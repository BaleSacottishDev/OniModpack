"""English quest subtitles (one short line under the quest title), used by tools/gen_quests.py.
New quests can set sub='...' directly in Q(); this table covers the older quests. Thai ones are in quest_text_th.py."""
import re

SUB = {
 # Act 1
 'welcome': 'Your adventure starts here', 'origin': 'Race, Class and Blessing', 'path': '10 Blessings, each with a skill tree',
 'hunt_start': 'Combos and weapons', 'compass': 'Find any structure', 'chaos_night': 'Hunt 10 Decaying Zombies', 'graveyard': 'Hunt 5 Ghouls',
 'first_dungeon': 'Clear your first dungeon', 'bonescaller': 'Boss: Supreme Bonescaller', 'mutant': 'Boss: Mutant Zombie',
 'wroughtnaut': 'Boss: Ferrous Wroughtnaut', 'act1_done': 'End of Act 1',
 # Act 2
 'wild_intro': 'Start of Act 2', 'umvuthana': 'Get an Umvuthana mask', 'umvuthi': 'Boss: Umvuthi', 'yeti': 'Boss: Yeti',
 'frostmaw': 'Boss: Frostmaw', 'lich': 'Optional boss: Night Lich', 'sandworm': 'Boss: Sandworm', 'corrupted_champion': 'Optional boss: Corrupted Champion',
 'pirates': 'Raid the pirate ship', 'kraken': 'Boss: Kraken', 'cornelia': 'Optional boss: Captain Cornelia', 'maze_mother': 'Optional boss: Maze Mother',
 'dino_amber': 'Start the dinosaur line', 'dino_raptor': 'Hunt a Sculkraptor', 'dino_tame': 'Tame and ride a dinosaur',
 'dino_armor': 'Armor from Obsidiceratops horns', 'act2_done': 'End of Act 2',
 # Act 3
 'depths_intro': 'Start of Act 3', 'dwarf_city': 'Find a dwarf city', 'mythril_pick': 'Forge a Mythril Pickaxe',
 'skeleton_king': 'Boss: Skeleton Dwarf King', 'undergarden': 'The underground dimension', 'forgotten_guardian': 'Boss: Forgotten Guardian',
 'warden': 'Boss: Warden', 'otherside': 'The dimension behind the Ancient City', 'stalker': 'Boss: Stalker', 'void_blossom': 'Boss: Void Blossom',
 'ancient_remnant': 'Optional boss: Ancient Remnant', 'maledictus': 'Boss: Maledictus', 'act3_done': 'End of Act 3',
 # Act 4
 'fire_sky_intro': 'Start of Act 4', 'aether': 'The floating islands', 'slider': 'Boss: Bronze Dungeon', 'valkyrie_queen': 'Boss: Silver Dungeon',
 'sun_spirit': 'Boss: Gold Dungeon', 'eye_storm': 'Optional boss: Eye of the Storm', 'netherite_monstrosity': 'Boss: Netherite Monstrosity',
 'helvar': 'Boss: Underworld Knight', 'ashlord': 'Boss: Infernal Dragon', 'gauntlet': 'Boss: Gauntlet', 'ignis': 'Boss: Ignis',
 'wither': 'Boss: Wither', 'wildfire': 'Optional boss: Wildfire', 'act4_done': 'End of Act 4',
 # Act 5
 'dragon_intro': 'Optional, any time', 'dragon_book': 'Dragonskin Spell Book', 'dragon_done': 'End of the dragon hunt',
 # Act 6
 'hunt_end_intro': 'Start of Act 5', 'pumpkinhead': 'Boss: Lord Pumpkinhead', 'doppelganger': 'Boss: Dark Doppelganger',
 'harbinger': 'Boss: Harbinger', 'leviathan': 'Boss: Leviathan', 'scylla': 'Boss: Scylla', 'ender_dragon': 'Boss: Ender Dragon',
 'ender_guardian': 'Boss: Ender Guardian', 'obsidilith': 'Optional boss: Obsidilith', 'slayer': 'End of the main story',
 # Kingdom 1-7
 'supply': 'Start your kingdom', 'townhall': 'The heart of the kingdom', 'builder': "Builder's Hut", 'food': 'Farmer and Cook',
 'wood': 'Lumberjack and Miner', 'guard': 'Guard Tower', 'warehouse': 'Warehouse and Courier',
 'alloy': 'The basic Create material', 'wheel': 'Your first rotational power', 'press': 'Make iron sheets', 'mixer': 'Mixer and Basin',
 'millstone': 'Grind ores and plants', 'belt': 'Your first logistics', 'blaze': 'Heat for the Basin', 'stonemason': 'Stonemason and Sawmill',
 'cogs_done': 'End of the Age of Cogs',
 'brass': 'Copper + Zinc', 'precision': 'Your first Sequenced Assembly', 'tube': 'A part of brass machines', 'essence': 'Magic from machines',
 'ink': 'Arcane Ink', 'inscription': 'Inscribe spells', 'spellbook': 'The court mage', 'university': 'University and Blacksmith',
 'steam': 'Steam Engine', 'crafter': 'Mechanical Crafters', 'rail': 'Tracks and stations', 'train': 'Run between 2 stations',
 'smeltery': 'Smeltery', 'coin': 'Numismatics', 'tavern': 'Tavern',
 'sky_intro': 'Start of the airship age', 'first_balloon': 'Something that floats', 'propulsion': 'Fly a 500-block round trip',
 'waystone': 'A Waystone at the dock', 'jetpack': 'Backtank to Jetpack', 'cannon': 'Create Big Cannons', 'barracks': 'Barracks',
 'generator': 'Make electricity', 'wire': 'Wires and connectors', 'motor': 'Electric Motor', 'oil': 'Pumpjack', 'diesel': 'Refine oil',
 'magnet': 'Layered Magnet', 'reactor': 'New Age reactor', 'university2': 'University level 3', 'electric_done': 'End of the electric age',
 'space_intro': 'Start of the space age', 'oxygen': 'Air Liquefier', 'fuel': 'Liquid hydrogen', 'engine': 'Design an engine',
 'suit': 'Suit and oxygen tank', 'rocket': 'Rocket Controls', 'orbit': 'Reach orbit', 'moon': 'Land on the Moon', 'moon_base': 'Oxygen Sealer',
 'advanced_suit': 'For harsher planets', 'mars': 'Travel to Mars', 'kingdom_end': 'End of the kingdom line',
 # Side chapters
 'bounty_intro': 'Repeatable quests that pay coins', 'market_intro': 'Spend your coins',
 'kobold': 'Trade with Kobolds', 'guards': 'Guard Villagers', 'illager_scout': 'Hunt 5 Marauders', 'recruits': 'Hire your first soldier',
 'invoker': 'Boss: Invoker', 'starfolk': 'Close the legend',
 'maid': 'Touhou Little Maid', 'maid_backpack': 'More room for your maid', 'knight_steel': 'Epic Knights', 'bastard_sword': 'Steel Bastard Sword',
 'knight_armor': 'Armet and Knight Chestplate', 'katana': 'Simply Swords', 'glaive': 'Diamond Glaive', 'runic': 'Runic Katana',
 'flintlock': 'Create: Gunsmithing', 'revolver': 'Revolver', 'gatling': 'Heavy weapon of the steam age', 'hazen_steel': "Hazen 'n Stuff",
 'zenalite': 'A high-tier magic metal', 'cosmic_orb': 'Starlit Zenalite', 'ignis_book': 'Cataclysm: Spellbooks', 'technomancy': 'Magic meets machines',
 'east_magic': 'ISS: Magic From The East',
 'night_intro': 'Vampire or hunter', 'v_curse': 'Become a vampire', 'v_blood': 'Drink blood', 'v_coffin': 'Coffin', 'v_fang': 'Vampire Fangs',
 'v_altar': 'Altar of Inspiration', 'v_infusion': 'Altar of Infusion', 'v_baron': 'Boss: Vampire Baron', 'v_lord': 'End of the vampire line',
 'h_oath': 'Become a hunter', 'h_garlic': 'Garlic', 'h_table': 'Hunter Table', 'h_stake': 'Wooden Stake', 'h_crossbow': 'Basic Crossbow',
 'h_slay': 'Slay 10 vampires', 'h_baron': 'Boss: Vampire Baron', 'h_lord': 'End of the hunter line',
 'realm_intro': 'Four NPC kingdoms', 'realm_aldria': 'The human kingdom', 'realm_dwarves': 'Dwarven Federation', 'realm_night': 'Night Dynasty',
 'realm_horde': 'Illager Horde', 'realm_citizen': 'Become a citizen', 'realm_helper': 'Help a kingdom in need', 'realm_taxes': 'Pay 7 days of taxes',
 'realm_noble': 'Rise to nobility', 'realm_envoy': 'Carry letters between kingdoms', 'realm_escort': 'Escort a caravan', 'realm_defend': 'Fight off a raid',
 'realm_war': 'Fight in a war', 'realm_conquer': 'Take a town',
}
for _el, _n in (('fire', 'Fire'), ('ice', 'Ice'), ('lightning', 'Lightning')):
    SUB.update({_el + '_slay': 'Boss: %s Dragon' % _n, _el + '_loot': 'Dragon materials', _el + '_forge': 'Dragon furnace', _el + '_steel': 'The strongest metal'})

def auto(q):
    """Subtitle for pattern quests (Town Hall gates, bounties, market goods), or None."""
    k = q['key']
    if re.match(r'th\d$', k): return 'Gate to the next era'
    if k.startswith('bounty_'): return 'Repeatable'
    if k.startswith('buy_'):
        m = re.match(r'Price: (\d+) (\w+?)s?$', q['desc'][0])
        return 'Price: %s %s' % (m.group(1), m.group(2)) if m else None
    return None
