# PLAN-20261218-04 — เพิ่มบอสให้เท่า Ambient Odyssey (ไม่เอา Twilight Forest)

สถานะ: building (อนุมัติ 2026-12-18 ผ่านการ์ด "อนุมัติ เริ่มเฟส A"; เฟส A = 0.14.0-kingdoms.49, เฟส B = kingdoms.50)
เจ้าของ: Claude (thread ตรวจสอบและเพิ่มมอด) · branch: claude/project-thread-71k8qv → dev/sacottish
ที่มา: Sacottish "อยากเพิ่ม บอสให้เท่า AO ไม่ต้องเอามาแค่ Twilight Forest พอ" (2026-12-18), ข้อมูลบอสจาก `docsAgent/context/STUDY-20261218_boss-compare.md`
ตอนนี้: เรา 46 บอส · AO 89 (ไม่นับ Twilight Forest 8 = 81)

## เฟส A — บอสจากมอดที่มีอยู่แล้ว + Legendary Monsters (ไม่มีมิติใหม่)

| มอด | บอสที่เพิ่ม | สถานะมอด |
|---|---|---|
| Born in Chaos (มีแล้ว) | pumpkinhead / headless set +2 | มีในแพ็ก แค่เพิ่มเควส + boss scaling |
| L_Ender's Cataclysm (มีแล้ว) | ignited_revenant, ender_golem | มีในแพ็ก |
| Discerning the Eldritch (มีแล้ว) | ascended_one | มีในแพ็ก |
| Ice and Fire (มีแล้ว) | hydra | มีในแพ็ก |
| Cataclysm: Spellbooks (มีแล้ว) | บอส 1 ตัวที่ AO ใช้ | มีในแพ็ก |
| **Legendary Monsters** 2.2.4 (Modrinth `9d9Bkqva` / `zkH9rSlF`) | 10 ตัว (cloud_golem, posessed_paladin, the_obliterator, ancient_guardian, beheaded_knight, ...) | ใหม่, dep มีแล้ว (ไม่มี required), structure ในโลกปกติ |
| **Archaion** 1.21.1-1.4.5 (Modrinth `W9McR7cY` / `ZaCOggz3`) | 1 | ใหม่, ไม่มี required dep, structure (Ancient Keep) |

ได้ประมาณ +18 บอส → ~64

## เฟส B — มอดม็อบ/End (ไม่มีมิติใหม่ แต่มี worldgen หรือ spawn ใหม่)

| มอด | บอส | ที่มา | dep ใหม่ |
|---|---|---|---|
| Unusual End 2.3.1b-neo (Modrinth `WKsNOKFh` / `oV8w25It`) | 1 | biome/structure ใน End | **Blueprint** |
| Alex's Mobs Neo 1.22.10 (CF 1613387 / 9585134) | 1 (AO ใช้ void worm) | ม็อบเยอะมาก spawn ทั่วโลก | **Citadel** |
| FTB Ocean Mobs 21.1.4 (CF 1197859 / 6539516) | 1 | ม็อบในทะเล | - |
| Ars Nouveau 5.14.0 (Modrinth `TKB6INcv`) | 1 (wilden chimera) | ระบบเวทใหญ่ทั้งระบบ + structure | - |

## เฟส C — มอดมิติใหม่ (ต้องตอบ Q ของมิติ)

| มอด | บอส | dep ใหม่ |
|---|---|---|
| Astral Dimension 3.1.0 (Modrinth `funkd2Dz` / `SLn6KPIM`) | 6 | - |
| The Abyss: The First Light 1.1.0 (CF 440647 / 9809284) | 5 | ต้องเช็ก |
| Eternal Starlight 0.9.2-hotfix (Modrinth `XvcfUGfB` / `nKBrKgEI`) | 4 | - |
| Remnants \| The Eclipsed Realm 3.1.6 (CF 1225026 / 10211998) | 4 | Jauml (น่าจะ) |
| Mine Cells [Unofficial] 2.0.3 (CF 1800549 / 10380534) | 2 | - (owo-lib มีแล้ว) |
| NeoPasterDream 0.2026.11.9 (CF 1575033 / 9731756) | 1 | - |
| The Bumblezone 7.20.2 (Modrinth `38tpSycf` / `AMCf0ZjG`) | 1 | - (Resourceful Lib มีแล้ว) |

ได้ +23 บอส → รวมทั้ง 3 เฟสประมาณ 91 (มากกว่า AO ที่ไม่นับ Twilight Forest)

## หาไม่เจอสำหรับ 1.21.1 NeoForge

- Stellaria (5 บอส) และ Netherman (1 บอส): ไม่เจอทั้ง Modrinth และ CurseForge สำหรับ 1.21.1 NeoForge ข้ามไว้ก่อน

## งาน (ทำทีละเฟส แต่ละเฟสเป็นเวอร์ชัน kingdoms ถัดไป)

- [ ] T1: เพิ่มแถว `mods.csv` + `tools/mod_info.tsv` (ผู้สร้างจาก jar) ของเฟสนั้น พร้อม dep ใหม่
- [ ] T2: เปิด jar ทุกตัวเช็ก version range ของ dep, ปุ่มลัดชน (แก้ใน `keybindings.txt` + `docs/KEYBINDS.md`), mixin ที่ชนกับมอดเดิม
- [ ] T3: ใส่บอสใหม่ใน `dragonfall_boss_scaling.js` (หรือ tag `c:bosses`) และ `DF_BOSS_COINS` ใน `tools/gen_quests.py` (เหรียญบอส)
- [ ] T4: generator ทั้งหมด + `agent_check.sh`, push ขึ้น dev/sacottish, CI server + client ผ่าน
- [ ] T5: ส่งรายชื่อบอสใหม่ให้เธรดเควสทำเควส/tier ต่อ (ไม่แก้เควสเองในแผนนี้)

## ความเสี่ยง

- เฟส B/C เพิ่ม worldgen: ใช้ได้เต็มที่กับโลกใหม่ ส่วนโลกเดิมได้เฉพาะ chunk ที่ยังไม่โหลด ตอนนี้ยังไม่มีเซิร์ฟเวอร์จริง เลยกระทบน้อย
- มิติใหม่ 7 มิติ: ต้องเพิ่มใน dimension lock (`dragonfall_*` dimension lock) และ HUD ฤดู/อุณหภูมิ ถ้าจำเป็น
- จำนวนมอดเพิ่ม ~16 ตัว: แรมและเวลาโหลดจะขึ้น ต้องดู client smoke test (timeout 75 นาที)
- Alex's Mobs Neo กับ Ars Nouveau เป็นมอดใหญ่ เพิ่มเนื้อหานอกเหนือบอสเยอะ

## คำถาม

- Q1: เอาทั้ง 3 เฟสไหม หรือหยุดที่เฟส A/B
- Q2 (มิติ): ยอมให้เพิ่มมิติใหม่ 7 มิติในเฟส C ไหม และควรล็อกมิติไว้ตาม Act ไหน (ให้เธรดเควสกำหนด)
- Q3: เอา Alex's Mobs Neo กับ Ars Nouveau ไหม (บอสละ 1 ตัว แต่เป็นมอดใหญ่)

## ข้อมูลเพิ่มจากการเปิด jar (2026-12-18)

- Legendary Monsters 2.2.4 มีแท็ก `c:bosses` ในตัว บอสของมันจึงถูก boss scaling อัตโนมัติ มีปุ่มลัด 5 ปุ่ม ค่าเริ่มต้น R / C / R / ? / X ชนกับปุ่มของแพ็ก ต้องย้าย (Alt+ตัวอักษรเต็มแล้ว, Alt+0-3 ยังว่าง)
- Archaion 1.4.5 ต้องการ **AAA Particles ≥ 2.2.3** (dep ใหม่) บอสคือ `archaion:last_of_deepslate`
- เหรียญบอส (`DF_BOSS_COINS`) สร้างจากเควส kill บอสของ Act หลัก บอสใหม่จะได้เหรียญเมื่อเธรดเควสเพิ่มเควสให้
- id บอสที่ต้องใส่ scaling เพิ่ม (มอดเดิม): `cataclysm:ender_golem`, `cataclysm:ignited_revenant`, `iceandfire:hydra`, `born_in_chaos_v1:pumpkinhead`, `born_in_chaos_v1:sir_pumpkinhead`, `born_in_chaos_v1:sir_the_headless`, `discerning_the_eldritch:ascended_one`, `cataclysm_spellbooks:ancient_ancient_remnant`

## ประเด็นที่รอเคาะ (จาก Sacottish)

- Q4: ปุ่มลัดของ Legendary Monsters ชนกับปุ่มของแพ็ก

## คำตอบ (Sacottish 2026-12-18 22:58)

- Q1: เอาทั้ง 3 เฟส
- Q2: เพิ่มมิติได้ (การล็อกมิติตาม Act ให้เธรดเควสกำหนด ในแผนนี้เปิดไว้ก่อน)
- Q3: เอา Alex's Mobs Neo และ Ars Nouveau
- Q4: ผู้เล่นตั้งปุ่มเองได้ → ตั้งปุ่มลัดของ Legendary Monsters ทั้ง 5 เป็น `key.keyboard.unknown` (ไม่มีปุ่ม) ใน `keybindings.txt` และเขียนใน `docs/KEYBINDS.md`

## Build log

- kingdoms.49 (เฟส A): CI server + client ผ่าน
- kingdoms.50 (เฟส B): server และ client เปิดไม่ขึ้น `ResolutionException: Modules jcodec and citadel export package org.jcodec.movtool` เพราะ Citadel 2.7.1 ใส่ jcodec ไว้ในตัว ชนกับ jcodec 0.2.5 ที่ Character Dice (`compat/character-dice`) bundle ไว้สำหรับวิดีโอเมนู
- kingdoms.51: เอา Alex's Mobs Neo + Citadel ออก (เสียบอส Void Worm 1 ตัว) ทางแก้ถ้าจะเอากลับ: ให้ Character Dice ใช้ jcodec จาก Citadel แทน (ลบ `jarJar` jcodec ใน build.gradle + ใส่ citadel เป็น required ใน mods.toml แล้ว build jar ใหม่)
- kingdoms.52: Sacottish เลือก "เอากลับ แก้ Character Dice" → Character Dice เลิก bundle jcodec (compileOnly) และต้องการ Citadel ≥2.7.0, เอา Alex's Mobs Neo + Citadel กลับ ต้องทดสอบวิดีโอเมนูของ Character Dice ในเกม
- kingdoms.52: server smoke ไม่ผ่านเพราะ Unusual End ใส่ id ไอเท็มใน tag trim_material ของ Blueprint แก้ใน dragonfall_tag_fixes.js เป็น kingdoms.53 (client test ผ่าน)
- kingdoms.53: CI server + client ผ่าน (เฟส B ครบ)
- kingdoms.54 (เฟส C): Astral Dimension, The Abyss, Eternal Starlight, Remnants (+Jauml), Mine Cells, NeoPasterDream, Bumblezone; มิติใหม่ยังไม่ล็อก (ให้เธรดเควสใส่ DIM_LOCKS)
- kingdoms.54: ไม่ผ่านเพราะ id บอส Remnants ใช้ namespace `remnants` ไม่ใช่ mod id `remnant_bosses` แก้เป็น kingdoms.55
- kingdoms.55: server smoke ผ่าน, client test ล้ม: `OutOfMemoryError: Java heap space` ตอนโหลดโลก (heap 5.5 GB) แล้ว mixin ของ legworks ล้มตามเพราะ OOM. kingdoms.56: เพิ่ม heap ของ client test เป็น 10 GB (runner ของ repo สาธารณะมี RAM 16 GB) และพิมพ์ `free -m` ใน CI. หมายเหตุ: ผู้เล่นควรให้ RAM อย่างน้อย 10 GB กับแพ็กนี้
- kingdoms.56: client test รันเกมจบได้แล้ว (ไม่มี OOM) แต่ข้อ Vampire Hunter ไม่ได้รัน เพราะ server ช้าจนเกมปิดก่อนถึง tick 1800. แก้ CI ให้รอ 5400 client ticks ก่อนปิดหน้าเลือกเผ่า (เปลี่ยนแค่ CI ไม่ bump เวอร์ชัน)
