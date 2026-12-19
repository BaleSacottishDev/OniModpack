"""Linear main story (PLAN-20261218-05, 7 acts since PLAN-20261219-01): every act is one chain of quests, boss 1 to the last boss.

FILES[n-1]  -> chapter file of act n (chapter ids come from the file name, so the five old files were kept)
LINE[file]  -> quest keys of the act's main line, in the order they must be done
SIDE[file]  -> optional quests hanging off the line: key -> parent key (not needed for the act's final quest)
apply()     -> moves quests to their act, rewrites deps and positions in place (quest keys, and so quest ids and progress, stay the same)
The boss order itself lives in boss_table.py (MAIN, SIDE); LINE adds the non-boss steps around it and is checked against it.
Quest text lives in gen_quests.py / quest_text_th.py / boss_table.py; only the order is decided here."""
import boss_table as BT

FILES = ['act1_wanderer', 'act2_wilds', 'act3_depths', 'act4_fire_sky', 'act5_burning', 'act6_dark', 'boss_hunt']
_MC = ['gate_minecells', 'conjunctivius', 'concierge'] if BT.MINECELLS_MAIN else []
LINE = {
 'act1_wanderer': ['welcome', 'origin', 'path', 'hunt_start', 'chaos_night', 'bonescaller', 'graveyard', 'mutant',
                   'compass', 'first_dungeon', 'beheaded_knight', 'resurrected_knight', 'dead_king'] + _MC + ['wroughtnaut', 'act1_done'],
 'act2_wilds': ['wild_intro', 'overgrown_colossus', 'umvuthana', 'umvuthi', 'frostbitten_golem', 'frostmaw', 'yeti',
                'dune_sentinel', 'sandworm', 'pirates', 'kraken', 'act2_done'],
 'act3_depths': ['depths_intro', 'dwarf_city', 'skeleton_king', 'possessed_paladin', 'undergarden', 'forgotten_guardian',
                 'void_blossom', 'sculksaur', 'warden', 'otherside', 'stalker', 'last_of_deepslate',
                 'gate_abyss', 'abyss_elder', 'abyss_roka', 'abyss_crystal_golem', 'act3_done'],
 'act4_fire_sky': ['fire_sky_intro', 'aether', 'slider', 'valkyrie_queen', 'sun_spirit', 'cumulonimbus', 'gatekeeper',
                   'gate_starlight', 'starlight_golem', 'lunar_monstrosity', 'gate_pasterdream', 'black_beetle_mother', 'aaroncos', 'act4_done'],
 'act5_burning': ['burning_intro', 'withered_abomination', 'helvar', 'ashlord', 'netherite_monstrosity', 'gauntlet',
                  'ignited_revenant', 'ignis', 'gate_astral', 'void_titan', 'void_visage', 'act5_done'],
 'act6_dark': ['hunt_end_intro', 'pumpkinhead', 'doppelganger', 'harbinger', 'leviathan', 'scylla', 'maledictus',
               'return_astral', 'tower_of_malice', 'anomal', 'void_giant', 'act6_done'],
 'boss_hunt': ['end_intro', 'enter_remnants', 'gravebound_warden', 'ossukage', 'forgotten_watcher', 'hollow_sovereign',
               'return_abyss', 'nightblade', 'ender_dragon', 'endstone_golem', 'ender_golem', 'ender_guardian', 'obliterator', 'slayer'],
}
# optional quests that are not bosses (the optional bosses come from boss_table.SIDE)
SIDE = {
 'act1_wanderer': {} if BT.MINECELLS_MAIN else {'gate_minecells': 'first_dungeon'},
 'act2_wilds': {'dino_amber': 'wild_intro', 'dino_raptor': 'dino_amber', 'dino_tame': 'dino_amber', 'dino_armor': 'dino_raptor'},
 'act3_depths': {'mythril_pick': 'dwarf_city'},
 'act4_fire_sky': {}, 'act5_burning': {}, 'act6_dark': {}, 'boss_hunt': {},
}
for _key, _name, _ents, _act, _dim, _parent in BT.SIDE:
    if _parent: SIDE[FILES[_act - 1]][_key] = _parent
# quest link (shown locked) from the act of part I to the first quest of part II of a two-part dimension: file -> (linked quest, next to)
LINKS = {'act3_depths': ('return_abyss', 'abyss_crystal_golem'), 'act5_burning': ('return_astral', 'void_visage')}

for _n, _f in enumerate(FILES):  # the boss order of LINE must be the order of the central table
    _bosses = [r[0] for r in BT.MAIN[_n + 1]]
    assert [k for k in LINE[_f] if k in _bosses] == _bosses, (_f, _bosses)
    assert LINE[_f][-1] == BT.ACT_FINAL[_n + 1], _f

# What a player should be wearing before starting the act (shown in the chapter title; the HUD keeps the short title)
READY = {
 'act1_wanderer': ('Iron armor', 'เกราะเหล็ก'),
 'act2_wilds': ('Full iron or diamond armor', 'เกราะเหล็กครบชุดหรือเกราะเพชร'),
 'act3_depths': ('Diamond armor + Rare gear', 'เกราะเพชร + ของระดับ Rare'),
 'act4_fire_sky': ('Enchanted diamond armor + Epic gear', 'เกราะเพชรลงมนตร์ + ของระดับ Epic'),
 'act5_burning': ('Netherite armor + Epic gear', 'เกราะเนเธอไรต์ + ของระดับ Epic'),
 'act6_dark': ('Netherite or Ignitium + Mythic gear', 'เนเธอไรต์หรือ Ignitium + ของระดับ Mythic'),
 'boss_hunt': ('The best gear in the realm', 'ของที่ดีที่สุดในแผ่นดิน'),
}


def apply(chapters):
    by_file = {c['file']: c for c in chapters}
    home = {k: f for f in FILES for k in list(LINE[f]) + list(SIDE[f])}
    for c in chapters:  # move quests to the act they belong to now (the key, and so the quest id, is kept)
        for q in list(c['quests']):
            dest = home.get(q['key'])
            if dest and c['file'] != dest:
                c['quests'].remove(q)
                by_file[dest]['quests'].append(q)
    for file, line in LINE.items():
        ch, side = by_file[file], SIDE.get(file, {})
        quests = {q['key']: q for q in ch['quests']}
        assert set(quests) == set(line) | set(side), (file, sorted(set(quests) ^ (set(line) | set(side))))
        assert line[-1] == ch['final'], file
        used = set()
        for i, k in enumerate(line):
            q = quests[k]
            q['deps'], q['x'], q['y'] = ([line[i - 1]] if i else []), i * 2, 0
            q['next'] = line[i + 1] if i + 1 < len(line) else None
            q['main_line'] = True
            used.add((q['x'], q['y']))
        if not quests[line[-1]]['next']:  # the act's final quest points at the first quest of the next act
            files = list(LINE)
            if files.index(file) + 1 < len(files): quests[line[-1]]['next'] = LINE[files[files.index(file) + 1]][0]
        todo = dict(side)
        while todo:
            progress = False
            for k, parent in list(todo.items()):
                p = quests[parent]
                if parent in todo:
                    continue
                signs = (-1, 1) if p['y'] == 0 else ((-1,) if p['y'] < 0 else (1,))
                spot = next(((p['x'] + dx, p['y'] + sg * 2) for dx in (0, 1, -1, 2, -2, 3) for sg in signs
                             if (p['x'] + dx, p['y'] + sg * 2) not in used and p['x'] + dx >= 0), None)
                assert spot, k
                q = quests[k]
                q['deps'], q['x'], q['y'] = [parent], spot[0], spot[1]
                q['optional'] = True
                used.add(spot)
                del todo[k]
                progress = True
            assert progress, todo
        if file in LINKS:  # the link sits under the last quest of part I
            target, near = LINKS[file]
            p = quests[near]
            spot = next((p['x'] + dx, sg * 2) for dx in (0, 1, -1, 2) for sg in (1, -1) if (p['x'] + dx, sg * 2) not in used)
            ch['links'] = [(target, spot[0], spot[1])]
    return by_file
