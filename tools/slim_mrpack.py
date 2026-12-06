#!/usr/bin/env python3
"""Turn a packwiz .mrpack (CurseForge jars embedded in overrides/) into a small .mrpack whose
CurseForge mods are download links to the CurseForge CDN, so the launcher downloads them itself.
usage: slim_mrpack.py <pack dir> <full.mrpack> <out.mrpack>"""
import hashlib, json, os, re, sys, urllib.parse, zipfile

pack_dir, src, dst = sys.argv[1:4]
cf = {}  # filename -> (file_id, side)
for root, _, files in os.walk(pack_dir):
    for f in files:
        if not f.endswith('.pw.toml'):
            continue
        t = open(os.path.join(root, f), encoding='utf-8').read()
        m = re.search(r'^file-id = (\d+)$', t, re.M)
        if not m:
            continue
        fn = re.search(r'^filename = "(.*)"$', t, re.M).group(1)
        side = (re.search(r'^side = "(.*)"$', t, re.M) or [None, 'both'])[1]
        cf[fn] = (m.group(1), side)

zin = zipfile.ZipFile(src)
index = json.loads(zin.read('modrinth.index.json'))
moved = 0
with zipfile.ZipFile(dst, 'w', zipfile.ZIP_DEFLATED) as zout:
    for info in zin.infolist():
        name = info.filename
        if name == 'modrinth.index.json':
            continue
        parts = name.split('/', 1)
        base = os.path.basename(name)
        if len(parts) == 2 and parts[0] in ('overrides', 'client-overrides', 'server-overrides') and base in cf:
            data = zin.read(info)
            fid, side = cf[base]
            url = 'https://mediafilez.forgecdn.net/files/%s/%d/%s' % (fid[:4], int(fid[4:]), urllib.parse.quote(base))
            env = {'client': 'required', 'server': 'required'}
            if parts[0] == 'client-overrides' or side == 'client':
                env['server'] = 'unsupported'
            if parts[0] == 'server-overrides' or side == 'server':
                env['client'] = 'unsupported'
            index['files'].append({
                'path': parts[1],
                'hashes': {'sha1': hashlib.sha1(data).hexdigest(), 'sha512': hashlib.sha512(data).hexdigest()},
                'env': env, 'downloads': [url], 'fileSize': len(data)})
            moved += 1
            continue
        zout.writestr(info, zin.read(info))
    zout.writestr('modrinth.index.json', json.dumps(index, indent=1))
print('slim mrpack: %d CurseForge jars turned into links -> %s (%.1f MB)' % (moved, dst, os.path.getsize(dst) / 1e6))
