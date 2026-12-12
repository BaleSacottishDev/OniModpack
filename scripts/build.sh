#!/usr/bin/env bash
# Builds everything into build/:
#   <name>-<ver>.mrpack           -> import into Prism Launcher (small, mods downloaded by the launcher)
#   <name>-<ver>-full.mrpack      -> same, with CurseForge-only jars embedded (fallback)
#   <name>-<ver>-curseforge.zip   -> import into the CurseForge app
#   <name>-<ver>-server.zip       -> dedicated server (NeoForge + server-side mods + start scripts)
# Requires: packwiz, java 21, curl, zip.   usage: scripts/build.sh [client|server|all]
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
PACKWIZ="${PACKWIZ:-packwiz}"
WHAT="${1:-all}"
cd "$ROOT"
toml() { grep -E "^$1 = " pack/pack.toml | head -n1 | sed -E 's/^[^=]+= "(.*)"/\1/'; }
NAME="$(toml name | tr ' ' '-')"; VER="$(toml version)"; NEO="$(toml neoforge)"
OUT="$ROOT/build"; mkdir -p "$OUT"
BOOTSTRAP_URL="https://github.com/packwiz/packwiz-installer-bootstrap/releases/latest/download/packwiz-installer-bootstrap.jar"
# download packwiz-installer directly: the bootstrap's own update check uses the GitHub API, which rate-limits CI (HTTP 403)
INSTALLER_URL="https://github.com/packwiz/packwiz-installer/releases/latest/download/packwiz-installer.jar"

(cd pack && "$PACKWIZ" refresh)

if [ "$WHAT" = client ] || [ "$WHAT" = all ]; then
  # full .mrpack: CurseForge-only jars embedded inside (fallback if a launcher refuses CurseForge links)
  (cd pack && "$PACKWIZ" modrinth export -o "$OUT/$NAME-$VER-full.mrpack")
  # small .mrpack: every mod is only a download link (Modrinth + CurseForge CDN), the launcher fetches them itself
  python3 "$ROOT/tools/slim_mrpack.py" "$ROOT/pack" "$OUT/$NAME-$VER-full.mrpack" "$OUT/$NAME-$VER.mrpack"
  # CurseForge zip: swap Modrinth metadata for CurseForge metadata where the exact same jar is on CurseForge
  # (fingerprint match via `packwiz curseforge detect`), so the CurseForge app downloads those mods itself.
  # Only jars that are not on CurseForge stay bundled inside the zip.
  CFP="$OUT/cfpack"; rm -rf "$CFP"; cp -r pack "$CFP"
  # tools/cf_pins.tsv: mods whose Modrinth jar is a different build than the CurseForge file, so detect can't match
  # them. Point their metadata at the pinned CurseForge file (CurseForge rejects packs that bundle these jars).
  while IFS=$'\t' read -r slug pid fid cfname _; do
    case "$slug" in ''|'#'*) continue ;; esac
    meta="$CFP/mods/$slug.pw.toml"; [ -f "$meta" ] || continue
    sha1="$(curl -fsSL "https://mediafilez.forgecdn.net/files/$((fid / 1000))/$((fid % 1000))/$cfname" | sha1sum | cut -d' ' -f1)"
    { grep -E '^name = ' "$meta"; printf 'filename = "%s"\n' "$cfname"; grep -E '^side = ' "$meta"
      printf '\n[download]\nhash-format = "sha1"\nhash = "%s"\nmode = "metadata:curseforge"\n' "$sha1"
      printf '\n[update]\n[update.curseforge]\nfile-id = %s\nproject-id = %s\n' "$fid" "$pid"; } > "$meta.new"
    mv "$meta.new" "$meta"
  done < "$ROOT/tools/cf_pins.tsv"
  for meta in "$CFP"/mods/*.pw.toml; do
    grep -q '^\[update.modrinth\]' "$meta" || continue
    url="$(grep -E '^url = ' "$meta" | head -n1 | sed -E 's/^url = "(.*)"/\1/')"
    fname="$(grep -E '^filename = ' "$meta" | head -n1 | sed -E 's/^filename = "(.*)"/\1/')"
    curl -fsSL -o "$CFP/mods/$fname" "$url" && rm "$meta"
  done
  (cd "$CFP" && "$PACKWIZ" refresh >/dev/null && "$PACKWIZ" curseforge detect && "$PACKWIZ" refresh >/dev/null)
  # jars made by this pack (compat/, dice) may stay bundled; anything else fails CurseForge's redistribution check
  for jar in "$CFP"/mods/*.jar; do
    [ -f "$jar" ] || continue
    case "$(basename "$jar")" in dragonfall_*|handson_apothic-*) continue ;; esac
    echo "::warning::$(basename "$jar") is bundled in the CurseForge zip (no CurseForge match); add it to tools/cf_pins.tsv"
  done
  echo "CurseForge pack: $(grep -l '^\[update.curseforge\]' "$CFP"/mods/*.pw.toml | wc -l) mods linked to CurseForge, $(ls "$CFP"/mods/*.jar 2>/dev/null | wc -l) jars bundled"
  (cd "$CFP" && "$PACKWIZ" curseforge export -s client -o "$OUT/$NAME-$VER-curseforge.zip")
  rm -rf "$CFP"
fi

if [ "$WHAT" = server ] || [ "$WHAT" = all ]; then
  SRV="$OUT/server"; rm -rf "$SRV"; mkdir -p "$SRV"
  curl -fsSL -o "$OUT/neoforge-installer.jar" \
    "https://maven.neoforged.net/releases/net/neoforged/neoforge/$NEO/neoforge-$NEO-installer.jar"
  (cd "$SRV" && java -jar "$OUT/neoforge-installer.jar" --installServer . >/dev/null)
  rm -f "$SRV"/*installer*.log
  curl -fsSL -o "$OUT/packwiz-installer-bootstrap.jar" "$BOOTSTRAP_URL"
  curl -fsSL -o "$OUT/packwiz-installer.jar" "$INSTALLER_URL"
  # serve the pack locally and let packwiz-installer pull only server-side files
  (cd pack && "$PACKWIZ" serve --port 8089) & SERVE_PID=$!
  trap 'kill $SERVE_PID 2>/dev/null || true' EXIT
  for i in $(seq 1 30); do curl -fs http://localhost:8089/pack.toml >/dev/null && break; sleep 1; done
  (cd "$SRV" && java -jar "$OUT/packwiz-installer-bootstrap.jar" --bootstrap-no-update --bootstrap-main-jar "$OUT/packwiz-installer.jar" -g -s server http://localhost:8089/pack.toml)
  kill $SERVE_PID 2>/dev/null || true
  # keep the installer + its manifest (packwiz.json) so start.bat/start.sh can update this server in place
  cp "$OUT/packwiz-installer-bootstrap.jar" "$OUT/packwiz-installer.jar" "$SRV/"
  cp pack/pack.toml "$SRV/pack-installed.toml"
  # PACK_URL = public URL of the published pack.toml (see scripts/publish-pack.sh); empty = no auto update
  if [ -n "${PACK_URL:-}" ]; then printf '%s\r\n' "$PACK_URL" > "$SRV/pack-url.txt"; fi
  cp server/start.sh server/start.bat server/panel-start.sh server/panel-start.bat server/server.properties server/README-SERVER.md "$SRV/"
  cat server/user_jvm_args.txt > "$SRV/user_jvm_args.txt"
  chmod +x "$SRV/start.sh" "$SRV/panel-start.sh" "$SRV/run.sh" 2>/dev/null || true
  (cd "$SRV" && zip -qr "$OUT/$NAME-$VER-server.zip" .)
fi
ls -lh "$OUT"
