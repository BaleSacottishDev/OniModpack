# STUDY-20261218 — เปรียบเทียบบอส 4 แพ็ก

วันที่: 2026-12-18

แหล่งข้อมูล: เรา = tag บอสในไฟล์มอด + `dragonfall_boss_scaling.js` (dev/sacottish), Raven's High Fantasy 0.4.4 = kill task ในบทเนื้อเรื่อง, Ambient Odyssey 1.8.3 = `config/ao_campaign/boss_tuning.json`, Ascendra V9.2 = kill task ในบทบอสและบท progression (มีม็อบธรรมดาปนอยู่บ้าง)

ค่าในช่อง: เรา = ✓, Raven's = เลขบท, AO = tier, Ascendra = chapter

## 1. จำนวนบอสต่อมอด

| มอด | เรา | Raven's | AO | Ascendra |
|---|---|---|---|---|
| cataclysm | 8 | 7 | 10 | 8 |
| minecraft | 3 | 1 | 3 | 5 |
| irons_spellbooks | 2 | 4 | 2 | 1 |
| mowziesmobs | 4 | 2 | 3 | 3 |
| legendary_monsters | – | 6 | 3 | 7 |
| block_factorys_bosses | 5 | – | 5 | 3 |
| bosses_of_mass_destruction | 4 | – | 4 | 4 |
| iceandfire | 3 | 3 | 4 | – |
| aether | 3 | 3 | 3 | – |
| aquamirae | 2 | 1 | 1 | – |
| darkdoppelganger | 1 | 1 | – | 1 |
| deep_aether | 1 | 1 | 1 | – |
| born_in_chaos_v1 | 2 | – | 4 | – |
| discerning_the_eldritch | – | 2 | 1 | – |
| archaion | – | 1 | 1 | – |
| graveyard | 1 | – | 1 | – |
| illagerinvasion | 1 | – | 1 | – |
| terramity | – | – | – | 8 |
| twilightforest | – | – | 8 | – |
| astral_dimension | – | – | 6 | – |
| stellaria | – | – | 5 | – |
| theabyss | – | – | 5 | – |
| eternal_starlight | – | – | 4 | – |
| meetyourfight | – | – | – | 4 |
| remnants | – | – | 4 | – |
| alexscaves | – | – | – | 3 |
| callfromthedepth_ | – | – | – | 3 |
| soulsweapons | – | – | – | 3 |
| eeeabsmobs | – | – | – | 2 |
| goety | – | – | – | 2 |
| minecells | – | – | 2 | – |
| alexsmobs | – | – | 1 | – |
| ancient_elements | – | – | – | 1 |
| ars_nouveau | – | – | 1 | – |
| cataclysm_spellbooks | – | – | 1 | – |
| deeperdarker | 1 | – | – | – |
| dodosmobs | – | – | – | 1 |
| dungeonnowloading | – | – | – | 1 |
| dwarfs_tyranny | 1 | – | – | – |
| ec_ad | 1 | – | – | – |
| friendsandfoes | 1 | – | – | – |
| ftboceanmobs | – | – | 1 | – |
| mutantmonsters | 1 | – | – | – |
| netherman | – | – | 1 | – |
| pasterdream | – | – | 1 | – |
| the_bumblezone | – | – | 1 | – |
| traveloptics | – | – | – | 1 |
| undergarden | 1 | – | – | – |
| unusualend | – | – | 1 | – |
| **รวม** | **46** | **32** | **89** | **61** |

## 2. รายตัว

| บอส | เรา | Raven's | AO | Ascendra |
|---|---|---|---|---|
| `cataclysm:ancient_remnant` | ✓ | 4 | T7 | III |
| `cataclysm:ender_golem` |  |  | T7 |  |
| `cataclysm:ender_guardian` | ✓ | 6 | T7 | III |
| `cataclysm:ignis` | ✓ | 3 | T8 | IV |
| `cataclysm:ignited_revenant` |  |  | T6 |  |
| `cataclysm:maledictus` | ✓ | 5 | T8 | IV |
| `cataclysm:netherite_monstrosity` | ✓ | 3 | T7 | II |
| `cataclysm:scylla` | ✓ |  | T9 | IV |
| `cataclysm:the_harbinger` | ✓ | 4 | T7 | III |
| `cataclysm:the_leviathan` | ✓ | 5 | T8 | IV |
| `minecraft:elder_guardian` |  |  |  | I |
| `minecraft:ender_dragon` | ✓ | 6 | T6 | P1 |
| `minecraft:piglin_brute` |  |  |  | ? |
| `minecraft:warden` | ✓ |  | T5 | I |
| `minecraft:wither` | ✓ |  | T5 | I |
| `irons_spellbooks:cryomancer` |  | 5 |  |  |
| `irons_spellbooks:dead_king` | ✓ | 1 | T6 | III |
| `irons_spellbooks:fire_boss` | ✓ | 3 | T9 |  |
| `irons_spellbooks:pyromancer` |  | 5 |  |  |
| `mowziesmobs:ferrous_wroughtnaut` | ✓ | 4 |  | II |
| `mowziesmobs:frostmaw` | ✓ |  | T4 | II |
| `mowziesmobs:sculptor` | ✓ |  | T4 |  |
| `mowziesmobs:umvuthi` | ✓ | 2 | T3 | II |
| `legendary_monsters:ancient_guardian` |  | 5 |  |  |
| `legendary_monsters:beheaded_knight` |  | 1 |  |  |
| `legendary_monsters:cloud_golem` |  |  | T5 | II |
| `legendary_monsters:dune_sentinel` |  |  |  | III |
| `legendary_monsters:frostbitten_golem` |  |  |  | III |
| `legendary_monsters:overgrown_colossus` |  |  |  | III |
| `legendary_monsters:posessed_paladin` |  | 1 | T5 | II |
| `legendary_monsters:resurrected_knight` |  | 1 |  |  |
| `legendary_monsters:skeletosaurus` |  |  |  | AP |
| `legendary_monsters:the_obliterator` |  | 6 | T6 | IV |
| `legendary_monsters:withered_abomination` |  | 3 |  |  |
| `block_factorys_bosses:infernal_dragon` | ✓ |  | T8 | III |
| `block_factorys_bosses:kraken` | ✓ |  | T8 |  |
| `block_factorys_bosses:sandworm` | ✓ |  | T8 | II |
| `block_factorys_bosses:underworld_knight` | ✓ |  | T8 | IV |
| `block_factorys_bosses:yeti` | ✓ |  | T8 |  |
| `bosses_of_mass_destruction:gauntlet` | ✓ |  | T5 | III |
| `bosses_of_mass_destruction:lich` | ✓ |  | T5 | III |
| `bosses_of_mass_destruction:obsidilith` | ✓ |  | T9 | III |
| `bosses_of_mass_destruction:void_blossom` | ✓ |  | T5 | III |
| `iceandfire:fire_dragon` | ✓ | 5 | T7 |  |
| `iceandfire:hydra` |  |  | T7 |  |
| `iceandfire:ice_dragon` | ✓ | 5 | T7 |  |
| `iceandfire:lightning_dragon` | ✓ | 5 | T7 |  |
| `aether:slider` | ✓ | 2 | T3 |  |
| `aether:sun_spirit` | ✓ | 2 | T5 |  |
| `aether:valkyrie_queen` | ✓ | 2 | T4 |  |
| `aquamirae:captain_cornelia` | ✓ | 1 | T6 |  |
| `aquamirae:maze_mother` | ✓ |  |  |  |
| `darkdoppelganger:dark_doppelganger` | ✓ | 6 |  | IV |
| `deep_aether:eots_controller` | ✓ | 2 | T5 |  |
| `born_in_chaos_v1:lord_pumpkinhead` | ✓ |  |  |  |
| `born_in_chaos_v1:pumpkinhead` |  |  | T8 |  |
| `born_in_chaos_v1:sir_pumpkinhead` |  |  | T8 |  |
| `born_in_chaos_v1:sir_pumpkinhead_without_horse` |  |  | T8 |  |
| `born_in_chaos_v1:sir_the_headless` |  |  | T8 |  |
| `born_in_chaos_v1:supreme_bonescaller` | ✓ |  |  |  |
| `discerning_the_eldritch:ascended_one` |  | 1 | T7 |  |
| `discerning_the_eldritch:electromancer` |  | 5 |  |  |
| `archaion:last_of_deepslate` |  | 4 | T8 |  |
| `graveyard:lich` | ✓ |  | T4 |  |
| `illagerinvasion:invoker` | ✓ |  | T5 |  |
| `terramity:enchanter_merlin` |  |  |  | P2 |
| `terramity:gob` |  |  |  | P1 |
| `terramity:gundalf` |  |  |  | P2 |
| `terramity:sorceress_circe` |  |  |  | P2 |
| `terramity:super_sniffer` |  |  |  | P1 |
| `terramity:trial_guardian` |  |  |  | P2 |
| `terramity:ultra_sniffer` |  |  |  | P2 |
| `terramity:virtue` |  |  |  | P2 |
| `twilightforest:alpha_yeti` |  |  | T5 |  |
| `twilightforest:hydra` |  |  | T4 |  |
| `twilightforest:knight_phantom` |  |  | T4 |  |
| `twilightforest:lich` |  |  | T3 |  |
| `twilightforest:minoshroom` |  |  | T3 |  |
| `twilightforest:naga` |  |  | T2 |  |
| `twilightforest:snow_queen` |  |  | T6 |  |
| `twilightforest:ur_ghast` |  |  | T5 |  |
| `astral_dimension:anomal` |  |  | T8 |  |
| `astral_dimension:jailor` |  |  | T7 |  |
| `astral_dimension:tower_of_malice` |  |  | T8 |  |
| `astral_dimension:void_giant` |  |  | T8 |  |
| `astral_dimension:void_titan` |  |  | T6 |  |
| `astral_dimension:void_visage` |  |  | T7 |  |
| `stellaria:einfarbig` |  |  | T10 |  |
| `stellaria:messier` |  |  | T10 |  |
| `stellaria:star_phantom` |  |  | T10 |  |
| `stellaria:void_dealer` |  |  | T10 |  |
| `stellaria:zregos` |  |  | T10 |  |
| `theabyss:crystal_golem` |  |  | T8 |  |
| `theabyss:elder` |  |  | T6 |  |
| `theabyss:night_blade_boss_clone` |  |  | T9 |  |
| `theabyss:nightblade_boss` |  |  | T9 |  |
| `theabyss:the_roka` |  |  | T7 |  |
| `eternal_starlight:lunar_monstrosity` |  |  | T5 |  |
| `eternal_starlight:solar_creeper` |  |  | T5 |  |
| `eternal_starlight:starlight_golem` |  |  | T4 |  |
| `eternal_starlight:the_gatekeeper` |  |  | T3 |  |
| `meetyourfight:bellringer` |  |  |  | III |
| `meetyourfight:dame_fortuna` |  |  |  | III |
| `meetyourfight:rosalyne` |  |  |  | III |
| `meetyourfight:swampjaw` |  |  |  | II |
| `remnants:forgotten_watcher` |  |  | T8 |  |
| `remnants:gravebound_warden` |  |  | T7 |  |
| `remnants:hollow_sovereign` |  |  | T8 |  |
| `remnants:ossukage` |  |  | T7 |  |
| `alexscaves:forsaken` |  |  |  | III |
| `alexscaves:gammaroach` |  |  |  | AC |
| `alexscaves:luxtructosaurus` |  |  |  | III |
| `callfromthedepth_:agonysoul` |  |  |  | MP |
| `callfromthedepth_:deepdarkestspawn` |  |  |  | MP |
| `callfromthedepth_:injured_ancient_guard` |  |  |  | MP |
| `soulsweapons:accursed_lord_boss` |  |  |  | IV |
| `soulsweapons:draugr_boss` |  |  |  | III |
| `soulsweapons:returning_knight` |  |  |  | III |
| `eeeabsmobs:corpse_warlock` |  |  |  | II |
| `eeeabsmobs:nameless_guardian` |  |  |  | IV |
| `goety:apostle` |  |  |  | G |
| `goety:wraith` |  |  |  | G |
| `minecells:concierge` |  |  | T3 |  |
| `minecells:conjunctivius` |  |  | T4 |  |
| `alexsmobs:void_worm` |  |  | T7 |  |
| `ancient_elements:ancient_elemental` |  |  |  | P2 |
| `ars_nouveau:wilden_boss` |  |  | T6 |  |
| `cataclysm_spellbooks:ancient_ancient_remnant` |  |  | T8 |  |
| `deeperdarker:stalker` | ✓ |  |  |  |
| `dodosmobs:bone_chimera` |  |  |  | III |
| `dungeonnowloading:chaos_spawner` |  |  |  | E |
| `dwarfs_tyranny:skeleton_dwarf_king` | ✓ |  |  |  |
| `ec_ad:sculksaur` | ✓ |  |  |  |
| `friendsandfoes:wildfire` | ✓ |  |  |  |
| `ftboceanmobs:rift_weaver` |  |  | T7 |  |
| `mutantmonsters:mutant_zombie` | ✓ |  |  |  |
| `netherman:azazel_human` |  |  | T8 |  |
| `pasterdream:black_beetle_mother` |  |  | T4 |  |
| `the_bumblezone:cosmic_crystal_entity` |  |  | T4 |  |
| `traveloptics:the_nightwarden` |  |  |  | IV |
| `undergarden:forgotten_guardian` | ✓ |  |  |  |
| `unusualend:endstone_golem` |  |  | T6 |  |
