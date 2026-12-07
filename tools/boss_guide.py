"""In-game boss guide for the main story quests (imported by tools/gen_quests.py).

GUIDE[quest key]   -> lines added on a second page of that quest's description ("Boss Guide" page)
ACT_GUIDE[key]     -> lines added on a second page of an act's intro quest (order, optional bosses, gear)
LOCATORS[key]      -> extra item rewards that help the player find bosses (locator eyes, compasses)
Formatting: FTB Quests '&' colour codes, '{@pagebreak}' starts a new page.
Keep wording short: players read this mid-adventure."""

H = lambda t: '&6&l' + t + '&r'          # section header
FIND, START, FIGHT, BRING = H('Where: '), H('Start: '), H('Fight: '), H('Bring: ')
NOTE = '&7'                               # grey note

GUIDE = {
 # ---------------- Act 1 ----------------
 'bonescaller': [
  FIND + 'Born in Chaos: it waits at the top of a dark tower. Born in Chaos mobs are also more common on dark nights',
  FIGHT + 'It summons skeletons. Kill the summons near you, then rush the Bonescaller itself',
  BRING + 'Iron armor, a shield, a bow and some food'],
 'mutant': [
  FIND + 'Mutant Zombies replace a small share of normal night spawns. Roam open ground at night',
  FIGHT + 'It slams the ground: jump or step back when it raises its arms',
  '&cIt gets back up after "dying"!&r Set the body on fire (Flint and Steel) while it lies down to finish it for good',
  BRING + 'Flint and Steel, a shield, Smite on your sword helps (undead)'],
 'wroughtnaut': [
  FIND + 'A hidden iron chamber deep underground. Explorer\'s Compass: search "wrought"',
  FIGHT + '&cIt only takes damage from behind&r, right after it swings. Bait a swing, step to the side, run behind and hit',
  'Patience beats gear here: do not trade hits from the front',
  BRING + 'Any armor, a fast weapon. Reward: the unbreakable Wrought Axe and Helm'],

 # ---------------- Act 2 ----------------
 'umvuthana': [
  FIND + 'Umvuthana Groves in savannas. Explorer\'s Compass: search "umvuthana"',
  'Kill a masked warrior to get a mask, or wear a mask so the tribe treats you as one of them'],
 'umvuthi': [
  FIND + 'On the throne in the middle of an Umvuthana Grove',
  FIGHT + 'Clear his warriors first. Step out of the glowing sun spots on the ground (Sunstrike). When he charges a big glow (Supernova), run far away',
  BRING + 'Fire Resistance potions, a bow, iron or diamond armor'],
 'yeti': [
  FIND + 'Bosses\'Rise Yeti Hideout in Snowy Plains. Explorer\'s Compass: search "yeti"',
  START + 'He is frozen in ice: break a normal Ice block near him. He needs about 10 seconds to break free',
  FIGHT + '250 HP, one of the easier Bosses\'Rise fights. Bosses do not heal if you leave, so you can retreat and come back',
  BRING + 'Iron or diamond armor, food'],
 'frostmaw': [
  FIND + 'Snowy biomes: a huge white beast, often asleep next to an Ice Crystal. Explorer\'s Compass: search "frostmaw"',
  FIGHT + 'Learn to dodge its charges and ice breath first, then hit it after a charge. Do not stand in front of it',
  BRING + 'A shield, a bow, diamond armor. Reward: the Ice Crystal'],
 'lich': [
  NOTE + 'Optional (not needed to finish the act)&r',
  FIND + 'Lich Tower on the surface of cold biomes. &aThrow a Soul Star (quest reward of "Beyond the Roads")&r: it flies toward the nearest tower and never breaks',
  START + 'Light the altars at the top with 4 Soul Stars',
  FIGHT + 'It keeps 15-30 blocks away and throws exploding comets. Use a bow, keep moving',
  BRING + 'Bow + lots of arrows, Fire Resistance'],
 'sandworm': [
  FIND + 'Bosses\'Rise Sandworm Nest in deserts. Explorer\'s Compass: search "sandworm"',
  START + 'You will not see him: he circles under the sand and surfaces after a roar',
  FIGHT + '200 HP. Keep moving when the sand shakes and hit him when he is above ground',
  BRING + 'Diamond armor, healing potions, golden apples'],
 'corrupted_champion': [
  NOTE + 'Optional and long to set up&r',
  FIND + 'The Lich Prison, a floating island above the ocean (Explorer\'s Compass: search "lich")',
  START + 'Collect the 3 Ominous Bone Staff Fragments from Graveyard ruins, fill a Vial of Blood (Bone Dagger + glass bottle in off-hand), then at night place the fragments in front of the altar and pour in the blood',
  FIGHT + 'When darkness falls (hunt phase), get away from it and wait',
  BRING + 'Diamond armor, healing, a bow'],
 'wildfire': [
  NOTE + 'Optional and fairly easy&r',
  FIND + 'In the Nether, inside Bastion Remnants',
  FIGHT + 'Break the blaze shields that circle it, then hit the Wildfire itself',
  BRING + 'Fire Resistance potions, snowballs or a bow'],
 'pirates': [
  FIND + 'Bosses\'Rise Kraken Ship in deep oceans. Explorer\'s Compass: search "kraken"',
  START + 'Walk within 32 blocks of the spawner at the front: a Pirate Captain and 2 pirates appear. Killing all 3 calls the Kraken',
  BRING + 'A boat, blocks to build a platform'],
 'kraken': [
  FIND + 'Same Kraken Ship, right after the 3 pirates die',
  FIGHT + '500 HP, the hardest boss in this act: fight from the ship deck, not in the water. Ranged attacks are safest',
  BRING + 'Water Breathing potions, a bow or crossbow with many arrows, diamond armor, golden apples'],
 'cornelia': [
  NOTE + 'Optional&r',
  FIND + 'Aquamirae Ice Maze (frozen ocean). Explorer\'s Compass: search "ice_maze"',
  START + 'Get a Shell Horn from the Frozen Pirate Ships in the maze, then blow it in the maze near open water',
  FIGHT + '&cMelee only&r: arrows and tridents do nothing, and normal swords deal only 20% (use Aquamirae blades). Smite works. Below 20 HP she regenerates: throw a Splash Potion of Weakness',
  BRING + 'A shield, golden apples, a Splash Potion of Weakness'],
 'maze_mother': [
  NOTE + 'Optional and luck-based&r',
  FIND + 'She can appear with Anglerfish while you swim through the Ice Maze. No summon item: explore more of the maze for more chances',
  FIGHT + 'Build a small platform of stone (she breaks ice). Hit her as she rises out of the water',
  BRING + 'Water Breathing, golden apples'],
 'dino_raptor': [
   FIGHT + 'They hunt in packs: fight in a corridor so only one reaches you at a time'],

 # ---------------- Act 3 ----------------
 'dwarf_city': [
  FIND + 'Dwarf cities are hidden deep underground. Mosstone walls are a good sign you are close',
  '&cNever attack a dwarf&r: the whole city turns hostile. Trade and do their quests to earn reputation'],
 'skeleton_king': [
  FIND + 'Abandoned (undead) dwarf villages deep underground',
  FIGHT + 'He calls skeleton guards and grows stronger after summoning: kill the guards fast. Jump over or back off from his ground shockwave',
  BRING + 'Mythril or diamond armor, Smite on your weapon'],
 'undergarden': [
  START + 'Portal: a frame of Stone Bricks (like a Nether portal) lit with a Catalyst (see JEI for the Catalyst recipe)'],
 'forgotten_guardian': [
  FIND + 'In the Catacombs of the Undergarden. Explorer\'s Compass (works there too): search "catacombs"',
  FIGHT + 'Slow but hits hard: hit and back away, do not stand still in front of it',
  BRING + 'Diamond or Mythril armor, healing'],
 'warden': [
  FIND + 'Ancient Cities in the Deep Dark (Explorer\'s Compass: search "ancient_city")',
  FIGHT + 'Sneak to avoid waking it. It is very strong up close: keep your distance and shoot it. Its sonic boom goes through walls and shields, so break line of fire by moving sideways',
  'It drops the Heart of the Deep, which you need for the Otherside',
  BRING + 'Bow with Power, lots of arrows, blocks, diamond armor or better'],
 'otherside': [
  START + 'Use the Heart of the Deep (from the Warden) on the Reinforced Deepslate frame in the middle of an Ancient City'],
 'stalker': [
  FIND + 'In the Otherside: Stalkers burst out of fake Ancient Vases. Break vases inside temples and be ready',
  FIGHT + 'It hunts by sound: fight it in a tight space and keep hitting it, do not run around making noise',
  BRING + 'Diamond armor, healing, a strong melee weapon'],
 'obsidilith': [
  '&c&lHeads-up:&r&c the Obsidilith lives in the End (outer islands, past the Ender Dragon). Most players do it later, around Act 6&r',
  FIND + 'A tall End Stone Brick spire on the outer End islands. Elytra make the search much faster',
  FIGHT + 'It cannot be hurt while its Obsidian Runes stand: break the runes first. Its ground attacks go through shields',
  BRING + 'Netherite-level armor, Slow Falling potions, blocks'],
 'void_blossom': [
  FIND + 'A cavern deep in the deepslate layer. &aPlant the Void Lily (quest reward of "Downward")&r: its pollen drifts toward the cavern. Replant it to get a fresh direction',
  FIGHT + 'It never moves: shoot it with a bow from a distance. Its spikes go through shields, so keep moving',
  BRING + 'Bow + arrows, Night Vision, food'],
 'ancient_remnant': [
  NOTE + 'Optional and end-game hard (450 HP): leave it for later&r',
  FIND + 'Cursed Pyramid in deserts, half-buried. &aThrow the Eye of Desert (quest reward of "Downward")&r: it flies toward the pyramid and is not used up',
  START + 'Brush the Suspicious Sand inside for a Necklace of the Desert and give it to the sleeping Remnant',
  FIGHT + 'When its rage meter fills it gets stunned: that is the moment to shoot arrows',
  BRING + 'Netherite or Mythril armor, bow, a brush, healing'],
 'maledictus': [
  NOTE + 'Optional here (420 HP, end-game). Act 6 asks for it, so you can do it then&r',
  FIND + 'Frosted Prison in Snowy Plains. &aThrow the Eye of Curse (quest reward of "Downward")&r',
  START + 'Aptrgangrs in the prison drop a Strange Key that opens the sealed door at the bottom. The Cursed Tombstone behind it summons him',
  FIGHT + 'Every hit he lands makes him stronger, so avoid getting hit rather than trading hits',
  BRING + 'Netherite-level armor, shield, golden apples'],

 # ---------------- Act 4 ----------------
 'aether': [
  START + 'Portal: a Glowstone frame (like a Nether portal) in the Overworld, then pour a Water Bucket inside'],
 'slider': [
  FIND + 'Bronze Dungeon hidden inside Aether hills',
  FIGHT + '&cOnly pickaxes hurt it.&r Step aside when it slides, then hit it while it is still. You must be inside the room',
  BRING + 'A good pickaxe (Zanite or diamond), Aether armor'],
 'valkyrie_queen': [
  FIND + 'Silver Dungeon on a large Aether cloud island',
  START + 'Kill Valkyries in the dungeon for 10 Victory Medals, then talk to the Queen',
  FIGHT + 'Hard-hitting melee: full Zanite armor or better and healing',
  BRING + 'Zanite or diamond armor, healing, a strong sword'],
 'sun_spirit': [
  FIND + 'Gold Dungeon on a floating island (use the Silver Key loot route)',
  FIGHT + '&cNormal hits do nothing.&r Hit one of its Ice Crystals back at it: it freezes for a few seconds, then attack it. Each freeze spawns a Fire Minion',
  BRING + 'Fire Resistance potions, Gravitite or Zanite armor'],
 'eye_storm': [
  NOTE + 'Optional&r',
  FIND + 'Deep Aether Brass Dungeon, up in Storm Cloud areas of the Aether',
  FIGHT + 'A flying storm made of segments. Strong winds push you: fight on solid ground and attack the eye',
  BRING + 'Slow Falling or Feather Falling, a bow'],
 'netherite_monstrosity': [
  FIND + 'Soul Forge (blackstone) in the Nether. &aThrow the Eye of Monstrous (quest reward of "Two Worlds")&r',
  START + 'It sleeps in a lava alcove and wakes when you get close',
  FIGHT + '600 HP. It heals by draining nearby lava: drag it away from lava. At low HP it goes berserk',
  BRING + 'Fire Resistance potions (lots), diamond or netherite armor'],
 'helvar': [
  FIND + 'Bosses\'Rise Underworld Arena in Nether Wastes or Soul Sand Valley. Explorer\'s Compass (works in the Nether): search "underworld"',
  START + 'Walk into the arena: a cutscene starts and clears the other mobs, then it is just you and him',
  BRING + 'Netherite or diamond armor, Fire Resistance, healing'],
 'ashlord': [
  FIND + 'Bosses\'Rise Dragon Tower in the Overworld (plains, jungles, swamps, savannas, windswept hills). Explorer\'s Compass: search "dragon_tower"',
  START + 'Climb the tower (guards on the way) and step near the spawner at the top. &cA wall seals you in&r, so stock up before the top',
  FIGHT + '250 HP, 15 armor. Fire attacks: Fire Resistance is a must',
  BRING + 'Fire Resistance, golden apples, a bow, good armor'],
 'gauntlet': [
  FIND + 'Sealed arena deep in the Nether (Y 15-40), often under the lava sea. Dig in around Y 20',
  START + 'Break the Ancient Carved Blackstone on the pillar in the middle',
  FIGHT + '&cOnly the eye in its palm takes damage&r, and it closes when it punches. It heals fully in under a minute, so do not leave mid-fight',
  BRING + 'Good armor, Fire Resistance, a bow for the eye'],
 'ignis': [
  FIND + 'Burning Arena in Nether Wastes. &aThrow the Eye of Flame (quest reward of "Two Worlds")&r',
  FIGHT + 'His shield blocks hits from the front: &areflect his blue Abyss Fireballs back at him 3 times&r (hit them with a sword) to break it. His hits burn away armor, so do not stand and trade',
  BRING + 'Fire Resistance, a shield, netherite armor, golden apples'],
 'wither': [
  NOTE + 'Optional here, but the Harbinger in Act 6 needs a Nether Star to wake up, so it is worth doing&r',
  FIGHT + 'Summon it underground in a tight tunnel so it cannot fly around. Smite works well',
  BRING + 'Milk for Wither effect, Smite V sword, healing'],

 # ---------------- Act 5 ----------------
 'fire_slay': [
  FIND + 'Fire Dragons nest in deserts and hot grasslands: look for burnt ground and a gold pile. Nature\'s Compass helps find the biome',
  FIGHT + 'Young dragons (small, stage 1-2) are much easier. Fight from cover and shoot it when it lands',
  BRING + 'Fire Resistance, a bow/crossbow, Dragonbone or netherite gear'],
 'ice_slay': [
  FIND + 'Ice Dragons nest in snowy lands, on glaciers and ice spikes',
  FIGHT + 'Its breath freezes you in place: break line of sight behind blocks. Fire Dragonbone weapons deal bonus damage',
  BRING + 'A bow, warm food (Survive), good armor'],
 'lightning_slay': [
  FIND + 'Lightning Dragons nest in badlands and savannas',
  FIGHT + 'Keep moving and break line of sight when it breathes',
  BRING + 'A bow, golden apples, good armor'],

 # ---------------- Act 6 ----------------
 'pumpkinhead': [
  START + 'Place an Infernal Evil Pumpkin and right-click it with a Transmuting Elixir (see JEI for both recipes). &cDo not break the pumpkin&r, that summons a weaker Sir Pumpkinhead instead',
  FIGHT + 'Phase 1: his hits burn and water does not put it out (Fire Resistance). Phase 2: kill his horse first. Phase 3: hit the floating head; it teleports and drops pumpkin bombs',
  BRING + 'Fire Resistance, a shield, open flat ground'],
 'doppelganger': [
  START + 'Look up the Summon Scroll in JEI (press R on it) for how to get it, then summon the boss',
  FIGHT + 'It copies your look, gear and weapon, then casts spells and summons minions. If you knock it into the void it teleports back',
  BRING + 'Your best gear (it copies it anyway), mana potions, healing'],
 'harbinger': [
  FIND + 'Ancient Factory underground (about Y -30). &aThrow the Eye of Mech (quest reward of "The Last Hunt")&r. Enter from the side',
  START + '&cIt needs a Nether Star to wake up&r (kill the Wither first)',
  FIGHT + 'Below half HP, arrows stop working: switch to melee. EMP blasts stun it and destroy its Watchers',
  BRING + 'A Nether Star, netherite armor, a strong melee weapon'],
 'leviathan': [
  FIND + 'Sunken City on the deep ocean floor. &aThrow the Eye of Abyss (quest reward of "The Last Hunt")&r',
  START + 'Place an Abyssal Sacrifice on the Altar of Abyss in the flooded arena',
  FIGHT + 'It only takes damage in water. Blessed Amethyst Crab Meat protects against its Abyssal Burn and Fear',
  BRING + 'Water Breathing (or Conduit), Depth Strider, a trident or melee weapon'],
 'scylla': [
  FIND + 'Acropolis floating high above warm oceans. &aThrow the Eye of Storm (quest reward of "The Last Hunt")&r',
  START + 'Clear the guards, then right-click her in the middle of the temple',
  FIGHT + 'Her lightning ignores shields and armor (Protection still helps). Keep moving',
  BRING + 'Protection IV armor, Slow Falling, golden apples'],
 'ender_dragon': [
  FIND + 'A stronghold (YUNG\'s Better Strongholds): throw Eyes of Ender or search "stronghold" in the Explorer\'s Compass',
  FIGHT + 'Shoot the End Crystals on the pillars first, then hit the dragon when it lands on the portal',
  BRING + 'A bow, blocks, Slow Falling, a pumpkin to wear vs Endermen'],
 'ender_guardian': [
  FIND + 'Ruined Citadel in the outer End (after the dragon). &aThrow the Eye of Void (quest reward of "The Last Hunt")&r',
  START + 'Walk near the Altar of Void at the bottom of the citadel. Kill the 3 Ender Golems first for Void Cores',
  FIGHT + 'Arrows bounce off until its helmet breaks at half HP. In phase 2 it breaks the floor: bring Slow Falling',
  BRING + 'Netherite armor, Slow Falling, a melee weapon, then a bow'],
}

ACT_GUIDE = {
 'welcome': [
  H('Boss Guide'), '',
  'Every boss quest has a &eBoss Guide&r on its second page: where the boss lives, how to start the fight, what to watch out for and what to bring. Turn the page with the arrow at the bottom',
  '', H('Finding bosses'),
  '&aExplorer\'s Compass&r (reward below): open it and type a structure name in the search box, for example "yeti" or "sandworm". It points to the nearest one',
  '&aNature\'s Compass&r (reward below): finds biomes, handy for dragon nests',
  'Act intro quests also give you locator items (Cataclysm Eyes, Soul Stars, a Void Lily). Throw an Eye like an Eye of Ender: it flies toward the boss and is not used up',
  '', H('General tips'),
  'Many bosses do not heal if you walk away, so you can retreat, heal and come back. The guide warns you about the ones that do',
  'Optional bosses are marked in their guide. Skip them if a fight feels too hard and come back later with better gear'],
 'hunt_start': [
  H('Act 1 suggested order'),
  '1. Mutant Zombie (easiest, but bring Flint and Steel)  2. Supreme Bonescaller  3. Ferrous Wroughtnaut',
  H('Gear'), 'Iron armor + a shield is enough. Epic Knights steel weapons are a nice upgrade'],
 'wild_intro': [
  H('Act 2: Boss Guide'),
  '&eNeeded for the act:&r Umvuthi, Frostmaw, the Sandworm and the Kraken (plus the Umvuthana mask, Skor the Yeti and the pirates that lead to them)',
  '&7Optional:&r Night Lich, Corrupted Champion, Wildfire, Captain Cornelia, the Maze Mother and the dinosaurs',
  '', H('Suggested order'),
  '1. Skor the Yeti (250 HP)  2. Frostmaw  3. Umvuthi  4. Sirok the Sandworm  5. Pirates, then the Kraken last (500 HP, the toughest)',
  '', H('Gear'),
  'Diamond armor (or Epic Knights knight armor), a shield, a bow with plenty of arrows, golden apples, Water Breathing for the Kraken',
  '', H('Locator'), 'Reward: 4 Soul Stars. Throw one to find a Night Lich tower'],
 'depths_intro': [
  H('Act 3: Boss Guide'),
  '&eNeeded for the act:&r the Skeleton Dwarf King, the Forgotten Guardian, the Stalker (after the Warden) and the Void Blossom',
  '&7Optional:&r the Ancient Remnant and Maledictus. They are end-game Cataclysm bosses, so skip them for now (Act 6 needs Maledictus)',
  '&c&lHeads-up:&r&c in the quest book the Void Blossom comes after the Obsidilith, which lives in the End (past the Ender Dragon). If you want to finish this act early, visit the End first&r',
  '', H('Suggested order'),
  '1. Skeleton Dwarf King  2. Forgotten Guardian  3. Void Blossom  4. Warden  5. Stalker',
  '', H('Gear'),
  'Mythril (from the dwarves) or diamond armor, a bow, torches, Night Vision, blocks',
  '', H('Locators'), 'Reward: a Void Lily (plant it, the pollen points to the Void Blossom), an Eye of Desert and an Eye of Curse'],
 'fire_sky_intro': [
  H('Act 4: Boss Guide'),
  '&eNeeded for the act:&r the Sun Spirit (after the Slider and Valkyrie Queen), Ignis (after the Netherite Monstrosity and the Gauntlet) and Ashlord (after Helvar)',
  '&7Optional:&r the Eye of the Storm and the Wither (but kill the Wither once: the Harbinger in Act 6 needs a Nether Star)',
  '', H('Suggested order'),
  'Aether: Slider, Valkyrie Queen, Sun Spirit. Nether: Helvar, Netherite Monstrosity, Gauntlet, Ignis. Ashlord last',
  '', H('Gear'),
  'Netherite or Aether armor (Zanite/Gravitite), a pickaxe for the Slider, lots of Fire Resistance potions, golden apples',
  '', H('Locators'), 'Reward: an Eye of Flame (Ignis) and an Eye of Monstrous (Netherite Monstrosity). The Explorer\'s Compass also works in the Nether and the Aether'],
 'dragon_intro': [
  H('Act 5: Dragon Guide'),
  'Young dragons (stage 1-2) are much easier than adults. Any dragon of the right element counts for the slay quests',
  'Nature\'s Compass finds the right biome: deserts (fire), snowy lands (ice), badlands and savannas (lightning)',
  'Dragonsteel is made in a Dragonforge powered by a dragon\'s breath (see JEI and the Bestiary). A tamed dragon makes this easy, so grab an egg from a nest and start raising it early',
  '', H('Gear'), 'Netherite or Dragonbone armor, a strong bow or crossbow, Fire Resistance for fire dragons, golden apples'],
 'hunt_end_intro': [
  H('Act 6: Boss Guide'),
  '&eNeeded for the finale:&r Lord Pumpkinhead, the Dark Doppelganger, Scylla (after the Harbinger and the Leviathan), the Ender Guardian (after the Ender Dragon) and Maledictus (from Act 3)',
  '', H('Suggested order'),
  '1. Lord Pumpkinhead  2. Ender Dragon  3. Ender Guardian  4. Harbinger (needs a Nether Star)  5. Leviathan  6. Scylla  7. Maledictus  8. Dark Doppelganger',
  'Bring a friend if you play on a server: every final boss is easier with two',
  '', H('Gear'),
  'Dragonsteel, Ignitium or Cursium armor, a good bow, Slow Falling, Water Breathing, golden apples',
  '', H('Locators'), 'Reward: Eyes of Mech, Abyss, Storm and Void. Each one flies toward its Cataclysm boss'],
}

LOCATORS = {
 'welcome': [('explorerscompass:explorerscompass', 1), ('naturescompass:naturescompass', 1)],
 'wild_intro': [('bosses_of_mass_destruction:soul_star', 4)],
 'depths_intro': [('bosses_of_mass_destruction:void_lily', 1), ('cataclysm:desert_eye', 1), ('cataclysm:cursed_eye', 1)],
 'fire_sky_intro': [('cataclysm:flame_eye', 1), ('cataclysm:monstrous_eye', 1)],
 'hunt_end_intro': [('cataclysm:mech_eye', 1), ('cataclysm:abyss_eye', 1), ('cataclysm:storm_eye', 1), ('cataclysm:void_eye', 1)],
}


def apply(chapters):
    """Adds the guide pages and locator rewards to the quest dicts in place."""
    seen = set()
    for ch in chapters:
        for q in ch['quests']:
            k = q['key']
            extra = ACT_GUIDE.get(k, []) + ([H('Boss Guide')] + GUIDE[k] if k in GUIDE else [])
            if extra:
                q['desc'] = list(q['desc']) + ['{@pagebreak}'] + extra
                seen.add(k)
            for i, c in LOCATORS.get(k, []):
                q['rewards'].append(('item', i, c))
                seen.add(k)
    missing = (set(GUIDE) | set(ACT_GUIDE) | set(LOCATORS)) - seen
    assert not missing, 'boss guide keys not found in quests: %s' % sorted(missing)
