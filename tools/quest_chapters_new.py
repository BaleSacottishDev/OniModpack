"""New side chapters of PLAN-20261213-05 (v0.15.0), imported by tools/gen_quests.py.
Checklist chapters (biomes, structures, monsters) are built from short tables; every quest carries its own Thai text
(th=dict(t=title, s=subtitle, d=[lines])). Ids of biomes / structures / entities were read from the mod jars of this
pack version, and dragonfall_selfcheck.js checks them again on server start (CI smoke test)."""

def build(Q, C, I, K, A, B, S, XP, LV, IT):
    chapters = []

    def pretty(rid):
        return ' '.join(w.capitalize() for w in rid.split(':')[1].split('/')[-1].replace('_', ' ').split())

    def checklist(file, title, th_title, sub, th_sub, icon, group, intro, th_intro, entries, per_row=7, milestone_lv=(5, 10, 15, 25)):
        """entries: (key, task, icon, en_title, en_line, th_line, xp). An intro quest, the entries on a grid and
        4 milestone quests (25/50/75/100%) that need that many of the entries (min_required_dependencies)."""
        qs = [Q(file + '_intro', title, icon, intro, [C()], [XP(50)], [], 0, 0, 'gear', sub=sub,
                th=dict(t=th_title, s=th_sub, d=th_intro))]
        keys = []
        for n, (key, task, ic, en_t, en_line, th_line, xp) in enumerate(entries):
            row, col = divmod(n, per_row)
            qs.append(Q(key, en_t, ic, [en_line], [task], [XP(xp)], [file + '_intro'], 2 + col, row - 2,
                        sub=None, th=dict(t=en_t, d=[th_line]), hide_lines=True))
            keys.append(key)
        total = len(keys)
        rows = (total + per_row - 1) // per_row
        for i, pct in enumerate((25, 50, 75, 100)):
            need = max(1, round(total * pct / 100))
            qs.append(Q('%s_m%d' % (file, pct), '%s: %d%%' % (title, pct), icon,
                        ['Complete %d of the %d quests in this chapter' % (need, total)], [C()], [LV(milestone_lv[i])], keys,
                        3 + per_row, i * max(1, rows) / 4.0 - 2, 'hexagon' if pct == 100 else 'diamond', min_deps=need, hide_lines=True,
                        sub='Milestone', th=dict(t='%s: %d%%' % (th_title, pct), s='เป้าหมายสะสม',
                                                  d=['ทำเควสในบทนี้ให้ครบ %d จาก %d ข้อ' % (need, total)])))
        chapters.append(dict(file=file, title=title, icon=icon, sub=sub, th=(th_title, th_sub), quests=qs, final=None,
                             side=True, group=group))

    # ---------------------------------------------------------------- Biome Explorer
    def biome(rid, mod, mod_th=None, name=None, xp=100):
        name = name or pretty(rid)
        return ('biome_' + rid.replace(':', '_'), B(rid), 'naturescompass:naturescompass', name,
                'Visit the %s biome (%s). Nature\'s Compass can find it' % (name, mod),
                'ไปเยือน biome %s (%s) ใช้ Nature\'s Compass หาได้' % (name, mod_th or mod), xp)
    V, BOP = 'Minecraft', "Biomes O' Plenty"
    over = [biome('minecraft:' + b, V) for b in (
        'cherry_grove', 'mushroom_fields', 'badlands', 'eroded_badlands', 'jungle', 'bamboo_jungle', 'ice_spikes', 'mangrove_swamp',
        'dark_forest', 'flower_forest', 'old_growth_spruce_taiga', 'frozen_peaks', 'lush_caves', 'dripstone_caves', 'deep_dark',
        'warm_ocean', 'deep_frozen_ocean')]
    over += [biome('biomesoplenty:' + b, BOP) for b in (
        'lavender_field', 'redwood_forest', 'mystic_grove', 'ominous_woods', 'bayou', 'rainforest', 'tropics', 'volcano',
        'hot_springs', 'jade_cliffs', 'snowblossom_grove', 'auroral_garden', 'maple_woods', 'jacaranda_glade', 'wasteland',
        'dead_forest', 'pumpkin_patch', 'origin_valley', 'glowing_grotto', 'spider_nest', 'fungal_jungle', 'lush_desert', 'tundra')]
    checklist('explore_overworld', 'Biome Explorer: The Overworld', 'นักสำรวจ biome: โลกปกติ',
              'Vanilla and Biomes O\' Plenty biomes', 'biome ของเกมและ Biomes O\' Plenty', 'naturescompass:naturescompass', 'explore',
              ['The world is wide. Visit its biomes: Nature\'s Compass points to any biome you name',
               'Quests here can be done in any order. Milestones reward you at 25, 50, 75 and 100%'],
              ['โลกนี้กว้างใหญ่ ออกไปเยือน biome ต่าง ๆ: Nature\'s Compass ชี้ไปยัง biome ที่ระบุชื่อได้',
               'เควสในบทนี้ทำลำดับไหนก็ได้ เป้าหมายสะสมให้รางวัลที่ 25, 50, 75 และ 100%'], over)
    other = [biome('minecraft:' + b, V, xp=150) for b in ('nether_wastes', 'crimson_forest', 'warped_forest', 'soul_sand_valley', 'basalt_deltas', 'end_highlands')]
    other += [biome('biomesoplenty:' + b, BOP, xp=150) for b in ('erupting_inferno', 'withered_abyss', 'crystalline_chasm', 'visceral_heap', 'undergrowth',
                                                                  'end_wilds', 'end_corruption', 'end_reef')]
    other += [biome('aether:' + b, 'The Aether', xp=150) for b in ('skyroot_meadow', 'skyroot_forest', 'skyroot_woodland', 'skyroot_grove')]
    other += [biome('deep_aether:' + b, 'Deep Aether', xp=150) for b in ('aerglow_forest', 'aerlavender_fields', 'golden_heights', 'golden_grove',
                                                                         'mystic_aerglow_forest', 'yagroot_swamp')]
    other += [biome('undergarden:' + b, 'The Undergarden', xp=150) for b in ('forgotten_field', 'smogstem_forest', 'wigglewood_forest', 'gronglegrowth',
                                                                             'frostfields', 'blood_mushroom_bog', 'infected_depths', 'dense_forest')]
    other += [biome('deeperdarker:' + b, 'Deeper and Darker', xp=150) for b in ('deeplands', 'echoing_forest', 'overcast_columns', 'blooming_caverns')]
    other.append(biome('vampirism:vampire_forest', 'Vampirism', xp=150))
    checklist('explore_worlds', 'Biome Explorer: Other Worlds', 'นักสำรวจ biome: โลกอื่น',
              'Nether, End, Aether, Undergarden and the Otherside', 'Nether, End, Aether, Undergarden และ Otherside', 'minecraft:ender_eye', 'explore',
              ['Other dimensions have biomes too. Their portals open as the main story goes on (see the Sealed Worlds page in Start Here)',
               'Nature\'s Compass works in every dimension'],
              ['มิติอื่นก็มี biome ของมันเอง ประตูมิติเปิดตามเส้นเรื่องหลัก (ดูหน้า โลกที่ถูกผนึก ในบทเริ่มต้น)',
               'Nature\'s Compass ใช้ได้ในทุกมิติ'], other)

    # ---------------------------------------------------------------- Ruins and Dungeons
    def place(rid, mod, name=None, xp=200, search=None):
        name = name or pretty(rid)
        search = search or rid.split(':')[1].split('/')[-1]
        return ('ruin_' + rid.replace(':', '_').replace('/', '_'), S(rid), 'explorerscompass:explorerscompass', name,
                'Find and step inside: %s (%s). Explorer\'s Compass: search "%s"' % (name, mod, search),
                'หาแล้วเข้าไปข้างใน: %s (%s) Explorer\'s Compass: ค้น "%s"' % (name, mod, search), xp)
    WDA = 'When Dungeons Arise'
    arise = [place('dungeons_arise:' + s, WDA) for s in (
        'abandoned_temple', 'aviary', 'bandit_towers', 'bandit_village', 'bathhouse', 'ceryneian_hind', 'coliseum', 'fishing_hut',
        'foundry', 'giant_mushroom', 'greenwood_pub', 'heavenly_challenger', 'heavenly_conqueror', 'heavenly_rider', 'illager_campsite',
        'illager_corsair', 'illager_fort', 'illager_galley', 'illager_windmill', 'infested_temple', 'jungle_tree_house', 'keep_kayra',
        'kisegi_sanctuary', 'lighthouse', 'mechanical_nest', 'merchant_campsite', 'mining_system', 'monastery', 'mushroom_village',
        'plague_asylum', 'scorched_mines', 'shiraz_palace', 'small_blimp', 'thornborn_towers', 'typhon', 'undead_pirate_ship', 'wishing_well')]
    checklist('ruins_arise', 'Ruins: When Dungeons Arise', 'ซากปรักหักพัง: When Dungeons Arise',
              'The great dungeons and towers of the world', 'ดันเจี้ยนและหอคอยใหญ่ทั่วโลก', 'minecraft:mossy_stone_bricks', 'explore',
              ['When Dungeons Arise fills the world with huge dungeons, ships and towers full of loot',
               'Step inside each one to tick it off. The Explorer\'s Compass finds them by name'],
              ['When Dungeons Arise สร้างดันเจี้ยน เรือ และหอคอยขนาดใหญ่ที่เต็มไปด้วยของทั่วโลก',
               'เข้าไปข้างในแต่ละแห่งเพื่อทำเควส Explorer\'s Compass หาได้จากชื่อ'], arise)
    lairs = [place('irons_spellbooks:' + s, "Iron's Spells") for s in (
        'catacombs', 'citadel', 'evoker_fort', 'ice_spider_den', 'mountain_tower', 'pyromancer_tower', 'mangrove_hut', 'ancient_battleground', 'impaled_icebreaker')]
    lairs += [place('iceandfire:' + s, 'Ice and Fire') for s in ('cyclops_cave', 'gorgon_temple', 'hydra_cave', 'mausoleum', 'pixie_village', 'siren_island')]
    lairs += [place('graveyard:' + s, 'The Graveyard') for s in ('crypt', 'large_graveyard', 'haunted_house', 'altar')]
    lairs += [place('illagerinvasion:' + s, 'Illager Invasion') for s in ('illager_fort', 'labyrinth', 'sorcerer_hut', 'firecaller_hut', 'illusioner_tower')]
    lairs += [place('friendsandfoes:' + s, 'Friends&Foes') for s in ('citadel', 'iceologer_cabin', 'illusioner_shack')]
    lairs += [place('vampirism:' + s, 'Vampirism') for s in ('hunter_camp', 'vampire_altar', 'crypt')]
    lairs += [place('discerning_the_eldritch:' + s, 'Discerning the Eldritch') for s in ('cultist_base', 'electromancer_tower', 'blood_cultist_hut')]
    lairs += [place('iss_magicfromtheeast:' + s, 'Magic From The East') for s in ('onmyoji_shrine', 'taoist_house')]
    checklist('ruins_lairs', 'Ruins: Mage Towers and Monster Lairs', 'ซากปรักหักพัง: หอคอยจอมเวทและรังอสูร',
              'Spell towers, beast caves, crypts and cult hideouts', 'หอเวท ถ้ำอสูร สุสาน และที่ซ่อนลัทธิ', 'irons_spellbooks:copper_spell_book', 'explore',
              ['Mages, monsters and cults build their own places. Many hold spell scrolls, rare loot or a mini-boss',
               'Step inside each one to tick it off'],
              ['จอมเวท อสูร และลัทธิต่าง ๆ มีที่ของตัวเอง หลายแห่งมี scroll เวท ของหายาก หรือมินิบอส',
               'เข้าไปข้างในแต่ละแห่งเพื่อทำเควส'], lairs)
    roads = [place('betterdungeons:' + s, "YUNG's Better Dungeons") for s in ('skeleton_dungeon', 'zombie_dungeon', 'spider_dungeon', 'small_dungeon', 'small_nether_dungeon')]
    roads.append(place('betterstrongholds:stronghold', "YUNG's Better Strongholds", 'Stronghold'))
    roads += [place('nova_structures:' + s, 'Dungeons and Taverns') for s in (
        'creeping_crypt', 'illager_manor', 'lone_citadel', 'ruin_town', 'hamlet', 'bunker', 'conduit_ruin', 'desert_ruins', 'jungle_ruins',
        'nether_keep', 'piglin_donjon', 'end_castle', 'shrine_tower')]
    roads += [place('medieval_buildings:' + s, 'Medieval Buildings') for s in ('fort', 'tower', 'ship')]
    roads += [place('kobolds:kobold_den', 'Kobolds'), place('dwarfs_tyranny:village', "Dwarf's Tyranny", 'Dwarf City', search='village'),
              place('apotheosis:tower_main', 'Apotheosis', 'Apotheosis Tower', search='tower'),
              place('aquamirae:pirate_ship', 'Aquamirae', 'Frozen Pirate Ship'),
              place('born_in_chaos_v1:mound_of_hounds', 'Born in Chaos'), place('born_in_chaos_v1:infernal_pumpkin', 'Born in Chaos'),
              place('alshanex_familiars:hunter_campsite', "Alshanex's Familiars")]
    checklist('ruins_roads', 'Ruins: Old Roads and Lost Places', 'ซากปรักหักพัง: ถนนเก่าและสถานที่ที่ถูกลืม',
              'Dungeons, crypts, castles and towns from many mods', 'ดันเจี้ยน สุสาน ปราสาท และเมืองจากหลายมอด', 'minecraft:cracked_stone_bricks', 'explore',
              ['Smaller places worth a detour: monster dungeons, a stronghold, crypts, castles, dwarf cities and kobold dens',
               'Step inside each one to tick it off'],
              ['สถานที่เล็ก ๆ ที่น่าแวะ: ดันเจี้ยนมอนสเตอร์ stronghold สุสาน ปราสาท เมืองคนแคระ และรัง Kobold',
               'เข้าไปข้างในแต่ละแห่งเพื่อทำเควส'], roads)

    # ---------------------------------------------------------------- Bestiary
    def mob(rid, mod, n=1, name=None, xp=None):
        name = name or pretty(rid)
        xp = xp or (100 if n > 1 else 150)
        what = ('%d %s' % (n, name)) if n > 1 else name
        return ('hunt_' + rid.replace(':', '_'), K(rid, n), 'minecraft:iron_sword', name,
                'Defeat %s (%s)' % (what, mod), 'ปราบ %s%s (%s)' % (name, (' %d ตัว' % n) if n > 1 else '', mod), xp)
    BIC, GY = 'Born in Chaos', 'The Graveyard'
    night = [mob('born_in_chaos_v1:' + m, BIC, n) for m, n in (
        ('dread_hound', 5), ('zombie_clown', 1), ('skeleton_thrasher', 3), ('bloody_gadfly', 5), ('pumpkin_bruiser', 1), ('fallen_chaos_knight', 1),
        ('nightmare_stalker', 1), ('zombie_bruiser', 3), ('skeleton_demoman', 3), ('restless_spirit', 3), ('lifestealer', 1), ('missioner', 1))]
    night += [mob('graveyard:' + m, GY, n) for m, n in (('revenant', 5), ('reaper', 3), ('wraith', 3), ('nightmare', 1), ('acolyte', 3),
                                                       ('corrupted_vindicator', 3), ('skeleton_creeper', 3))]
    night += [mob('mutantmonsters:' + m, 'Mutant Monsters') for m in ('mutant_skeleton', 'mutant_creeper', 'mutant_enderman')]
    night += [mob('illagerinvasion:' + m, 'Illager Invasion', n) for m, n in (('firecaller', 1), ('necromancer', 1), ('sorcerer', 1), ('basher', 3),
                                                                             ('provoker', 3), ('inquisitor', 1), ('alchemist', 1))]
    night += [mob('friendsandfoes:' + m, 'Friends&Foes') for m in ('iceologer', 'illusioner')]
    night += [mob('irons_spellbooks:' + m, "Iron's Spells") for m in ('necromancer', 'archevoker', 'cryomancer', 'pyromancer', 'ice_spider', 'citadel_keeper')]
    checklist('hunt_night', 'Bestiary: Things in the Dark', 'สารานุกรมอสูร: สิ่งที่อยู่ในความมืด',
              'Night monsters, the restless dead, illagers and rogue mages', 'มอนสเตอร์กลางคืน ผีดิบ อิลเลเจอร์ และจอมเวทนอกรีต', 'minecraft:skeleton_skull', 'explore',
              ['A hunter\'s record of the monsters of the overworld. Hunt each one to fill the book'],
              ['บันทึกของนักล่าเรื่องมอนสเตอร์บนโลก ล่าให้ครบเพื่อเติมสมุดเล่มนี้'], night)
    beasts = [mob('iceandfire:' + m, 'Ice and Fire', n) for m, n in (
        ('cyclops', 1), ('gorgon', 1), ('hydra', 1), ('troll', 3), ('siren', 1), ('sea_serpent', 1), ('cockatrice', 1), ('amphithere', 1),
        ('deathworm', 3), ('stymphalian_bird', 3), ('dread_thrall', 5), ('dread_knight', 1), ('dread_lich', 1))]
    beasts += [mob('mowziesmobs:' + m, "Mowzie's Mobs", n) for m, n in (('foliaath', 3), ('naga', 1), ('grottol', 1), ('umvuthana_raptor', 1))]
    beasts += [mob('aquamirae:' + m, 'Aquamirae', n) for m, n in (('maw', 1), ('anglerfish', 1), ('eel', 1), ('tortured_soul', 3), ('shellback', 1))]
    beasts += [mob('vampirism:' + m, 'Vampirism', n) for m, n in (('vampire', 5), ('advanced_vampire', 1))]
    beasts += [mob('vampirism:hunter', 'Vampirism', 3, 'Vampire Hunter')]
    beasts += [mob('naturalist:' + m, 'Naturalist') for m in ('alligator', 'komodo_dragon', 'great_white_shark')]
    beasts += [mob('discerning_the_eldritch:' + m, 'Discerning the Eldritch') for m in ('blood_cultist_mage', 'electromancer')]
    checklist('hunt_beasts', 'Bestiary: Legendary Beasts', 'สารานุกรมอสูร: สัตว์ในตำนาน',
              'Myths, sea monsters, vampires and the wild', 'สัตว์ในตำนาน อสูรทะเล แวมไพร์ และสัตว์ป่า', 'iceandfire:dragonbone', 'explore',
              ['Cyclopes, gorgons, hydras, sea serpents, vampires and worse. Some of them guard their own lairs (see the Ruins chapters)'],
              ['ไซคลอปส์ กอร์กอน ไฮดรา งูทะเล แวมไพร์ และที่แย่กว่านั้น บางตัวเฝ้ารังของตัวเอง (ดูบทซากปรักหักพัง)'], beasts)
    worlds = [mob('minecraft:' + m, V, n) for m, n in (('ghast', 3), ('blaze', 5), ('wither_skeleton', 5), ('piglin_brute', 1), ('hoglin', 3), ('shulker', 3))]
    worlds += [mob('deeperdarker:' + m, 'Deeper and Darker', n) for m, n in (('sculk_centipede', 3), ('sculk_leech', 5), ('sculk_snapper', 3), ('shattered', 3), ('shriek_worm', 1))]
    worlds += [mob('undergarden:' + m, 'The Undergarden', n) for m, n in (('rotwalker', 5), ('rotbeast', 1), ('nargoyle', 3), ('muncher', 3), ('sploogie', 3))]
    worlds += [mob('aether:' + m, 'The Aether', n) for m, n in (('aechor_plant', 3), ('zephyr', 3), ('cockatrice', 3), ('mimic', 1), ('sentry', 3))]
    worlds += [mob('deep_aether:venomite', 'Deep Aether', 3)]
    worlds += [mob('cataclysm:' + m, "L_Ender's Cataclysm", n) for m, n in (
        ('ignited_revenant', 1), ('ignited_berserker', 1), ('deepling', 5), ('deepling_brute', 1), ('coral_golem', 1), ('ender_golem', 1),
        ('endermaptera', 3), ('koboleton', 3), ('draugr', 3), ('aptrgangr', 1), ('amethyst_crab', 1))]
    checklist('hunt_worlds', 'Bestiary: Beyond the Portals', 'สารานุกรมอสูร: หลังประตูมิติ',
              'The Nether, the End, the Aether, the Undergarden, the Otherside and Cataclysm minions', 'Nether, End, Aether, Undergarden, Otherside และลูกสมุน Cataclysm',
              'minecraft:blaze_rod', 'explore',
              ['What waits on the other side of each portal. Portals open as the main story goes on'],
              ['สิ่งที่รออยู่อีกฝั่งของประตูมิติ ประตูเปิดตามเส้นเรื่องหลัก'], worlds)
    # ---------------------------------------------------------------- Gear and Loot (Apotheosis)
    def entry(key, task, icon, name, en, th, xp=150):
        return (key, task, icon, name, en, th, xp)
    AP = 'Apotheosis'
    gear = [
        entry('gear_salvage', I('apotheosis:salvaging_table'), 'apotheosis:salvaging_table', 'Salvaging Table',
              'Craft a Salvaging Table: break unwanted affix gear down into materials', 'คราฟต์ Salvaging Table: แยกของ affix ที่ไม่ใช้เป็นวัตถุดิบ'),
        entry('gear_scrap', I('apotheosis:mysterious_scrap_metal'), 'apotheosis:mysterious_scrap_metal', 'Mysterious Scrap Metal',
              'Salvage gear until you get Mysterious Scrap Metal (Uncommon)', 'แยกของจนได้ Mysterious Scrap Metal (Uncommon)'),
        entry('gear_fabric', I('apotheosis:timeworn_fabric'), 'apotheosis:timeworn_fabric', 'Timeworn Fabric',
              'Salvage Rare gear for Timeworn Fabric', 'แยกของระดับ Rare เพื่อได้ Timeworn Fabric'),
        entry('gear_crystal', I('apotheosis:luminous_crystal_shard'), 'apotheosis:luminous_crystal_shard', 'Luminous Crystal Shard',
              'Salvage Epic gear for Luminous Crystal Shards', 'แยกของระดับ Epic เพื่อได้ Luminous Crystal Shard', 250),
        entry('gear_sands', I('apotheosis:arcane_sands'), 'apotheosis:arcane_sands', 'Arcane Sands',
              'Salvage Mythic gear for Arcane Sands', 'แยกของระดับ Mythic เพื่อได้ Arcane Sands', 300),
        entry('gear_pearl', I('apotheosis:godforged_pearl'), 'apotheosis:godforged_pearl', 'Godforged Pearl',
              'The rarest salvage: Godforged Pearl from Ancient gear', 'วัตถุดิบหายากที่สุด: Godforged Pearl จากของ Ancient', 500),
        entry('gear_gem', I('apotheosis:gem'), 'apotheosis:gem', 'A Gem',
              'Find a Gem. Gems drop from monsters and go into the sockets of your gear', 'หา Gem สักเม็ด Gem ดรอปจากมอนสเตอร์และใส่ในช่อง socket ของอุปกรณ์'),
        entry('gear_gem_dust', I('apotheosis:gem_dust', 4), 'apotheosis:gem_dust', 'Gem Dust',
              'Crush spare gems into Gem Dust (Salvaging Table)', 'บด Gem ที่เหลือเป็น Gem Dust (Salvaging Table)'),
        entry('gear_gem_table', I('apotheosis:gem_cutting_table'), 'apotheosis:gem_cutting_table', 'Gem Cutting Table',
              'Combine gems of the same kind into a higher purity at a Gem Cutting Table', 'รวม Gem ชนิดเดียวกันให้คุณภาพสูงขึ้นที่ Gem Cutting Table'),
        entry('gear_socket', I('apotheosis:sigil_of_socketing'), 'apotheosis:sigil_of_socketing', 'Sigil of Socketing',
              'A Sigil of Socketing adds a socket to a piece of gear (smithing table)', 'Sigil of Socketing เพิ่มช่อง socket ให้อุปกรณ์ (smithing table)'),
        entry('gear_withdraw', I('apotheosis:sigil_of_withdrawal'), 'apotheosis:sigil_of_withdrawal', 'Sigil of Withdrawal',
              'Take gems back out of your gear without breaking them', 'ถอด Gem ออกจากอุปกรณ์โดยไม่แตก'),
        entry('gear_reforge_simple', I('apotheosis:simple_reforging_table'), 'apotheosis:simple_reforging_table', 'Simple Reforging Table',
              'Reroll the affixes of Common to Rare gear', 'สุ่ม affix ใหม่ให้ของระดับ Common ถึง Rare'),
        entry('gear_reforge', I('apotheosis:reforging_table'), 'apotheosis:reforging_table', 'Reforging Table',
              'Reroll the affixes of any rarity', 'สุ่ม affix ใหม่ได้ทุกระดับ', 300),
        entry('gear_augment', I('apotheosis:augmenting_table'), 'apotheosis:augmenting_table', 'Augmenting Table',
              'Upgrade or reroll one affix at a time', 'อัปเกรดหรือสุ่มใหม่ทีละ affix', 300),
        entry('gear_vial', I('apotheosis:sigil_of_withdrawal'), 'apotheosis:sigil_of_withdrawal', 'Sigil of Withdrawal',
              'Pull every gem out of an item and keep them', 'ดึง Gem ทั้งหมดออกจากอุปกรณ์แล้วเก็บไว้'),
        entry('gear_tier_frontier', A('apotheosis:progression/frontier'), 'minecraft:iron_sword', 'World Tier: Frontier',
              'Reach the Frontier world tier: better loot, stronger monsters', 'ไปถึง world tier Frontier: ของดีขึ้น มอนสเตอร์แข็งขึ้น', 300),
        entry('gear_tier_ascent', A('apotheosis:progression/ascent'), 'minecraft:diamond_sword', 'World Tier: Ascent',
              'Reach the Ascent world tier', 'ไปถึง world tier Ascent', 400),
        entry('gear_tier_summit', A('apotheosis:progression/summit'), 'minecraft:netherite_sword', 'World Tier: Summit',
              'Reach the Summit world tier', 'ไปถึง world tier Summit', 500),
        entry('gear_tier_pinnacle', A('apotheosis:progression/pinnacle'), 'minecraft:nether_star', 'World Tier: Pinnacle',
              'Reach the Pinnacle world tier, the highest', 'ไปถึง world tier Pinnacle ขั้นสูงสุด', 800),
        entry('gear_case', I('apotheosis:gem_case'), 'apotheosis:gem_case', 'Gem Case',
              'A Gem Case stores your gems', 'Gem Case ใช้เก็บ Gem'),
    ]
    checklist('gear_loot', 'Gear and Loot', 'อุปกรณ์และของดรอป',
              'Apotheosis: affixes, gems, salvage, reforging and world tiers', 'Apotheosis: affix, Gem, แยกของ, reforge และ world tier', 'apotheosis:gem', 'world',
              ['Apotheosis gives weapons and armor a rarity (Common to Mythic) and random affixes. Better rarities drop as the world tier rises',
               'Salvage what you do not need, socket gems, and reforge your favourite piece until it is perfect',
               'The world tier goes up when you hit its goals (see the Apotheosis advancements); a higher tier means stronger monsters and better loot'],
              ['Apotheosis ให้อาวุธและชุดเกราะมีระดับความหายาก (Common ถึง Mythic) และ affix สุ่ม ยิ่ง world tier สูง ของดีก็ยิ่งดรอป',
               'แยกของที่ไม่ใช้ ใส่ Gem และ reforge ชิ้นโปรดจนสมบูรณ์แบบ',
               'world tier ขึ้นเมื่อทำเป้าหมายของมันครบ (ดู advancement ของ Apotheosis) tier สูงขึ้น มอนสเตอร์แรงขึ้นและของดีขึ้น'], gear, per_row=5)

    # ---------------------------------------------------------------- Magic and Spells (Iron's Spells + add-ons)
    def book(iid, mod, name, en, th, xp=200):
        return entry('magic_' + iid.split(':')[1], I(iid), iid, name, en + ' (%s)' % mod, th + ' (%s)' % mod, xp)
    ISS = "Iron's Spells"
    magic = [
        book('irons_spellbooks:inscription_table', ISS, 'Inscription Table', 'Inscribe spell scrolls into a spell book', 'จารึก scroll เวทลงในสมุดเวท', 150),
        book('irons_spellbooks:scroll_forge', ISS, 'Scroll Forge', 'Write your own spell scrolls with ink and paper', 'เขียน scroll เวทเองด้วยหมึกและกระดาษ', 150),
        book('irons_spellbooks:arcane_anvil', ISS, 'Arcane Anvil', 'Upgrade spell books and imbue spells into weapons', 'อัปเกรดสมุดเวทและฝังเวทลงในอาวุธ'),
        book('irons_spellbooks:alchemist_cauldron', ISS, 'Alchemist Cauldron', 'Brew inks and mana potions', 'ต้มหมึกและยามานา'),
        book('irons_spellbooks:common_ink', ISS, 'Common Ink', 'Common Ink writes Common spells', 'Common Ink ใช้เขียนเวทระดับ Common', 100),
        book('irons_spellbooks:rare_ink', ISS, 'Rare Ink', 'Rare Ink writes Rare spells', 'Rare Ink ใช้เขียนเวทระดับ Rare'),
        book('irons_spellbooks:legendary_ink', ISS, 'Legendary Ink', 'Legendary Ink writes the strongest spells', 'Legendary Ink ใช้เขียนเวทที่แรงที่สุด', 500),
        book('irons_spellbooks:copper_spell_book', ISS, 'Flimsy Journal', 'The first spell book', 'สมุดเวทเล่มแรก', 100),
        book('irons_spellbooks:iron_spell_book', ISS, 'Ironbound Tome', 'More spell slots', 'ช่องเวทมากขึ้น'),
        book('irons_spellbooks:gold_spell_book', ISS, "Apprentice's Spell Book", 'A real mage\'s book', 'สมุดของจอมเวทตัวจริง'),
        book('irons_spellbooks:diamond_spell_book', ISS, 'Enchanted Spell Book', 'A high-tier spell book', 'สมุดเวทระดับสูง', 300),
        book('irons_spellbooks:netherite_spell_book', ISS, 'Ancient Codex', 'The best plain spell book', 'สมุดเวทธรรมดาที่ดีที่สุด', 500),
        book('irons_spellbooks:blaze_spell_book', ISS, 'Blaze Instruction Manual', 'A school book for fire mages', 'สมุดสำนักไฟ'),
        book('irons_spellbooks:ice_spell_book', ISS, 'Frostbranded Book', 'A school book for ice mages', 'สมุดสำนักน้ำแข็ง'),
        book('irons_spellbooks:druidic_spell_book', ISS, 'Druidic Tome', 'A school book for nature mages', 'สมุดสำนักธรรมชาติ'),
        book('irons_spellbooks:evoker_spell_book', ISS, 'Grimoire of Evokation', 'Taken from an Archevoker', 'ได้จาก Archevoker', 300),
        book('irons_spellbooks:necronomicon_spell_book', ISS, 'Necronomicon', 'Taken from a Necromancer', 'ได้จาก Necromancer', 300),
        book('irons_spellbooks:mana_ring', ISS, 'Ring of Mana', 'A ring for your curios slot: more mana', 'แหวนใส่ช่อง curios: มานาเพิ่ม'),
        book('irons_spellbooks:cooldown_ring', ISS, 'Ring of Recovery', 'Shorter spell cooldowns', 'cooldown เวทสั้นลง'),
        book('irons_spellbooks:concentration_amulet', ISS, 'Amulet of Concentration', 'Casting is not interrupted as easily', 'ร่ายเวทถูกขัดจังหวะยากขึ้น'),
        book('irons_spellbooks:mana_upgrade_orb', ISS, 'Mana Upgrade Orb', 'Upgrade orbs add a bonus to armor (Arcane Anvil)', 'Upgrade Orb เพิ่มโบนัสให้ชุดเกราะ (Arcane Anvil)'),
    ]
    for school, th in (('fire', 'ไฟ'), ('ice', 'น้ำแข็ง'), ('lightning', 'สายฟ้า'), ('holy', 'ศักดิ์สิทธิ์'), ('blood', 'เลือด'),
                       ('evocation', 'อัญเชิญ'), ('ender', 'เอนเดอร์'), ('nature', 'ธรรมชาติ')):
        magic.append(book('irons_spellbooks:%s_rune' % school, ISS, '%s Rune' % school.capitalize(),
                          'A rune of the %s school, used for its upgrade orb and gear' % school, 'รูนสำนัก%s ใช้ทำ Upgrade Orb และอุปกรณ์ของสำนัก' % th, 150))
    magic += [
        book('cataclysm_spellbooks:ignis_spell_book', 'Cataclysm: Spellbooks', 'Ignis Spellbook', 'Fire spells from Ignis', 'เวทไฟจาก Ignis', 400),
        book('cataclysm_spellbooks:abyss_spell_book', 'Cataclysm: Spellbooks', "Book o' R'lyeh", 'Abyss spells from the Leviathan', 'เวทห้วงลึกจาก Leviathan', 500),
        book('wind_spellbooks:wind_spell_book', "Wind's Spellbooks", 'Book of Tempests', 'The wind school', 'สำนักลม', 300),
        book('somakespells:tidebound_spell_book', 'Somake Spells', 'Tidebound', 'Water spells', 'เวทน้ำ', 300),
        book('discerning_the_eldritch:black_book_spellbook', 'Discerning the Eldritch', 'Black Book', 'Eldritch spells of the cults', 'เวทนอกรีตของลัทธิ', 400),
        book('alshanex_familiars:familiar_spellbook', "Alshanex's Familiars", 'Tome of Familiar Alignment', 'Bond with magic familiars', 'ผูกพันธะกับสัตว์เวท', 300),
    ]
    checklist('magic_spells', 'Magic and Spells', 'เวทมนตร์และคาถา',
              "Iron's Spells 'n Spellbooks and its add-ons", "Iron's Spells 'n Spellbooks และ addon", 'irons_spellbooks:gold_spell_book', 'world',
              ['Spells live on scrolls. Inscribe them into a spell book, hold the book in a curios slot and cast with the spell wheel',
               'Mana grows with armor and rings. Each school has a rune, an upgrade orb and its own gear',
               'The first row here makes Arcane Essence and ink with Create machines'],
              ['เวทอยู่บน scroll จารึกลงสมุดเวท ใส่สมุดในช่อง curios แล้วร่ายด้วยวงล้อเวท',
               'มานาเพิ่มจากชุดเกราะและแหวน แต่ละสำนักมีรูน Upgrade Orb และอุปกรณ์ของตัวเอง',
               'แถวแรกของบทนี้ทำ Arcane Essence และหมึกด้วยเครื่องจักร Create'], magic)

    # ---------------------------------------------------------------- Food and Farming
    def dish(iid, mod, name, th_note, xp=100):
        return entry('food_' + iid.split(':')[1], I(iid), iid, name, 'Make %s (%s)' % (name, mod), 'ทำ %s (%s) %s' % (name, mod, th_note), xp)
    FD = "Farmer's Delight"
    food = [dish('farmersdelight:' + i, FD, n, '') for i, n in (
        ('cooking_pot', 'a Cooking Pot'), ('cutting_board', 'a Cutting Board'), ('skillet', 'a Skillet'), ('stove', 'a Stove'),
        ('rich_soil', 'Rich Soil'), ('cooked_rice', 'Cooked Rice'), ('tomato_sauce', 'Tomato Sauce'), ('mixed_salad', 'Mixed Salad'),
        ('beef_stew', 'Beef Stew'), ('chicken_soup', 'Chicken Soup'), ('vegetable_soup', 'Vegetable Soup'), ('fish_stew', 'Fish Stew'),
        ('fried_rice', 'Fried Rice'), ('pumpkin_soup', 'Pumpkin Soup'), ('noodle_soup', 'Noodle Soup'), ('bacon_and_eggs', 'Bacon and Eggs'),
        ('pasta_with_meatballs', 'Pasta with Meatballs'), ('ratatouille', 'Ratatouille'), ('steak_and_potatoes', 'Steak and Potatoes'),
        ('hamburger', 'a Hamburger'), ('dumplings', 'Dumplings'), ('cabbage_rolls', 'Cabbage Rolls'), ('salmon_roll', 'a Salmon Roll'),
        ('apple_pie', 'an Apple Pie'), ('sweet_berry_cheesecake', 'a Sweet Berry Cheesecake'), ('hot_cocoa', 'Hot Cocoa'),
        ('roast_chicken', 'a Roast Chicken'), ('honey_glazed_ham', 'a Honey Glazed Ham'), ('shepherds_pie', "a Shepherd's Pie"))]
    food += [dish('brewinandchewin:keg', "Brewin' and Chewin'", 'a Keg', '', 150), dish('brewinandchewin:mead', "Brewin' and Chewin'", 'Mead', ''),
             dish('brewinandchewin:kimchi', "Brewin' and Chewin'", 'Kimchi', ''),
             dish('mynethersdelight:nether_bricks_stove', "My Nether's Delight", 'a Nether Stove', '', 150),
             dish('endersdelight:ender_paella', "Ender's Delight", 'Ender Paella', '', 200),
             dish('vampiresdelight:black_mushroom_soup', "Vampire's Delight", 'Black Mushroom Soup', '', 150),
             dish('dungeonsdelight:monster_cake', "Dungeons' Delight", 'a Monster Cake', '', 150)]
    checklist('food_farming', 'Food and Farming', 'อาหารและการเกษตร',
              "Farmer's Delight and its add-ons: cook, farm and stay warm", "Farmer's Delight และ addon: ทำอาหาร ทำไร่ และรักษาความอบอุ่น", 'farmersdelight:cooking_pot', 'explore',
              ['Good food heals more, fills you for longer and gives buffs. Survive also makes hot meals warm you up and cold drinks cool you down',
               'Crops grow by season (Serene Seasons): plant what the season allows, or farm in a greenhouse'],
              ['อาหารดีฟื้นเลือดมากกว่า อิ่มนานกว่า และให้บัฟ Survive ทำให้อาหารร้อนช่วยให้อุ่นและเครื่องดื่มเย็นช่วยคลายร้อน',
               'พืชโตตามฤดูกาล (Serene Seasons): ปลูกตามที่ฤดูอนุญาต หรือทำไร่ในเรือนกระจก'], food)
    return chapters


def build_guide(Q, C, I, XP, IT):
    """Start Here: a short checkmark tour of the pack's systems, placed before Act 1."""
    pages = [
     ('guide_book', 'How This Book Works', 'minecraft:book', 'The quest book', 'สมุดเควส', 'วิธีใช้สมุดเล่มนี้',
      ['The seven &6Acts&r are the main story. Bosses come in a fixed order: the next one opens when the one before it is down. A boss you kill early still counts when its turn comes. The dragon hunt is optional and open at any time',
       'Side chapters (races, armory, exploration, building) are optional and give rewards along the way',
       'Each quest has a short line under its title. Quests with a second page have a guide: turn the page with the arrow at the bottom',
       'Change your game language to Thai to read the quests in Thai'],
      ['&6Act&r ทั้งเจ็ดคือเส้นเรื่องหลัก บอสเรียงตามลำดับ ตัวถัดไปเปิดเมื่อปราบตัวก่อนหน้า บอสที่ฆ่าไปก่อนยังนับเมื่อถึงคิว ส่วนการล่ามังกรไม่บังคับและทำได้ทุกเมื่อ',
       'บทเสริม (เผ่า คลังอาวุธ สำรวจ สายสร้าง) ไม่บังคับ และให้รางวัลระหว่างทาง',
       'ทุกเควสมีคำอธิบายสั้น ๆ ใต้ชื่อ เควสที่มีหน้าสองจะมีคู่มือ พลิกหน้าด้วยลูกศรด้านล่าง',
       'ตั้งภาษาเกมเป็นภาษาไทยเพื่ออ่านเควสเป็นภาษาไทย']),
     ('guide_team', 'Play Together', 'minecraft:player_head', 'Teams share quests', 'ทีมแบ่งความคืบหน้าเควส', 'เล่นด้วยกัน',
      ['Make a team with /ftbteams party create <name> and invite friends with /ftbteams party invite <player>',
       'A team shares quest progress. Bosses get stronger with more players nearby (more health and damage), so bring the whole team'],
      ['ตั้งทีมด้วย /ftbteams party create <ชื่อ> แล้วชวนเพื่อนด้วย /ftbteams party invite <ผู้เล่น>',
       'ทีมแบ่งความคืบหน้าเควสกัน บอสแรงขึ้นเมื่อมีผู้เล่นอยู่ใกล้มากขึ้น (เลือดและดาเมจเพิ่ม) จึงควรไปกันทั้งทีม']),
     ('guide_skills', 'Race, Class and Skills', 'minecraft:nether_star', 'Your character', 'ตัวละครของคุณ', 'เผ่า Class และสกิล',
      ['Neo Origins gives you a race and a Class. Race skills use Z, X, C and Y',
       'Press K to open the skill tree of your Class. Points come from playing your Class and from the quests that end an Act'],
      ['Neo Origins ให้เผ่าและ Class สกิลของเผ่าใช้ปุ่ม Z, X, C และ Y',
       'กด K เพื่อเปิดต้นสกิลของ Class แต้มได้จากการเล่นตามแนวของ Class และจากเควสจบแต่ละ Act']),
     ('guide_survive', 'Heat, Cold and Thirst', 'minecraft:water_bucket', 'Survive', 'Survive', 'ร้อน หนาว และกระหายน้ำ',
      ['Survive adds body temperature and thirst. Drink clean water (boil or purify it) and dress for the weather',
       'Deserts and the Nether are hot, snow and high peaks are cold. Some races handle heat or cold better'],
      ['Survive เพิ่มอุณหภูมิร่างกายและความกระหาย ดื่มน้ำสะอาด (ต้มหรือกรอง) และแต่งตัวให้เหมาะกับอากาศ',
       'ทะเลทรายและ Nether ร้อน หิมะและยอดเขาสูงหนาว บางเผ่าทนร้อนหรือหนาวได้ดีกว่า']),
     ('guide_seasons', 'The Seasons', 'minecraft:wheat', 'Serene Seasons', 'Serene Seasons', 'ฤดูกาล',
      ['Serene Seasons turns the year: spring, summer, autumn and winter. Crops only grow in their seasons, and winter is cold',
       'Check the season with a Season Sensor or the HUD'],
      ['Serene Seasons ทำให้มีสี่ฤดู: ใบไม้ผลิ ร้อน ใบไม้ร่วง และหนาว พืชโตเฉพาะในฤดูของมัน และฤดูหนาวหนาวจริง',
       'ดูฤดูได้จาก Season Sensor หรือ HUD']),
     ('guide_death', 'If You Die', 'minecraft:skeleton_skull', 'Your corpse keeps your items', 'ศพของคุณเก็บของไว้', 'ถ้าตาย',
      ['When you die, your items stay in your corpse. Walk back and open it to take them back',
       'Alt+P shows your death history and where your corpses are'],
      ['เมื่อตาย ของจะอยู่ในศพของคุณ เดินกลับไปเปิดศพเพื่อเก็บคืน',
       'Alt+P แสดงประวัติการตายและตำแหน่งศพ']),
     ('guide_travel', 'Getting Around', 'waystones:waystone', 'Waystones and maps', 'Waystone และแผนที่', 'การเดินทาง',
      ['Waystones link places: activate one and teleport between the ones you know. Xaero\'s minimap and world map show where you have been',
       'Alt+W opens your waypoints, Alt+Q adds one'],
      ['Waystone เชื่อมสถานที่: เปิดใช้แล้ววาร์ประหว่าง Waystone ที่รู้จัก มินิแมพและแผนที่โลกของ Xaero แสดงที่ที่เคยไป',
       'Alt+W เปิดรายการ waypoint, Alt+Q เพิ่ม waypoint']),
     ('guide_coins', 'Coins and Trade', 'numismatics:cog', 'The economy', 'ระบบเศรษฐกิจ', 'เหรียญและการค้า',
      ['Quests and bosses pay Numismatics coins. Spend them at the merchants of the NPC kingdoms or with other players',
       'The notice boards of the kingdoms post repeatable jobs that pay coins'],
      ['เควสและบอสจ่ายเป็นเหรียญ Numismatics ใช้กับพ่อค้าของอาณาจักร NPC หรือซื้อขายกับผู้เล่นอื่น',
       'กระดานประกาศของอาณาจักรมีงานทำซ้ำได้ที่จ่ายเป็นเหรียญ']),
     ('guide_gear', 'Loot With Affixes', 'apotheosis:gem', 'Apotheosis', 'Apotheosis', 'ของดรอปที่มี affix',
      ['Gear can drop with a rarity and random affixes. Gems go into sockets. The world tier rises as you progress and makes everything stronger',
       'See the Gear and Loot chapter'],
      ['อุปกรณ์อาจดรอปพร้อมระดับความหายากและ affix สุ่ม Gem ใส่ในช่อง socket ได้ world tier เพิ่มขึ้นตามความคืบหน้าและทำให้ทุกอย่างแรงขึ้น',
       'ดูบทอุปกรณ์และของดรอป']),
     ('guide_portals', 'Sealed Worlds', 'minecraft:obsidian', 'Portals open with the story', 'ประตูมิติเปิดตามเรื่อง', 'โลกที่ถูกผนึก',
      ['Other dimensions are sealed until the story reaches them: the Undergarden and the Otherside after Act 2, the Aether after Act 3, the Nether and space after Act 4, the End and the Eclipsed Realm after Act 6',
       'Mine Cells, The Abyss, Eternal Starlight, NeoPasterDream and the Astral Dimension open with their own &6Gate&r quest on the main line. The Bumblezone is always open'],
      ['มิติอื่นถูกผนึกจนกว่าเนื้อเรื่องจะไปถึง: Undergarden และ Otherside หลัง Act 2, Aether หลัง Act 3, Nether และอวกาศหลัง Act 4, The End และ Eclipsed Realm หลัง Act 6',
       'Mine Cells, The Abyss, Eternal Starlight, NeoPasterDream และ Astral Dimension เปิดด้วยเควส &6ประตู&r ของตัวเองบนเส้นหลัก ส่วน Bumblezone เปิดตลอด']),
     ('guide_kingdoms', 'Kingdoms of the Realm', 'minecolonies:blockhuttownhall', 'NPC kingdoms and your colony', 'อาณาจักร NPC และอาณานิคมของคุณ', 'อาณาจักรแห่งแผ่นดิน',
      ['NPC kingdoms already rule parts of the world: trade, swear in, fight their wars (Kingdoms of the Realm chapter)',
       'You can also found your own colony with MineColonies (the Colony chapters). Both are optional'],
      ['อาณาจักร NPC ครองบางส่วนของโลกอยู่แล้ว: ค้าขาย สาบานตน ร่วมสงคราม (บทอาณาจักรแห่งแผ่นดิน)',
       'คุณยังตั้งอาณานิคมของตัวเองด้วย MineColonies ได้ (บทสายสร้าง) ทั้งสองอย่างไม่บังคับ']),
     ('guide_keys', 'Useful Keys', 'minecraft:tripwire_hook', 'Default key bindings', 'ปุ่มลัดเริ่มต้น', 'ปุ่มที่ควรรู้',
      ['K skills, Z X C Y race skills, U Recruits commands, N drink blood (vampires), G dodge roll, J summon familiar',
       'If two keys clash, open Options > Controls > Key Binds and press Reset'],
      ['K ต้นสกิล, Z X C Y สกิลเผ่า, U สั่ง Recruits, N ดูดเลือด (แวมไพร์), G กลิ้งหลบ, J เรียกสัตว์เวท',
       'ถ้าปุ่มชนกัน เปิด Options > Controls > Key Binds แล้วกด Reset']),
    ]
    qs = []
    prev = None
    for n, (key, title, icon, sub, th_sub, th_title, en, th) in enumerate(pages):
        qs.append(Q(key, title, icon, en, [C()], [XP(25)], [prev] if prev else [], (n % 6) * 2, (n // 6) * 2, 'gear' if n == 0 else None,
                    sub=sub, th=dict(t=th_title, s=th_sub, d=th)))
        prev = key
    return dict(file='start_here', title='Start Here', icon='minecraft:writable_book', sub='A short tour of the pack: read it once and you are ready',
                th=('เริ่มที่นี่', 'ทัวร์สั้น ๆ ของแพ็ก อ่านครั้งเดียวก็พร้อมเล่น'), quests=qs, final=None, side=True)
