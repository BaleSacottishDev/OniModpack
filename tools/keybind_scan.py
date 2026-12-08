#!/usr/bin/env python3
# run: 4 (constant pools)
"""Scan every client-side mod jar in the pack for default key bindings.

Runs in CI (needs network + javap). For each pack/mods/*.pw.toml that is not server-only it downloads the jar,
finds classes that reference KeyMapping, disassembles them with javap and records, for every constructor call
(`new X ... X.<init>`) in those classes, the string / int / static-field arguments. Key codes are GLFW constants
(inlined by javac), so `name + key + modifier + conflict context` can be read back from the bytecode.

Output: TSV on stdout. Columns: mod, class, new-type, strings, ints, statics, english names (from en_us.json).
"""
import io
import json
import os
import re
import subprocess
import sys
import tempfile
import tomllib
import urllib.request
import zipfile

MODS_DIR = sys.argv[1] if len(sys.argv) > 1 else "pack/mods"
KM = b"net/minecraft/client/KeyMapping"


def jar_url(meta):
    d = meta["download"]
    if "url" in d:
        return d["url"]
    fid = meta["update"]["curseforge"]["file-id"]
    return f"https://mediafilez.forgecdn.net/files/{fid // 1000}/{fid % 1000}/{meta['filename']}"


def walk_jar(zf, prefix, out_classes, out_lang):
    for name in zf.namelist():
        if name.endswith(".jar"):
            try:
                inner = zipfile.ZipFile(io.BytesIO(zf.read(name)))
                walk_jar(inner, prefix + name + "!", out_classes, out_lang)
            except Exception:
                pass
        elif name.endswith(".class"):
            data = zf.read(name)
            if KM in data:
                out_classes[prefix + name] = data
        elif re.search(r"assets/[^/]+/lang/en_us\.json$", name):
            try:
                out_lang.update(json.loads(zf.read(name).decode("utf-8", "replace")))
            except Exception:
                pass


INT_RE = re.compile(r"\b(?:iconst_(m1|\d)|bipush\s+(-?\d+)|sipush\s+(-?\d+)|ldc(?:_w)?\s+#\d+\s+//\s+int\s+(-?\d+))")
STR_RE = re.compile(r"ldc(?:_w)?\s+#\d+\s+//\s+String\s+(.*)$")
STATIC_RE = re.compile(r"getstatic\s+#\d+\s+//\s+Field\s+(\S+)")
NEW_RE = re.compile(r"\bnew\s+#\d+\s+//\s+class\s+(\S+)")
INIT_RE = re.compile(r"invokespecial\s+#\d+\s+//\s+Method\s+(\S+)\.\"<init>\"")


def scan_disasm(text):
    """Yield (newtype, strings, ints, statics) for each constructor call frame."""
    stack = []  # frames: [type, strings, ints, statics]
    for line in text.splitlines():
        if line.strip() == "Code:":
            stack = []
        m = NEW_RE.search(line)
        if m:
            stack.append([m.group(1), [], [], []])
            continue
        if not stack:
            continue
        top = stack[-1]
        m = STR_RE.search(line)
        if m:
            top[1].append(m.group(1).strip())
        m = INT_RE.search(line)
        if m:
            v = next(g for g in m.groups() if g is not None)
            top[2].append(-1 if v == "m1" else int(v))
        m = STATIC_RE.search(line)
        if m:
            top[3].append(m.group(1).split(":")[0])
        m = INIT_RE.search(line)
        if m:
            f = stack.pop()
            if f[1] or f[2]:
                yield f
            if stack:  # nested constructor result is an argument of the outer one
                stack[-1][1].extend(f[1])
                stack[-1][2].extend(f[2])
                stack[-1][3].extend(f[3])


DUMP = {}  # mod -> class-name regex, from env KEYBIND_DUMP="mod=regex;mod=regex"
for part in filter(None, os.environ.get("KEYBIND_DUMP", "").split(";")):
    k, v = part.split("=", 1)
    DUMP[k] = re.compile(v)
KEEP = re.compile(r"(ldc|push|iconst|getstatic|putstatic|invoke|\bnew\b|Code:|^\s*(public|private|protected|static|final))")


def dump_mod(mod, zf, rx, out):
    found = {}
    def walk(z):
        for n in z.namelist():
            if n.endswith(".jar"):
                try:
                    walk(zipfile.ZipFile(io.BytesIO(z.read(n))))
                except Exception:
                    pass
            elif n.endswith(".class") and rx.search(n):
                found[n] = z.read(n)
            elif re.search(r"lang/en_us\.json$", n):
                try:
                    for k, v in json.loads(z.read(n).decode("utf-8", "replace")).items():
                        if re.search(r"key", k, re.I) and not k.startswith("key.categor"):
                            out.write(f"LANG {mod} {k} = {v}\n")
                except Exception:
                    pass
    walk(zf)
    with tempfile.TemporaryDirectory() as td:
        for i, (n, b) in enumerate(sorted(found.items())[:40]):
            p = os.path.join(td, f"d{i}.class")
            with open(p, "wb") as fh:
                fh.write(b)
            txt = subprocess.run(["javap", "-c", "-p", p], capture_output=True, text=True).stdout
            out.write(f"===== {mod} {n}\n")
            out.writelines(l + "\n" for l in txt.splitlines() if KEEP.search(l))
            cp = subprocess.run(["javap", "-v", p], capture_output=True, text=True).stdout
            out.writelines("CP " + l.strip() + "\n" for l in cp.splitlines()
                           if "Utf8" in l and ("\\u0001" in l or "\u0001" in l or re.search(r"Utf8 (key|keys|keybind)", l)))


def main():
    dump_out = open("ci/keybinds-dump.txt", "w") if DUMP else None
    print("mod\tclass\tnew\tstrings\tints\tstatics\tnames")
    for fn in sorted(os.listdir(MODS_DIR)):
        if not fn.endswith(".pw.toml"):
            continue
        with open(os.path.join(MODS_DIR, fn), "rb") as fh:
            meta = tomllib.load(fh)
        if meta.get("side") == "server":
            continue
        mod = fn[: -len(".pw.toml")]
        try:
            req = urllib.request.Request(jar_url(meta), headers={"User-Agent": "keybind-scan"})
            data = urllib.request.urlopen(req, timeout=120).read()
            zf = zipfile.ZipFile(io.BytesIO(data))
        except Exception as e:
            print(f"{mod}\t!download failed: {e}", file=sys.stderr)
            print(f"{mod}\t!DOWNLOAD_FAILED\t\t\t\t\t")
            continue
        if dump_out is not None:
            if mod in DUMP:
                dump_mod(mod, zf, DUMP[mod], dump_out)
            continue
        classes, lang = {}, {}
        walk_jar(zf, "", classes, lang)
        if not classes:
            continue
        with tempfile.TemporaryDirectory() as td:
            paths = []
            for i, (name, b) in enumerate(classes.items()):
                p = os.path.join(td, f"c{i}.class")
                with open(p, "wb") as fh:
                    fh.write(b)
                paths.append((name, p))
            for name, p in paths:
                try:
                    out = subprocess.run(["javap", "-c", "-p", p], capture_output=True, text=True, timeout=60).stdout
                except Exception:
                    continue
                for newtype, strs, ints, statics in scan_disasm(out):
                    keys = [s for s in strs if s.startswith("key.") or "key" in s.lower()]
                    if not keys and "KeyMapping" not in newtype:
                        # enum-style holders (e.g. Create's AllKeys): keep only if an int looks like a key code
                        if not any(32 <= v <= 348 for v in ints):
                            continue
                    names = "; ".join(lang[s] for s in strs if s in lang)
                    print("\t".join([mod, name.split("!")[-1], newtype, " | ".join(strs), " ".join(map(str, ints)),
                                     " ".join(s.split("/")[-1] for s in statics), names]))
        sys.stdout.flush()


if __name__ == "__main__":
    main()
