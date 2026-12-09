#!/usr/bin/env python3
"""Regenerates docs/MODLIST.md from mods.csv."""
import csv, os
root = os.path.join(os.path.dirname(__file__), '..')
rows = list(csv.DictReader(open(os.path.join(root, 'mods.csv'), encoding='utf-8')))
info = {r['slug']: r for r in csv.DictReader(open(os.path.join(root, 'tools', 'mod_info.tsv'), encoding='utf-8'), delimiter='\t')}
missing = [r['slug'] for r in rows if r['slug'] not in info]
if missing: raise SystemExit(f'tools/mod_info.tsv is missing: {missing}')
names = {'core': 'Core', 'factions': 'Races & factions (เผ่าและฝ่ายต่าง ๆ)', 'companions': 'Companions (ผู้ช่วย)', 'create-addon': 'Create addons', 'aeronautics-addon': 'Aeronautics / Sable addons',
         'magic-addon': "Iron's Spells addons (ส่วนเสริมเวทมนตร์)", 'bosses': 'Monsters & bosses (มอนสเตอร์และบอส)', 'combat': 'Combat & weapons (การต่อสู้และอาวุธ)', 'gameplay': 'Gameplay', 'worldgen': 'World, dimensions & structures (โลก มิติ และสิ่งก่อสร้าง)', 'food': "Food (อาหาร ส่วนเสริม Farmer's Delight)", 'ambience': 'Ambience & animation (บรรยากาศ ฝั่ง client)', 'tooling': 'Quests & scripting', 'qol': 'Quality of life', 'debug': 'Debug / crash helpers',
         'performance': 'Performance', 'shader': 'Shaders', 'library': 'Libraries'}
out = ['# Mod list', '', f'{len(rows)} entries, Minecraft 1.21.1, NeoForge. Generated from `mods.csv` by `tools/gen_modlist.py`.', '',
       'Author and Thai description come from `tools/mod_info.tsv` (authors as listed on Modrinth / CurseForge).', '', 'Side: `both` = client + server, `client` = client only (not in the server pack), `server` = server only.', '']
for g, title in names.items():
    rs = [r for r in rows if r['group'] == g]
    if not rs: continue
    out += [f'## {title} ({len(rs)})', '', '| Mod | Author | What it does | Version | Side | Source |', '|---|---|---|---|---|---|']
    for r in rs:
        url = (f"https://modrinth.com/project/{r['project_id']}" if r['source'] == 'modrinth'
               else f"https://www.curseforge.com/projects/{r['project_id']}")
        m = info[r['slug']]
        out.append(f"| [{m['name']}]({url}) | {m['author']} | {m['desc_th']} | {r['version']} | {r['side']} | {r['source']} |")
    out.append('')
open(os.path.join(root, 'docs', 'MODLIST.md'), 'w', encoding='utf-8').write('\n'.join(out))
print('ok', len(rows))
