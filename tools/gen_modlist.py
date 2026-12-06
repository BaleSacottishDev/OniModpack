#!/usr/bin/env python3
"""Regenerates docs/MODLIST.md from mods.csv."""
import csv, os
root = os.path.join(os.path.dirname(__file__), '..')
rows = list(csv.DictReader(open(os.path.join(root, 'mods.csv'), encoding='utf-8')))
names = {'core': 'Core', 'factions': 'Races & factions (เผ่าและฝ่ายต่าง ๆ)', 'create-addon': 'Create addons', 'aeronautics-addon': 'Aeronautics / Sable addons',
         'gameplay': 'Gameplay', 'tooling': 'Quests & scripting', 'qol': 'Quality of life', 'debug': 'Debug / crash helpers',
         'performance': 'Performance', 'shader': 'Shaders', 'library': 'Libraries'}
out = ['# Mod list', '', f'{len(rows)} entries, Minecraft 1.21.1, NeoForge. Generated from `mods.csv` by `tools/gen_modlist.py`.', '',
       'Side: `both` = client + server, `client` = client only (not in the server pack), `server` = server only.', '']
for g, title in names.items():
    rs = [r for r in rows if r['group'] == g]
    if not rs: continue
    out += [f'## {title} ({len(rs)})', '', '| Mod | Version | Side | Source |', '|---|---|---|---|']
    for r in rs:
        url = (f"https://modrinth.com/project/{r['project_id']}" if r['source'] == 'modrinth'
               else f"https://www.curseforge.com/projects/{r['project_id']}")
        out.append(f"| [{r['slug']}]({url}) | {r['version']} | {r['side']} | {r['source']} |")
    out.append('')
open(os.path.join(root, 'docs', 'MODLIST.md'), 'w', encoding='utf-8').write('\n'.join(out))
print('ok', len(rows))
