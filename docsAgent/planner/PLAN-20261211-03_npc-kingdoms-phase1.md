# PLAN-20261211-03 — NPC Kingdoms add-on, phase 1 (foundation)

สถานะ: done
วันที่: 2026-12-11
ผู้ขอ: Sacottish (project thread "Build NPC kingdoms add-on"; approved design direction and "แตก branch จาก main (v0.12.5)")
Branch: claude/project-thread-517jou (from main f0c673e, v0.12.5)
Design doc: https://claude.ai/artifact/1weVA9oajm7KKsUbX6AGbR
เวอร์ชันเป้าหมาย: test builds `0.14.0-kingdoms.N` (pre-release only, never the server mirror). Final release to main = 0.14.0 after all phases pass (minor: new system; 0.13.0 is taken by PLAN-20261211-01 dragon bosses). Reserve 0.14.0 in STATE.

## เป้าหมาย

A new pack-made Java mod `dragonfall_kingdoms` (in `compat/dragonfall-kingdoms/`) that adds 4 NPC kingdoms to the world. Phase 1 is the playable foundation, no economy simulation yet:

- 4 kingdoms, defined as data (JSON in the mod, overridable by datapack): Human Kingdom (friendly, ~800-1,000 blocks from spawn), Dwarven Guild Federation (neutral, ~2,000, mountains), Night Dynasty / vampires (hostile but joinable, ~3,500, dark forest/swamp), Illager Horde / barbarians (shared threat, capital 2,500-3,500 + small camps). Placeholder names; final Thai names chosen later (Q-free, data only).
- Placement: random point on each kingdom's distance ring around world spawn (any direction, by seed), min ~1,500 blocks between kingdoms, flat-ish land, preferred biomes, no overlap with other structures. Auto-placement only in a **new** world (or when enabled in config); existing worlds use admin command `/kingdoms place <id> [x z]`.
- Buildings: MineColonies blueprints only (no custom buildings). Each kingdom uses a different MineColonies style available in the pack's MineColonies 1.1.1420 (style list verified at build time). Pasted gradually (block budget per tick).
- Territory: core (~100 blocks) protected (non-members cannot break/place), governed territory (~250, claimed through Recruits claims), buffer (+200, warning + reputation penalty for founding a colony there). Placing a MineColonies town hall inside a kingdom's territory is cancelled.
- NPCs: at most ~30 live NPCs per kingdom (config), soldiers are Recruits units in a Recruits faction per kingdom; townsfolk are lightweight vanilla-based NPCs. Kingdom data stores large abstract numbers (population/army in hundreds or thousands); live NPCs are representatives. Phase 1 stores and displays the numbers; reinforcement waves come in phase 3.
- Player status per kingdom: enemy / stranger (default) / citizen / noble / ruler, driven by reputation. Starting reputation from Neo Origins race and Vampirism faction (vampire player = stranger at Night Dynasty, hunter = enemy). Phase 1: rep gains/losses from killing kingdom NPCs/soldiers, trading, joining as citizen (command/charter); noble/ruler reachable by admin command only (earned paths in phase 2/3).
- Shop: one merchant per kingdom using the pack coin item (`dragonfall:coins` items as used by `dragonfall_coins.js`), prices scaled by status.
- HUD: entering/leaving territory shows a title/actionbar "Entering the lands of …" + your status (server-sent, no client script).
- Dragon friendly fire: cancel direct damage (breath, bite, stomp) from a tamed Ice and Fire dragon to players, recruits and pets in the owner's Recruits faction/team. Fire left on the ground is not covered (agreed).
- Commands: `/kingdoms list|info|status`, admin `/kingdoms place|remove|rep set|status set|reload`.
- Illager Siege Weapons 1.0.0 (Modrinth, NeoForge 1.21.1, no deps, worldgen structures with illager guards) added to the pack to give the Illager Horde siege engines in the world (user: "ถ้ามีใช้ได้").
- Test releases are clearly labelled and never reach the live server.

Out of scope (later plans): economy/taxes/treasury simulation, events, FTB quests chapter (phase 2); raids, diplomacy, war/siege integration, conquest (phase 3); staged town growth (phase 4). World pre-generation is a separate thread.

## Tasks

- [x] T1: CI safety first. `.github/workflows/build.yml`: run "Publish pack for auto-updating servers" only when `github.ref == 'refs/heads/main'`; when the version contains `-kingdoms`, release name `[ทดสอบ Addon อาณาจักร] Onitensei Empires v…` and a warning line at the top of the body. Verify `scripts/build.sh`/`publish-pack.sh` handle a version string with a `-kingdoms.N` suffix (read only; change only if they break).
- [x] T2: New mod skeleton `compat/dragonfall-kingdoms/` (NeoForge 21.1.268, moddev 2.0.107, Java 21, like `compat/character-dice`), modid `dragonfall_kingdoms`, LICENSE, README. compileOnly: Villager Recruits 1.15.2, Vampirism 1.10.13, Neo Origins 2.2.44 (Modrinth maven); MineColonies 1.1.1420 + Structurize 1.0.840 via cursemaven (CurseForge-only mods). Optional mods (Vampirism, Neo Origins, Ice and Fire) accessed behind `ModList.isLoaded` guards.
- [x] T3: New workflow `.github/workflows/kingdoms-build.yml` modelled on `compat-build.yml`: build the jar, copy into `pack/mods/`, `packwiz refresh`, commit `[skip ci]`.
- [x] T4: Kingdom data model + JSON definitions (4 kingdoms: id, placeholder names th/en, style, distance ring, biome prefs, territory radii, NPC caps, starting relations, race/faction rep modifiers, shop table). `SavedData` for kingdom state (position, abstract population/army numbers, placement progress) and per-player reputation/status.
- [x] T5: Placement: site search on the ring (flatness, biome, structure overlap), new-world auto-placement (config default: on for new worlds, off for existing), admin `/kingdoms place`. Gradual blueprint pasting of the MineColonies style buildings with a per-tick block budget, resumable across restarts.
- [x] T6: Territory: core protection events, Recruits claim creation for the governed territory, buffer warnings, cancel MineColonies town-hall placement inside territory, enter/leave title + status.
- [x] T7: NPCs: Recruits faction per kingdom + soldier spawning up to cap; townsfolk NPCs up to cap; respawn slowly from the abstract numbers. Illager Horde uses Illager Invasion units instead of Recruits.
- [x] T8: Reputation/status: thresholds, starting values from Neo Origins race and Vampirism faction, rep changes (kill/trade/join), citizen join, Illager Horde special case (no citizenship), commands.
- [x] T9: Merchants with coin prices scaled by status.
- [x] T10: Dragon friendly-fire guard (`LivingIncomingDamageEvent`, Ice and Fire tamed dragon owner vs victim's team/faction).
- [x] T11: Add Illager Siege Weapons to `mods.csv` (modrinth, project 48wSZ5DR, version faqzzhHf, side both) + `tools/mod_info.tsv`; run `scripts/sync-mods.sh` and `python3 tools/gen_modlist.py`.
- [x] T12: Config (TOML server config): distances, radii, NPC caps, block budget, auto-place toggle, rep thresholds.
- [x] T13: Docs: `docs/THEME.md` section for the kingdoms; admin guide `docs/KINGDOMS.md` (commands, config, existing-world placement).
- [x] T14: bump `pack/pack.toml` version to `0.14.0-kingdoms.1`.
- [x] T15: run generators (`scripts/sync-mods.sh`, `python3 tools/gen_selfcheck.py`, `python3 tools/gen_modlist.py`) and `tools/agent_check.sh` until it passes. Local Java compile is attempted; if cursemaven is blocked in the agent network the MineColonies-dependent classes are compiled only by CI (see Q2).
- [x] T16: Client test: not triggered automatically (no `ci/client-test.txt` line); the human tests the client with the pre-release `.mrpack` in Prism.

## ไฟล์ที่จะแตะ

- `.github/workflows/build.yml` — mirror publish only on main; test-release labelling (sensitive)
- `.github/workflows/kingdoms-build.yml` — new (sensitive)
- `compat/dragonfall-kingdoms/**` — new mod source (sensitive)
- `pack/mods/dragonfall_kingdoms-*.jar` + its packwiz metadata — written by CI (T3)
- `mods.csv`, `tools/mod_info.tsv` — Illager Siege Weapons
- `pack/mods/*.pw.toml`, `pack/index.toml` — generated by `scripts/sync-mods.sh` / packwiz
- `docs/MODLIST.md` — generated
- `pack/kubejs/server_scripts/dragonfall_selfcheck.js` — generated, if ids change
- `pack/config/dragonfall_kingdoms-server.toml` or `pack/defaultconfigs/` — defaults if they differ from code defaults
- `docs/THEME.md`, `docs/KINGDOMS.md`
- `pack/pack.toml` — version only
- `docsAgent/STATE.md`, this plan

## กระทบโลก/เซิร์ฟเวอร์เดิม

- Test builds do not reach the live server (T1). Nothing changes on the server until a later merge to main.
- When eventually shipped: kingdoms auto-place only in new worlds; existing worlds need an admin command. Buildings are pasted into the world (worldgen-like), so placement is permanent; removal command clears kingdom data but not blocks (to decide in phase 4).
- Illager Siege Weapons adds worldgen structures in new chunks only (sensitive scope: worldgen mod). Already generated chunks are unaffected.
- Removing the add-on later would leave Recruits factions/claims it created and the pasted buildings.

## ความเสี่ยง

- R1: MineColonies/Structurize are CurseForge-only; their jars cannot be fetched in the agent network (cursemaven/forgecdn blocked). Code that touches them may only compile in CI, slowing iteration.
- R2: Recruits has no formal API; we call public classes (`RecruitsFactionManager`, `RecruitsClaimManager`, `RecruitsDiplomacyManager`, `ClaimEvent`). A Recruits update can break this; pin 1.15.2.
- R3: Pasting MineColonies blueprints outside a real colony: blueprint loading/paste API must be verified; huts may expect a colony and show warnings when clicked. Fallback: strip hut blocks to their decorative equivalent when pasting.
- R4: Placement in modded worldgen (Towns and Towers, Cataclysm structures, etc.) may fail to find flat spots; search widens and logs `[Dragonfall] kingdom ... placement failed`.
- R5: Server performance when a kingdom is pasted; per-tick budget + spark measurement in the test guide.
- R6: Illager Siege Weapons is All-Rights-Reserved licensed but explicitly allows modpack use (Modrinth page); spawn frequency unknown, may need a config/datapack override.
- R7: Version string `0.14.0-kingdoms.N` in tooling (build.sh, publish-pack.sh, agent_check.sh) not tested yet.

## คำถาม Q (คนต้องตอบก่อน approved)

- Q1 (sensitive scope `compat/**`, `.github/workflows/**`): approve the new Java mod `compat/dragonfall-kingdoms/`, the new workflow `kingdoms-build.yml`, and the `build.yml` change so only `main` publishes to the server mirror?
- Q2: MineColonies jars cannot be downloaded in this agent environment. Either (a) allow `cursemaven.com` in the environment's network settings so the mod compiles locally, or (b) accept that MineColonies-dependent code compiles only in CI. Recommended: (a).
- Q3 (sensitive scope worldgen): approve adding Illager Siege Weapons 1.0.0 (adds illager siege-engine structures in Plains, Snowy Plains, Desert, Savanna, Taiga; new chunks only)?
- Q4: Phase 1 towns are not real MineColonies colonies (no colony owner, no MineColonies citizen AI); they are MineColonies buildings + lightweight NPCs + Recruits soldiers, which keeps NPCs within ~30 and avoids needing a fake owner. OK?
- Q5: Mod side: server-side logic but installed on both client and server (side `both`) like the other compat mods. OK?

## คำตอบ Q (Sacottish, 2026-12-11 12:51 +07)

- Q1: ใช่ (approved new mod, new workflow, build.yml mirror restriction)
- Q2: cursemaven.com + forgecdn hosts allowed in the agent environment (approval card)
- Q3: อนุมัติ แต่ต้องคุมไม่ให้เกิดเยอะจนรกโลก -> T11 also lowers Illager Siege Weapons spawn frequency via datapack override of its structure sets if possible, and the test guide counts them
- Q4: use MineColonies assets almost entirely -> blueprints 100%, decoration blocks from MineColonies/Domum Ornamentum, townsfolk rendered with MineColonies citizen model/skins referenced from the MineColonies jar at runtime (no copied assets), fallback vanilla villager look; soldiers stay Recruits
- Q5: โอเค (side both)

## บันทึก build

รอบ 1 (2026-12-11):
- agent_check: ผ่าน (SKIP: packwiz ไม่มีในเครื่อง agent, CI รัน sync-mods/refresh ให้)
- generator ที่รัน: `python3 tools/gen_modlist.py` (docs/MODLIST.md), `python3 tools/gen_selfcheck.py` (ไม่มี diff), `scripts/sync-mods.sh` ไม่ได้รัน (ไม่มี packwiz; CI รัน)
- เวอร์ชัน: 0.12.5 -> 0.14.0-kingdoms.1
- ไฟล์ที่แก้: `.github/workflows/build.yml`, `mods.csv`, `tools/mod_info.tsv`, `pack/pack.toml`, `docs/MODLIST.md`, `docs/THEME.md`, `docs/KINGDOMS.md` (ใหม่), `pack/kubejs/data/illager_siege_weapons/worldgen/structure_set/*.json` (ใหม่ 6 ไฟล์), `compat/dragonfall-kingdoms/**` (ใหม่: 21 ไฟล์ Java, 4 JSON อาณาจักร, lang en_us/th_th, build files, README, LICENSE, .gitignore)
- compile ในเครื่อง: ผ่าน (`gradle build`, compileOnly ต้องเพิ่ม BlockUI 1.0.209 เพราะ Blueprint ของ Structurize อ้าง `com.ldtteam.common`)
- ทดสอบเซิร์ฟในเครื่อง (`runServer` + MineColonies/Structurize/BlockUI/Domum/Recruits, ไม่ใช่ทั้งแพ็ก): โลกใหม่วางครบ 4 อาณาจักรในระยะที่กำหนด, สร้างตึกเสร็จใน ~45 วินาที (builder สูงสุด 8 ms/tick, ไม่มี "Can't keep up" หลังแก้), Recruits faction + claim ถูกสร้าง, `/kingdoms info` และ error path ใช้ได้ผ่าน RCON, summon townsfolk แล้วข้อมูล Skin/Kingdom ถูกบันทึก, ตรวจไฟล์ region แล้วมีบล็อกตึก MineColonies/Domum จริง
- แก้ระหว่าง build: `ServerChunkCache.hasChunk()` เป็น true ก่อน chunk generate เสร็จ ทำให้ main thread ค้าง 1-1.8 วินาที -> เปลี่ยนเป็น `getChunkNow()`; การหาที่ตั้งเมืองกระจายเป็น 2 จุดต่อ tick
- ต้องตรวจในเกม: หน้าตา NPC (โมเดล/สกินพลเมือง MineColonies), title ตอนเข้า/ออกดินแดน, พ่อค้า + ราคาเหรียญตามสถานะ, ทหาร Recruits/อิลเลเจอร์เกิดและไล่ตีศัตรู, `/kingdoms join`, ห้ามทุบ/วางในใจกลาง, Town Hall MineColonies ในดินแดนถูกห้าม, มังกรเชื่องไม่ทำดาเมจเพื่อน, ความถี่ค่าย Illager Siege Weapons (`/locate structure illager_siege_weapons:catapult` ฯลฯ)
- หมายเหตุ:
  - ต่างจากแผน T3: ไม่ได้สร้าง `kingdoms-build.yml` แยก แต่ build ใน `build.yml` แบบเดียวกับ character-dice (jar ถูกคัดลอกเข้า `pack/mods/` แล้ว CI commit ให้) เพราะต้องได้ jar ก่อน packwiz refresh และ smoke test ในรอบเดียวกัน
  - T6: claim ของ Recruits ครอบแค่ใจกลาง 7x7 chunk (Recruits จำกัด 50 chunk ต่อ claim); เขตปกครอง/ชายแดนใช้ระบบของมอดเอง
  - T5: ยังไม่เช็กการทับโครงสร้างอื่น (หมู่บ้าน ฯลฯ) ตอนเลือกที่ตั้ง; เลือกตามความราบ/น้ำ/biome เท่านั้น
  - Log คำเตือน vanilla "Tried to load a DUMMY block entity" ขึ้นบ้างตอน generate chunk รอบเมือง (มาจาก world gen ไม่ใช่ error ของมอด)

รอบ 2 (2026-12-11), แก้จากผลทดสอบ kingdoms.1:
- A3 ตึกจม: หาชั้นพื้นของ blueprint จากแท็ก `groundlevel` (แบบ Structurize) หรือชั้นที่มีดิน/หญ้ามากที่สุด แทนการวางตาม hut
- B5: กันวาง/ทุบในใจกลางและวาง Town Hall ในดินแดน สำหรับทุกคนที่ไม่ใช่ creative (เดิมยกเว้น op ทำให้ทดสอบใน single player ผ่านไม่ได้)
- D2/E3: แสดง actionbar ทุกครั้งที่ชื่อเสียงเปลี่ยน (เปลี่ยนเท่าไหร่ รวม สถานะ), ชื่อหน้าพ่อค้าแสดงสถานะ+ชื่อเสียง, บอกวิธี `/kingdoms join` เมื่อถึงเกณฑ์
- ทหารของเมือง: ผู้เล่นที่ไม่ใช่ creative คลิกไม่ได้ (เดิมจ้างไปเป็นของตัวเองได้)
- B1/B2: เข้าเมืองแล้วส่งข้อความในแชทด้วย + log `[Dragonfall] kingdoms: <ชื่อ> zone ...` ไว้ตรวจ
- A5: NPC เกิดทีละไม่เกิน 3 ต่อชนิดทุก 2 วินาที, สร้างตึกไม่เกิน 250 บล็อกและ 8 ms ต่อ tick (config `buildMsPerTick`)
- ทดสอบเซิร์ฟเวอร์ในเครื่อง: 4 เมืองสร้างเสร็จ max 16 ms/tick ไม่มี error
- เวอร์ชัน: 0.14.0-kingdoms.1 → 0.14.0-kingdoms.2

รอบ 3 (2026-12-11), แก้จากผลทดสอบ kingdoms.2:
- B1/B2: กรอบเข้าเขตเป็นของ Recruits สีพื้นเป็นสีขาวเพราะ unit colour 0 ตอนนี้เลือกสีเข้มที่ใกล้สีอาณาจักร + ธงสีของอาณาจักร (โลกเดิมอัปเดตให้ตอนเปิดเซิร์ฟ)
- ข้อความ "ชื่อเสียงถึงเกณฑ์" ขึ้นเฉพาะตอนเพิ่งข้ามเกณฑ์ ตอนเข้าเมือง หรือคุยกับชาวเมือง (เดิมขึ้นทุกครั้งที่ซื้อของ)
- B5: MineColonies สร้างอาณานิคมผ่าน build tool/GUI โดยไม่สน event ที่ถูกยกเลิก ตอนนี้ฟัง `ColonyCreatedModEvent` แล้วลบอาณานิคมที่อยู่ในดินแดน (ไม่ใช่ชายแดน) ใน tick ถัดไป คืน Town Hall ให้ผู้เล่น; ที่ชายแดนหักชื่อเสียงตอนสร้างอาณานิคม
- C6: ฟัง `RecruitEvent.Hired` ของ Recruits แล้วยกเลิกการจ้างทหารที่มีแท็ก `dfk_soldier` (หน้าจ้างเปิดจาก client)
- A3: ขั้นที่ 3 ของการสร้างตึก เกลี่ยดินรอบตึก 5 บล็อกให้ลาดไม่เกิน 1 บล็อกต่อ 1 ช่อง (ขุด/ถมเฉพาะดิน หิน ทราย ใบไม้)
- ประสิทธิภาพ: เช็กเวลาทุกบล็อก, โหลด chunk ล่วงหน้าครอบวงเกลี่ยดินด้วย (ไม่งั้นโหลด chunk บน main thread ได้ถึง 480 ms) และ log `slow build tick` เมื่อ tick เกิน 50 ms
- ทดสอบเซิร์ฟเวอร์ในเครื่อง: 4 เมืองสร้างเสร็จ max 15 ms/tick ไม่มี error
- เวอร์ชัน: 0.14.0-kingdoms.2 → 0.14.0-kingdoms.3

รอบ 4 (2026-12-11), แก้จากผลทดสอบ kingdoms.3:
- A3: ตอนหาที่ตั้งเมือง เช็ก structure set ที่อยู่บนผิวดิน (หมู่บ้าน ซากปรักหักพัง ฯลฯ) ด้วย `hasStructureChunkInRange` ในรัศมีใจกลาง+24 หักคะแนน 150 ต่อชุด และ "ดีพอ" ต้องไม่มี structure เลย กันเมืองสร้างทับสิ่งปลูกสร้างเดิม
- B1: ชื่อ faction ของ Recruits เป็นภาษาอังกฤษ (ป้ายของ Recruits ไม่มีฟอนต์ไทย)
- B5: MineColonies วาง Town Hall เองแม้ event ถูกยกเลิก: จดตำแหน่งไว้แล้วลบบล็อกใน tick ถัดไป คืนไอเท็มให้ผู้เล่น; log ยืนยันว่า colony/hire guard ลงทะเบียนแล้ว
- E3: หัวหน้าซื้อขายแสดงเปอร์เซ็นต์ราคา (คนแปลกหน้า 125%, พลเมือง 100%, ขุนนาง 85%) + log ตอนเปิดหน้าซื้อขาย เพื่อตรวจ
- ข้อความ "ชื่อเสียงถึงเกณฑ์" ไม่เกิน 1 ครั้งต่อ 10 นาทีต่ออาณาจักร
- เกลี่ยดินไม่เกิน 64 คอลัมน์ต่อ tick
- ทดสอบเซิร์ฟเวอร์ในเครื่อง: guard ลงทะเบียนครบ, 4 เมืองสร้างเสร็จ max 23 ms/tick
- เวอร์ชัน: 0.14.0-kingdoms.3 → 0.14.0-kingdoms.4

รอบ 5 (2026-12-11), ต่อจากผลทดสอบรอบ 4 (ผู้ใช้ขอแผนที่แยกเขตเมือง/อาณาเขต และเลือกอาณาเขตตามภูมิประเทศ):
- อาณาเขตนับเป็น chunk (`LandPlanner`): ขยายจากใจกลางทีละ chunk (ใกล้ก่อน) ตาม noise ของ world gen หยุดที่ทะเล/แม่น้ำ/ทะเลสาบ และหน้าผาสูงเกิน `landCliffHeight` (12) จนครบ `landChunks` (0 = π·(territoryRadius/16)²) ไม่เกิน 2 เท่าของรัศมีเดิม ไม่ทับอาณาเขตอาณาจักรอื่น อุดรูที่ถูกล้อมด้วยอาณาเขตทั้งหมด ทำงานไม่เกิน 5 ms/tick
- ขยายทีหลังได้โดยเพิ่มเป้าหมาย chunk (ผลลัพธ์เดิมเป็นส่วนหนึ่งของผลใหม่)
- Recruits: 2 claim ต่อเมือง: เขตเมือง (สีอาณาจักร ห้ามสร้าง/ทุบ) และ "<ชื่อ> Lands" (สีเทา สร้างได้) แทน claim 7x7 เดิม; โลกเก่าคำนวณอาณาเขตใหม่ตอนเปิดเซิร์ฟ
- เขตห้ามตั้งอาณานิคม/ข้อความเข้าเขต ใช้ชุด chunk เดียวกัน (เขตกันชน = รอบอาณาเขต bufferRadius); ข้อความตอนถูกห้ามบอกระยะที่ต้องออกไปและ "ให้พ้นเขตสีเทา"
- พ่อค้าเกิดและอยู่ไม่เกิน 12 บล็อกจากใจกลาง; `/kingdoms rep <ชื่อ>` แสดงชื่อเสียงของผู้เล่นคนนั้นกับทุกอาณาจักร
- ทดสอบเซิร์ฟเวอร์ในเครื่อง (โลกใหม่): อาณาเขต 776/775/782/514 chunk, ค้นใช้ 38-134 วินาทีหลังวางเมือง, ไม่มี "Can't keep up", claim ของ Recruits บันทึกครบ 6 อัน (อิลเลเจอร์ไม่ใช้ Recruits)
- เวอร์ชัน: 0.14.0-kingdoms.4 → 0.14.0-kingdoms.5
- ผลทดสอบในเกมรอบ 5: ผ่าน (ผู้ใช้ยืนยัน 2026-12-11)
