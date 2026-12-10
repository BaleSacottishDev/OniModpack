# PLAN-20261211-01 — Calmer outdoor spawns

Status: testing
Date: 2026-12-11
Requester: Sacottish, current chat ("go ahead" to first-pass spawn balancing)
Branch: dev/outdoor-spawns
Target version: 0.12.5 (main/local 0.12.4); patch balance adjustment, no mod removal or worldgen change. Recheck reservations before build.

## Goal

Calmer ordinary outdoor travel with themed habitats for the three strongest configuration suspects. Preserve vanilla spawning, existing biome-specific Mowzie mobs, patrols, progression and structure generation. No mob deletion from existing worlds.

## Proposed changes

### Born in Chaos

Override only the 41 add-spawn modifiers currently using the unrestricted `neoforge:any` biome selector. Preserve the four already biome-specific modifiers (Bone Imp, Firelight, Seared Spirit, Thornshell Crab). Preserve each mob's own placement checks; biome registration cannot force a mob to spawn in an otherwise invalid place.

Use reusable custom biome tags, including suitable modded biomes through existing tags where present:

| Habitat group | Members | Biomes |
|---|---|---|
| Forest | baby_spider, mother_spider, dread_hound, dire_hound_leader, zombie_lumberjack, swarmer | forest/taiga groups, excluding mushroom fields |
| Marsh | bloody_gadfly, corpse_fly, decaying_zombie | swamp/mangrove swamp groups |
| Cold | krampus, krampus_henchman | snowy/icy Overworld groups |
| Water | corpse_fish, glutton_fish, zombie_fisherman | river/swamp/Overworld ocean groups |
| Pumpkin | mr_pumpkin, mrs_pumpkin, pumpkin_bruiser, pumpkin_dunce, senor_pumpkin, sir_pumpkinhead | dark forest and forest groups |
| Haunted | all remaining unrestricted Born in Chaos undead/spirits/knights | dark forest/swamp/badlands groups |

Common spawn weight: ceil(old weight / 3), minimum 1. Strong/leader mobs (bonescaller, supreme_bonescaller, fallen_chaos_knight, lifestealer, missioner, nightmare_stalker, sir_pumpkinhead, dire_hound_leader) use weight 1 and group 1. All other affected groups become minimum 1 and maximum min(old maximum, 2). Do not change the mobs' summoned children or scripted combat reinforcements in this pass.

### Bones Uprising

Warrior/Guard/Archer weights 80/50/80 -> 20/10/20; groups 1–2. Restrict to dark forests and badlands via one custom biome group, retaining existing exclusions. Confirm tag intersection is nonempty; preserve sensible existing cold/hot restrictions rather than silently making any skeleton type impossible.

### Graveyard

Revenant group 5–8 -> 1–3, weight unchanged at 25. Disable random hordes (`hordes.enabled=false`). Preserve structure generation and structure encounters. Do not promise structure-only natural spawning: verify the mod's actual biome/config support before introducing any additional restriction; a new structure-distance system is outside this first pass.

## Tasks

- [x] T1: Verify exact installed/pinned mod IDs, modifier names, config fields and habitat tags against their shipped JSON/configs; confirm 41 Born overrides and no nonexistent biome references.
- [x] T2: Add a deterministic spawn-rule generator and generate Born in Chaos biome modifier overrides and reusable habitat tags. No manual edits to generator-owned output.
- [x] T3: Add minimal Bones Uprising and Graveyard config overrides, preserving unrelated defaults and existing exclusions. Verify partial configuration loading and restart requirements; use complete validated defaults if partial configs are unsupported.
- [x] T4: Add balance/test documentation and bump pack version. Refresh packwiz metadata using packwiz; run the relevant existing generators and tools/agent_check.sh.
- [x] T5: Tester guide: verify plains are calmer, themed encounters still exist, Born Nether/shore rules unchanged, vanilla night threats remain, no broken boss/quest availability. Run build/server and client smoke tests; record actual evidence, never invent game results.
- [x] T6: At tester gate use standing authorization to commit/push the dev branch and create a draft PR, never main/merge. Back up and apply the update to the user's local stopped profile for a full day/night test. Push can publish the live server mirror; this is already authorized by the user's standing update/push request.

## Files to edit

- tools/gen_spawn_rules.py — new deterministic generator, explicit mob-to-habitat table and count/id assertions.
- pack/kubejs/data/born_in_chaos_v1/neoforge/biome_modifier/<existing-name>.json — 41 generated replacements, retaining each original resource ID.
- pack/kubejs/data/dragonfall/tags/worldgen/biome/spawns/<habitat>.json — generated forest, marsh, cold, water, pumpkin, haunted and bones groups.
- pack/config/bones_uprising-common.toml — spawn weights, group sizes and allowed biome group only.
- pack/config/graveyard/graveyard.json5 — Revenant group and hordes switch only (plus unchanged validated default fields if needed).
- pack/pack.toml — version and generated hash only.
- pack/index.toml — generated packwiz refresh only.
- ci/client-test.txt — append trigger, preserve existing checks.
- docs/TESTING.md — spawn validation checklist.
- docsAgent/STATE.md; this plan; docsAgent/tester/PLAN-20261211-01_TEST.md; docsAgent/worklog/2026-12-11.md.

## Existing worlds / server impact

No mod removal, loader upgrade, entity cleanup or structure/worldgen change. Already spawned mobs remain. Spawn configurations take effect on restart; COMMON settings should be shipped to client and server consistently. Existing player saves remain untouched by local file update. Lower weights change relative selection, not the global vanilla mob cap.

## Risks

- Modded biome tags vary: verify actual membership and provide explicit vanilla fallbacks; do not create empty habitats.
- Bones Uprising currently excludes hot biomes: the proposed badlands overlap must be checked, and dark forest remains a valid habitat. Do not clear the existing climate exclusions without showing the resulting change.
- Biome restrictions may make a quest ingredient harder to obtain; verify each affected mob remains available.
- Scripted reinforcements and persistent existing mobs can still cause crowds; this pass does not establish a world census or modify combat summons.
- Full day/night density and perceived difficulty need human testing; the agent must not launch Minecraft under the repo gate rules.

## Questions requiring approval

Q1: Approve this exact first pass (habitat groups and reductions above), targeting v0.12.5? Your earlier "go ahead" authorizes preparing this work; Gate 1 requires approval of the written plan before editing pack files. No sensitive workflow/Java/server-start/mod-removal edits are proposed.

## Build log

Not started. Read-only audit completed against installed v0.12.4 configs and JAR JSON resources. No spawn settings changed.

Approval recorded: user said "Approve" on 2026-12-11. Approved -> building. Full validated config defaults will preserve unrelated fields.

Build round 1 (2026-12-11): Gate 2 built -> Gate 3 testing. tools/agent_check.sh: ALL PASSED, no SKIP. Spawn generator --verify-jar confirmed all 41 original IDs/weights/groups against pinned Born in Chaos 1.7.6; second generation produced identical hashes. Every mandatory habitat biome/tag was verified in the Minecraft 1.21.1 client data. NeoForge 21.1.268 source confirms AND holder-set JSON syntax. Bones TOML parsed; Graveyard JSON5 parsed and its diff changes only Revenant min/max and the horde switch. Full existing configs preserve unrelated defaults. Existing Bones badlands exclusions retained, making dark forest the guaranteed effective habitat. No world/entity cleanup performed.

Tester result (2026-12-11): Build/server smoke run 48632051093 PASS; client smoke run 48632051084 PASS. Draft PR #21. Installed v0.12.5 into the stopped local profile with backups and byte verification of 50 changed files. Human day/night balance checks remain pending, so plan stays testing. No merge or main push.
