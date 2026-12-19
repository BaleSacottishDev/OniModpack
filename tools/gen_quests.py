#!/usr/bin/env python3
"""Generates FTB Quests SNBT for Dragonfall Kingdom: 7 adventure acts (main story, boss order in boss_table.py) + optional kingdom and side chapters, into pack/config/ftbquests/quests.
Edit the CHAPTERS data below and re-run:  python3 tools/gen_quests.py
Quest text is written to quests/lang/en_us.snbt and quests/lang/th_th.snbt (FTB Quests 2101.x translation tables);
English lives here (and in boss_guide.py), Thai in quest_text_th.py (+ boss_guide_th.py). A missing Thai entry falls back to English.
(Do not edit quests in-game with the FTB Quests editor: the next run of this script overwrites it.)"""
import hashlib, os, shutil, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))

OUT = os.path.join(os.path.dirname(__file__), '..', 'pack', 'config', 'ftbquests', 'quests')

def qid(*parts):
    # FTB Quests reads ids with Long.parseLong(hex, 16): a 16-digit hex id whose first digit is 8-F overflows a signed
    # long, the id is read as 0 and the object gets a random id on every load (titles, chapter groups, dependencies and
    # the dimension locks then miss it). So the top bit is cleared: the first digit is always 0-7.
    h = hashlib.sha1('/'.join(parts).encode()).hexdigest()[:16].upper()
    return '%X' % (int(h[0], 16) & 7) + h[1:]

def s(v):  # snbt string
    return '"' + v.replace('\\', '\\\\').replace('"', '\\"') + '"'

def item(i, c=1):
    return '{ count: %d, id: %s }' % (c, s(i))

# task helpers -> (kind, data)
def I(i, c=1): return ('item', i, c)
def K(e, c=1): return ('kill', e, c)
def C(): return ('checkmark',)
def B(b): return ('biome', b)            # be in a biome (or '#tag')
def S(st): return ('structure', st)      # be inside a structure (or '#tag')
def ST(stat, n): return ('stat', stat, n)  # vanilla statistic, e.g. ST('minecraft:jump', 100)
def A(adv): return ('advancement', adv)

# FTB Quests Entity Visualization (PLAN-20261218-03 adds the mod): a boss kill task shows the boss as the quest icon.
# Only written once the mod is in mods.csv, so the quest files do not carry fields nothing reads.
ENTITY_VIS = any(l.split(',')[1:2] == ['ftb-quests-entity-visualization']
                 for l in open(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'mods.csv'), encoding='utf-8'))

def task_snbt(t, tid, consume=False, boss_icon=False):
    if t[0] == 'kill' and boss_icon and ENTITY_VIS:
        return '{ id: %s, type: "kill", entity: %s, value: %dL, entity_vis_use_as_quest_icon: true }' % (s(tid), s(t[1]), t[2])
    if t[0] == 'item':
        return '{ id: %s, type: "item", item: %s, count: %dL%s }' % (s(tid), item(t[1]), t[2], ', consume_items: true' if consume else '')
    if t[0] == 'kill':
        return '{ id: %s, type: "kill", entity: %s, value: %dL }' % (s(tid), s(t[1]), t[2])
    if t[0] == 'advancement':
        return '{ id: %s, type: "advancement", advancement: %s, criterion: "" }' % (s(tid), s(t[1]))
    if t[0] == 'biome':
        return '{ id: %s, type: "biome", biome: %s }' % (s(tid), s(t[1]))
    if t[0] == 'structure':
        return '{ id: %s, type: "structure", structure: %s }' % (s(tid), s(t[1]))
    if t[0] == 'stat':
        return '{ id: %s, type: "stat", stat: %s, value: %d }' % (s(tid), s(t[1]), t[2])
    if t[0] == 'dimension':
        return '{ id: %s, type: "dimension", dimension: %s }' % (s(tid), s(t[1]))
    return '{ id: %s, type: "checkmark" }' % s(tid)

def reward_snbt(r, rid):
    if r[0] == 'command':  # ('command', command, feedback) - runs as the player with op level 2, {p} = player name
        return '{ id: %s, type: "command", command: %s, permission_level: 2, silent: true, feedback_message: %s }' % (s(rid), s(r[1]), s(r[2]))
    if r[0] == 'xp':
        return '{ id: %s, type: "xp", xp: %d }' % (s(rid), r[1])
    if r[0] == 'levels':
        return '{ id: %s, type: "xp_levels", xp_levels: %d }' % (s(rid), r[1])
    return '{ id: %s, type: "item", item: %s }' % (s(rid), item(r[1], r[2] if len(r) > 2 else 1))

# Quest: key, title, icon, desc(list), tasks(list), rewards(list), deps(list of keys), x, y
def Q(key, title, icon, desc, tasks, rewards=(), deps=(), x=0, y=0, shape=None, **opt):
    # opt: sub='...' (subtitle under the title), repeat=True (can be done again), consume=True (item tasks take the items), max_deps=N (only N quests that
    #      depend on this one can be completed: used for "pick one" choices)
    return dict(key=key, title=title, icon=icon, desc=desc, tasks=tasks, rewards=list(rewards), deps=list(deps), x=x, y=y, shape=shape, **opt)

XP = lambda n: ('xp', n)
LV = lambda n: ('levels', n)
IT = lambda i, c=1: ('item', i, c)
# Pufferfish's Skills points in the skill tree of the player's Class (tools/gen_blessings.py: function
# dragonfall:blessing_point_<n> adds n points to the tree tagged on the player by dragonfall_blessings.js;
# the function keeps its old name from the Blessing system of v0.12.0)
BP = lambda n=1: ('command', 'execute as {p} run function dragonfall:blessing_point_%d' % n, '+%d Class skill point%s' % (n, 's' if n > 1 else ''))
# Create: Numismatics coins (value in spurs): spur 1, bevel 8, sprocket 16, cog 64, crown 512, sun 4096
COIN = lambda kind, n=1: ('item', 'numismatics:' + kind, n)

def D(dim): return ('dimension', dim)

def TH(level):  # MineColonies Town Hall level gate (checked by the player)
    return Q('th%d' % level, 'Town Hall Level %d' % level, 'minecolonies:blockhuttownhall',
             ['Upgrade your Town Hall to level %d, then press the checkmark' % level,
              'A bigger Town Hall lets every other building reach a higher level'], [C()], [LV(level * 2)])

# =====================================================================================
# MAIN STORY: adventure and boss hunting. Seven acts in a fixed boss order (tools/boss_table.py, tools/quest_linear.py) plus the optional dragon hunt, each opens when the previous act's
# final (hexagon) quest is done. Kingdom building (MineColonies, Create, space) is a
# separate optional side line further down.
# Quest ids come from the quest keys, so existing keys were kept to preserve progress.
# =====================================================================================
def act(file, title, icon, sub, quests, final_key):
    return dict(file=file, title=title, icon=icon, sub=sub, quests=quests, final=final_key, chain='main')

CHAPTERS = [
 act('act1_wanderer', 'Act 1: The Wanderer', 'minecraft:filled_map', 'Find your feet, your race and your first dungeons', [
  Q('welcome', 'Welcome to Dragonfall Kingdom', 'minecraft:filled_map',
    ['Dragons rule the skies, the old kingdoms have fallen and monsters roam the land', '',
     'Your story is one of adventure: explore dungeons, other dimensions and beast lairs, and slay the bosses that rule them', '',
     'Building is optional and open from the start: the Colony chapters (MineColonies, soldiers) and the Technology chapters (Create, airships, power, space) do not depend on each other', '',
     'Press the checkmark to begin'], [C()], [IT('minecraft:bread', 16), XP(50)], x=0, y=0, shape='gear'),
  Q('origin', 'Choose Your Race', 'neoorigins:orb_of_origin',
    ['When you first join, Neo Origins you settle your race (Origin) and your Class: roll the two dice, or choose either one yourself',
     'Each race has its own powers and weaknesses. Pick one that suits your play style, then press the checkmark',
     'You can change race later with an Orb of Origin'], [C()], [XP(100)], ['welcome'], 2, -2),
  Q('path', 'Your Class Skill Tree', 'minecraft:nether_star',
    ['Your &lClass&r opens its own skill tree: Blade, Bulwark, Hunt, Shadow, Light, Command, Forge, Harvest or Fortune',
     'The tree comes with starting items and three branches, each ending in a Mastery skill. Press the Skills key (K) to open it',
     'You earn a point for every level of the tree, by playing the way your Class plays, and a few more from the quests that end an Act',
     'A Nitwit has no tree of its own, but may spend points in every Class tree (without Mastery). Press the checkmark to continue'],
    [C()], [XP(50), BP(1)], ['origin'], 4, -3),
  Q('hunt_start', 'The Hunters\' Guild', 'minecraft:iron_sword',
    ['Better Combat lets you chain combos, and each weapon type has its own moves',
     'Epic Knights, Simply Swords and Iron\'s Spells give you the tools. Press the checkmark to join the guild'], [C()], [IT('minecraft:shield'), XP(100)], ['welcome'], 2, 0),
  Q('compass', 'Explorer\'s Compass', 'explorerscompass:explorerscompass',
    ['An Explorer\'s Compass points to any structure: YUNG\'s dungeons, When Dungeons Arise, Towns and Towers, Dungeons and Taverns...',
     'Nature\'s Compass does the same for biomes'], [I('explorerscompass:explorerscompass')], [XP(150)], ['welcome'], 2, 2),
  Q('chaos_night', 'Night of Chaos', 'minecraft:carved_pumpkin',
    ['Born in Chaos monsters hunt on dark nights. Defeat 10 Decaying Zombies'],
    [K('born_in_chaos_v1:decaying_zombie', 10)], [XP(200)], ['hunt_start'], 4, -1),
  Q('graveyard', 'The Haunted Graveyard', 'minecraft:skeleton_skull',
    ['The Graveyard: crypts and graveyards are full of ghouls. Defeat 5 Ghouls'],
    [K('graveyard:ghoul', 5)], [XP(200)], ['hunt_start'], 4, 1),
  Q('first_dungeon', 'Into the Dungeon', 'minecraft:spawner',
    ['Use your compass to find a dungeon (YUNG\'s Better Dungeons, When Dungeons Arise or Dungeons and Taverns)',
     'Clear it and loot the chests, then press the checkmark'], [C()], [IT('minecraft:golden_apple', 2), XP(300)], ['compass'], 4, 3),
  Q('bonescaller', 'The Bonescaller', 'minecraft:bone', ['Defeat the Supreme Bonescaller'],
    [K('born_in_chaos_v1:supreme_bonescaller')], [LV(5)], ['chaos_night'], 6, -1),
  Q('mutant', 'Something Bigger', 'minecraft:rotten_flesh', ['Mutant Monsters: defeat a Mutant Zombie'],
    [K('mutantmonsters:mutant_zombie')], [LV(5)], ['graveyard'], 6, 1),
  Q('wroughtnaut', 'The Iron Knight Below', 'mowziesmobs:wrought_axe', ['The Ferrous Wroughtnaut guards a secret underground chamber', 'Defeat it and bring back the Wrought Axe'],
    [K('mowziesmobs:ferrous_wroughtnaut'), I('mowziesmobs:wrought_axe')], [LV(5)], ['first_dungeon'], 6, 3),
  Q('act1_done', 'A Name Among Heroes', 'minecraft:golden_sword', ['The realm has started telling stories about you. Press the checkmark to continue your journey'],
    [C()], [LV(5)], ['bonescaller', 'mutant', 'wroughtnaut'], 8, 1, 'hexagon'),
 ], 'act1_done'),

 act('act2_wilds', 'Act 2: Beasts of the Wild', 'mowziesmobs:umvuthana_mask_fury', 'Overworld lairs: tribes, yetis, sandworms, pirates and ghost ships', [
  Q('wild_intro', 'Beyond the Roads', 'minecraft:compass', ['Bosses lurk in every biome. This act takes you through their lairs one by one'], [C()], [XP(200)], [], 0, 0, 'gear'),
  Q('umvuthana', 'The Masked Tribe of the Savanna', 'mowziesmobs:umvuthana_mask_fury',
    ['The Umvuthana tribe (Mowzie\'s Mobs) fiercely guards the savanna', 'Wear one of their masks to show you have proven yourself'],
    [I('mowziesmobs:umvuthana_mask_fury')], [XP(300)], ['wild_intro'], 2, -4),
  Q('umvuthi', 'Chieftain Umvuthi', 'mowziesmobs:sol_visage', ['Challenge the chieftain of the sun'],
    [K('mowziesmobs:umvuthi')], [LV(10)], ['umvuthana'], 4, -4),
  Q('yeti', 'Skor, the Yeti', 'minecraft:snowball', ['Bosses\'Rise: a giant yeti rules the frozen peaks'],
    [K('block_factorys_bosses:yeti')], [LV(8)], ['wild_intro'], 2, -2),
  Q('frostmaw', 'Frostmaw, the Ice Beast', 'mowziesmobs:ice_crystal', ['An ancient creature of the snowy lands. Could it be a distant relative of the ice dragons?'],
    [K('mowziesmobs:frostmaw')], [LV(10)], ['yeti'], 4, -2),
  Q('lich', 'Night Lich', 'bosses_of_mass_destruction:ancient_anima', ['An ancient boss of the snow. Defeat it and collect its Ancient Anima'],
    [K('bosses_of_mass_destruction:lich'), I('bosses_of_mass_destruction:ancient_anima')], [LV(10)], ['yeti'], 6, -2),
  Q('sandworm', 'Sirok, the Sandworm', 'minecraft:sand', ['Bosses\'Rise: something huge moves under the desert sand'],
    [K('block_factorys_bosses:sandworm')], [LV(8)], ['wild_intro'], 2, 0),
  Q('corrupted_champion', 'The Corrupted Champion', 'minecraft:wither_skeleton_skull', ['The Graveyard: defeat the Corrupted Champion that guards the great crypt'],
    [K('graveyard:lich')], [LV(10)], ['sandworm'], 4, 0),
  Q('pirates', 'Pirate Captain', 'minecraft:spyglass', ['Bosses\'Rise: raid a pirate ship and defeat its captain'],
    [K('block_factorys_bosses:pirate_captain')], [LV(8)], ['wild_intro'], 2, 2),
  Q('kraken', 'Nerakyss, the Kraken', 'minecraft:nautilus_shell', ['Bosses\'Rise: the Kraken rises from the depths'],
    [K('block_factorys_bosses:kraken')], [LV(10)], ['pirates'], 4, 2),
  Q('cornelia', 'Ghost of Captain Cornelia', 'minecraft:heart_of_the_sea', ['Aquamirae: find the Ice Maze in the frozen ocean and defeat the ghost captain'],
    [K('aquamirae:captain_cornelia')], [LV(10)], ['pirates'], 4, 4),
  Q('maze_mother', 'The Maze Mother', 'minecraft:prismarine_crystals', ['Aquamirae: the mother of the Ice Maze'],
    [K('aquamirae:maze_mother')], [LV(8)], ['cornelia'], 6, 4),
  Q('dino_amber', 'Prehistoric Amber', 'ec_ad:amber',
    ["Archie's Dinosaurs: dinosaurs that mutate by biome (Sculk, Coral, Lush, Obsidian, Chorus). Collect your first piece of Amber"],
    [I('ec_ad:amber')], [XP(200)], ['wild_intro'], 2, 6),
  Q('dino_raptor', 'Raptor of the Dark', 'ec_ad:raptor_talon', ['Sculkraptors hunt in packs deep underground. Defeat one and bring back its talon'],
    [K('ec_ad:sculkraptor'), I('ec_ad:raptor_talon')], [LV(5)], ['dino_amber'], 4, 6),
  Q('dino_tame', 'Prehistoric Mount', 'ec_ad:lushsaur_spawn_egg', ['Tame a dinosaur and ride it (see the mod\'s Guidebook), then press the checkmark'],
    [C()], [XP(300)], ['dino_amber'], 4, 8),
  Q('dino_armor', 'Obsidian Spike Armor', 'ec_ad:obsidiceratops_chestplate', ['Wear a chestplate made from Obsidiceratops horns'],
    [I('ec_ad:obsidiceratops_chestplate')], [LV(10)], ['dino_raptor'], 6, 6),
  Q('act2_done', 'Tamer of the Wilds', 'minecraft:goat_horn', ['Beat the great beasts of the overworld: Umvuthi, Frostmaw, the Sandworm and the Kraken'],
    [C()], [LV(10)], ['umvuthi', 'frostmaw', 'sandworm', 'kraken'], 8, 0, 'hexagon'),
 ], 'act2_done'),

 act('act3_depths', 'Act 3: The Deep Below', 'minecraft:sculk_shrieker', 'Dwarf cities, the Undergarden, the Deep Dark and the Otherside', [
  Q('depths_intro', 'Downward', 'minecraft:iron_pickaxe', ['The oldest dangers sleep underground. Bring torches'], [C()], [IT('minecraft:torch', 64), XP(200)], [], 0, 0, 'gear'),
  Q('dwarf_city', 'Down Where the Stone Sings', 'dwarfs_tyranny:mythril_ingot',
    ['Dwarf\'s Tyranny: find an underground Dwarf city. Earn reputation with quests and trade, and get your first Mythril Ingot',
     'Careful: attacking dwarves turns the whole city against you'], [I('dwarfs_tyranny:mythril_ingot')], [XP(300)], ['depths_intro'], 2, -2),
  Q('mythril_pick', 'Dwarven Tools', 'dwarfs_tyranny:mythril_pickaxe', ['Forge a Mythril Pickaxe'], [I('dwarfs_tyranny:mythril_pickaxe')], [XP(300)], ['dwarf_city'], 4, -3),
  Q('skeleton_king', 'The Skeleton Dwarf King', 'dwarfs_tyranny:broken_crown', ['A fallen dwarf village is ruled by its undead king. Lay him to rest'],
    [K('dwarfs_tyranny:skeleton_dwarf_king')], [LV(10)], ['dwarf_city'], 4, -1),
  Q('undergarden', 'The Undergarden', 'minecraft:moss_block', ['Build a portal of Stone Bricks and light it with a Catalyst to enter the Undergarden'],
    [D('undergarden:undergarden')], [XP(300)], ['depths_intro'], 2, 1),
  Q('forgotten_guardian', 'The Forgotten Guardian', 'minecraft:chiseled_stone_bricks', ['Defeat the Forgotten Guardian of the catacombs'],
    [K('undergarden:forgotten_guardian')], [LV(10)], ['undergarden'], 4, 1),
  Q('warden', 'Silence', 'minecraft:echo_shard', ['Deep in the Ancient City sleeps the Warden. Defeat it'],
    [K('minecraft:warden')], [LV(10)], ['depths_intro'], 2, 3),
  Q('otherside', 'The Otherside', 'minecraft:sculk_catalyst', ['Deeper and Darker: open the portal in an Ancient City and step through to the Otherside'],
    [D('deeperdarker:otherside')], [XP(400)], ['warden'], 4, 3),
  Q('stalker', 'Stalker', 'minecraft:sculk_sensor', ['The Stalker hunts by sound. Defeat it'],
    [K('deeperdarker:stalker')], [LV(10)], ['otherside'], 6, 3),
  Q('void_blossom', 'Void Blossom', 'bosses_of_mass_destruction:void_thorn', ['An underground flower of the void. Defeat it and collect its Void Thorn'],
    [K('bosses_of_mass_destruction:void_blossom'), I('bosses_of_mass_destruction:void_thorn')], [LV(10)], ['depths_intro'], 2, 5),
  Q('ancient_remnant', 'The Ancient Remnant of the Desert', 'minecraft:sand', ['L_Ender\'s Cataclysm: defeat the Ancient Remnant in its buried tomb'],
    [K('cataclysm:ancient_remnant')], [LV(15)], ['depths_intro'], 2, 7),
  Q('maledictus', 'Maledictus, the Cursed Spirit', 'cataclysm:cursium_ingot', ['Defeat Maledictus and bring back a Cursium Ingot'],
    [K('cataclysm:maledictus'), I('cataclysm:cursium_ingot')], [LV(20)], ['ancient_remnant'], 4, 7),
  Q('act3_done', 'Master of the Deep', 'minecraft:recovery_compass', ['The underworld bows to you: the Dwarf King, the Forgotten Guardian, the Warden and the Void Blossom are defeated'],
    [C()], [LV(10)], ['skeleton_king', 'forgotten_guardian', 'stalker', 'void_blossom'], 8, 1, 'hexagon'),
 ], 'act3_done'),

 act('act4_fire_sky', 'Act 4: Skies and Stars', 'minecraft:glowstone', 'The Aether, the Starlight dimension and the Dyedream', [
  Q('fire_sky_intro', 'Look Up', 'minecraft:flint_and_steel', ['Build an Aether portal: a Glowstone frame lit with a water bucket', 'The Nether stays sealed until this act is done'], [C()], [XP(200)], [], 0, 0, 'gear'),
  Q('aether', 'The Aether', 'minecraft:glowstone', ['Enter the Aether, a paradise of floating islands'], [D('aether:the_aether')], [XP(300)], ['fire_sky_intro'], 2, -3),
  Q('slider', 'The Slider', 'minecraft:stone', ['Clear the Bronze Dungeon and defeat the Slider'], [K('aether:slider')], [LV(8)], ['aether'], 4, -4),
  Q('valkyrie_queen', 'The Valkyrie Queen', 'minecraft:golden_helmet', ['Clear the Silver Dungeon and defeat the Valkyrie Queen'], [K('aether:valkyrie_queen')], [LV(10)], ['slider'], 6, -4),
  Q('sun_spirit', 'The Sun Spirit', 'minecraft:sunflower', ['Clear the Gold Dungeon and defeat the Sun Spirit'], [K('aether:sun_spirit')], [LV(15)], ['valkyrie_queen'], 8, -4),
  Q('eye_storm', 'Eye of the Storm', 'minecraft:breeze_rod', ['Deep Aether: defeat the Eye of the Storm'], [K('deep_aether:eots_controller')], [LV(10)], ['aether'], 4, -2),
  Q('netherite_monstrosity', 'The Netherite Monstrosity', 'minecraft:netherite_ingot', ['Defeat the Netherite Monstrosity in the Soul Black Smith'],
    [K('cataclysm:netherite_monstrosity')], [LV(10)], ['fire_sky_intro'], 2, 1),
  Q('helvar', 'Helvar, the Underworld Knight', 'minecraft:netherite_sword', ['Bosses\'Rise: the knight of the underworld waits in his fortress'],
    [K('block_factorys_bosses:underworld_knight')], [LV(10)], ['fire_sky_intro'], 2, 3),
  Q('ashlord', 'Ashlord, the Infernal Dragon', 'minecraft:fire_charge', ['Bosses\'Rise: a dragon of ash and fire. Practice for the real dragon hunt'],
    [K('block_factorys_bosses:infernal_dragon')], [LV(15)], ['helvar'], 4, 3),
  Q('gauntlet', 'Gauntlet', 'bosses_of_mass_destruction:blazing_eye', ['A giant gauntlet of the Nether. Defeat it and collect its Blazing Eye'],
    [K('bosses_of_mass_destruction:gauntlet'), I('bosses_of_mass_destruction:blazing_eye')], [LV(10)], ['netherite_monstrosity'], 4, 1),
  Q('ignis', 'Ignis, the Flame Knight', 'cataclysm:ignitium_ingot', ['Defeat Ignis and bring back an Ignitium Ingot'],
    [K('cataclysm:ignis'), I('cataclysm:ignitium_ingot')], [LV(15)], ['gauntlet'], 6, 1),
  Q('wither', 'The Wither', 'minecraft:nether_star', ['Summon and defeat the Wither'], [K('minecraft:wither')], [LV(15)], ['netherite_monstrosity'], 4, 5),
  Q('wildfire', 'Wildfire', 'minecraft:blaze_powder', ['Friends&Foes: the Wildfire leads the blazes of the bastions'],
    [K('friendsandfoes:wildfire')], [LV(5)], ['fire_sky_intro'], 2, 5),
  Q('act4_done', 'Above the Clouds', 'minecraft:beacon', ['The skies are yours: the Sun Spirit, the Lunar Monstrosity and the Touch of Aaroncos have fallen. The Nether opens now'],
    [C()], [LV(15)], ['sun_spirit', 'ignis', 'ashlord'], 10, 0, 'hexagon'),
 ], 'act4_done'),
]

# ---- act 5: dragons (three parallel hunts) ----
dq = [Q('dragon_intro', 'Dragon Hunting Season', 'iceandfire:dragon_seeker',
        ['Dragons rule the sky over most of the world. Whenever you feel ready, take it back', 'Hunt the three elemental dragons and forge Dragonsteel'], [C()], [XP(200)], [], 0, 0, 'gear')]
for i, (el, th, scale, biome) in enumerate([('fire', 'Fire', 'red', 'deserts and hot grasslands'), ('ice', 'Ice', 'white', 'snowy lands'), ('lightning', 'Lightning', 'electric', 'badlands and savannas')]):
    y = (i - 1) * 3
    p = el + '_'
    dq += [
      Q(p+'slay', 'Slay the %s Dragon' % th, 'iceandfire:dragon_skull_' + el, ['%s Dragons usually nest in %s' % (th, biome), 'Iron\'s Spells magic, good armor and a strong bow help a lot'],
        [K('iceandfire:%s_dragon' % el)], [LV(10)], ['dragon_intro'], 2, y),
      Q(p+'loot', '%s Dragon Blood and Scales' % th, 'iceandfire:%s_dragon_blood' % el, ['Used for elemental Runes (Mixer) and other special recipes'],
        [I('iceandfire:%s_dragon_blood' % el), I('iceandfire:dragonscales_%s' % scale, 8)], [XP(300)], [p+'slay'], 4, y - 0.5),
      Q(p+'forge', '%s Dragonforge' % th, 'iceandfire:dragonforge_%s_core' % el, ['A Dragonforge uses the fire of a dragon you have raised'],
        [I('iceandfire:dragonforge_%s_core' % el)], [XP(400)], [p+'slay'], 4, y + 0.5),
      Q(p+'steel', '%s Dragonsteel' % th, 'iceandfire:dragonsteel_%s_ingot' % el, ['The strongest metal in the realm'],
        [I('iceandfire:dragonsteel_%s_ingot' % el, 4)], [LV(10)], [p+'forge', p+'loot'], 6, y),
    ]
dq.append(Q('dragon_book', 'Dragonskin Spell Book', 'irons_spellbooks:dragonskin_spell_book', ['The finest spell book a mage can own'],
            [I('irons_spellbooks:dragonskin_spell_book')], [LV(10)], ['fire_steel'], 8, -3))
dq.append(Q('dragon_done', 'Dragon Conqueror', 'iceandfire:dragonsteel_fire_block', ['Own Dragonsteel of all three elements'],
            [I('iceandfire:dragonsteel_fire_ingot', 8), I('iceandfire:dragonsteel_ice_ingot', 8), I('iceandfire:dragonsteel_lightning_ingot', 8)],
            [LV(15)], ['fire_steel', 'ice_steel', 'lightning_steel'], 8, 0, 'hexagon'))
CHAPTERS.append(act('era6_dragons', 'The Dragon Hunt (Optional)', 'iceandfire:dragon_skull_fire', 'Ice and Fire: defeat the three elemental dragons', dq, 'dragon_done'))

CHAPTERS.append(act('boss_hunt', 'Act 7: The End of Days', 'minecraft:dragon_head', 'The Eclipsed Realm, the Night Altar and The End', [
  Q('hunt_end_intro', 'The Gathering Dark', 'cataclysm:witherite_ingot', ['The greatest threats of the Overworld remain. Each one guards a legendary reward'], [C()], [XP(300)], [], 0, 0, 'gear'),
  Q('pumpkinhead', 'Lord Pumpkinhead', 'minecraft:jack_o_lantern', ['Defeat Lord Pumpkinhead, king of Halloween night'],
    [K('born_in_chaos_v1:lord_pumpkinhead')], [LV(8)], ['hunt_end_intro'], 2, -4),
  Q('doppelganger', 'Your Own Shadow', 'darkdoppelganger:summon_scroll',
    ['The Dark Doppelganger is a shadow mage that copies you. Find or craft a Summon Scroll and summon it',
     'Press the checkmark once you win'], [I('darkdoppelganger:summon_scroll'), C()], [LV(15)], ['hunt_end_intro'], 2, -2),
  Q('harbinger', 'The Harbinger, Doomsday Machine', 'cataclysm:witherite_ingot',
    ['A world-ending war machine from the past', 'Defeat The Harbinger and bring back a Witherite Ingot'],
    [K('cataclysm:the_harbinger'), I('cataclysm:witherite_ingot')], [LV(15)], ['hunt_end_intro'], 2, 0),
  Q('leviathan', 'Leviathan of the Deep', 'minecraft:heart_of_the_sea', ['Defeat The Leviathan in the sunken city'],
    [K('cataclysm:the_leviathan')], [LV(20)], ['harbinger'], 4, 0),
  Q('scylla', 'Scylla, Queen of Storms', 'minecraft:trident', ['Defeat Scylla'],
    [K('cataclysm:scylla')], [LV(20)], ['leviathan'], 6, 0),
  Q('ender_dragon', 'The Ender Dragon', 'minecraft:dragon_head', ['Find a stronghold (YUNG\'s Better Strongholds) and defeat the Ender Dragon'],
    [K('minecraft:ender_dragon')], [LV(15)], ['hunt_end_intro'], 2, 2),
  Q('ender_guardian', 'Guardian of the End', 'cataclysm:void_core', ['Defeat the Ender Guardian and bring back a Void Core'],
    [K('cataclysm:ender_guardian'), I('cataclysm:void_core')], [LV(15)], ['ender_dragon'], 4, 2),
  Q('obsidilith', 'Obsidilith', 'bosses_of_mass_destruction:obsidian_heart', ['A living obsidian pillar on the outer End islands. Defeat it and collect its Obsidian Heart'],
    [K('bosses_of_mass_destruction:obsidilith'), I('bosses_of_mass_destruction:obsidian_heart')], [LV(10)], ['ender_dragon'], 4, 4),
  Q('slayer', 'Slayer of All Beasts', 'minecraft:nether_star', ['Every boss of the seven acts has fallen. Your legend will be told forever'], [C()], [LV(30)],
    ['pumpkinhead', 'doppelganger', 'scylla', 'ender_guardian', 'maledictus'], 8, 0, 'hexagon'),
 ], 'slayer'))

# =====================================================================================
# SIDE LINE: the kingdom (optional). These chapters keep their own chain:
# (v0.17.0: regrouped by tools/quest_building.py into one chapter per system; none gates another)
# =====================================================================================
def era(file, title, icon, sub, quests, final_key):
    return dict(file=file, title=title, icon=icon, sub=sub, quests=quests, final=final_key, chain='kingdom', side=True)

KINGDOM = [
 era('era1_founding', 'Kingdom 1: The Founding (Optional)', 'minecolonies:supplycampdeployer', 'Side line: settle down and build your first village', [
  Q('supply', 'Supply Camp', 'minecolonies:supplycampdeployer', ['Optional colony line: craft a Supply Camp (on land) or a Supply Ship (on water) and place it to start your colony',
    'A colony gives you a safe home base, guards, food and gear while you adventure'],
    [I('minecolonies:supplycampdeployer')], [XP(100)], ['welcome'], 0, 0, 'gear'),
  Q('townhall', 'Town Hall', 'minecolonies:blockhuttownhall', ['The heart of the kingdom. Place it and name your colony'],
    [I('minecolonies:blockhuttownhall')], [IT('minecolonies:build_goggles'), XP(150)], ['supply'], 2, 0),
  Q('builder', 'The First Builder', 'minecolonies:blockhutbuilder', ['Build a Builder\'s Hut, then have it build the Town Hall'],
    [I('minecolonies:blockhutbuilder')], [XP(150)], ['townhall'], 4, -1),
  Q('food', 'Feeding the People', 'minecolonies:blockhutfarmer', ['A Farmer and a Restaurant (Cook)'],
    [I('minecolonies:blockhutfarmer'), I('minecolonies:blockhutcook')], [IT('farmersdelight:cooking_pot'), XP(200)], ['builder'], 6, -1),
  Q('wood', 'Wood and Stone', 'minecolonies:blockhutlumberjack', ['A Lumberjack and a Miner'],
    [I('minecolonies:blockhutlumberjack'), I('minecolonies:blockhutminer')], [XP(200)], ['builder'], 6, 1),
  Q('guard', 'Guards', 'minecolonies:blockhutguardtower', ['Nights are dangerous. Build at least 1 Guard Tower'],
    [I('minecolonies:blockhutguardtower')], [IT('minecraft:shield'), XP(200)], ['townhall'], 4, 1),
  Q('warehouse', 'Central Storage', 'minecolonies:blockhutwarehouse', ['A Warehouse and a Courier keep the kingdom running on its own'],
    [I('minecolonies:blockhutwarehouse'), I('minecolonies:blockhutdeliveryman')], [XP(250)], ['food', 'wood'], 8, 0),
  dict(TH(2), deps=['warehouse', 'guard'], x=10, y=0, shape='hexagon'),
 ], 'th2'),
 era('era2_cogs', 'Kingdom 2: The Age of Cogs (Optional)', 'create:cogwheel', 'Your first Create machines', [
  Q('alloy', 'Andesite Alloy', 'create:andesite_alloy', ['The basic material for everything in Create'], [I('create:andesite_alloy', 16)], [XP(100)], [], 0, 0, 'gear'),
  Q('wheel', 'Power from the River', 'create:water_wheel', ['A water wheel or windmill is your first rotational power'], [I('create:water_wheel')], [IT('create:shaft', 16), XP(100)], ['alloy'], 2, 0),
  Q('press', 'Mechanical Press', 'create:mechanical_press', ['Used to make iron sheets'], [I('create:mechanical_press'), I('create:iron_sheet', 8)], [XP(150)], ['wheel'], 4, -1),
  Q('mixer', 'Mixer', 'create:mechanical_mixer', ['Mixer + Basin mix all kinds of recipes, including Arcane Essence for your spells'], [I('create:mechanical_mixer'), I('create:basin')], [XP(150)], ['wheel'], 4, 1),
  Q('millstone', 'Millstone', 'create:millstone', ['Grinds ores and plants'], [I('create:millstone')], [XP(100)], ['wheel'], 2, 2),
  Q('belt', 'Conveyor Belts', 'create:belt_connector', ['Your first logistics system'], [I('create:belt_connector', 8)], [XP(100)], ['press'], 6, -1),
  Q('blaze', 'Blaze Burner', 'create:blaze_burner', ['Heats up a Basin'], [I('create:blaze_burner')], [XP(200)], ['mixer'], 6, 1),
  Q('stonemason', 'Masons and Machines', 'minecolonies:blockhutstonemason', ['A Stonemason and a Sawmill'], [I('minecolonies:blockhutstonemason'), I('minecolonies:blockhutsawmill')], [XP(200)], ['belt'], 8, -1),
  Q('cogs_done', 'A Stockpile of Cogs', 'create:cogwheel', ['Stock up on cogwheels for your first factory'], [I('create:cogwheel', 32), I('create:large_cogwheel', 16)], [LV(3)], ['belt', 'blaze'], 8, 1),
  dict(TH(3), deps=['cogs_done', 'stonemason'], x=10, y=0, shape='hexagon'),
 ], 'th3'),
 era('era3_brass_arcane', 'Kingdom 3: Brass and Arcana (Optional)', 'irons_spellbooks:arcane_essence', 'Create meets the magic of Iron\'s Spells', [
  Q('brass', 'Brass', 'create:brass_ingot', ['Mix Copper + Zinc in a heated Mixer'], [I('create:brass_ingot', 16)], [XP(200)], [], 0, 0, 'gear'),
  Q('precision', 'Precision Mechanism', 'create:precision_mechanism', ['Your first Sequenced Assembly'], [I('create:precision_mechanism', 4)], [XP(300)], ['brass'], 2, -1),
  Q('tube', 'Electron Tube', 'create:electron_tube', ['Used in many brass machines'], [I('create:electron_tube', 8)], [XP(150)], ['brass'], 2, 1),
  Q('essence', 'Arcane Essence', 'irons_spellbooks:arcane_essence', ['In this kingdom, magic is made by machines!', 'Heated Mixing: Lapis + Amethyst Shard + Experience Nugget = Arcane Essence x2'],
    [I('irons_spellbooks:arcane_essence', 16)], [XP(200)], ['brass'], 4, 0),
  Q('ink', 'Arcane Ink', 'irons_spellbooks:common_ink', ['Mixing: Ink Sac + Arcane Essence + 250mB of water'], [I('irons_spellbooks:common_ink', 4)], [XP(150)], ['essence'], 6, -1),
  Q('inscription', 'Inscription Table', 'irons_spellbooks:inscription_table', ['Used to inscribe spells into a spell book'], [I('irons_spellbooks:inscription_table')], [XP(200)], ['essence'], 6, 1),
  Q('spellbook', 'Your First Spell Book', 'irons_spellbooks:copper_spell_book', ['The kingdom\'s first court mage is born'], [I('irons_spellbooks:copper_spell_book')], [IT('irons_spellbooks:scroll'), XP(300)], ['ink', 'inscription'], 8, 0),
  Q('university', 'University', 'minecolonies:blockhutuniversity', ['Research unlocks advanced buildings: a University and a Blacksmith'], [I('minecolonies:blockhutuniversity'), I('minecolonies:blockhutblacksmith')], [XP(300)], ['precision'], 4, -2),
  dict(TH(4), deps=['spellbook', 'university'], x=10, y=0, shape='hexagon'),
 ], 'th4'),
 era('era4_steam_rail', 'Kingdom 4: Steam and Rail (Optional)', 'create:steam_engine', 'Steam power, trains and trade', [
  Q('steam', 'Steam Power', 'create:steam_engine', ['Big factories need steam'], [I('create:steam_engine', 2), I('create:fluid_tank', 9)], [XP(300)], [], 0, 0, 'gear'),
  Q('crafter', 'Mechanical Crafting', 'create:mechanical_crafter', ['Mechanical Crafters for large recipes'], [I('create:mechanical_crafter', 9)], [XP(200)], ['steam'], 2, -1),
  Q('rail', 'Railways', 'create:track', ['Connect towns and mines by train'], [I('create:track', 64), I('create:track_station')], [XP(200)], ['steam'], 2, 1),
  Q('train', 'The First Train', 'create:controls', ['Assemble a train with Controls and run it between 2 stations, then press the checkmark'], [I('create:controls'), C()], [XP(400)], ['rail'], 4, 1),
  Q('smeltery', 'The Kingdom Smeltery', 'minecolonies:blockhutsmeltery', ['Let your citizens smelt ore for you'], [I('minecolonies:blockhutsmeltery')], [XP(200)], ['crafter'], 4, -1),
  Q('coin', 'Kingdom Currency', 'numismatics:bank_terminal', ['Set up a currency with Create: Numismatics'], [I('numismatics:bank_terminal')], [XP(300)], ['train'], 6, 1),
  Q('tavern', 'Tavern', 'minecolonies:blockhuttavern', ['Attracts new people to the kingdom'], [I('minecolonies:blockhuttavern')], [XP(200)], ['smeltery'], 6, -1),
  dict(TH(5), title='Town Hall Level 5', deps=['coin', 'tavern'], x=8, y=0, shape='hexagon'),
 ], 'th5'),
 era('era5_sky', 'Kingdom 5: The Age of Airships (Optional)', 'create:propeller', 'Create Aeronautics: take to the skies', [
  Q('sky_intro', 'Why Fly?', 'minecraft:feather', ['Airships carry you, your loot and your cannons to far-away lairs and dragon nests', 'Open JEI and browse the Create Aeronautics / Simulated categories'], [C()], [XP(100)], [], 0, 0, 'gear'),
  Q('first_balloon', 'The First Balloon', 'minecraft:white_wool', ['Build a balloon or small airship that actually floats, then press the checkmark', 'You can practice in a Creative world first'], [C()], [XP(400)], ['sky_intro'], 2, 0),
  Q('propulsion', 'Propellers and Steering', 'create:propeller', ['Add propellers or engines and controls, fly a 500-block round trip, then press the checkmark'], [C()], [XP(400)], ['first_balloon'], 4, 0),
  Q('waystone', 'Airship Dock', 'waystones:waystone', ['A Waystone at your dock (it can also be mounted on a ship with Waystones: Sable)'], [I('waystones:waystone')], [XP(200)], ['first_balloon'], 4, -2),
  Q('jetpack', 'Jetpack', 'create:copper_backtank', ['Make a Backtank, then upgrade it to a Jetpack (Create Jetpack)'], [I('create:copper_backtank')], [XP(200)], ['sky_intro'], 2, 2),
  Q('cannon', 'Ship Cannons', 'minecraft:tnt', ['Mount a Create Big Cannons cannon on your airship, then press the checkmark'], [C()], [XP(400)], ['propulsion'], 6, 0),
  Q('barracks', 'The Kingdom Air Corps', 'minecolonies:blockhutbarracks', ['Barracks train a combat-ready force'], [I('minecolonies:blockhutbarracks')], [XP(400)], ['cannon'], 8, 0, 'hexagon'),
 ], 'barracks'),
 era('era7_electric', 'Kingdom 6: The Electric Age (Optional)', 'create_new_age:basic_motor', 'Electricity, oil and heavy industry', [
  Q('generator', 'The First Current', 'create_new_age:generator_coil', ['Create: New Age or Crafts & Additions: turn rotation into electricity'], [I('createaddition:alternator')], [XP(300)], [], 0, 0, 'gear'),
  Q('wire', 'Wiring the Town', 'createaddition:copper_spool', ['Run wires between your factories'], [I('createaddition:copper_spool', 4), I('createaddition:connector', 8)], [XP(200)], ['generator'], 2, -1),
  Q('motor', 'Electric Motor', 'createaddition:electric_motor', ['No more relying on water wheels'], [I('createaddition:electric_motor', 2)], [XP(300)], ['generator'], 2, 1),
  Q('oil', 'Crude Oil', 'createdieselgenerators:pumpjack_head', ['Find an oil deposit with an Oil Scanner and set up a Pumpjack'], [I('createdieselgenerators:crude_oil_bucket')], [XP(300)], ['motor'], 4, 1),
  Q('diesel', 'Diesel Engine', 'createdieselgenerators:diesel_engine', ['Refine oil into diesel'], [I('createdieselgenerators:diesel_engine'), I('createdieselgenerators:diesel_bucket')], [XP(400)], ['oil'], 6, 1),
  Q('magnet', 'Electromagnets', 'create_new_age:layered_magnet', ['A component of advanced generators'], [I('create_new_age:layered_magnet', 4)], [XP(300)], ['wire'], 4, -1),
  Q('reactor', 'Nuclear Power (Optional)', 'create_new_age:reactor_rod', ['Build a New Age reactor for enormous power'], [I('create_new_age:reactor_rod')], [XP(500)], ['magnet'], 6, -1),
  Q('university2', 'A Full University', 'minecolonies:blockhutuniversity', ['Upgrade the University to level 3, then press the checkmark'], [C()], [XP(300)], ['generator'], 0, 2),
  Q('electric_done', 'The Kingdom Lights Up', 'create_new_age:basic_motor', ['Every district of the kingdom has power. Press the checkmark when ready'], [I('create_new_age:basic_motor', 2), C()], [LV(10)], ['diesel', 'magnet', 'university2'], 8, 0, 'hexagon'),
 ], 'electric_done'),
 era('era8_space', 'Kingdom 7: The Space Age (Optional)', 'creatingspace:rocket_engine', 'Creating Space: the kingdom reaches for the stars', [
  Q('space_intro', 'Dreaming of the Stars', 'creatingspace:rocket_engineer_table', ['The far end of the technology line: build a rocket with Create and travel to the Moon and Mars', 'Start with a Rocket Engineer Table to design engines'],
    [I('creatingspace:rocket_engineer_table')], [XP(300)], [], 0, 0, 'gear'),
  Q('oxygen', 'Liquid Oxygen', 'creatingspace:air_liquefier', ['An Air Liquefier turns air into liquid oxygen. Store it in a Create Fluid Tank, then press the checkmark'], [I('creatingspace:air_liquefier'), C()], [XP(300)], ['space_intro'], 2, -1),
  Q('fuel', 'Rocket Fuel', 'creatingspace:mechanical_electrolyzer', ['A Mechanical Electrolyzer makes liquid hydrogen (it needs electricity: see Electricity and Oil). Store it in a tank, then press the checkmark'], [I('creatingspace:mechanical_electrolyzer'), C()], [XP(300)], ['space_intro'], 2, 1),
  Q('engine', 'Rocket Engine', 'creatingspace:rocket_engine', ['Design and assemble a rocket engine'], [I('creatingspace:rocket_engine')], [XP(400)], ['oxygen', 'fuel'], 4, 0),
  Q('suit', 'Spacesuit', 'creatingspace:basic_spacesuit_helmet', ['A spacesuit and an oxygen backtank'],
    [I('creatingspace:basic_spacesuit_helmet'), I('creatingspace:basic_spacesuit_leggings'), I('creatingspace:basic_spacesuit_boots'), I('creatingspace:copper_oxygen_backtank')], [XP(300)], ['space_intro'], 2, 3),
  Q('rocket', 'The First Rocket', 'creatingspace:rocket_controls', ['Assemble a rocket with Rocket Controls, an engine and fuel tanks'], [I('creatingspace:rocket_controls')], [XP(400)], ['engine', 'suit'], 6, 1),
  Q('orbit', 'Earth Orbit', 'minecraft:ender_eye', ['Launch a rocket into Earth orbit'], [D('creatingspace:earth_orbit')], [LV(10)], ['rocket'], 8, 1),
  Q('moon', 'First Steps on the Moon', 'creatingspace:moon_regolith', ['Land on the Moon and bring back some lunar regolith'], [D('creatingspace:the_moon'), I('creatingspace:moon_regolith', 16)], [LV(15)], ['orbit'], 10, 0),
  Q('moon_base', 'Moon Base', 'creatingspace:oxygen_sealer', ['Build a base with breathable air (Oxygen Sealer), then press the checkmark'], [I('creatingspace:oxygen_sealer'), C()], [XP(500)], ['moon'], 12, -1),
  Q('advanced_suit', 'Advanced Spacesuit', 'creatingspace:advanced_spacesuit_helmet', ['For harsher planets'], [I('creatingspace:advanced_spacesuit_helmet')], [XP(400)], ['moon'], 12, 1),
  Q('mars', 'Mars', 'creatingspace:mars_regolith', ['Travel to Mars'], [D('creatingspace:mars'), I('creatingspace:mars_regolith', 16)], [LV(20)], ['advanced_suit', 'moon_base'], 14, 0),
  Q('kingdom_end', 'Kingdom of the Stars', 'iceandfire:dragonsteel_fire_block',
    ['Plant the kingdom\'s flag on Mars: place a Colony Banner and a Waystone at your Mars base, then press the checkmark', '', 'From a supply camp to the stars: you are the ruler of Dragonfall Kingdom!'],
    [I('minecolonies:colony_banner'), C()], [LV(30)], ['mars'], 16, 0, 'hexagon'),
 ], 'kingdom_end'),
]
CHAPTERS += KINGDOM

# ---- side chapter: races & factions of the world (unlocks alongside the acts) ----
FACTIONS = dict(file='factions', title='Side Chapter: Races and Factions', icon='mowziesmobs:umvuthana_mask_fury', side=True,
  sub='Your race, your allies and your enemies in a fantasy sci-fi world', final=None, quests=[
  Q('kobold', 'Traders of the Underground', 'kobolds:kobold_iron_pickaxe',
    ['Kobolds live in caves beneath forests. They love Amethyst Shards and are happy to trade',
     'Find a Kobold Den and trade with them, then press the checkmark'], [C()], [IT('minecraft:amethyst_shard', 8), XP(200)], ['origin'], 2, -2),
  Q('guards', 'Village Allies', 'minecraft:iron_sword',
    ['Villages are protected by guards (Guard Villagers). Defend a village from an attack, then press the checkmark'], [C()], [XP(200)], ['origin'], 2, 0),
  Q('illager_scout', 'Shadow of the Illager Empire', 'illagerinvasion:horn_of_sight',
    ['The Illagers (Illager Invasion) are the main enemy on land, with Firecallers, Necromancers and Sorcerers',
     'Defeat 5 Marauders'], [K('illagerinvasion:marauder', 5)], [XP(300)], ['guards', 'act1_done'], 4, 0),
  Q('recruits', 'The Kingdom Army', 'recruits:recruit_block',
    ['Villager Recruits: hire soldiers with emeralds, form armies and conquer territory', 'Make a Recruit Block and hire at least 1 soldier'],
    [I('recruits:recruit_block')], [IT('minecraft:emerald', 16), XP(300)], ['illager_scout', 'act2_done'], 6, 0),
  Q('invoker', 'The Illager Archmage', 'illagerinvasion:hallowed_gem', ['Defeat the Invoker, leader of the Illager mages'],
    [K('illagerinvasion:invoker')], [LV(10)], ['recruits'], 8, 0),
  Q('starfolk', 'Secret of the Star Folk', 'creatingspace:moon_regolith',
    ['Legend says the dragons fell from the stars, and that Dragonsteel is metal from a meteorite',
     'Now that you have conquered the dragons, the truth is close. Press the checkmark to close the legend'], [C()], [LV(20)], ['invoker', 'dragon_done'], 10, 0, 'hexagon'),
 ])


# ---- side chapter: armory, magic addons and companions ----
ARMORY = dict(file='armory', title='Side Chapter: Armory, Magic and Companions', icon='simplyswords:iron_katana', side=True,
  sub='Weapons, armor, magic add-ons, maids and robot animals', final=None, quests=[
  Q('maid', 'Your First Maid', 'touhou_little_maid:hakurei_gohei',
    ['Touhou Little Maid: collect Power Points and use a Hakurei Gohei on an altar (see JEI) to summon a maid',
     'Maids can farm, collect items and fight for you'], [I('touhou_little_maid:hakurei_gohei')], [IT('touhou_little_maid:power_point', 8), XP(150)], ['hunt_start'], 0, 0, 'gear'),
  Q('maid_backpack', 'Maid Backpack', 'touhou_little_maid:maid_backpack_small', ['Give your maid a backpack so she can carry more'],
    [I('touhou_little_maid:maid_backpack_small')], [XP(150)], ['maid'], 2, -1),
  Q('knight_steel', 'Knight\'s Steel', 'magistuarmory:steel_ingot', ['Epic Knights: smelt Steel Ingots to make medieval weapons and armor'],
    [I('magistuarmory:steel_ingot', 4)], [XP(150)], ['hunt_start'], 0, 3),
  Q('bastard_sword', 'Two-Handed Sword', 'magistuarmory:steel_bastardsword', ['Craft a Steel Bastard Sword (Better Combat gives it wide sweeps that hit several targets)'],
    [I('magistuarmory:steel_bastardsword')], [XP(200)], ['knight_steel'], 2, 3),
  Q('knight_armor', 'Knight Armor', 'magistuarmory:armet', ['Wear an Armet helmet and a Knight Chestplate'],
    [I('magistuarmory:armet'), I('magistuarmory:knight_chestplate')], [XP(300)], ['knight_steel', 'act1_done'], 2, 5),
  Q('katana', 'Katana', 'simplyswords:iron_katana', ['Simply Swords: craft an Iron Katana'], [I('simplyswords:iron_katana')], [XP(150)], ['hunt_start'], 0, 7),
  Q('glaive', 'Diamond Glaive', 'simplyswords:diamond_glaive', ['Craft a Diamond Glaive, a long-reach weapon'], [I('simplyswords:diamond_glaive')], [XP(250)], ['katana', 'act1_done'], 2, 7),
  Q('runic', 'Runic Weapons', 'simplyswords:runic_katana', ['Runic weapons are found in dungeon chests. Find a Runic Katana'],
    [I('simplyswords:runic_katana')], [LV(10)], ['glaive', 'act2_done'], 4, 7),
  Q('flintlock', 'Flintlock', 'cgs:flintlock', ['Create: Gunsmithing: make a Flintlock with Create machines'],
    [I('cgs:flintlock')], [XP(200)], ['act1_done'], 4, 3),
  Q('revolver', 'Brass Revolver', 'cgs:revolver', ['Make a Revolver'], [I('cgs:revolver')], [XP(300)], ['flintlock', 'act2_done'], 6, 3),
  Q('gatling', 'Gatling Gun', 'cgs:gatling', ['The heavy weapon of the steam age'], [I('cgs:gatling')], [LV(10)], ['revolver', 'act3_done'], 8, 3),
  Q('hazen_steel', 'Hazen\'s Handbook', 'hazennstuff:steel_ingot',
    ['Hazen \'n Stuff adds magic armor and new gear. Start with Hazen\'s Steel Ingot'], [I('hazennstuff:steel_ingot', 4)], [XP(200)], ['act1_done'], 4, 9),
  Q('zenalite', 'Zenalite of the Stars', 'hazennstuff:zenalite_ingot', ['A high-tier magic metal'], [I('hazennstuff:zenalite_ingot')], [LV(10)], ['hazen_steel', 'act3_done'], 6, 9),
  Q('cosmic_orb', 'Starkissed Zenalite', 'hazennstuff:starkissed_zenalite', ['Zenalite touched by starlight, a perfect fit for the space age'], [I('hazennstuff:starkissed_zenalite')], [LV(15)], ['zenalite', 'act4_done'], 8, 9),
  Q('ignis_book', 'The Ignis Spell Book', 'cataclysm_spellbooks:ignis_spell_book', ['Cataclysm: Spellbooks: a spell book drawn from the power of Ignis'],
    [I('cataclysm_spellbooks:ignis_spell_book')], [LV(15)], ['ignis'], 6, 11),
  Q('technomancy', 'Technomancy Rune', 'cataclysm_spellbooks:technomancy_rune', ['Magic fused with machines, the heart of the fantasy and sci-fi theme'],
    [I('cataclysm_spellbooks:technomancy_rune')], [LV(15)], ['harbinger'], 8, 11),
  Q('east_magic', 'Magic of the East', 'irons_spellbooks:inscription_table',
    ['ISS: Magic From The East adds Eastern schools of magic and spells. Learn 1 spell from them, then press the checkmark'], [C()], [XP(300)], ['act2_done'], 4, 13),
 ])

# ---- side chapter: Bloodline of the Night (Vampirism; v0.10.8) ----
# Vampires come only from Vampirism. Neo Origins' Vampire race has no powers of its own (kubejs/data override);
# picking it makes the player a Vampirism vampire (dragonfall_vampire_origin.js, v0.10.11). Pick ONE line: vampire or hunter.
NIGHT = dict(file='bloodline', title='Side Chapter: Bloodline of the Night', icon='vampirism:vampire_fang', side=True,
  sub='Become a vampire or hunt them: every vampire is a Vampirism vampire', final=None, quests=[
  Q('night_intro', 'Bloodline of the Night', 'vampirism:vampire_fang',
    ['In this world every vampire is a Vampirism vampire: be born one by picking the Vampire race, or catch the curse later',
     'Hunters too: pick the Vampire Hunter race to start as a Vampirism hunter, or swear the oath later',
     'Pick &lONE&r of the two lines: walk the night as a vampire, or hunt them as a vampire hunter',
     'Vampires drink blood instead of eating, burn in the sun and get strong skills. The pack keeps vampires free of thirst, body temperature and stamina loss (Survive)',
     '&cOnce you complete one line\'s first quest, the other line is locked&r'], [C()], [XP(100)], ['origin'], 0, 0, 'gear', max_deps=1),
  # vampire line (top)
  Q('v_curse', 'The Sanguine Curse', 'vampirism:vampire_book',
    ['Picked the Vampire race? You are already a vampire: just press the checkmark',
     'Otherwise get bitten by a vampire (they roam at night and in Vampire Forests) or use a Sanguinare injection',
     'When the Sanguinare Vampiris effect ends you become a vampire. Then press the checkmark'], [C()], [XP(200)], ['night_intro'], 2, -2),
  Q('v_blood', 'First Taste', 'vampirism:blood_bottle',
    ['Your hunger bar is now a blood bar. Bite animals or villagers (default key: V) to drink',
     'Fill a Blood Bottle (drink from a creature while holding a Glass Bottle, or use a Blood Grinder)'],
    [I('vampirism:blood_bottle')], [XP(200)], ['v_curse'], 4, -3),
  Q('v_coffin', 'Sleep by Day', 'vampirism:coffin_red',
    ['Vampires cannot sleep in beds. Craft a Coffin and sleep through the day, away from the sun'], [C()], [XP(200)], ['v_curse'], 4, -1),
  Q('v_fang', 'Fangs of the Kin', 'vampirism:vampire_fang', ['Collect Vampire Fangs from other vampires'],
    [I('vampirism:vampire_fang', 8)], [XP(300)], ['v_blood'], 6, -3),
  Q('v_altar', 'Altar of Inspiration', 'vampirism:altar_inspiration',
    ['Level up with an Altar of Inspiration: fill it with blood and use it at night'],
    [I('vampirism:altar_inspiration')], [XP(300)], ['v_fang', 'v_coffin'], 8, -2),
  Q('v_infusion', 'Altar of Infusion', 'vampirism:altar_infusion',
    ['Higher levels need the Altar of Infusion, Pure Blood and a ritual structure (see the Vampire Book)'],
    [I('vampirism:altar_infusion')], [LV(10)], ['v_altar', 'act2_done'], 10, -2),
  Q('v_baron', 'The Vampire Baron', 'vampirism:pure_blood_0',
    ['Vampire Barons rule the Vampire Forests and drop Pure Blood. Defeat one'],
    [K('vampirism:vampire_baron')], [LV(10)], ['v_infusion'], 12, -2),
  Q('v_lord', 'Lord of the Night', 'vampirism:vampire_fang',
    ['Reach the highest vampire level and take your first Lord title (Vampirism lord tasks), then press the checkmark'],
    [C()], [LV(20)], ['v_baron', 'act4_done'], 14, -2, 'hexagon'),
  # hunter line (bottom)
  Q('h_oath', 'Hunter\'s Oath', 'vampirism:hunter_intel_0',
    ['Picked the Vampire Hunter race? You are already a hunter: just press the checkmark',
     'Otherwise become a vampire hunter: talk to a Hunter Trainer in a hunter camp, or use a Garlic injection',
     'You cannot be both a vampire and a hunter. Press the checkmark once you are a hunter'], [C()], [XP(200)], ['night_intro'], 2, 2),
  Q('h_garlic', 'Garlic Harvest', 'vampirism:garlic', ['Garlic hurts vampires. Grow or find Garlic'],
    [I('vampirism:garlic', 16)], [XP(200)], ['h_oath'], 4, 1),
  Q('h_table', 'The Hunter Table', 'vampirism:hunter_table', ['Craft a Hunter Table to level up as a hunter'],
    [I('vampirism:hunter_table')], [XP(300)], ['h_oath'], 4, 3),
  Q('h_stake', 'Wooden Stake', 'vampirism:stake', ['A stake kills a weakened vampire in one hit'],
    [I('vampirism:stake')], [XP(200)], ['h_garlic'], 6, 1),
  Q('h_crossbow', 'Hunter\'s Crossbow', 'vampirism:basic_crossbow', ['Craft a Basic Crossbow (Hunter Weapon Table)'],
    [I('vampirism:basic_crossbow')], [XP(300)], ['h_table'], 6, 3),
  Q('h_slay', 'Night Watch', 'vampirism:vampire_fang', ['Slay 10 vampires'],
    [K('vampirism:vampire', 10)], [XP(500)], ['h_stake', 'h_crossbow'], 8, 2),
  Q('h_baron', 'Baron Slayer', 'vampirism:pure_blood_0', ['Hunt down and defeat a Vampire Baron'],
    [K('vampirism:vampire_baron')], [LV(10)], ['h_slay', 'act2_done'], 10, 2),
  Q('h_lord', 'Master Hunter', 'vampirism:hunter_table',
    ['Reach the highest hunter level and take your first Lord title (Vampirism lord tasks), then press the checkmark'],
    [C()], [LV(20)], ['h_baron', 'act4_done'], 12, 2, 'hexagon'),
 ])
SIDES = [FACTIONS, ARMORY, NIGHT]

# =====================================================================================
# 7 ACTS (PLAN-20261219-01): two new act chapters and the quests of the new bosses, built from tools/boss_table.py.
# Old Act 4 keeps the sky half; its Nether half moves to Act 5. Old Act 5 keeps the End (Act 7); its Overworld half moves to Act 6.
# quest_linear.apply() below moves every quest to its act and chains them.
# =====================================================================================
import boss_table as BT
import boss_guide  # in-game boss guide pages + locator rewards (tools/boss_guide.py)
import quest_linear
CHAPTERS.insert(4, act('act5_burning', 'Act 5: The Burning Depths', 'minecraft:blaze_powder', 'The Nether and the first half of the Astral Dimension', [], 'act5_done'))
CHAPTERS.insert(5, act('act6_dark', 'Act 6: The Gathering Dark', 'cataclysm:witherite_ingot', 'The last threats of the Overworld and the Setback of the Astral Dimension', [], 'act6_done'))
_STEP_TH = {'return_astral': 'กลับสู่ Astral Dimension', 'return_abyss': 'กลับสู่ The Abyss', 'enter_remnants': 'Eclipsed Realm',
            'burning_intro': 'ฝ่าเปลวเพลิง', 'act5_done': 'ผ่านกองเพลิง', 'act6_done': 'ก่อนวันสิ้นยุค', 'end_intro': 'วันสิ้นยุค'}
_existing = {q['key'] for c in CHAPTERS + SIDES for q in c['quests']}
_home = {k: f for f in quest_linear.FILES for k in list(quest_linear.LINE[f]) + list(quest_linear.SIDE[f])}
_chap = {c['file']: c for c in CHAPTERS}
NEW_KEYS = set()

def _add_new(q):
    assert q['key'] not in _existing, q['key']
    q['no_bp'] = True  # Blessing point rewards are on hold (the person is reworking them): new quests give none
    NEW_KEYS.add(q['key'])
    _chap[_home[q['key']]]['quests'].append(q)

def _boss_quest(key, name, ents):
    n = BT.NEW[key]
    tasks = ([K(n['kill'])] if n['kill'] else [C()]) if 'kill' in n else [K(e) for e in ents]
    if n.get('item'): tasks.append(I(*n['item']))
    title = n.get('title', name)
    return Q(key, title, n['icon'], n['en'] + ['{@pagebreak}', boss_guide.H('Boss Guide')] + n['g_en'], tasks, [LV(n['lv'])],
             th=dict(t=title, d=n['th'] + ['{@pagebreak}', boss_guide.H('คู่มือบอส')] + n['g_th']))

for _rows in BT.MAIN.values():
    for _key, _name, _ents, _tier, _kind, _dim in _rows:
        if _key in BT.NEW: _add_new(_boss_quest(_key, _name, _ents))
for _key, _name, _ents, _act, _dim, _parent in BT.SIDE:
    if _key in BT.NEW and _parent: _add_new(_boss_quest(_key, _name, _ents))
assert not set(BT.NEW) - NEW_KEYS - {'wilden_chimera'}, sorted(set(BT.NEW) - NEW_KEYS)
for _key, _n in BT.STEPS.items():
    _title = _n['title']
    _add_new(Q(_key, _title, _n['icon'], _n['en'], [_n['task']] if _n.get('task') else [C()],
               [LV(_n['lv'])] if _n.get('lv') else [XP(_n.get('xp', 200))], shape=_n.get('shape'), sub=_n['sub'],
               th=dict(t=_STEP_TH.get(_key, _title.replace('Gate: ', 'ประตู: ')), s=_n['sub_th'], d=_n['th'])))

# "order of the act" page of each act's guide quest, generated from the table so it cannot disagree with the quests
_ORDER_AT = ['hunt_start', 'wild_intro', 'depths_intro', 'fire_sky_intro', 'burning_intro', 'hunt_end_intro', 'end_intro']
for _n, _k in enumerate(_ORDER_AT, 1):
    _main = '  '.join('%d. %s%s' % (i, r[1], ' (outpost)' if r[4] == BT.O else '') for i, r in enumerate(BT.MAIN[_n], 1))
    _main_th = '  '.join('%d. %s%s' % (i, r[1], ' (ด่านหน้า)' if r[4] == BT.O else '') for i, r in enumerate(BT.MAIN[_n], 1))
    _opt = ', '.join(r[1] for r in BT.SIDE if r[3] == _n)
    boss_guide.ACT_ORDER[_k] = [boss_guide.H('Act %d: Boss Guide' % _n), '&eMain line, tier T%d to T%d:&r %s' % (2 * _n - 1, 2 * _n, _main),
                                '&7Optional:&r ' + _opt, 'Each quest opens when the one before it is done', '']
    boss_guide.ACT_ORDER_TH[_k] = [boss_guide.H('Act %d: คู่มือบอส' % _n), '&eเส้นหลัก ขั้น T%d ถึง T%d:&r %s' % (2 * _n - 1, 2 * _n, _main_th),
                                   '&7ไม่บังคับ:&r ' + _opt, 'เควสถัดไปเปิดเมื่อทำข้อก่อนหน้าเสร็จ', '']

boss_guide.apply(CHAPTERS)

# ---- linear main story (PLAN-20261218-05): one chain per act, the dragon hunt is an optional chapter open from the start ----
_by_file = quest_linear.apply(CHAPTERS)
_dragons = _by_file['era6_dragons']
_dragons.update(chain=None, side=True, econ_main=True,
                sub='Ice and Fire: slay the three dragon kinds whenever you feel ready')
for _f, (_en, _th) in quest_linear.READY.items():
    _by_file[_f]['hud_title'] = _by_file[_f]['title']
    _by_file[_f]['title'] += ' | ' + _en
    _by_file[_f]['ready_th'] = _th
for _f in list(quest_linear.LINE) + ['era6_dragons']:  # boss quests of the story chapters show the boss as their icon
    for _q in _by_file[_f]['quests']:
        if any(_t[0] == 'kill' and _t[2] == 1 for _t in _q['tasks']): _q['boss_icon'] = True
for _f, _g in (('act1_wanderer', 'early'), ('act2_wilds', 'early'), ('act3_depths', 'mid'), ('act4_fire_sky', 'mid'), ('act5_burning', 'mid'),
               ('act6_dark', 'late'), ('boss_hunt', 'late'), ('era6_dragons', 'late')):
    _by_file[_f]['group'] = _g

# every boss quest of the table: subtitle with Act and dimension, Flexible progression (a kill before the quest opens is kept)
_quests = {q['key']: q for c in CHAPTERS + SIDES for q in c['quests']}
BOSS_ROWS = [(k, name, ents, act_n, tier, kind, dim) for act_n, rows in BT.MAIN.items() for k, name, ents, tier, kind, dim in rows] + \
            [(k, name, ents, act_n, 2 * act_n - 1, 'side', dim) for k, name, ents, act_n, dim, parent in BT.SIDE]
_LABEL = {BT.B: ('Boss', 'บอส'), BT.O: ('Outpost boss', 'บอสด่านหน้า'), 'side': ('Optional boss', 'บอสไม่บังคับ')}
for _k, _name, _ents, _act, _tier, _kind, _dim in BOSS_ROWS:
    if _k not in _quests:
        assert _k == 'wilden_chimera', _k  # added to the Magic chapter further down
        continue
    _q = _quests[_k]
    _q['sub'] = '%s: %s | Act %d | %s' % (_LABEL[_kind][0], _name, _act, BT.DIMS[_dim][0])
    _q['sub_th'] = '%s: %s | Act %d | %s' % (_LABEL[_kind][1], _name, _act, BT.DIMS[_dim][1])
    if any(_t[0] == 'kill' for _t in _q['tasks']): _q['flex'] = True

# =====================================================================================
# ECONOMY AND SKILLS (Ascendra-style, v0.10.0)
# New rewards are only ever APPENDED to a quest's reward list: reward ids come from their position,
# so existing ids (and claimed rewards in old saves) stay the same. Players with old saves can claim
# the new coin/skill rewards on quests they already finished.
# =====================================================================================
MAIN_ACTS = [c for c in CHAPTERS if c.get('chain') == 'main']
COIN_ACTS = [c for c in CHAPTERS if c.get('chain') == 'main' or c.get('econ_main')]  # the dragon hunt keeps its act 5 payouts
ACT_BOSS_COINS = {'act1_wanderer': ('cog', 1), 'act2_wilds': ('cog', 2), 'act3_depths': ('cog', 3), 'act4_fire_sky': ('cog', 4), 'act5_burning': ('cog', 5),
                  'act6_dark': ('cog', 6), 'era6_dragons': ('cog', 6), 'boss_hunt': ('crown', 1)}  # coins a boss drops, per act

def add_economy():
    finals = {c['final'] for c in CHAPTERS if c.get('final')}
    for ch in CHAPTERS + SIDES:
        main = ch.get('chain') == 'main' or ch.get('econ_main')
        for q in ch['quests']:
            if q['key'] == 'path':  # the skill tree quest has its own rewards
                continue
            lv = sum(r[1] for r in q['rewards'] if r[0] == 'levels')
            xp = sum(r[1] for r in q['rewards'] if r[0] == 'xp')
            extra = []
            if lv:
                extra.append(COIN('cog', max(1, lv // 5)))
            elif xp:
                extra.append(COIN('bevel', max(1, round(xp / 100))))
            if q['key'] in finals:
                extra.append(COIN('crown', 1))
                # skill points from quests: only the quest that ends a main Act (PLAN-20261219-05: about 15 in total,
                # so a Class tree of 112 points fills up late in the game together with its 100 levels)
                if main and not q.get('no_bp'): extra.append(BP(2))
            q['rewards'] += extra
add_economy()

# coins dropped by every main-story boss (KubeJS, pack/kubejs/server_scripts/dragonfall_coins.js)
BOSS_COINS = {}
for ch in COIN_ACTS:
    for q in ch['quests']:
        if any(r[0] == 'levels' for r in q['rewards']):
            for tk in q['tasks']:
                if tk[0] == 'kill' and tk[2] == 1:
                    BOSS_COINS.setdefault(tk[1], ACT_BOSS_COINS[ch['file']])

# The Bounty Board and Market chapters were removed in v0.18.0 (PLAN-20261219-01): trading moved to the town NPCs of the
# Dragonfall Kingdoms add-on, which sells the same goods and posts the same jobs. Coins, coin rewards and boss coins stay.

# ---- side chapter: the NPC kingdoms of the Dragonfall Kingdoms add-on (compat/dragonfall-kingdoms, phase 2) ----
# Tasks are the add-on's advancements (granted from its code); /kingdoms list shows where the kingdoms are.
KA = lambda path: A('dragonfall_kingdoms:' + path)
# a clickable line in the quest book that opens the add-on's management screen (same as the \ key)
MANAGE_LINK = '{"text":"[Open the management screen]","color":"gold","underlined":true,"clickEvent":{"action":"run_command","value":"/kingdoms manage"}}'
REALMS = dict(file='realms', title='Side Chapter: Kingdoms of the Realm', icon='minecolonies:blockhuttownhall', side=True, group='world',
  sub='Four NPC kingdoms: visit them, swear in, pay taxes, help in hard times, rise to nobility, defend, fight their wars or take a throne', final=None, quests=[
  Q('realm_intro', 'Kingdoms of the Realm', 'minecolonies:blockhuttownhall',
    ['Four kingdoms already rule parts of the world: Aldria (humans), the Dwarven Federation, the Night Dynasty and the Illager Horde',
     'Type /kingdoms list to see how far each one is and in which direction, then set foot in any kingdom\'s land', '',
     'Press the backslash key (\\) or click below to open the management screen: your family\'s kingdoms and MineColonies colonies', MANAGE_LINK],
    [KA('root')], [XP(100)], [], 0, 0, 'gear'),
  Q('realm_aldria', 'Aldria', 'minecraft:white_banner', ['Visit the Kingdom of Aldria (humans, farmland)'], [KA('visit_human_kingdom')], [COIN('bevel', 2)], ['realm_intro'], 2, -2),
  Q('realm_dwarves', 'Under the Mountain', 'minecraft:iron_pickaxe', ['Visit the Dwarven Federation (miners and smiths, always hungry)'], [KA('visit_dwarven_federation')], [COIN('bevel', 2)], ['realm_intro'], 2, -1),
  Q('realm_night', 'The Night Court', 'minecraft:red_banner', ['Visit the Night Dynasty (vampires; vampires and hunters are welcomed very differently)'], [KA('visit_night_dynasty')], [COIN('bevel', 2)], ['realm_intro'], 2, 1),
  Q('realm_horde', 'Into the Horde', 'minecraft:crossbow', ['Find the camp of the Illager Horde. It takes no citizens and raids its neighbours: go armed'], [KA('visit_illager_horde')], [COIN('sprocket', 2)], ['realm_intro'], 2, 2),
  Q('realm_citizen', 'Sworn In', 'minecraft:name_tag',
    ['Raise your reputation with a kingdom to 50 (trade with its merchant, help it), then swear in at the notice board by its town hall',
     'Citizens pay 8 spur of taxes per day played and get fair prices. Nobody reminds you: check what you owe and pay at a notice board (town hall or the edge of town)'],
    [KA('citizen')], [COIN('cog', 1)], ['realm_aldria', 'realm_dwarves', 'realm_night'], 4, 0),
  Q('realm_helper', 'A Friend in Need', 'minecraft:bread',
    ['Kingdoms fall into food or material shortages. Hand in the goods they need at a notice board, or sell them to the merchant, while it lasts',
     'Running events are posted on the notice boards; /kingdoms events lists them all'],
    [KA('helped_event')], [COIN('cog', 1), XP(300)], ['realm_citizen'], 6, -1),
  Q('realm_taxes', 'Model Citizen', 'numismatics:cog', ['Pay 7 days of taxes in full'], [KA('taxes_7')], [COIN('cog', 2)], ['realm_citizen'], 6, 1),
  Q('realm_noble', 'Of Noble Blood', 'minecraft:golden_helmet',
    ['With 800 reputation, 5 service points (events helped) and no tax debt, petition at the town hall notice board',
     'Nobles pay half the tax, get 15% lower prices and a daily stipend from the treasury'],
    [KA('noble')], [COIN('crown', 1), LV(10)], ['realm_helper', 'realm_taxes'], 8, 0, 'hexagon'),
  Q('realm_envoy', 'Envoy', 'minecraft:paper',
    ['Take a sealed letter from a town hall notice board to a notice board of another kingdom (one a day)',
     'Both kingdoms like you better, and they like each other a little better too'],
    [KA('envoy')], [COIN('cog', 1)], ['realm_intro'], 4, -2),
  Q('realm_escort', 'Safe Roads', 'minecraft:chest',
    ['Friendly kingdoms send caravans (pack mules and guards) along the road between their towns',
     'Walk with one until it arrives. Robbing one instead costs 150 reputation with its owner (enemy at once) and 30 with its allies'],
    [KA('escort_caravan')], [COIN('cog', 1), XP(200)], ['realm_envoy'], 6, -3),
  Q('realm_defend', 'Hold the Line', 'minecraft:shield',
    ['Hostile kingdoms raid each other. When war horns sound in a town you are in, fight the raiders off',
     'The Illager Horde also raids player colonies near its camp, at most once every 13 days and only while someone is near'],
    [KA('defend_raid')], [COIN('cog', 2), XP(300)], ['realm_citizen'], 6, 2),
  Q('realm_war', 'To Victory', 'minecraft:golden_sword',
    ['When your kingdom is at war, join its levy at a notice board and enter the enemy\'s land to fight a battle beside its soldiers',
     'If your kingdom wins the war the levy is paid'],
    [KA('war_victory')], [COIN('crown', 1)], ['realm_defend'], 8, 2),
  Q('realm_conquer', 'Usurper', 'minecraft:golden_helmet',
    ['An enemy of a kingdom who reaches its town centre lays siege: defeat 15 of its soldiers, then hold the centre for 60 seconds',
     'The conqueror rules: sets the tax and takes a share of the income at the town hall board or from the management screen. A rebellion, a lost war or two weeks away ends the rule',
     'Your Recruits faction is your family: every member shares its standing and rules with you', MANAGE_LINK],
    [KA('conquer')], [COIN('crown', 2), LV(15)], ['realm_war'], 10, 2, 'hexagon'),
 ])
SIDES = SIDES + [REALMS]

# ---- chapter groups: main story stays on top (no group), side lines are folded into groups ----
# ---- new side chapters (v0.15.0): exploration and bestiary checklists, guide, gear, magic, food (tools/quest_chapters_new.py) ----
import quest_chapters_new
SIDES = SIDES + quest_chapters_new.build(Q, C, I, K, A, B, S, XP, LV, IT)
CHAPTERS.insert(0, quest_chapters_new.build_guide(Q, C, I, XP, IT))  # Start Here, first in the book (not part of the act chain)

GROUPS = [('early', 'Early Game'), ('mid', 'Mid Game'), ('late', 'Late Game'), ('world', 'Races, Armory and Magic'), ('explore', 'Exploration and Bestiary'), ('building', 'Building: Colony and Technology (Optional)')]
FACTIONS['group'] = ARMORY['group'] = NIGHT['group'] = 'world'

# ---- the building line (PLAN-20261218-02): Kingdom 1-7 regrouped into one chapter per system, none gates another ----
# Done after add_economy so the old quests keep the rewards (and reward ids) they already had.
import quest_building
_old_keys = {q['key'] for c in KINGDOM for q in c['quests']}
BUILDING, _used = quest_building.build(KINGDOM, CHAPTERS + SIDES, Q, C, I, XP)
_magic = next(c for c in SIDES if c['file'] == 'magic_spells')
_prev = 'magic_spells_intro'
for _n, _k in enumerate(quest_building.MAGIC):  # Iron's Spells quests of the old Kingdom 3: a row above the checklist
    _q = next(q for c in KINGDOM for q in c['quests'] if q['key'] == _k)
    _q['deps'], _q['x'], _q['y'] = [_prev], 2 + _n, -4
    _magic['quests'].append(_q)
    _prev = _k
assert _old_keys - _used == set(quest_building.MAGIC), sorted(_old_keys - _used - set(quest_building.MAGIC))
_row = next(r for r in BOSS_ROWS if r[0] == 'wilden_chimera')  # optional boss of Act 3 that lives in the Magic chapter
_q = _boss_quest('wilden_chimera', _row[1], _row[2])
_q.update(deps=[_prev], x=2 + len(quest_building.MAGIC) + 1, y=-4, optional=True, flex=True, no_bp=True,
          sub='Optional boss: %s | Act %d | %s' % (_row[1], _row[3], BT.DIMS[_row[6]][0]), sub_th='บอสไม่บังคับ: %s | Act %d | %s' % (_row[1], _row[3], BT.DIMS[_row[6]][1]))
_q['rewards'].append(COIN('cog', 2))
_magic['quests'].append(_q)
NEW_KEYS.add('wilden_chimera')
_at = CHAPTERS.index(KINGDOM[0])
CHAPTERS[:] = [c for c in CHAPTERS if c not in KINGDOM]
CHAPTERS[_at:_at] = BUILDING

# ---- dimension locks: a dimension opens once the act before it is done (KubeJS, dragonfall_dimension_lock.js) ----
# (dimension id or 'namespace:*', quest key that opens it): from boss_table.DIMS (act finals and the gate quests of the new dimensions)
DIM_LOCKS = [(d[2], d[3]) for d in BT.DIMS.values() if d[2]] + BT.OTHER_LOCKS

def check_bosses():
    """Stops the generator when the boss table and the quests disagree (PLAN-20261219-01 T9)."""
    import re
    quests = {q['key']: (q, c) for c in CHAPTERS + SIDES for q in c['quests']}
    seen = {}
    for k, name, ents, act_n, tier, kind, dim in BOSS_ROWS:
        assert k in quests, 'boss %s has no quest' % k
        for e in ents:
            assert e not in seen, 'entity %s is in two boss rows: %s and %s' % (e, seen[e], k)
            seen[e] = k
        kills = [tk[1] for tk in quests[k][0]['tasks'] if tk[0] == 'kill']
        assert not kills or set(kills) <= set(ents), 'quest %s kills %s, the table says %s' % (k, kills, ents)
    order = [k for f in quest_linear.FILES for k in quest_linear.LINE[f]]
    last = 0
    for act_n in sorted(BT.MAIN):
        for k, name, ents, tier, kind, dim in BT.MAIN[act_n]:
            assert tier in (2 * act_n - 1, 2 * act_n), 'boss %s: tier T%d does not belong to Act %d' % (k, tier, act_n)
            assert tier >= last, 'boss %s: tier goes down (T%d after T%d)' % (k, tier, last)
            last = tier
            assert quests[k][1]['file'] == quest_linear.FILES[act_n - 1], 'boss %s is not in the chapter of Act %d' % (k, act_n)
    def anchor(k):  # position on the main line of a quest, or of the main-line quest a side quest hangs off
        while k not in order: k = quests[k][0]['deps'][0]
        return order.index(k)
    for k, name, ents, act_n, tier, kind, dim in BOSS_ROWS:
        gate = BT.DIMS[dim][3]
        if gate and quests[k][1].get('chain') == 'main':
            assert anchor(gate) < anchor(k) or (kind == 'side' and anchor(gate) <= anchor(k)), 'boss %s is in %s before %s opens it' % (k, dim, gate)
    for k in ('act1_done', 'act2_done', 'act3_done', 'act4_done', 'act5_done', 'act6_done', 'slayer', 'dragon_done'):
        assert k in quests, 'act key %s is gone (other chapters and the kingdoms add-on use it as a gate)' % k
    for d, k in DIM_LOCKS:
        assert k in quests, 'dimension %s opens with a quest that does not exist: %s' % (d, k)
    js = open(os.path.join(KJS, 'dragonfall_boss_scaling.js'), encoding='utf-8').read()
    listed = set(re.findall(r"'([a-z0-9_]+:[a-z0-9_]+)'", js[js.index('BOSSES: ['):js.index('],\n}', js.index('BOSSES: ['))]))
    unplaced = sorted(e for e in listed - set(seen) if not e.startswith('iceandfire:') or e == 'iceandfire:hydra')
    assert not unplaced, 'bosses in dragonfall_boss_scaling.js with no row in boss_table.py: %s' % unplaced
    print('boss table ok: %d main bosses, %d side bosses, %d entity ids, %d dimension locks' % (
        sum(len(v) for v in BT.MAIN.values()), len(BT.SIDE), len(seen), len(DIM_LOCKS)))

import quest_text_en           # English subtitles of quests that do not set sub= inline
import quest_text_th as TT    # Thai text (titles, subtitles, descriptions)
import boss_guide_th          # Thai boss guide pages

class Lang:
    """FTB Quests translation tables: quests/lang/<locale>.snbt, keys '<object type>.<hex id>.<field>'."""
    def __init__(self):
        self.en, self.th, self.th_quests, self.titles = {}, {}, 0, {}
    def add(self, kind, oid, field, en, th=None):
        k = '%s.%s.%s' % (kind, oid, field)
        self.en[k] = en
        if th: self.th[k] = th
    def quest(self, q):
        if not q.get('sub'): q['sub'] = quest_text_en.SUB.get(q['key']) or quest_text_en.auto(q)
        oid, th = qid('quest', q['key']), q.get('th') or TT.QUESTS.get(q['key']) or TT.auto(q)
        if th and q.get('sub_th'): th = dict(th, s=q['sub_th'])
        self.add('quest', oid, 'title', q['title'], th and th.get('t'))
        if q.get('sub'): self.add('quest', oid, 'quest_subtitle', q['sub'], th and th.get('s'))
        if q['desc']:
            thd, nxt = None, q.get('next') and self.titles.get(q['next'])
            if nxt:  # main line: point at the next step (before the boss guide pages)
                en = list(q['desc'])
                at = en.index('{@pagebreak}') if '{@pagebreak}' in en else len(en)
                q = dict(q, desc=en[:at] + ['', '&6&lNext: &r' + nxt[0]] + en[at:])
            elif q.get('optional'):
                en = list(q['desc'])
                at = en.index('{@pagebreak}') if '{@pagebreak}' in en else len(en)
                q = dict(q, desc=en[:at] + ['', '&7Optional: the main story does not need this quest&r'] + en[at:])
            if th and th.get('d'):
                thd, tail = list(th['d']), []
                if '{@pagebreak}' in thd: thd, tail = thd[:thd.index('{@pagebreak}')], thd[thd.index('{@pagebreak}'):]
                if nxt: thd += ['', '&6&lถัดไป: &r' + (nxt[1] or nxt[0])]
                elif q.get('optional'): thd += ['', '&7ไม่บังคับ: เส้นเรื่องหลักไม่ต้องใช้เควสนี้&r']
                thd += tail
                extra = boss_guide_th.extra(q['key'])
                if extra: thd += ['{@pagebreak}'] + extra
            self.add('quest', oid, 'quest_desc', list(q['desc']), thd)
        if th: self.th_quests += 1
    def write(self):
        os.makedirs(os.path.join(OUT, 'lang'), exist_ok=True)
        for loc, table in (('en_us', self.en), ('th_th', self.th)):
            out = ['{']
            for k in sorted(table):
                v = table[k]
                out.append('\t%s: %s' % (k, '[%s]' % ', '.join(s(x) for x in v) if isinstance(v, list) else s(v)))
            out += ['}', '']
            with open(os.path.join(OUT, 'lang', loc + '.snbt'), 'w', encoding='utf-8') as f:
                f.write('\n'.join(out))

def write():
    check_bosses()
    if os.path.isdir(OUT): shutil.rmtree(OUT)
    os.makedirs(os.path.join(OUT, 'chapters'))
    with open(os.path.join(OUT, 'data.snbt'), 'w', encoding='utf-8') as f:
        f.write('{\n\tdefault_autoclaim_rewards: "disabled"\n\tdefault_consume_items: false\n\tdefault_quest_disable_jei: false\n'
                '\tdefault_quest_shape: "circle"\n\tdefault_reward_team: false\n\tdisable_gui: false\n\tgrid_scale: 0.5d\n'
                '\tfallback_locale: "en_us"\n\ticon: %s\n\tlock_message: ""\n\tprogression_mode: "linear"\n\tversion: 13\n}\n'
                % item('iceandfire:dragon_skull_fire'))
    with open(os.path.join(OUT, 'chapter_groups.snbt'), 'w', encoding='utf-8') as f:
        f.write('{\n\tchapter_groups: [\n%s\n\t]\n}\n' % '\n'.join(
            '\t\t{ id: %s }' % s(qid('group', g)) for g, title in GROUPS))
    lang = Lang()
    for ch in CHAPTERS + SIDES:  # quest key -> (English title, Thai title), for the "Next:" line of main-line quests
        for q in ch['quests']:
            th = q.get('th') or TT.QUESTS.get(q['key']) or TT.auto(q)
            lang.titles[q['key']] = (q['title'], th and th.get('t'))
    lang.add('file', '0000000000000001', 'title', 'Dragonfall Kingdom', TT.FILE_TITLE)
    for g, title in GROUPS:
        lang.add('chapter_group', qid('group', g), 'title', title, TT.GROUPS.get(g))
    total = 0
    prev_final = {}
    for ci, ch in enumerate(CHAPTERS + SIDES):
        lines = ['{', '\tdefault_hide_dependency_lines: false', '\tdefault_quest_shape: ""',
                 '\tfilename: %s' % s(ch['file']), '\tgroup: %s' % s(qid('group', ch['group']) if ch.get('group') else ''), '\ticon: %s' % item(ch['icon']),
                 '\tid: %s' % s(qid('chapter', ch['file'])), '\torder_index: %d' % ci,
                 '\tquest_links: [%s]' % (' ' if not ch.get('links') else '\n' + '\n'.join(
                     '\t\t{ id: %s, linked_quest: %s, shape: "diamond", x: %.1fd, y: %.1fd }' % (s(qid('link', ch['file'], k)), s(qid('quest', k)), x, y)
                     for k, x, y in ch['links']) + '\n\t'),
                 '\tquests: [']
        cid, cth = qid('chapter', ch['file']), TT.CHAPTERS.get(ch['file']) or ch.get('th') or (None, None)
        lang.add('chapter', cid, 'title', ch['title'], cth[0] and cth[0] + (' | ' + ch['ready_th'] if ch.get('ready_th') else ''))
        lang.add('chapter', cid, 'chapter_subtitle', [ch['sub']], [cth[1]] if cth[1] else None)
        for q in ch['quests']:
            for d in q['deps']:
                assert any(d == qq['key'] for c in CHAPTERS + SIDES for qq in c['quests']), d
            deps = [qid('quest', d) for d in q['deps']]
            chain = ch.get('chain')
            if not q['deps'] and chain and prev_final.get(chain):  # act/era gate: first quest needs the previous chapter's final quest
                deps.append(qid('quest', prev_final[chain]))
            ql = ['\t\t{', '\t\t\tid: %s' % s(qid('quest', q['key'])),
                  '\t\t\ticon: %s' % item(q['icon']), '\t\t\tx: %.1fd' % q['x'], '\t\t\ty: %.1fd' % q['y']]
            if q['shape']: ql.append('\t\t\tshape: %s' % s(q['shape']))
            if q.get('repeat'): ql.append('\t\t\tcan_repeat: true')
            if q.get('max_deps'): ql.append('\t\t\tmax_completable_dependents: %d' % q['max_deps'])
            if q.get('min_deps'): ql.append('\t\t\tmin_required_dependencies: %d' % q['min_deps'])
            if q.get('hide_lines'): ql.append('\t\t\thide_dependency_lines: true')
            if q.get('optional'): ql.append('\t\t\toptional: true')                      # not counted in the chapter's percentage
            if q.get('flex'): ql.append('\t\t\tprogression_mode: "flexible"')            # boss kills before the quest opens are kept
            lang.quest(q)
            ql.append('\t\t\tdependencies: [%s]' % ', '.join(s(d) for d in deps))
            ql.append('\t\t\ttasks: [%s]' % ', '.join(task_snbt(t, qid('task', q['key'], str(n)), q.get('consume', False), boss_icon=q.get('boss_icon') and t[2] == 1) for n, t in enumerate(q['tasks'])))
            ql.append('\t\t\trewards: [%s]' % ', '.join(reward_snbt(r, qid('reward', q['key'], str(n))) for n, r in enumerate(q['rewards'])))
            ql.append('\t\t}')
            lines += ql
            total += 1
        lines += ['\t]', '}', '']
        with open(os.path.join(OUT, 'chapters', ch['file'] + '.snbt'), 'w', encoding='utf-8') as f:
            f.write('\n'.join(lines))
        if ch.get('chain'): prev_final[ch['chain']] = ch['final']
    lang.write()
    print('wrote %d chapters, %d quests -> %s' % (len(CHAPTERS) + len(SIDES), total, os.path.normpath(OUT)))
    print('th_th: %d/%d quests translated' % (lang.th_quests, total))
    write_kubejs()
    write_hud_acts()

KJS = os.path.join(os.path.dirname(__file__), '..', 'pack', 'kubejs', 'server_scripts')

def write_boss_data():
    """Boss tiers for dragonfall_boss_scaling.js (tier floor, difficulty, 'which Act is this boss' notice)."""
    import json
    kinds = {BT.B: 0, BT.O: 1, 'side': 2}
    data = {e: [act_n, tier, kinds[kind], name] for k, name, ents, act_n, tier, kind, dim in BOSS_ROWS for e in ents}
    titles = {c['final']: c.get('hud_title') or c['title'] for c in MAIN_ACTS}
    acts = [[qid('quest', BT.ACT_FINAL[n]), titles[BT.ACT_FINAL[n]]] for n in sorted(BT.ACT_FINAL)]
    with open(os.path.join(KJS, 'dragonfall_boss_data.js'), 'w', encoding='utf-8') as f:
        f.write('''// GENERATED by tools/gen_quests.py from tools/boss_table.py - do not edit by hand.
// Read by dragonfall_boss_scaling.js (this file loads first: server scripts load in file-name order).
// DF_BOSS_DATA: entity id -> [act, tier, kind (0 boss, 1 outpost boss = half the tier's health, 2 optional boss), name]
// DF_BOSS_TIERS: tier -> [health, base attack damage, armor], the minimum on Normal with one player
// DF_BOSS_ACTS: [final quest id of the act, act title], act 1 first
const DF_BOSS_DATA = %s
const DF_BOSS_TIERS = %s
const DF_BOSS_ACTS = %s
''' % (json.dumps(data, indent=1, sort_keys=True), json.dumps({str(k): list(v) for k, v in BT.TIERS.items()}), json.dumps(acts, indent=1)))

def write_kubejs():
    import json
    write_boss_data()
    titles = {q['key']: (q['title'], ch['title']) for ch in CHAPTERS + SIDES for q in ch['quests']}
    locks = {d: [qid('quest', k), titles[k][1], titles[k][0]] for d, k in DIM_LOCKS}
    with open(os.path.join(KJS, 'dragonfall_dimension_lock.js'), 'w', encoding='utf-8') as f:
        f.write('''// GENERATED by tools/gen_quests.py (DIM_LOCKS) - do not edit by hand.
// Ascendra-style progression: a dimension stays sealed until the player's team has completed the quest
// that ends the act before it. Creative/spectator players and non-player entities are not affected.
// The check reads FTB Quests progress directly, so old saves that already finished an act are unlocked.
// If FTB Quests cannot be read for any reason the portal is allowed (fail open), never a hard lock.
const DF_LOCKS = %s

const $DfQuestsAPI = Java.loadClass('dev.ftb.mods.ftbquests.api.FTBQuestsAPI')
const $DfTravelEvent = Java.loadClass('net.neoforged.neoforge.event.entity.EntityTravelToDimensionEvent')
let dfLockQuests = null

function dfLockFor(dim) {
  return DF_LOCKS[dim] || DF_LOCKS[dim.split(':')[0] + ':*'] || null
}

function dfQuestDone(player, code) {
  const file = $DfQuestsAPI.api().getQuestFile(false)
  if (dfLockQuests == null) {
    dfLockQuests = {}
    file.forAllQuests(q => { dfLockQuests[String(q.getCodeString())] = q })
  }
  const quest = dfLockQuests[code]
  if (!quest) return true
  return file.getOrCreateTeamData(player).isCompleted(quest)
}

NativeEvents.onEvent($DfTravelEvent, event => {
  const player = event.getEntity()
  if (!player || !player.isPlayer() || player.isCreative() || player.isSpectator()) return
  const lock = dfLockFor(String(event.getDimension().location()))
  if (!lock) return
  try {
    if (dfQuestDone(player, lock[0])) return
  } catch (e) {
    console.error(`[Dragonfall] dimension lock check failed, allowing travel: ${e}`)
    return
  }
  event.setCanceled(true)
  const now = Date.now()
  const last = player.persistentData.getLong('df_lock_msg')
  if (now - last > 5000) {
    player.persistentData.putLong('df_lock_msg', now)
    player.tell(Text.red('[Dragonfall] This world is sealed. ').append(Text.white(`Finish "${lock[2]}" in ${lock[1]} to open it.`)))
  }
})
''' % json.dumps(locks, indent=1))
    with open(os.path.join(KJS, 'dragonfall_coins.js'), 'w', encoding='utf-8') as f:
        f.write('''// GENERATED by tools/gen_quests.py (BOSS_COINS) - do not edit by hand.
// Ascendra-style economy with Create: Numismatics coins.
// - Main-story bosses pay coins to every player within 48 blocks when they die (amount grows per act)
// - Hostile mobs killed by a player sometimes drop a Spur or two
// - Coins can be swapped up and down in a crafting grid
const DF_BOSS_COINS = %s
const DF_COINS = ['spur', 'bevel', 'sprocket', 'cog', 'crown', 'sun']
const DF_COIN_STEP = [8, 2, 4, 8, 8]  // 8 spur = bevel, 2 bevel = sprocket, 4 sprocket = cog, 8 cog = crown, 8 crown = sun

// Rhino reports const/let declared directly inside a try block as "redeclaration of var" (every death after the first),
// so the try body lives in its own function.
function dfCoinDrop(event, entity) {
  const killer = event.source.player
  if (killer && entity.isMonster() && Math.random() < 0.15) {
    killer.give(Item.of('numismatics:spur', 1 + Math.floor(Math.random() * 2)))
  }
}

// Pays every player within 48 blocks in the boss's dimension.
// level.players() can't be called from Rhino (a field named players hides it), so use the server list.
function dfPayBossBounty(entity, boss) {
  var dim = String(entity.level.dimension)
  entity.server.players.forEach(p => {
    if (String(p.level.dimension) == dim && p.distanceTo(entity) <= 48) {
      p.give(Item.of('numismatics:' + boss[0], boss[1]))
      p.tell(Text.gold(`[Dragonfall] Bounty paid: ${boss[1]} ${boss[0]}${boss[1] > 1 ? 's' : ''}`))
    }
  })
}

EntityEvents.death(event => {
  const entity = event.entity
  const boss = DF_BOSS_COINS[String(entity.getEncodeId())]
  if (boss) {
    try {
      dfPayBossBounty(entity, boss)
    } catch (e) {
      console.error(`[Dragonfall] boss bounty failed: ${e}`)
    }
    return
  }
  try {
    dfCoinDrop(event, entity)
  } catch (e) {
    console.error(`[Dragonfall] coin drop failed: ${e}`)
  }
})

ServerEvents.recipes(event => {
  for (let i = 0; i < DF_COIN_STEP.length; i++) {
    const small = 'numismatics:' + DF_COINS[i], big = 'numismatics:' + DF_COINS[i + 1], n = DF_COIN_STEP[i]
    const smalls = []
    for (let k = 0; k < n; k++) smalls.push(small)
    event.shapeless(Item.of(big), smalls).id(`dragonfall:coins/${DF_COINS[i]}_to_${DF_COINS[i + 1]}`)
    event.shapeless(Item.of(small, n), [big]).id(`dragonfall:coins/${DF_COINS[i + 1]}_to_${DF_COINS[i]}`)
  }
})
''' % json.dumps(BOSS_COINS, indent=1, sort_keys=True))


KJS_CLIENT = os.path.join(os.path.dirname(__file__), '..', 'pack', 'kubejs', 'client_scripts')

def write_hud_acts():
    """Act list for the on-screen HUD (pack/kubejs/client_scripts/dragonfall_hud.js): the player's act is the first
    main-story act whose final quest the team has not finished yet."""
    import json
    acts = [[qid('quest', ch['final']), ch.get('hud_title') or ch['title']] for ch in MAIN_ACTS]
    os.makedirs(KJS_CLIENT, exist_ok=True)
    with open(os.path.join(KJS_CLIENT, 'dragonfall_acts.js'), 'w', encoding='utf-8') as f:
        f.write('// GENERATED by tools/gen_quests.py (write_hud_acts) - do not edit by hand.\n'
                '// Main-story acts in order: [final quest id, chapter title]. Read by dragonfall_hud.js.\n'
                'const DF_HUD_ACTS = %s\n' % json.dumps(acts, indent=1))

if __name__ == '__main__':
    write()
