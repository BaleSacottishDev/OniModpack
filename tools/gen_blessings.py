#!/usr/bin/env python3
"""Generates the Class skill trees (PLAN-20261219-05; replaces the Blessing layer of PLAN-20261210-05):
  - pack/kubejs/data/dragonfall/puffish_skills/**                     one Pufferfish's Skills tree per group of Classes
  - pack/kubejs/data/dragonfall/tags/damage_type/*.json               damage type groups used for skill experience
  - pack/kubejs/data/dragonfall/function/blessing_point_<n>.mcfunction  +n points in the player's Class tree
                                                                      (name kept: quest rewards call it)
  - pack/kubejs/server_scripts/dragonfall_blessing_data.js           ids the sync script needs (trees, classes, kits)
There is no Blessing layer any more: the player's Class (Neo Origins) decides the tree. Every Class tree starts
locked; dragonfall_blessings.js unlocks the tree of the player's Class together with its "sigil" skills, which open
each branch's Mastery. The 9 Class trees are large pages (3 branches, about 109 skills). The Nitwit Class may spend
in all 9 Class trees from one shared budget and never gets sigils.
Magic is its own system (PLAN-20261219-06; the old Arcana tree is gone):
  - Spellcraft: one page for every player (max mana, mana regeneration, cooldown, spell power), open from the start;
  - one small page per mage race (7 races), which adds the spell power of that race's school; opened by
    dragonfall_blessings.js for the player's race.
Run after changing this file:  python3 tools/gen_blessings.py
"""
import json, math, os, shutil

ROOT = os.path.join(os.path.dirname(__file__), '..')
DATA = os.path.join(ROOT, 'pack', 'kubejs', 'data', 'dragonfall')
KJS = os.path.join(ROOT, 'pack', 'kubejs', 'server_scripts')

# ---------------------------------------------------------------------------------------------------------------
# Stats: key -> (attribute, operation, value per step, title format (receives the shown number), icon)
# Pufferfish's Attributes (puffish_attributes:*) percentage attributes use multiply_total like Default Skill Trees.
# ---------------------------------------------------------------------------------------------------------------
def I(item): return {'type': 'item', 'data': {'item': item}}
def E(effect): return {'type': 'effect', 'data': {'effect': effect}}

PA, AA, IS, MC = 'puffish_attributes:', 'apothic_attributes:', 'irons_spellbooks:', 'minecraft:'
STATS = {
    # offence
    'melee':     (PA + 'melee_damage', 'multiply_total', 0.03, '+{p}% Melee Damage', E('minecraft:strength')),
    'sword':     (PA + 'sword_damage', 'multiply_total', 0.04, '+{p}% Sword Damage', I('minecraft:iron_sword')),
    'axe':       (PA + 'axe_damage', 'multiply_total', 0.04, '+{p}% Axe Damage', I('minecraft:iron_axe')),
    'atkspd':    (MC + 'generic.attack_speed', 'multiply_base', 0.04, '+{p}% Attack Speed', I('minecraft:golden_sword')),
    'crit':      (AA + 'crit_chance', 'addition', 0.02, '+{p}% Crit Chance', I('minecraft:flint')),
    'critdmg':   (AA + 'crit_damage', 'addition', 0.05, '+{p}% Crit Damage', I('minecraft:redstone')),
    'shred':     (AA + 'armor_shred', 'addition', 0.03, '+{p}% Armor Shred', I('minecraft:iron_nugget')),
    'lifesteal': (AA + 'life_steal', 'addition', 0.01, '+{p}% Life Steal', I('minecraft:ghast_tear')),
    'knock':     (MC + 'generic.attack_knockback', 'addition', 0.2, '+{n} Attack Knockback', I('minecraft:piston')),
    'curhp':     (AA + 'current_hp_damage', 'addition', 0.01, '+{p}% Current Health Damage', I('minecraft:dragon_breath')),
    'ranged':    (PA + 'ranged_damage', 'multiply_total', 0.03, '+{p}% Ranged Damage', I('minecraft:arrow')),
    'arrowdmg':  (AA + 'arrow_damage', 'addition', 0.03, '+{p}% Arrow Damage', I('minecraft:spectral_arrow')),
    'bowspd':    (PA + 'bow_projectile_speed', 'multiply_total', 0.05, '+{p}% Bow Projectile Speed', I('minecraft:bow')),
    'xbowspd':   (PA + 'crossbow_projectile_speed', 'multiply_total', 0.05, '+{p}% Crossbow Projectile Speed', I('minecraft:crossbow')),
    'draw':      (AA + 'draw_speed', 'addition', 0.05, '+{p}% Draw Speed', I('minecraft:string')),
    'magic':     (PA + 'magic_damage', 'multiply_total', 0.03, '+{p}% Magic Damage', E('minecraft:instant_damage')),
    'tamed':     (PA + 'tamed_damage', 'multiply_total', 0.05, '+{p}% Pet and Mount Damage', I('minecraft:bone')),
    # defence
    'hp':        (MC + 'generic.max_health', 'addition', 2, '+{h} Heart', E('minecraft:health_boost')),
    'armor':     (MC + 'generic.armor', 'addition', 1, '+{n} Armor', I('minecraft:iron_chestplate')),
    'tough':     (MC + 'generic.armor_toughness', 'addition', 1, '+{n} Armor Toughness', I('minecraft:diamond_chestplate')),
    'kbres':     (MC + 'generic.knockback_resistance', 'addition', 0.05, '+{p}% Knockback Resistance', I('minecraft:anvil')),
    'resist':    (PA + 'resistance', 'multiply_total', 0.02, '+{p}% Resistance', E('minecraft:resistance')),
    'meleeres':  (PA + 'melee_resistance', 'multiply_total', 0.03, '+{p}% Melee Resistance', I('minecraft:shield')),
    'rangedres': (PA + 'ranged_resistance', 'multiply_total', 0.03, '+{p}% Ranged Resistance', I('minecraft:leather_chestplate')),
    'magicres':  (PA + 'magic_resistance', 'multiply_total', 0.03, '+{p}% Magic Resistance', I('minecraft:amethyst_shard')),
    'spellres':  (IS + 'spell_resist', 'addition', 0.03, '+{p}% Spell Resistance', I('minecraft:enchanted_book')),
    'reflect':   (PA + 'damage_reflection', 'multiply_total', 0.03, '+{p}% Damage Reflection', I('minecraft:cactus')),
    'regen':     (PA + 'natural_regeneration', 'multiply_total', 0.05, '+{p}% Natural Regeneration', E('minecraft:regeneration')),
    'healing':   (PA + 'healing', 'multiply_total', 0.05, '+{p}% Healing', E('minecraft:instant_health')),
    'healrecv':  (AA + 'healing_received', 'addition', 0.05, '+{p}% Healing Received', I('minecraft:glistering_melon_slice')),
    'dodge':     (AA + 'dodge_chance', 'addition', 0.02, '+{p}% Dodge Chance', I('minecraft:feather')),
    'tamedres':  (PA + 'tamed_resistance', 'multiply_total', 0.05, '+{p}% Pet and Mount Resistance', I('minecraft:leather_horse_armor')),
    # mobility / utility
    'speed':     (MC + 'generic.movement_speed', 'multiply_base', 0.03, '+{p}% Movement Speed', E('minecraft:speed')),
    'sprint':    (PA + 'sprinting_speed', 'multiply_total', 0.05, '+{p}% Sprinting Speed', I('minecraft:sugar')),
    'jump':      (PA + 'jump', 'multiply_total', 0.05, '+{p}% Jump', E('minecraft:jump_boost')),
    'fall':      (PA + 'fall_reduction', 'multiply_total', 0.1, '+{p}% Fall Damage Reduction', I('minecraft:hay_block')),
    'stealth':   (PA + 'stealth', 'multiply_total', 0.05, '+{p}% Stealth', E('minecraft:invisibility')),
    'luck':      (MC + 'generic.luck', 'addition', 0.25, '+{n} Luck', E('minecraft:luck')),
    'mount':     (PA + 'mount_speed', 'multiply_total', 0.05, '+{p}% Mount Speed', I('minecraft:saddle')),
    'xp':        (AA + 'experience_gained', 'addition', 0.05, '+{p}% Experience Gained', I('minecraft:experience_bottle')),
    'mining':    (PA + 'mining_speed', 'multiply_base', 0.04, '+{p}% Mining Speed', E('minecraft:haste')),
    'pickspd':   (PA + 'pickaxe_speed', 'multiply_base', 0.05, '+{p}% Pickaxe Speed', I('minecraft:iron_pickaxe')),
    'axespd':    (PA + 'axe_speed', 'multiply_base', 0.05, '+{p}% Axe Speed', I('minecraft:iron_axe')),
    'shovelspd': (PA + 'shovel_speed', 'multiply_base', 0.05, '+{p}% Shovel Speed', I('minecraft:iron_shovel')),
    'fortune':   (PA + 'fortune', 'addition', 0.1, '+{n} Fortune', I('minecraft:diamond')),
    'repair':    (PA + 'repair_cost', 'multiply_total', -0.05, '-{p}% Repair Cost', I('minecraft:anvil')),
    'reach':     (MC + 'player.block_interaction_range', 'addition', 0.5, '+{n} Block Reach', I('minecraft:scaffolding')),
    'ereach':    (MC + 'player.entity_interaction_range', 'addition', 0.25, '+{n} Attack Reach', I('minecraft:trident')),
    'consume':   (PA + 'consuming_speed', 'multiply_total', 0.1, '+{p}% Eating Speed', I('minecraft:cooked_beef')),
    'oxygen':    (MC + 'generic.oxygen_bonus', 'addition', 1, '+{n} Oxygen', E('minecraft:water_breathing')),
    'swim':      ('neoforge:swim_speed', 'multiply_base', 0.05, '+{p}% Swim Speed', E('minecraft:dolphins_grace')),
    # Iron's Spells
    'mana':      (IS + 'max_mana', 'addition', 15, '+{n} Max Mana', I('irons_spellbooks:arcane_essence')),
    'manaregen': (IS + 'mana_regen', 'multiply_base', 0.05, '+{p}% Mana Regeneration', I('minecraft:lapis_lazuli')),
    'spell':     (IS + 'spell_power', 'addition', 0.03, '+{p}% Spell Power', I('minecraft:enchanted_book')),
    'cdr':       (IS + 'cooldown_reduction', 'addition', 0.03, '+{p}% Cooldown Reduction', I('minecraft:clock')),
    'cast':      (IS + 'cast_time_reduction', 'addition', 0.03, '+{p}% Cast Time Reduction', I('minecraft:amethyst_shard')),
    'summon':    (IS + 'summon_damage', 'addition', 0.05, '+{p}% Summon Damage', I('minecraft:zombie_head')),
    'fire':      (IS + 'fire_spell_power', 'addition', 0.05, '+{p}% Fire Spell Power', I('minecraft:blaze_powder')),
    'ice':       (IS + 'ice_spell_power', 'addition', 0.05, '+{p}% Ice Spell Power', I('minecraft:blue_ice')),
    'lightning': (IS + 'lightning_spell_power', 'addition', 0.05, '+{p}% Lightning Spell Power', I('minecraft:lightning_rod')),
    'blood':     (IS + 'blood_spell_power', 'addition', 0.05, '+{p}% Blood Spell Power', I('minecraft:redstone')),
    'eldritch':  (IS + 'eldritch_spell_power', 'addition', 0.05, '+{p}% Eldritch Spell Power', I('minecraft:sculk')),
    'ender':     (IS + 'ender_spell_power', 'addition', 0.05, '+{p}% Ender Spell Power', I('minecraft:ender_pearl')),
    'evocation': (IS + 'evocation_spell_power', 'addition', 0.05, '+{p}% Evocation Spell Power', I('minecraft:totem_of_undying')),
    'holy':      (IS + 'holy_spell_power', 'addition', 0.05, '+{p}% Holy Spell Power', I('minecraft:golden_apple')),
    'nature':    (IS + 'nature_spell_power', 'addition', 0.05, '+{p}% Nature Spell Power', I('minecraft:oak_sapling')),
    # schools of Iron's Spells add-ons (attribute ids read from the add-on jars: <school>_spell_power)
    'abyssal':   ('cataclysm_spellbooks:abyssal_spell_power', 'addition', 0.05, '+{p}% Abyssal Spell Power', I('minecraft:prismarine_shard')),
    'wind':      ('wind_spellbooks:wind_spell_power', 'addition', 0.05, '+{p}% Wind Spell Power', I('minecraft:feather')),
    # Spellcraft page (PLAN-20261219-06): smaller steps, because the page has about 100 skills of only four stats
    'sc_mana':   (IS + 'max_mana', 'addition', 10, '+{n} Max Mana', I('irons_spellbooks:arcane_essence')),
    'sc_regen':  (IS + 'mana_regen', 'multiply_base', 0.03, '+{p}% Mana Regeneration', I('minecraft:lapis_lazuli')),
    'sc_cdr':    (IS + 'cooldown_reduction', 'addition', 0.008, '+{p}% Cooldown Reduction', I('minecraft:clock')),
    'sc_spell':  (IS + 'spell_power', 'addition', 0.012, '+{p}% Spell Power', I('minecraft:enchanted_book')),
}

SCALE = [1.0]   # multiplier of the page being built (STYLES[...]['scale']), so small pages can give smaller steps

def shown(stat, k):
    _, _, v, fmt, _ = STATS[stat]
    v = v * k * SCALE[0]
    p = abs(v) * 100
    return fmt.format(p=('%g' % round(p, 1)), n=('%g' % round(v, 2)), h=('%g' % (v / 2)))

def reward(stat, k):
    attr, op, v, _, _ = STATS[stat]
    return {'type': 'puffish_skills:attribute', 'data': {'attribute': attr, 'value': round(v * k * SCALE[0], 5), 'operation': op}}

# A node is a list of (stat, multiplier). Minor nodes have one stat x1, notables two stats x2, capstones three x3-4.
def minor(s): return [(s, 1)]
def notable(a, b): return [(a, 2), (b, 2)]
def cap(*stats): return [(s, 4) for s in stats]

# Branch: name, title, [3 minors], notable, [2 minors], notable, [1 minor], capstone (9 skills + sigil)
def B(key, title, m1, n1, m2, n2, m3, c):
    return dict(key=key, title=title, nodes=[minor(m1[0]), minor(m1[1]), minor(m1[2]), notable(*n1), minor(m2[0]),
                minor(m2[1]), notable(*n2), minor(m3), cap(*c)])

# ---------------------------------------------------------------------------------------------------------------
# Damage-type groups for experience
# ---------------------------------------------------------------------------------------------------------------
SCHOOLS = ['fire_magic', 'ice_magic', 'lightning_magic', 'blood_magic', 'eldritch_magic', 'ender_magic', 'evocation_magic',
           'holy_magic', 'nature_magic']
DAMAGE_TAGS = {
    'spell': [{'id': '#irons_spellbooks:' + s, 'required': False} for s in SCHOOLS] +
             [{'id': 'cataclysm_spellbooks:abyssal_magic', 'required': False}, {'id': 'wind_spellbooks:wind_magic', 'required': False}],
    'light_spell': [{'id': '#irons_spellbooks:holy_magic', 'required': False}, {'id': '#irons_spellbooks:nature_magic', 'required': False}],
}

def var_damage(tag):
    return {'operations': [{'type': 'get_damage_source'}, {'type': 'get_type'},
                           {'type': 'puffish_skills:test', 'data': {'damage_type': tag}}]}
KILL_VARS = {
    'dropped_xp': {'operations': [{'type': 'get_dropped_experience'}]},
    'max_health': {'operations': [{'type': 'get_killed_living_entity'}, {'type': 'get_max_health'}]},
}
ANTI = {'limit_per_chunk': 15, 'reset_after_seconds': 300}
def kill(cond_tag, scale=1.0, tamed=None):
    data = {'variables': dict(KILL_VARS), 'experience': '(dropped_xp + max_health / 20) * %g' % scale, 'anti_farming': ANTI}
    if cond_tag:
        data['variables']['hit'] = var_damage(cond_tag)
        data['experience'] = [{'condition': 'hit', 'expression': data['experience']}]
    if tamed: data['tamed'] = tamed
    return {'type': 'puffish_skills:kill_entity', 'data': data}
def take_damage(scale):
    return {'type': 'puffish_skills:take_damage', 'data': {'variables': {'damage': {'operations': [{'type': 'get_taken_damage'}]}},
            'experience': 'min(damage, 20) * %g' % scale}}
def heal(scale):
    return {'type': 'puffish_skills:heal', 'data': {'variables': {'amount': {'operations': [{'type': 'get_heal_amount'}]}},
            'experience': 'min(amount, 20) * %g' % scale}}
def item_var(op, tag):
    return {'operations': [{'type': op}, {'type': 'puffish_skills:test', 'data': {'item': tag}}]}
def block_source(kind, tag, xp):
    op = 'get_mined_block_state' if kind == 'mine_block' else 'get_broken_block_state'
    return {'type': 'puffish_skills:' + kind, 'data': {'variables': {
        'match': {'operations': [{'type': op}, {'type': 'puffish_skills:test', 'data': {'block': tag}}]},
        'silk': {'operations': [{'type': 'get_tool_item_stack'}, {'type': 'puffish_skills:test',
                 'data': {'nbt': '{Enchantments:[{id:"minecraft:silk_touch"}]}'}}]}},
        'experience': [{'condition': 'match & !silk', 'expression': '%g' % xp}]}}
def simple(kind, xp):
    return {'type': 'puffish_skills:' + kind, 'data': {'experience': '%g' % xp}}
def crafted(tag, xp):
    return {'type': 'puffish_skills:craft_item', 'data': {'variables': {'match': item_var('get_crafted_item_stack', tag)},
            'experience': [{'condition': 'match', 'expression': '%g' % xp}]}}
def smelted(tag, xp):
    return {'type': 'puffish_skills:smelt_item', 'data': {'variables': {'match': item_var('get_smelted_item_stack', tag)},
            'experience': [{'condition': 'match', 'expression': '%g' % xp}]}}
def enchant(scale):
    return {'type': 'puffish_skills:enchant_item', 'data': {'variables': {'levels': {'operations': [{'type': 'get_levels'}]}},
            'experience': 'levels * %g' % scale}}

MELEE = 'minecraft:player_attack'
PROJECTILE = '#minecraft:is_projectile'

# ---------------------------------------------------------------------------------------------------------------
# The 9 Class trees (list name kept from the Blessing system)
#   affinity_class: Neo Origins classes that get this tree (each Class is in exactly one tree)
#   affinity_race: unused since Arcana left (kept so the data file keeps its shape)
#   kit: starting items (item, count), given once by dragonfall_blessings.js
# ---------------------------------------------------------------------------------------------------------------
BLESSINGS = [
 dict(id='blade', name='Blessing of the Blade', icon='minecraft:iron_sword', bg='minecraft:textures/block/polished_blackstone_bricks.png',
  desc='Masters of steel. Skill tree: Duelist (fast sword play), Executioner (axes and heavy blows), Dragonslayer (bosses and dragons). Grows by melee kills.',
  affinity_class=['warrior', 'berserker'], affinity_race=[],
  kit=[('simplyswords:iron_longsword', 1), ('minecraft:cooked_beef', 16)],
  xp=[kill(MELEE)],
  root=[('melee', 1), ('hp', 0.5)],
  branches=[
   B('duelist', 'Duelist', ['sword', 'atkspd', 'sword'], ('atkspd', 'crit'), ['sword', 'dodge'], ('sword', 'critdmg'), 'atkspd', ('atkspd', 'sword', 'crit')),
   B('executioner', 'Executioner', ['axe', 'critdmg', 'axe'], ('axe', 'shred'), ['critdmg', 'knock'], ('axe', 'critdmg'), 'shred', ('critdmg', 'axe', 'shred')),
   B('dragonslayer', 'Dragonslayer', ['melee', 'hp', 'melee'], ('curhp', 'resist'), ['lifesteal', 'melee'], ('curhp', 'lifesteal'), 'hp', ('curhp', 'melee', 'lifesteal')),
  ]),
 dict(id='bulwark', name='Blessing of the Bulwark', icon='minecraft:shield', bg='minecraft:textures/block/deepslate_tiles.png',
  desc='The shield of the realm. Skill tree: Shieldwall (armor and blocking), Juggernaut (health, unmovable, reflect damage), Guardian (regeneration and resistance). Grows by taking hits and melee kills.',
  affinity_class=['sentinel', 'titan', 'paladin'], affinity_race=[],
  kit=[('minecraft:shield', 1), ('minecraft:iron_helmet', 1), ('minecraft:iron_chestplate', 1), ('minecraft:bread', 16)],
  xp=[take_damage(1), kill(MELEE, 0.5)],
  root=[('armor', 1), ('hp', 0.5)],
  branches=[
   B('shieldwall', 'Shieldwall', ['armor', 'meleeres', 'armor'], ('armor', 'tough'), ['rangedres', 'tough'], ('meleeres', 'rangedres'), 'armor', ('armor', 'tough', 'meleeres')),
   B('juggernaut', 'Juggernaut', ['hp', 'kbres', 'hp'], ('hp', 'reflect'), ['kbres', 'reflect'], ('hp', 'kbres'), 'hp', ('hp', 'reflect', 'kbres')),
   B('guardian', 'Guardian', ['regen', 'resist', 'regen'], ('resist', 'healrecv'), ['magicres', 'regen'], ('resist', 'magicres'), 'healrecv', ('resist', 'regen', 'healrecv')),
  ]),
 dict(id='hunt', name='Blessing of the Hunt', icon='minecraft:bow', bg='minecraft:textures/block/moss_block.png',
  desc='Death from afar. Skill tree: Sharpshooter (bow power and crits), Skirmisher (speed, crossbows, dodging), Stalker (stealth and ambush). Grows by projectile kills.',
  affinity_class=['archer', 'scout'], affinity_race=[],
  kit=[('minecraft:bow', 1), ('minecraft:crossbow', 1), ('minecraft:arrow', 64), ('minecraft:cooked_chicken', 16)],
  xp=[kill(PROJECTILE)],
  root=[('ranged', 1), ('speed', 0.5)],
  branches=[
   B('sharpshooter', 'Sharpshooter', ['ranged', 'bowspd', 'arrowdmg'], ('ranged', 'crit'), ['draw', 'ranged'], ('arrowdmg', 'critdmg'), 'bowspd', ('ranged', 'arrowdmg', 'critdmg')),
   B('skirmisher', 'Skirmisher', ['speed', 'xbowspd', 'dodge'], ('speed', 'ranged'), ['jump', 'xbowspd'], ('dodge', 'sprint'), 'draw', ('speed', 'dodge', 'ranged')),
   B('stalker', 'Stalker', ['stealth', 'ranged', 'luck'], ('stealth', 'crit'), ['fall', 'arrowdmg'], ('crit', 'luck'), 'stealth', ('stealth', 'crit', 'arrowdmg')),
  ]),
 dict(id='shadow', name='Blessing of Shadow', icon='minecraft:ender_eye', bg='minecraft:textures/block/blackstone.png',
  desc='Strike unseen. Skill tree: Assassin (crits and burst), Phantom (stealth and speed), Thief (luck and loot). Grows by melee and projectile kills.',
  affinity_class=['rogue'], affinity_race=[],
  kit=[('simplyswords:iron_katana', 1), ('minecraft:leather_boots', 1), ('minecraft:cooked_porkchop', 16)],
  xp=[kill(MELEE), kill(PROJECTILE, 0.5)],
  root=[('crit', 1), ('speed', 0.5)],
  branches=[
   B('assassin', 'Assassin', ['crit', 'critdmg', 'atkspd'], ('crit', 'critdmg'), ['shred', 'crit'], ('critdmg', 'atkspd'), 'critdmg', ('crit', 'critdmg', 'atkspd')),
   B('phantom', 'Phantom', ['stealth', 'speed', 'fall'], ('stealth', 'dodge'), ['sprint', 'jump'], ('stealth', 'speed'), 'dodge', ('stealth', 'dodge', 'speed')),
   B('thief', 'Thief', ['luck', 'fortune', 'luck'], ('luck', 'xp'), ['fortune', 'lifesteal'], ('luck', 'fortune'), 'xp', ('luck', 'fortune', 'xp')),
  ]),
 dict(id='light', name='Blessing of Light', icon='minecraft:golden_apple', bg='minecraft:textures/block/calcite.png',
  desc='Heal the faithful, smite the wicked. Skill tree: Healer (holy magic and healing), Templar (holy magic and armor), Druid (nature magic and regeneration). Grows by healing and holy or nature spell kills.',
  affinity_class=['cleric'], affinity_race=[],
  kit=[('irons_spellbooks:copper_spell_book', 1), ('irons_spellbooks:inscription_table', 1), ('minecraft:golden_apple', 2), ('minecraft:bread', 16)],
  xp=[heal(1), kill('#dragonfall:light_spell'), kill(MELEE, 0.3)],
  root=[('holy', 1), ('healing', 1)],
  branches=[
   B('healer', 'Healer', ['healing', 'holy', 'mana'], ('holy', 'healing'), ['manaregen', 'healrecv'], ('holy', 'mana'), 'healing', ('holy', 'healing', 'manaregen')),
   B('templar', 'Templar', ['holy', 'armor', 'melee'], ('holy', 'armor'), ['hp', 'magicres'], ('melee', 'holy'), 'armor', ('holy', 'armor', 'melee')),
   B('druid', 'Druid', ['nature', 'regen', 'nature'], ('nature', 'regen'), ['mana', 'healrecv'], ('nature', 'spell'), 'regen', ('nature', 'regen', 'spell')),
  ]),
 dict(id='command', name='Blessing of Command', icon='minecraft:saddle', bg='minecraft:textures/block/dark_prismarine.png',
  desc='Lead beasts and soldiers. Skill tree: Dragon Rider (your dragons and mounts), Warlord (pets, summons and your own blade), Beastkeeper (tougher, healthier companions). Dragons, dinosaurs, familiars and Recruits all count. Grows by kills made by your tamed animals and by you.',
  affinity_class=['beastmaster', 'rancher'], affinity_race=[],
  kit=[('minecraft:saddle', 1), ('minecraft:lead', 2), ('minecraft:bone', 16), ('minecraft:golden_carrot', 16)],
  xp=[kill(None, 1, 'only'), kill(None, 0.4)],
  root=[('tamed', 1), ('mount', 1)],
  branches=[
   B('dragon_rider', 'Dragon Rider', ['mount', 'tamedres', 'mount'], ('tamed', 'mount'), ['fall', 'tamedres'], ('tamed', 'tamedres'), 'mount', ('mount', 'tamed', 'tamedres')),
   B('warlord', 'Warlord', ['tamed', 'summon', 'melee'], ('tamed', 'hp'), ['summon', 'armor'], ('tamed', 'melee'), 'tamedres', ('tamed', 'summon', 'hp')),
   B('beastkeeper', 'Beastkeeper', ['tamedres', 'regen', 'speed'], ('tamedres', 'healing'), ['regen', 'tamed'], ('healing', 'hp'), 'tamedres', ('tamedres', 'healing', 'regen')),
  ]),
 dict(id='forge', name='Blessing of the Forge', icon='minecraft:anvil', bg='minecraft:textures/block/bricks.png',
  desc='Build the kingdom\'s strength. Skill tree: Smith (repairs, toughness, axes), Engineer (reach and speed for Create builders), Delver (mining and fortune). Grows by mining ores, crafting and smelting.',
  affinity_class=['blacksmith', 'miner', 'mason', 'lumberjack'], affinity_race=[],
  kit=[('minecraft:iron_pickaxe', 1), ('create:wrench', 1), ('minecraft:iron_ingot', 8), ('minecraft:bread', 16)],
  xp=[block_source('mine_block', '#c:ores', 8), simple('craft_item', 0.5), simple('smelt_item', 0.5)],
  root=[('mining', 1), ('reach', 1)],
  branches=[
   B('smith', 'Smith', ['repair', 'tough', 'axespd'], ('repair', 'tough'), ['armor', 'repair'], ('tough', 'hp'), 'armor', ('repair', 'tough', 'armor')),
   B('engineer', 'Engineer', ['reach', 'speed', 'shovelspd'], ('reach', 'ereach'), ['fall', 'axespd'], ('reach', 'speed'), 'ranged', ('reach', 'speed', 'ranged')),
   B('delver', 'Delver', ['mining', 'pickspd', 'fortune'], ('mining', 'fortune'), ['pickspd', 'luck'], ('fortune', 'mining'), 'pickspd', ('fortune', 'mining', 'pickspd')),
  ]),
 dict(id='harvest', name='Blessing of the Harvest', icon='minecraft:wheat', bg='minecraft:textures/block/hay_block_side.png',
  desc='Feed the realm. Skill tree: Farmer (health, luck, harvests), Chef (food and healing, Farmer\'s Delight), Angler (fishing and swimming). Grows by cooking, eating and fishing.',
  affinity_class=['farmer', 'cook', 'fisher', 'herbalist'], affinity_race=[],
  kit=[('farmersdelight:cooking_pot', 1), ('farmersdelight:iron_knife', 1), ('minecraft:fishing_rod', 1), ('minecraft:wheat_seeds', 16), ('minecraft:bread', 16)],
  xp=[simple('eat_food', 2), smelted('#c:foods', 1), crafted('#c:foods', 1), simple('fish_item', 6)],
  root=[('hp', 0.5), ('consume', 1)],
  branches=[
   B('farmer', 'Farmer', ['hp', 'luck', 'shovelspd'], ('hp', 'regen'), ['fortune', 'hp'], ('luck', 'regen'), 'hp', ('hp', 'regen', 'fortune')),
   B('chef', 'Chef', ['consume', 'healing', 'regen'], ('healing', 'healrecv'), ['consume', 'resist'], ('healing', 'regen'), 'healrecv', ('healing', 'healrecv', 'resist')),
   B('angler', 'Angler', ['luck', 'swim', 'oxygen'], ('luck', 'swim'), ['oxygen', 'luck'], ('swim', 'luck'), 'oxygen', ('luck', 'swim', 'oxygen')),
  ]),
 dict(id='fortune', name='Blessing of Fortune', icon='minecraft:emerald', bg='minecraft:textures/block/smooth_sandstone.png',
  desc='Gold opens every door. Skill tree: Merchant (luck, loot and experience), Wayfarer (speed and travel), Prospector (treasure, mining and reach). Grows by kills, fishing and enchanting.',
  affinity_class=['merchant', 'explorer'], affinity_race=[],
  kit=[('numismatics:cog', 2), ('explorerscompass:explorerscompass', 1), ('minecraft:map', 4), ('minecraft:bread', 16)],
  xp=[kill(None, 0.6), simple('fish_item', 4), enchant(2)],
  root=[('luck', 1), ('speed', 0.5)],
  branches=[
   B('merchant', 'Merchant', ['luck', 'xp', 'fortune'], ('luck', 'xp'), ['fortune', 'lifesteal'], ('luck', 'fortune'), 'xp', ('luck', 'xp', 'fortune')),
   B('wayfarer', 'Wayfarer', ['speed', 'sprint', 'jump'], ('speed', 'fall'), ['mount', 'dodge'], ('speed', 'sprint'), 'jump', ('speed', 'dodge', 'mount')),
   B('prospector', 'Prospector', ['fortune', 'mining', 'reach'], ('fortune', 'mining'), ['oxygen', 'swim'], ('reach', 'luck'), 'fortune', ('fortune', 'mining', 'reach')),
  ]),
]

# ---------------------------------------------------------------------------------------------------------------
# Magic pages (PLAN-20261219-06). Same dict shape as a Class tree, plus style and (race pages) race.
# Spellcraft: for everyone, four branches, only the four stats the person named. No school power here.
# ---------------------------------------------------------------------------------------------------------------
SPELL_KILL = '#dragonfall:spell'
SPELLCRAFT = dict(id='spellcraft', name='Spellcraft', style='spellcraft', icon='irons_spellbooks:copper_spell_book',
  bg='minecraft:textures/block/amethyst_block.png', affinity_class=[], affinity_race=[], kit=[],
  xp=[kill(SPELL_KILL), enchant(2)],
  root=[('sc_mana', 1), ('sc_spell', 1)],
  branches=[
   B('wellspring', 'Wellspring', ['sc_mana', 'sc_mana', 'sc_mana'], ('sc_mana', 'sc_regen'), ['sc_mana', 'sc_mana'], ('sc_mana', 'sc_spell'), 'sc_mana', ('sc_mana', 'sc_regen', 'sc_cdr')),
   B('flow', 'Flow', ['sc_regen', 'sc_regen', 'sc_regen'], ('sc_regen', 'sc_mana'), ['sc_regen', 'sc_regen'], ('sc_regen', 'sc_cdr'), 'sc_regen', ('sc_regen', 'sc_mana', 'sc_spell')),
   B('tempo', 'Tempo', ['sc_cdr', 'sc_cdr', 'sc_cdr'], ('sc_cdr', 'sc_regen'), ['sc_cdr', 'sc_cdr'], ('sc_cdr', 'sc_spell'), 'sc_cdr', ('sc_cdr', 'sc_regen', 'sc_mana')),
   B('might', 'Might', ['sc_spell', 'sc_spell', 'sc_spell'], ('sc_spell', 'sc_mana'), ['sc_spell', 'sc_spell'], ('sc_spell', 'sc_cdr'), 'sc_spell', ('sc_spell', 'sc_cdr', 'sc_mana')),
  ])

# Race pages: race -> (page id, title, icon, background, school stat, second branch title, x, y, z).
# Branch 1 is the school itself; branch 2 leans on what the race already has in Neo Origins.
# water_mage and air_mage use two schools: ice + abyssal (Cataclysm Spellbooks), wind (Wind's Spellbooks) + lightning.
def race_page(race, pid, title, icon, bg, school, b1, b2, x, y, z, school2=None):
    s2 = school2 or school
    return dict(id=pid, name=title, style='race', race=race, icon=icon, bg=bg, affinity_class=[], affinity_race=[race],
                kit=[('irons_spellbooks:copper_spell_book', 1)],
                xp=[kill(SPELL_KILL)],
                root=[(school, 1), ('mana', 1)],
                branches=[
                 B(b1[0], b1[1], [school, school, x], (school, x), [school, y], (school, 'spell'), school, (school, x, 'spell')),
                 B(b2[0], b2[1], [y, s2, y], (y, z), [s2, y], (s2, y), z, (s2, y, z)),
                ])
RACE_PAGES = [
 race_page('fire_mage', 'race_fire', 'Pyromancy', 'minecraft:blaze_powder', 'minecraft:textures/block/magma.png',
           'fire', ('inferno', 'Inferno'), ('ember', 'Ember'), 'cdr', 'mana', 'cast'),
 race_page('water_mage', 'race_water', 'Tidecalling', 'minecraft:heart_of_the_sea', 'minecraft:textures/block/prismarine_bricks.png',
           'ice', ('frost', 'Frost'), ('tide', 'Tide'), 'manaregen', 'cdr', 'swim', school2='abyssal'),
 race_page('earth_mage', 'race_earth', 'Geomancy', 'minecraft:oak_sapling', 'minecraft:textures/block/rooted_dirt.png',
           'nature', ('grove', 'Grove'), ('bedrock', 'Bedrock'), 'spellres', 'mana', 'armor'),
 race_page('air_mage', 'race_air', 'Stormcalling', 'minecraft:lightning_rod', 'minecraft:textures/block/white_concrete_powder.png',
           'wind', ('gale', 'Gale'), ('thunder', 'Thunder'), 'cast', 'manaregen', 'speed', school2='lightning'),
 race_page('gravity_mage', 'race_gravity', 'Graviturgy', 'minecraft:ender_pearl', 'minecraft:textures/block/end_stone_bricks.png',
           'ender', ('rift', 'Rift'), ('weight', 'Weight'), 'cdr', 'mana', 'fall'),
 race_page('darkness_mage', 'race_darkness', 'Umbramancy', 'minecraft:sculk', 'minecraft:textures/block/sculk.png',
           'eldritch', ('void', 'Void'), ('veil', 'Veil'), 'cdr', 'cast', 'stealth'),
 race_page('necromancer', 'race_necromancer', 'Necromancy', 'minecraft:zombie_head', 'minecraft:textures/block/soul_soil.png',
           'blood', ('blood_rite', 'Blood Rite'), ('legion', 'Legion'), 'summon', 'mana', 'lifesteal', school2='blood'),
]
MAGIC_PAGES = [SPELLCRAFT] + RACE_PAGES

# ---------------------------------------------------------------------------------------------------------------
# Page styles. Class trees are large pages (PLAN-20261219-05 part C): the 9 key skills of a branch are its spine,
# with small skills (half value) between them and on two side twigs.
#   columns: x of each branch; between: small skills before each spine skill; twigs: spine index -> small skills on
#   the side twig that starts there; spent_for: spine index -> points that must already be spent in the page;
#   sigils: Mastery needs the branch sigil (Class trees only: the Nitwit must not get Mastery)
#   scale: multiplier on every stat step of the page (race pages are small and stack on Spellcraft, so half steps)
STYLES = {
    'class':      dict(columns=[-340, 0, 340], between=2, twigs={3: 4, 6: 4}, spent_for={3: 10, 6: 30, 8: 60}, level_limit=100, sigils=True, default=False, scale=1.0),
    'spellcraft': dict(columns=[-510, -170, 170, 510], between=1, twigs={3: 3, 6: 3}, spent_for={3: 8, 6: 24, 8: 48}, level_limit=100, sigils=False, default=True, scale=1.0),
    'race':       dict(columns=[-120, 120], between=0, twigs={3: 2, 6: 2}, spent_for={3: 4, 6: 10, 8: 16}, level_limit=30, sigils=False, default=False, scale=0.5),
}
LEVEL_LIMIT = STYLES['class']['level_limit']   # 1 point per level; quests add more (function dragonfall:blessing_point_<n>)
CAP_COST = 2
SMALL = 0.5                      # value of a small skill, in steps of the stat
NITWIT = 'nitwit'                # Class with no tree of its own: all 9 Class trees, one shared budget, no sigils
NITWIT_KIT = [('minecraft:bread', 16)]

def tree_name(b):
    n = b['name'].replace('Blessing of ', '')
    return n[0].upper() + n[1:]

def who_of(b):
    return ', '.join([c.capitalize() for c in b['affinity_class']] + [r.replace('_', ' ').title() for r in b['affinity_race']])

def node_def(stats, frame, extra=None):
    d = {'title': ', '.join(shown(s, k) for s, k in stats), 'icon': STATS[stats[0][0]][4],
         'frame': {'type': 'advancement', 'data': {'frame': frame}}, 'rewards': [reward(s, k) for s, k in stats]}
    if extra: d.update(extra)
    return d

def twig_direction(bi, n, i):
    """Side of a twig: outwards for the outer columns; inner columns alternate so neighbours never meet."""
    if bi == 0: return -1
    if bi == n - 1: return 1
    first = -1 if bi % 2 == 1 else 1
    return first if i == 3 else -first

def tree(b):
    st = STYLES[b.get('style', 'class')]
    SCALE[0] = st['scale']
    spent_for, between, twigs, sigils = st['spent_for'], st['between'], st['twigs'], st['sigils']
    step = 44
    defs, skills, bidi, uni = {}, {}, [], []
    defs['root'] = node_def(b['root'], 'challenge', {'title': tree_name(b) + ': ' + ', '.join(shown(s, k) for s, k in b['root']),
                                                    'icon': I(b['icon']), 'size': 1.5})
    skills['root'] = {'x': 0, 'y': 0, 'definition': 'root', 'root': True}
    n = len(b['branches'])
    # upright tree: root at the bottom, one column per branch growing upwards, small skills zigzag around the column
    columns = st['columns']
    if len(columns) != n: raise SystemExit('page %s needs %d branches' % (b['id'], len(columns)))
    who = who_of(b)

    def small(stat):
        did = 'small_' + stat
        if did not in defs: defs[did] = node_def([(stat, SMALL)], 'task', {'size': 0.8})
        return did

    for bi, (br, cx) in enumerate(zip(b['branches'], columns)):
        pool = []
        for stats in br['nodes']:
            for s, _ in stats:
                if s not in pool: pool.append(s)
        used = [0]
        def next_small():
            s = pool[used[0] % len(pool)]
            used[0] += 1
            return small(s)
        prev = 'root'
        zig = -1
        row = 0
        smalls = 0
        for i, stats in enumerate(br['nodes']):
            for _ in range(between):
                sid = '%s_s%d' % (br['key'], smalls)
                smalls += 1
                zig = -zig
                skills[sid] = {'x': cx + 26 * zig, 'y': -(90 + row * step), 'definition': next_small()}
                row += 1
                bidi.append([prev, sid])
                prev = sid
            sid = '%s_%d' % (br['key'], i)
            last = i == len(br['nodes']) - 1
            frame = 'challenge' if last else ('goal' if len(stats) > 1 else 'task')
            extra = {}
            if i in spent_for: extra['required_spent_points'] = spent_for[i]
            if last:
                extra.update({'cost': CAP_COST, 'size': 1.3,
                              'title': br['title'] + ' Mastery: ' + ', '.join(shown(s, k) for s, k in stats)})
                if sigils:
                    extra.update({'required_skills': 2, 'description': {'text': 'Needs the %s Sigil next to it, which the Classes of this tree have.' % br['title']}})
            elif len(stats) > 1:
                extra['title'] = br['title'] + ': ' + ', '.join(shown(s, k) for s, k in stats)
            defs[sid] = node_def(stats, frame, extra)
            y = -(90 + row * step)
            skills[sid] = {'x': cx, 'y': y, 'definition': sid}
            row += 1
            bidi.append([prev, sid])
            prev = sid
            if i in twigs:
                direction = twig_direction(bi, n, i)
                tprev = sid
                for j in range(twigs[i]):
                    tid = '%s_t%d_%d' % (br['key'], i, j)
                    skills[tid] = {'x': cx + direction * (62 + j * 44), 'y': y, 'definition': next_small()}
                    bidi.append([tprev, tid])
                    tprev = tid
        if sigils:
            # sigil: never buyable (no incoming connection), unlocked by dragonfall_blessings.js for the tree's Classes
            sig = br['key'] + '_sigil'
            defs[sig] = {'title': br['title'] + ' Sigil', 'icon': I('minecraft:nether_star'),
                         'frame': {'type': 'advancement', 'data': {'frame': 'challenge'}}, 'size': 0.9,
                         'description': {'text': 'Granted automatically to %s. Opens %s Mastery.' % (who or 'none', br['title'])}}
            skills[sig] = {'x': cx + 52, 'y': skills[prev]['y'], 'definition': sig}
            uni.append([sig, prev])
    category = {'unlocked_by_default': st['default'], 'title': tree_name(b), 'icon': I(b['icon']), 'background': b['bg']}
    experience = {'level_limit': st['level_limit'],
                  'experience_per_level': {'type': 'expression', 'data': {'expression': 'min(level ^ 1.5 + 20, 300)'}},
                  'sources': b['xp']}
    connections = {'normal': {'bidirectional': bidi, 'unidirectional': uni}}
    return category, defs, skills, connections, experience

def totals(defs, skills):
    """Sum of every attribute a full page gives, and the points it costs."""
    out, cost = {}, 0
    for s in skills.values():
        d = defs[s['definition']]
        if not s.get('root'): cost += d.get('cost', 1) if d.get('rewards') else 0
        for r in d.get('rewards', []):
            a = r['data']['attribute']
            out[a] = round(out.get(a, 0) + r['data']['value'], 4)
    return out, cost

def w(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, 'w', encoding='utf-8', newline='\n') as f:
        if isinstance(obj, str): f.write(obj)
        else: json.dump(obj, f, indent=2, ensure_ascii=False); f.write('\n')

def main():
    sk = os.path.join(DATA, 'puffish_skills')
    if os.path.isdir(sk): shutil.rmtree(sk)
    # the Blessing layer, its origins and kit powers are gone (PLAN-20261219-05): remove what older runs wrote
    o = os.path.join(DATA, 'origins')
    for sub in ('origins', 'powers'):
        d = os.path.join(o, sub)
        if os.path.isdir(d):
            for f in os.listdir(d):
                if f.startswith('blessing_'): os.remove(os.path.join(d, f))
    layer = os.path.join(o, 'origin_layers', 'blessing.json')
    if os.path.exists(layer): os.remove(layer)
    seen = {}
    for b in BLESSINGS:
        for c in b['affinity_class']:
            if c in seen: raise SystemExit('class %s is in two trees: %s and %s' % (c, seen[c], b['id']))
            seen[c] = b['id']
    pages = BLESSINGS + MAGIC_PAGES
    w(os.path.join(sk, 'config.json'), {'version': 3, 'categories': [b['id'] for b in pages]})
    nodes = 0
    for b in pages:
        cat, defs, skills, conns, exp = tree(b)
        base = os.path.join(sk, 'categories', b['id'])
        w(os.path.join(base, 'category.json'), cat)
        w(os.path.join(base, 'definitions.json'), defs)
        w(os.path.join(base, 'skills.json'), skills)
        w(os.path.join(base, 'connections.json'), conns)
        w(os.path.join(base, 'experience.json'), exp)
        nodes += len(skills)
        spots = [(s['x'], s['y']) for s in skills.values()]
        if len(spots) != len(set(spots)): raise SystemExit('tree %s has two skills on one spot' % b['id'])
        full, cost = totals(defs, skills)
        if cost > exp['level_limit'] + (15 if b in BLESSINGS else 0):
            raise SystemExit('page %s costs %d points but only %d can be earned' % (b['id'], cost, exp['level_limit']))
        print('  %-16s %3d skills, %3d points, %d levels' % (b['id'], len(skills), cost, exp['level_limit']))
        if b in MAGIC_PAGES:  # the cap table of PLAN-20261219-06 (T6) reads these lines
            print('      full page: ' + ', '.join('%s %+g' % (a.split(':')[1], v) for a, v in sorted(full.items())))
    for name, values in DAMAGE_TAGS.items():
        w(os.path.join(DATA, 'tags', 'damage_type', name + '.json'), {'replace': False, 'values': values})
    class_trees = [b for b in BLESSINGS if b['affinity_class']]
    fdir = os.path.join(DATA, 'function')
    if os.path.isdir(fdir):
        for f in os.listdir(fdir):
            if f.startswith('blessing_point'): os.remove(os.path.join(fdir, f))
    for n in (1, 2, 3):  # quest rewards (tools/gen_quests.py BP(n)); run as the player
        w(os.path.join(fdir, 'blessing_point_%d.mcfunction' % n),
          '# GENERATED by tools/gen_blessings.py: +%d skill point(s) in the tree of the player\'s Class (tag set by dragonfall_blessings.js)\n' % n +
          ''.join('execute if entity @s[tag=df_tree_%s] run puffish_skills points add @s dragonfall:%s %d\n' % (b['id'], b['id'], n) for b in class_trees) +
          '# Nitwit: the points raise the shared budget (dragonfall_blessings.js reads this source)\n'
          'execute if entity @s[tag=df_tree_%s] run puffish_skills points add @s dragonfall:%s %d dragonfall:quest\n' % (NITWIT, class_trees[0]['id'], n) +
          '# no Class yet: keep the points; dragonfall_blessings.js pays them into the tree once one is picked\n'
          'execute unless entity @s[tag=df_blessed] run scoreboard players add @s df_bless_pending %d\n' % n)
    data = {
        'trees': [dict(id=b['id'], name=tree_name(b), classes=b['affinity_class'], races=b['affinity_race'],
                       sigils=[br['key'] + '_sigil' for br in b['branches']],
                       kit=[[it, c] for it, c in b['kit']]) for b in BLESSINGS],
        # magic pages (PLAN-20261219-06): Spellcraft is open by default; a race page is opened for its race,
        # and its kit is given once when the page first opens
        'spellcraft': SPELLCRAFT['id'],
        'race_pages': [dict(id=b['id'], name=b['name'], race=b['race'], kit=[[it, c] for it, c in b['kit']]) for b in RACE_PAGES],
        'nitwit': {'cls': NITWIT, 'trees': [b['id'] for b in class_trees], 'budget': LEVEL_LIMIT,
                   'quest_tree': class_trees[0]['id'], 'kit': [[it, c] for it, c in NITWIT_KIT]},
    }
    js = ('// GENERATED by tools/gen_blessings.py - do not edit by hand. Data for dragonfall_blessings.js.\n'
          '// Tree, class and race ids are stored without namespace; kit entries are full item ids on purpose, so\n'
          '// tools/gen_selfcheck.py checks that the starting items exist.\n'
          'const DF_TREE_DATA = %s\n') % json.dumps(data, indent=1)
    w(os.path.join(KJS, 'dragonfall_blessing_data.js'), js)
    print('wrote %d pages, %d skills' % (len(pages), nodes))

if __name__ == '__main__':
    main()
