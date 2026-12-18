"""Linear main story (PLAN-20261218-05): every act is one chain of quests, boss 1 to the last boss.

LINE[file]  -> quest keys of the act's main line, in the order they must be done
SIDE[file]  -> optional quests hanging off the line: key -> parent key (not needed for the act's final quest)
apply()     -> rewrites deps and positions in place (quest keys, and so quest ids and progress, stay the same)
Quest text lives in gen_quests.py / quest_text_th.py as before; only the order is decided here."""

LINE = {
 'act1_wanderer': ['welcome', 'origin', 'path', 'hunt_start', 'chaos_night', 'bonescaller', 'graveyard', 'mutant',
                   'compass', 'first_dungeon', 'wroughtnaut', 'act1_done'],
 'act2_wilds': ['wild_intro', 'umvuthana', 'umvuthi', 'yeti', 'frostmaw', 'sandworm', 'pirates', 'kraken', 'act2_done'],
 'act3_depths': ['depths_intro', 'dwarf_city', 'skeleton_king', 'undergarden', 'forgotten_guardian', 'void_blossom',
                 'warden', 'otherside', 'stalker', 'act3_done'],
 'act4_fire_sky': ['fire_sky_intro', 'aether', 'slider', 'valkyrie_queen', 'sun_spirit', 'helvar', 'ashlord',
                   'netherite_monstrosity', 'gauntlet', 'ignis', 'act4_done'],
 'boss_hunt': ['hunt_end_intro', 'pumpkinhead', 'doppelganger', 'harbinger', 'leviathan', 'scylla', 'maledictus',
               'ender_dragon', 'ender_guardian', 'slayer'],
}
SIDE = {
 'act2_wilds': {'lich': 'yeti', 'corrupted_champion': 'sandworm', 'cornelia': 'pirates', 'maze_mother': 'cornelia',
                'dino_amber': 'wild_intro', 'dino_raptor': 'dino_amber', 'dino_tame': 'dino_amber', 'dino_armor': 'dino_raptor'},
 'act3_depths': {'mythril_pick': 'dwarf_city', 'ancient_remnant': 'depths_intro'},
 'act4_fire_sky': {'eye_storm': 'aether', 'wither': 'netherite_monstrosity', 'wildfire': 'fire_sky_intro'},
 'boss_hunt': {'obsidilith': 'ender_dragon'},
}
MOVE = {'maledictus': 'boss_hunt'}  # quest key -> chapter file it moves to (the key, and so the quest id, is kept)

# What a player should be wearing before starting the act (shown in the chapter title; the HUD keeps the short title)
READY = {
 'act1_wanderer': ('Iron armor', 'เกราะเหล็ก'),
 'act2_wilds': ('Full iron or diamond armor', 'เกราะเหล็กครบชุดหรือเกราะเพชร'),
 'act3_depths': ('Diamond armor + Rare gear', 'เกราะเพชร + ของระดับ Rare'),
 'act4_fire_sky': ('Enchanted diamond or netherite + Epic gear', 'เกราะเพชรลงมนตร์หรือเนเธอไรต์ + ของระดับ Epic'),
 'boss_hunt': ('Netherite or dragonsteel + Mythic gear', 'เนเธอไรต์หรือ Dragonsteel + ของระดับ Mythic'),
}


def apply(chapters):
    by_file = {c['file']: c for c in chapters}
    for key, dest in MOVE.items():
        for c in chapters:
            for q in list(c['quests']):
                if q['key'] == key and c['file'] != dest:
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
    return by_file
