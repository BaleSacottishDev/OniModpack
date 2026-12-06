#!/usr/bin/env python3
"""Generates FTB Quests SNBT (8 eras) for Dragonfall Kingdom into pack/config/ftbquests/quests.
Edit the CHAPTERS data below and re-run:  python3 tools/gen_quests.py
(After that, you can also keep editing in-game with the FTB Quests editor.)"""
import hashlib, os, shutil

OUT = os.path.join(os.path.dirname(__file__), '..', 'pack', 'config', 'ftbquests', 'quests')

def qid(*parts):
    return hashlib.sha1('/'.join(parts).encode()).hexdigest()[:16].upper()

def s(v):  # snbt string
    return '"' + v.replace('\\', '\\\\').replace('"', '\\"') + '"'

def item(i, c=1):
    return '{ count: %d, id: %s }' % (c, s(i))

# task helpers -> (kind, data)
def I(i, c=1): return ('item', i, c)
def K(e, c=1): return ('kill', e, c)
def C(): return ('checkmark',)
def A(adv): return ('advancement', adv)

def task_snbt(t, tid):
    if t[0] == 'item':
        return '{ id: %s, type: "item", item: %s, count: %dL }' % (s(tid), item(t[1]), t[2])
    if t[0] == 'kill':
        return '{ id: %s, type: "kill", entity: %s, value: %dL }' % (s(tid), s(t[1]), t[2])
    if t[0] == 'advancement':
        return '{ id: %s, type: "advancement", advancement: %s, criterion: "" }' % (s(tid), s(t[1]))
    if t[0] == 'dimension':
        return '{ id: %s, type: "dimension", dimension: %s }' % (s(tid), s(t[1]))
    return '{ id: %s, type: "checkmark" }' % s(tid)

def reward_snbt(r, rid):
    if r[0] == 'xp':
        return '{ id: %s, type: "xp", xp: %d }' % (s(rid), r[1])
    if r[0] == 'levels':
        return '{ id: %s, type: "xp_levels", xp_levels: %d }' % (s(rid), r[1])
    return '{ id: %s, type: "item", item: %s }' % (s(rid), item(r[1], r[2] if len(r) > 2 else 1))

# Quest: key, title, icon, desc(list), tasks(list), rewards(list), deps(list of keys), x, y
def Q(key, title, icon, desc, tasks, rewards=(), deps=(), x=0, y=0, shape=None):
    return dict(key=key, title=title, icon=icon, desc=desc, tasks=tasks, rewards=list(rewards), deps=list(deps), x=x, y=y, shape=shape)

XP = lambda n: ('xp', n)
LV = lambda n: ('levels', n)
IT = lambda i, c=1: ('item', i, c)

def D(dim): return ('dimension', dim)

def TH(level):  # MineColonies Town Hall level gate (checked by the player)
    return Q('th%d' % level, 'Town Hall Level %d' % level, 'minecolonies:blockhuttownhall',
             ['Upgrade your Town Hall to level %d, then press the checkmark' % level,
              'The kingdom must grow alongside its technology: the next era opens once this quest is done'], [C()], [LV(level * 2)])

def era(file, title, icon, sub, quests, final_key):
    return dict(file=file, title=title, icon=icon, sub=sub, quests=quests, final=final_key)

CHAPTERS = [
 era('era1_founding', 'Era 1: The Founding', 'minecolonies:supplycampdeployer', 'Settle down and build your first village', [
  Q('welcome', 'Welcome to Dragonfall Kingdom', 'minecraft:filled_map',
    ['Dragons rule the skies and the old villages have fallen. You are the founder of a new kingdom', '',
     'Your kingdom will grow through 8 eras, from a supply camp all the way to planting a flag on Mars', '',
     'Each era opens once your kingdom (Town Hall) is big enough. Press the checkmark to begin'], [C()], [IT('minecraft:bread', 16), XP(50)], x=0, y=0, shape='gear'),
  Q('supply', 'Supply Camp', 'minecolonies:supplycampdeployer', ['Craft a Supply Camp (on land) or a Supply Ship (on water) and place it to start your colony'],
    [I('minecolonies:supplycampdeployer')], [XP(100)], ['welcome'], 2, 0),
  Q('townhall', 'Town Hall', 'minecolonies:blockhuttownhall', ['The heart of the kingdom. Place it and name your colony'],
    [I('minecolonies:blockhuttownhall')], [IT('minecolonies:build_goggles'), XP(150)], ['supply'], 4, 0),
  Q('builder', 'The First Builder', 'minecolonies:blockhutbuilder', ['Build a Builder\'s Hut, then have it build the Town Hall'],
    [I('minecolonies:blockhutbuilder')], [XP(150)], ['townhall'], 6, -1),
  Q('food', 'Feeding the People', 'minecolonies:blockhutfarmer', ['A Farmer and a Restaurant (Cook)'],
    [I('minecolonies:blockhutfarmer'), I('minecolonies:blockhutcook')], [IT('farmersdelight:cooking_pot'), XP(200)], ['builder'], 8, -1),
  Q('wood', 'Wood and Stone', 'minecolonies:blockhutlumberjack', ['A Lumberjack and a Miner'],
    [I('minecolonies:blockhutlumberjack'), I('minecolonies:blockhutminer')], [XP(200)], ['builder'], 8, 1),
  Q('guard', 'Guards', 'minecolonies:blockhutguardtower', ['Nights are dangerous. Build at least 1 Guard Tower'],
    [I('minecolonies:blockhutguardtower')], [IT('minecraft:shield'), XP(200)], ['townhall'], 6, 1),
  Q('warehouse', 'Central Storage', 'minecolonies:blockhutwarehouse', ['A Warehouse and a Courier keep the kingdom running on its own'],
    [I('minecolonies:blockhutwarehouse'), I('minecolonies:blockhutdeliveryman')], [XP(250)], ['food', 'wood'], 10, 0),
  dict(TH(2), deps=['warehouse', 'guard'], x=12, y=0, shape='hexagon'),
 ], 'th2'),
 era('era2_cogs', 'Era 2: The Age of Cogs', 'create:cogwheel', 'Your first Create machines', [
  Q('alloy', 'Andesite Alloy', 'create:andesite_alloy', ['The basic material for everything in Create'], [I('create:andesite_alloy', 16)], [XP(100)], [], 0, 0, 'gear'),
  Q('wheel', 'Power from the River', 'create:water_wheel', ['A water wheel or windmill is your first rotational power'], [I('create:water_wheel')], [IT('create:shaft', 16), XP(100)], ['alloy'], 2, 0),
  Q('press', 'Mechanical Press', 'create:mechanical_press', ['Used to make iron sheets'], [I('create:mechanical_press'), I('create:iron_sheet', 8)], [XP(150)], ['wheel'], 4, -1),
  Q('mixer', 'Mixer', 'create:mechanical_mixer', ['Mixer + Basin mix all kinds of recipes, including the magic recipes of the next era'], [I('create:mechanical_mixer'), I('create:basin')], [XP(150)], ['wheel'], 4, 1),
  Q('millstone', 'Millstone', 'create:millstone', ['Grinds ores and plants'], [I('create:millstone')], [XP(100)], ['wheel'], 2, 2),
  Q('belt', 'Conveyor Belts', 'create:belt_connector', ['Your first logistics system'], [I('create:belt_connector', 8)], [XP(100)], ['press'], 6, -1),
  Q('blaze', 'Blaze Burner', 'create:blaze_burner', ['Heats up a Basin'], [I('create:blaze_burner')], [XP(200)], ['mixer'], 6, 1),
  Q('stonemason', 'Masons and Machines', 'minecolonies:blockhutstonemason', ['A Stonemason and a Sawmill'], [I('minecolonies:blockhutstonemason'), I('minecolonies:blockhutsawmill')], [XP(200)], ['belt'], 8, -1),
  Q('cogs_done', 'A Stockpile of Cogs', 'create:cogwheel', ['Stock up on cogwheels for your first factory'], [I('create:cogwheel', 32), I('create:large_cogwheel', 16)], [LV(3)], ['belt', 'blaze'], 8, 1),
  dict(TH(3), deps=['cogs_done', 'stonemason'], x=10, y=0, shape='hexagon'),
 ], 'th3'),
 era('era3_brass_arcane', 'Era 3: Brass and Arcana', 'irons_spellbooks:arcane_essence', 'Create meets the magic of Iron\'s Spells', [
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
 era('era4_steam_rail', 'Era 4: Steam and Rail', 'create:steam_engine', 'Steam power, trains and trade', [
  Q('steam', 'Steam Power', 'create:steam_engine', ['Big factories need steam'], [I('create:steam_engine', 2), I('create:fluid_tank', 9)], [XP(300)], [], 0, 0, 'gear'),
  Q('crafter', 'Mechanical Crafting', 'create:mechanical_crafter', ['Mechanical Crafters for large recipes'], [I('create:mechanical_crafter', 9)], [XP(200)], ['steam'], 2, -1),
  Q('rail', 'Railways', 'create:track', ['Connect towns and mines by train'], [I('create:track', 64), I('create:track_station')], [XP(200)], ['steam'], 2, 1),
  Q('train', 'The First Train', 'create:controls', ['Assemble a train with Controls and run it between 2 stations, then press the checkmark'], [I('create:controls'), C()], [XP(400)], ['rail'], 4, 1),
  Q('smeltery', 'The Kingdom Smeltery', 'minecolonies:blockhutsmeltery', ['Let your citizens smelt ore for you'], [I('minecolonies:blockhutsmeltery')], [XP(200)], ['crafter'], 4, -1),
  Q('coin', 'Kingdom Currency', 'numismatics:bank_terminal', ['Set up a currency with Create: Numismatics'], [I('numismatics:bank_terminal')], [XP(300)], ['train'], 6, 1),
  Q('tavern', 'Tavern', 'minecolonies:blockhuttavern', ['Attracts new people to the kingdom'], [I('minecolonies:blockhuttavern')], [XP(200)], ['smeltery'], 6, -1),
  dict(TH(5), title='Town Hall Level 5', deps=['coin', 'tavern'], x=8, y=0, shape='hexagon'),
 ], 'th5'),
 era('era5_sky', 'Era 5: The Age of Airships', 'create:propeller', 'Create Aeronautics: take to the skies', [
  Q('sky_intro', 'Why Fly?', 'minecraft:feather', ['Dragon nests are far away and high up. The only way to reach them is by airship', 'Open JEI and browse the Create Aeronautics / Simulated categories'], [C()], [XP(100)], [], 0, 0, 'gear'),
  Q('first_balloon', 'The First Balloon', 'minecraft:white_wool', ['Build a balloon or small airship that actually floats, then press the checkmark', 'You can practice in a Creative world first'], [C()], [XP(400)], ['sky_intro'], 2, 0),
  Q('propulsion', 'Propellers and Steering', 'create:propeller', ['Add propellers or engines and controls, fly a 500-block round trip, then press the checkmark'], [C()], [XP(400)], ['first_balloon'], 4, 0),
  Q('waystone', 'Airship Dock', 'waystones:waystone', ['A Waystone at your dock (it can also be mounted on a ship with Waystones: Sable)'], [I('waystones:waystone')], [XP(200)], ['first_balloon'], 4, -2),
  Q('jetpack', 'Jetpack', 'create:copper_backtank', ['Make a Backtank, then upgrade it to a Jetpack (Create Jetpack)'], [I('create:copper_backtank')], [XP(200)], ['sky_intro'], 2, 2),
  Q('cannon', 'Ship Cannons', 'minecraft:tnt', ['Mount a Create Big Cannons cannon on your airship, then press the checkmark'], [C()], [XP(400)], ['propulsion'], 6, 0),
  Q('barracks', 'The Kingdom Air Corps', 'minecolonies:blockhutbarracks', ['Barracks train a combat-ready force'], [I('minecolonies:blockhutbarracks')], [XP(400)], ['cannon'], 8, 0, 'hexagon'),
 ], 'barracks'),
]

# ---- era 6: dragons (three parallel hunts) ----
dq = [Q('dragon_intro', 'Dragon Hunting Season', 'iceandfire:dragon_seeker',
        ['The airships are ready. Time to take back the sky', 'Hunt the three elemental dragons to forge Dragonsteel, a material the space era needs'], [C()], [XP(200)], [], 0, 0, 'gear')]
for i, (el, th, scale, biome) in enumerate([('fire', 'Fire', 'red', 'deserts and hot grasslands'), ('ice', 'Ice', 'white', 'snowy lands'), ('lightning', 'Lightning', 'electric', 'badlands and savannas')]):
    y = (i - 1) * 3
    p = el + '_'
    dq += [
      Q(p+'slay', 'Slay the %s Dragon' % th, 'iceandfire:dragon_skull_' + el, ['%s Dragons usually nest in %s' % (th, biome), 'Airship cannons and Iron\'s Spells magic help a lot'],
        [K('iceandfire:%s_dragon' % el)], [LV(10)], ['dragon_intro'], 2, y),
      Q(p+'loot', '%s Dragon Blood and Scales' % th, 'iceandfire:%s_dragon_blood' % el, ['Used for elemental Runes (Mixer) and other special recipes'],
        [I('iceandfire:%s_dragon_blood' % el), I('iceandfire:dragonscales_%s' % scale, 8)], [XP(300)], [p+'slay'], 4, y - 0.5),
      Q(p+'forge', '%s Dragonforge' % th, 'iceandfire:dragonforge_%s_core' % el, ['A Dragonforge uses the fire of a dragon you have raised'],
        [I('iceandfire:dragonforge_%s_core' % el)], [XP(400)], [p+'slay'], 4, y + 0.5),
      Q(p+'steel', '%s Dragonsteel' % th, 'iceandfire:dragonsteel_%s_ingot' % el, ['The strongest metal in the kingdom'],
        [I('iceandfire:dragonsteel_%s_ingot' % el, 4)], [LV(10)], [p+'forge', p+'loot'], 6, y),
    ]
dq.append(Q('dragon_book', 'Dragonskin Spell Book', 'irons_spellbooks:dragonskin_spell_book', ['The finest spell book a kingdom mage can own'],
            [I('irons_spellbooks:dragonskin_spell_book')], [LV(10)], ['fire_steel'], 8, -3))
dq.append(Q('dragon_done', 'Dragon Conqueror', 'iceandfire:dragonsteel_fire_block', ['Own Dragonsteel of all three elements'],
            [I('iceandfire:dragonsteel_fire_ingot', 8), I('iceandfire:dragonsteel_ice_ingot', 8), I('iceandfire:dragonsteel_lightning_ingot', 8)],
            [LV(15)], ['fire_steel', 'ice_steel', 'lightning_steel'], 8, 0, 'hexagon'))
CHAPTERS.append(era('era6_dragons', 'Era 6: The Dragon Hunt', 'iceandfire:dragon_skull_fire', 'Ice and Fire: defeat the three elemental dragons', dq, 'dragon_done'))

CHAPTERS += [
 era('era7_electric', 'Era 7: The Electric Age', 'create_new_age:basic_motor', 'Electricity, oil and heavy industry', [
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
 era('era8_space', 'Era 8: The Space Age', 'creatingspace:rocket_engine', 'Creating Space: the kingdom reaches for the stars', [
  Q('space_intro', 'Dreaming of the Stars', 'creatingspace:rocket_engineer_table', ['The kingdom\'s final era: build a rocket with Create and travel to the Moon and Mars', 'Start with a Rocket Engineer Table to design engines'],
    [I('creatingspace:rocket_engineer_table')], [XP(300)], [], 0, 0, 'gear'),
  Q('oxygen', 'Liquid Oxygen', 'creatingspace:air_liquefier', ['An Air Liquefier turns air into liquid oxygen. Store it in a Create Fluid Tank, then press the checkmark'], [I('creatingspace:air_liquefier'), C()], [XP(300)], ['space_intro'], 2, -1),
  Q('fuel', 'Rocket Fuel', 'creatingspace:mechanical_electrolyzer', ['A Mechanical Electrolyzer makes liquid hydrogen (using power from Era 7). Store it in a tank, then press the checkmark'], [I('creatingspace:mechanical_electrolyzer'), C()], [XP(300)], ['space_intro'], 2, 1),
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

# ---- side chapter: races & factions of the world (unlocks alongside the eras) ----
FACTIONS = dict(file='factions', title='Side Chapter: Races and Factions', icon='mowziesmobs:umvuthana_mask_fury', side=True,
  sub='Your race, your allies and your enemies in a fantasy sci-fi world', final=None, quests=[
  Q('origin', 'Choose Your Race', 'neoorigins:orb_of_origin',
    ['When you first join, Neo Origins asks you to pick a race (Origin) and a Class',
     'Each race has its own powers and weaknesses. Pick one that suits your play style, then press the checkmark',
     'You can change race later with an Orb of Origin'], [C()], [XP(100)], ['welcome'], 0, 0, 'gear'),
  Q('kobold', 'Traders of the Underground', 'kobolds:kobold_iron_pickaxe',
    ['Kobolds live in caves beneath forests. They love Amethyst Shards and are happy to trade',
     'Find a Kobold Den and trade with them, then press the checkmark'], [C()], [IT('minecraft:amethyst_shard', 8), XP(200)], ['origin', 'th2'], 2, -2),
  Q('guards', 'Village Allies', 'minecraft:iron_sword',
    ['Villages are protected by guards (Guard Villagers). Defend a village from an attack, then press the checkmark'], [C()], [XP(200)], ['origin'], 2, 0),
  Q('illager_scout', 'Shadow of the Illager Empire', 'illagerinvasion:horn_of_sight',
    ['The Illagers (Illager Invasion) are the main enemy on land, with Firecallers, Necromancers and Sorcerers',
     'Defeat 5 Marauders'], [K('illagerinvasion:marauder', 5)], [XP(300)], ['guards', 'th3'], 4, 0),
  Q('recruits', 'The Kingdom Army', 'recruits:recruit_block',
    ['Villager Recruits: hire soldiers with emeralds, form armies and conquer territory', 'Make a Recruit Block and hire at least 1 soldier'],
    [I('recruits:recruit_block')], [IT('minecraft:emerald', 16), XP(300)], ['illager_scout', 'th4'], 6, 0),
  Q('invoker', 'The Illager Archmage', 'illagerinvasion:hallowed_gem', ['Defeat the Invoker, leader of the Illager mages'],
    [K('illagerinvasion:invoker')], [LV(10)], ['recruits'], 8, 0),
  Q('umvuthana', 'The Masked Tribe of the Savanna', 'mowziesmobs:umvuthana_mask_fury',
    ['The Umvuthana tribe (Mowzie\'s Mobs) fiercely guards the savanna', 'Wear one of their masks to show you have proven yourself'],
    [I('mowziesmobs:umvuthana_mask_fury')], [XP(300)], ['origin', 'th3'], 4, 2),
  Q('umvuthi', 'Chieftain Umvuthi', 'mowziesmobs:sol_visage', ['Challenge the chieftain of the sun'],
    [K('mowziesmobs:umvuthi')], [LV(10)], ['umvuthana', 'th5'], 6, 2),
  Q('wroughtnaut', 'The Iron Knight Below', 'mowziesmobs:wrought_axe', ['The Ferrous Wroughtnaut guards a secret underground chamber', 'Defeat it and bring back the Wrought Axe'],
    [K('mowziesmobs:ferrous_wroughtnaut'), I('mowziesmobs:wrought_axe')], [LV(5)], ['kobold'], 4, -2),
  Q('frostmaw', 'Frostmaw, the Ice Beast', 'mowziesmobs:ice_crystal', ['An ancient creature of the snowy lands. Could it be a distant relative of the ice dragons?'],
    [K('mowziesmobs:frostmaw')], [LV(10)], ['wroughtnaut', 'barracks'], 6, -2),
  Q('starfolk', 'Secret of the Star Folk', 'creatingspace:moon_regolith',
    ['Legend says the dragons fell from the stars, and that Dragonsteel is metal from a meteorite',
     'Once you set foot on the Moon, the truth is close. Press the checkmark to close the legend'], [C()], [LV(20)], ['moon', 'invoker', 'umvuthi', 'frostmaw'], 10, 0, 'hexagon'),
 ])

# ---- side chapter: boss hunt (Cataclysm, Bosses of Mass Destruction, Born in Chaos, Dark Doppelganger) ----
BOSSES = dict(file='boss_hunt', title='Side Chapter: Boss Hunt', icon='cataclysm:ignitium_ingot', side=True,
  sub='Monsters and bosses across the realm. The bigger the kingdom, the tougher the enemies', final=None, quests=[
  Q('hunt_start', 'The Hunters\' Guild', 'minecraft:iron_sword',
    ['This world has horror monsters (Born in Chaos), boss dungeons (L_Ender\'s Cataclysm) and ancient bosses (Bosses of Mass Destruction)',
     'Better Combat lets you chain combos, and each weapon type has its own moves. Press the checkmark to open the guild'], [C()], [XP(100)], ['guard'], 0, 0, 'gear'),
  Q('chaos_night', 'Night of Chaos', 'minecraft:carved_pumpkin',
    ['Born in Chaos monsters hunt on dark nights. Defeat 10 Decaying Zombies'],
    [K('born_in_chaos_v1:decaying_zombie', 10)], [XP(200)], ['hunt_start'], 2, -2),
  Q('bonescaller', 'The Bonescaller', 'minecraft:bone', ['Defeat the Supreme Bonescaller'],
    [K('born_in_chaos_v1:supreme_bonescaller')], [LV(5)], ['chaos_night', 'th3'], 4, -2),
  Q('pumpkinhead', 'Lord Pumpkinhead', 'minecraft:jack_o_lantern', ['Defeat Lord Pumpkinhead, king of Halloween night'],
    [K('born_in_chaos_v1:lord_pumpkinhead')], [LV(8)], ['bonescaller', 'th4'], 6, -2),
  Q('lich', 'Night Lich', 'bosses_of_mass_destruction:ancient_anima', ['An ancient boss of the snow. Defeat it and collect its Ancient Anima'],
    [K('bosses_of_mass_destruction:lich'), I('bosses_of_mass_destruction:ancient_anima')], [LV(10)], ['hunt_start', 'th4'], 2, 0),
  Q('obsidilith', 'Obsidilith', 'bosses_of_mass_destruction:obsidian_heart', ['A living obsidian pillar. Defeat it and collect its Obsidian Heart'],
    [K('bosses_of_mass_destruction:obsidilith'), I('bosses_of_mass_destruction:obsidian_heart')], [LV(10)], ['lich'], 4, 0),
  Q('gauntlet', 'Gauntlet', 'bosses_of_mass_destruction:blazing_eye', ['A giant gauntlet of the Nether. Defeat it and collect its Blazing Eye'],
    [K('bosses_of_mass_destruction:gauntlet'), I('bosses_of_mass_destruction:blazing_eye')], [LV(10)], ['obsidilith'], 6, 0),
  Q('void_blossom', 'Void Blossom', 'bosses_of_mass_destruction:void_thorn', ['An underground flower of the void. Defeat it and collect its Void Thorn'],
    [K('bosses_of_mass_destruction:void_blossom'), I('bosses_of_mass_destruction:void_thorn')], [LV(10)], ['gauntlet'], 8, 0),
  Q('netherite_monstrosity', 'The Netherite Monstrosity', 'minecraft:netherite_ingot', ['Defeat the Netherite Monstrosity in the Soul Black Smith'],
    [K('cataclysm:netherite_monstrosity')], [LV(10)], ['hunt_start', 'th5'], 2, 2),
  Q('ignis', 'Ignis, the Flame Knight', 'cataclysm:ignitium_ingot', ['Defeat Ignis and bring back an Ignitium Ingot'],
    [K('cataclysm:ignis'), I('cataclysm:ignitium_ingot')], [LV(15)], ['netherite_monstrosity'], 4, 2),
  Q('harbinger', 'The Harbinger, Doomsday Machine', 'cataclysm:witherite_ingot',
    ['A world-ending war machine from the past. Prove the kingdom\'s machines are superior', 'Defeat The Harbinger and bring back a Witherite Ingot'],
    [K('cataclysm:the_harbinger'), I('cataclysm:witherite_ingot')], [LV(15)], ['ignis', 'electric_done'], 6, 2),
  Q('ender_guardian', 'Guardian of the End', 'cataclysm:void_core', ['Defeat the Ender Guardian and bring back a Void Core'],
    [K('cataclysm:ender_guardian'), I('cataclysm:void_core')], [LV(15)], ['ignis'], 6, 4),
  Q('leviathan', 'Leviathan of the Deep', 'minecraft:heart_of_the_sea', ['Defeat The Leviathan in the sunken city'],
    [K('cataclysm:the_leviathan')], [LV(20)], ['harbinger'], 8, 2),
  Q('ancient_remnant', 'The Ancient Remnant of the Desert', 'minecraft:sand', ['Defeat the Ancient Remnant'],
    [K('cataclysm:ancient_remnant')], [LV(15)], ['netherite_monstrosity'], 4, 4),
  Q('maledictus', 'Maledictus, the Cursed Spirit', 'cataclysm:cursium_ingot', ['Defeat Maledictus and bring back a Cursium Ingot'],
    [K('cataclysm:maledictus'), I('cataclysm:cursium_ingot')], [LV(20)], ['ancient_remnant'], 6, 6),
  Q('scylla', 'Scylla, Queen of Storms', 'minecraft:trident', ['Defeat Scylla'],
    [K('cataclysm:scylla')], [LV(20)], ['leviathan'], 10, 2),
  Q('doppelganger', 'Your Own Shadow', 'darkdoppelganger:summon_scroll',
    ['The Dark Doppelganger is a shadow mage that copies you. Find or craft a Summon Scroll and summon it',
     'Press the checkmark once you win'], [I('darkdoppelganger:summon_scroll'), C()], [LV(15)], ['hunt_start', 'th5'], 2, 4),
  Q('dino_amber', 'Prehistoric Amber', 'ec_ad:amber',
    ["Archie's Dinosaurs: dinosaurs that mutate by biome (Sculk, Coral, Lush, Obsidian, Chorus). Collect your first piece of Amber"],
    [I('ec_ad:amber')], [XP(200)], ['hunt_start'], 0, 8),
  Q('dino_raptor', 'Raptor of the Dark', 'ec_ad:raptor_talon', ['Sculkraptors hunt in packs deep underground. Defeat one and bring back its talon'],
    [K('ec_ad:sculkraptor'), I('ec_ad:raptor_talon')], [LV(5)], ['dino_amber', 'th3'], 2, 8),
  Q('dino_tame', 'Prehistoric Mount', 'ec_ad:lushsaur_spawn_egg', ['Tame a dinosaur and ride it (see the mod\'s Guidebook), then press the checkmark'],
    [C()], [XP(300)], ['dino_amber'], 2, 10),
  Q('dino_armor', 'Obsidian Spike Armor', 'ec_ad:obsidiceratops_chestplate', ['Wear a chestplate made from Obsidiceratops horns'],
    [I('ec_ad:obsidiceratops_chestplate')], [LV(10)], ['dino_raptor', 'th4'], 4, 8),
  Q('slayer', 'Slayer of All Beasts', 'minecraft:nether_star', ['Defeat every boss in this chapter'], [C()], [LV(30)],
    ['pumpkinhead', 'void_blossom', 'scylla', 'ender_guardian', 'maledictus', 'doppelganger'], 12, 2, 'hexagon'),
 ])

# ---- side chapter: armory, magic addons and companions ----
ARMORY = dict(file='armory', title='Side Chapter: Armory, Magic and Companions', icon='simplyswords:iron_katana', side=True,
  sub='Weapons, armor, magic add-ons, maids and robot animals', final=None, quests=[
  Q('maid', 'Your First Maid', 'touhou_little_maid:hakurei_gohei',
    ['Touhou Little Maid: collect Power Points and use a Hakurei Gohei on an altar (see JEI) to summon a maid',
     'Maids can farm, collect items and fight for you'], [I('touhou_little_maid:hakurei_gohei')], [IT('touhou_little_maid:power_point', 8), XP(150)], ['th2'], 0, 0, 'gear'),
  Q('maid_backpack', 'Maid Backpack', 'touhou_little_maid:maid_backpack_small', ['Give your maid a backpack so she can carry more'],
    [I('touhou_little_maid:maid_backpack_small')], [XP(150)], ['maid'], 2, -1),
  Q('knight_steel', 'Knight\'s Steel', 'magistuarmory:steel_ingot', ['Epic Knights: smelt Steel Ingots to make medieval weapons and armor'],
    [I('magistuarmory:steel_ingot', 4)], [XP(150)], ['th2'], 0, 3),
  Q('bastard_sword', 'Two-Handed Sword', 'magistuarmory:steel_bastardsword', ['Craft a Steel Bastard Sword (Better Combat gives it wide sweeps that hit several targets)'],
    [I('magistuarmory:steel_bastardsword')], [XP(200)], ['knight_steel'], 2, 3),
  Q('knight_armor', 'Knight Armor', 'magistuarmory:armet', ['Wear an Armet helmet and a Knight Chestplate'],
    [I('magistuarmory:armet'), I('magistuarmory:knight_chestplate')], [XP(300)], ['knight_steel', 'th3'], 2, 5),
  Q('katana', 'Katana', 'simplyswords:iron_katana', ['Simply Swords: craft an Iron Katana'], [I('simplyswords:iron_katana')], [XP(150)], ['th2'], 0, 7),
  Q('glaive', 'Diamond Glaive', 'simplyswords:diamond_glaive', ['Craft a Diamond Glaive, a long-reach weapon'], [I('simplyswords:diamond_glaive')], [XP(250)], ['katana', 'th3'], 2, 7),
  Q('runic', 'Runic Weapons', 'simplyswords:runic_katana', ['Runic weapons are found in dungeon chests. Find a Runic Katana'],
    [I('simplyswords:runic_katana')], [LV(10)], ['glaive', 'th4'], 4, 7),
  Q('flintlock', 'Flintlock', 'cgs:flintlock', ['Create: Gunsmithing: make a Flintlock with Create machines'],
    [I('cgs:flintlock')], [XP(200)], ['th3'], 4, 3),
  Q('revolver', 'Brass Revolver', 'cgs:revolver', ['Make a Revolver'], [I('cgs:revolver')], [XP(300)], ['flintlock', 'th4'], 6, 3),
  Q('gatling', 'Gatling Gun', 'cgs:gatling', ['The heavy weapon of the steam age'], [I('cgs:gatling')], [LV(10)], ['revolver', 'th5'], 8, 3),
  Q('bionics', 'Robot Animals', 'createbionics:robot_builder',
    ['Create: Bionics: build a Robot Builder and assemble your first robot animal (such as an Anole)'],
    [I('createbionics:robot_builder')], [XP(250)], ['th3'], 4, -3),
  Q('oxhauler', 'The Iron Hauler', 'createbionics:oxhauler_head_item', ['Assemble an Oxhauler, a large transport robot, starting with its head'],
    [I('createbionics:oxhauler_head_item')], [LV(10)], ['bionics', 'th4'], 6, -3),
  Q('hazen_steel', 'Hazen\'s Handbook', 'hazennstuff:steel_ingot',
    ['Hazen \'n Stuff adds magic armor and new gear. Start with Hazen\'s Steel Ingot'], [I('hazennstuff:steel_ingot', 4)], [XP(200)], ['th3'], 4, 9),
  Q('zenalite', 'Zenalite of the Stars', 'hazennstuff:zenalite_ingot', ['A high-tier magic metal'], [I('hazennstuff:zenalite_ingot')], [LV(10)], ['hazen_steel', 'th5'], 6, 9),
  Q('cosmic_orb', 'Starkissed Zenalite', 'hazennstuff:starkissed_zenalite', ['Zenalite touched by starlight, a perfect fit for the space age'], [I('hazennstuff:starkissed_zenalite')], [LV(15)], ['zenalite', 'electric_done'], 8, 9),
  Q('ignis_book', 'The Ignis Spell Book', 'cataclysm_spellbooks:ignis_spell_book', ['Cataclysm: Spellbooks: a spell book drawn from the power of Ignis'],
    [I('cataclysm_spellbooks:ignis_spell_book')], [LV(15)], ['ignis'], 6, 11),
  Q('technomancy', 'Technomancy Rune', 'cataclysm_spellbooks:technomancy_rune', ['Magic fused with machines, the heart of the fantasy and sci-fi theme'],
    [I('cataclysm_spellbooks:technomancy_rune')], [LV(15)], ['harbinger'], 8, 11),
  Q('east_magic', 'Magic of the East', 'irons_spellbooks:inscription_table',
    ['ISS: Magic From The East adds Eastern schools of magic and spells. Learn 1 spell from them, then press the checkmark'], [C()], [XP(300)], ['th4'], 4, 13),
 ])
SIDES = [FACTIONS, BOSSES, ARMORY]

def write():
    if os.path.isdir(OUT): shutil.rmtree(OUT)
    os.makedirs(os.path.join(OUT, 'chapters'))
    with open(os.path.join(OUT, 'data.snbt'), 'w', encoding='utf-8') as f:
        f.write('{\n\tdefault_autoclaim_rewards: "disabled"\n\tdefault_consume_items: false\n\tdefault_quest_disable_jei: false\n'
                '\tdefault_quest_shape: "circle"\n\tdefault_reward_team: false\n\tdisable_gui: false\n\tgrid_scale: 0.5d\n'
                '\ticon: %s\n\tlock_message: ""\n\tprogression_mode: "linear"\n\ttitle: "Dragonfall Kingdom"\n\tversion: 13\n}\n'
                % item('iceandfire:dragon_skull_fire'))
    with open(os.path.join(OUT, 'chapter_groups.snbt'), 'w', encoding='utf-8') as f:
        f.write('{\n\tchapter_groups: [ ]\n}\n')
    total = 0
    prev_final = None
    for ci, ch in enumerate(CHAPTERS + SIDES):
        lines = ['{', '\tdefault_hide_dependency_lines: false', '\tdefault_quest_shape: ""',
                 '\tfilename: %s' % s(ch['file']), '\tgroup: ""', '\ticon: %s' % item(ch['icon']),
                 '\tid: %s' % s(qid('chapter', ch['file'])), '\torder_index: %d' % ci, '\tquest_links: [ ]',
                 '\tsubtitle: [%s]' % s(ch['sub']), '\ttitle: %s' % s(ch['title']), '\tquests: [']
        for q in ch['quests']:
            for d in q['deps']:
                assert any(d == qq['key'] for c in CHAPTERS + SIDES for qq in c['quests']), d
            deps = [qid('quest', d) for d in q['deps']]
            if not q['deps'] and prev_final and not ch.get('side'):  # era gate: first quest needs previous era's final quest
                deps.append(qid('quest', prev_final))
            ql = ['\t\t{', '\t\t\tid: %s' % s(qid('quest', q['key'])), '\t\t\ttitle: %s' % s(q['title']),
                  '\t\t\ticon: %s' % item(q['icon']), '\t\t\tx: %.1fd' % q['x'], '\t\t\ty: %.1fd' % q['y']]
            if q['shape']: ql.append('\t\t\tshape: %s' % s(q['shape']))
            ql.append('\t\t\tdescription: [%s]' % ', '.join(s(d) for d in q['desc']))
            ql.append('\t\t\tdependencies: [%s]' % ', '.join(s(d) for d in deps))
            ql.append('\t\t\ttasks: [%s]' % ', '.join(task_snbt(t, qid('task', q['key'], str(n))) for n, t in enumerate(q['tasks'])))
            ql.append('\t\t\trewards: [%s]' % ', '.join(reward_snbt(r, qid('reward', q['key'], str(n))) for n, r in enumerate(q['rewards'])))
            ql.append('\t\t}')
            lines += ql
            total += 1
        lines += ['\t]', '}', '']
        with open(os.path.join(OUT, 'chapters', ch['file'] + '.snbt'), 'w', encoding='utf-8') as f:
            f.write('\n'.join(lines))
        if not ch.get('side'): prev_final = ch['final']
    print('wrote %d chapters, %d quests -> %s' % (len(CHAPTERS) + len(SIDES), total, os.path.normpath(OUT)))

if __name__ == '__main__':
    write()
