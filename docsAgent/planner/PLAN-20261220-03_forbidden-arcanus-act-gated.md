# PLAN-20261220-03 — เพิ่ม Forbidden and Arcanus แบบผูกกับ Act (ระดับ 2)

สถานะ: draft
วันที่: 2026-12-20
ผู้ขอ: Sacottish ("งั้นเอาแผนระดับ 2 Act แบบ Ambient Odyssey", 2026-12-20 22:34)
เจ้าของ: เธรด "ศึกษา UI และระบบเควสของ Ambient Odyssey" (Claude)
เวอร์ชันเป้าหมาย: 0.20.0 (ปัจจุบัน 0.19.12, minor เพราะเพิ่มมอดที่มี worldgen และของปลายเกม)

## เป้าหมาย

เพิ่มมอด Forbidden and Arcanus เป็นสายคราฟต์เวทปลายเกม โดยคุมสมดุลแบบที่ Ambient Odyssey ทำ:
ผู้เล่นอัปเกรด Hephaestus Forge ได้ทีละระดับตาม Act ที่ผ่าน ของแรง (เกราะ Draco Arcanus, Tyr, Eternal Stella, Soulbound)
ได้ตอนปลายเกมเท่านั้น และไม่มีทางใช้ Quantum Catcher หรือ Boss Catcher ข้ามบอสสายหลัก
มอดนี้เป็นทางเลือก ไม่บังคับในสายหลัก 7 Act

ข้อมูลที่ตรวจแล้วจากไฟล์มอด (`forbidden_arcanus-2.6.1.jar`):
- ritual ของ Forge เป็นไฟล์ datapack (`data/forbidden_arcanus/forbidden_arcanus/hephaestus_forge/ritual/*.json`) จึงแก้วัตถุดิบได้ด้วยไฟล์ override ใน `pack/kubejs/data/` ไม่ต้องเขียนโค้ด
- ระดับ Forge ที่ ritual ต้องการตามค่าเดิม: Draco Arcanus = 2, Eternal Stella = 3, Tyr = 4, Soul Binding Crystal = 4, Boss Catcher = 4
- มี tag `forbidden_arcanus:boss_catcher_blacklisted` และ `quantum_catcher_blacklisted` (ตัวหลังรวม `#c:bosses` อยู่แล้ว)
- Dragon Scale ดรอปจาก Ender Dragon และกล่อง End City เท่านั้น (ของเราคือ Act 7)
- worldgen: Arcane Crystal Ore, Rune Ore, Stella Arcanum, Darkstone, Runic Stone, ต้น Edelwood และ Aurum, Yellow Orchid

## มอดที่จะเพิ่ม (Modrinth, NeoForge 1.21.1, side both)

| มอด | slug | version id | เวอร์ชัน | หมายเหตุ |
|---|---|---|---|---|
| Forbidden and Arcanus | forbidden-arcanus | fNjxgZPH | 2.6.1 | All Rights Reserved: ลิงก์จาก Modrinth ได้ ห้ามแนบ jar |
| Valhelsia Core | valhelsia-core | cttRekq9 | 1.1.4 | library ที่ทั้งสองมอดบังคับ ยังไม่มีในแพ็ก |
| Valhelsia Furniture | valhelsia-furniture | SZm6bDvf | 1.1.1 | เฟอร์นิเจอร์ยุคกลาง (Sacottish 2026-12-21 "ใส่แผนไว้ก่อน") ใช้ Valhelsia Core ตัวเดียวกัน |

## การผูกกับ Act

| ระดับ Forge | เปิดเมื่อ | ของที่ได้ในระดับนี้ |
|---|---|---|
| 1 | คราฟต์ได้เลย (ต้องหา Arcane Crystal) | prism พื้นฐาน, Ferrognetic Mixture, เก็บเลือด วิญญาณ XP |
| 2 | ผ่าน Act 3 | Terrastomp Prism (Draco Arcanus ย้ายไประดับ 4 ดู T3) |
| 3 | ผ่าน Act 4 | Sea และ Whirlwind Prism |
| 4 | ผ่าน Act 6 | Eternal Stella, Soul Binding Crystal (Soulbound), Draco Arcanus |
| 5 | ผ่าน Act 7 | Tyr |

วิธีล็อก: แก้ ritual `upgrade_tier_2` ถึง `upgrade_tier_5` ให้ต้องใช้ของดรอปจากบอสตัวจบของ Act นั้นเพิ่ม 1 ชิ้น
(ไม่เพิ่มไอเทมใหม่ ไม่ต้องมีสคริปต์) รายชื่อไอเทมบอสเลือกตอน build จาก `tools/boss_table.py` และต้องผ่าน `gen_selfcheck.py`

## Tasks

- [ ] T1: เพิ่ม 3 แถวใน `mods.csv` และ `tools/mod_info.tsv` (ชื่อ ผู้ทำ คำอธิบายไทย)
- [ ] T2: override ritual `upgrade_tier_2..5` ใน `pack/kubejs/data/forbidden_arcanus/forbidden_arcanus/hephaestus_forge/ritual/` ให้ใช้ของดรอปบอสจบ Act 3, 4, 6, 7
- [ ] T3: override ritual ของแรง: `eternal_stella` และ `draco_arcanus_*` ย้ายไป `forge_tier` 4, `tyr_*` ย้ายไป 5 (ถ้า Q2 ตอบให้ Draco มาเร็วกว่า ให้เปลี่ยนแหล่ง Dragon Scale แทน)
- [ ] T4: tag `forbidden_arcanus:boss_catcher_blacklisted` ใส่บอสทุกตัวใน `DF_BOSS_DATA` (generate จาก `tools/gen_quests.py` พร้อมไฟล์บอสอื่น) และตรวจว่า `quantum_catcher_blacklisted` ครอบบอสเราครบ
- [ ] T5: เควส 8 ข้อในบท "Magic and Spells" (`tools/quest_chapters_new.py`): Arcane Crystal, Hephaestus Forge, เติมเชื้อเพลิง 4 ชนิด, Forge ระดับ 2 ถึง 5 (ข้อละระดับ บอก Act ที่ต้องผ่าน), Eternal Stella พร้อมข้อความไทยใน `tools/quest_text_th.py`
- [ ] T6: รางวัลเควสบอสจบ Act 6 เพิ่ม Eternal Stella 1 ชิ้น (ตาม Q3)
- [ ] T7: ปรับการเกิดของ Lost Soul ถ้าทดสอบแล้วรก (biome modifier override) ไม่ทำถ้าค่าเดิมพอดี
- [ ] T8: รัน `scripts/sync-mods.sh` (หรือให้ CI รัน), `python3 tools/gen_modlist.py`, `python3 tools/gen_quests.py`, `python3 tools/gen_selfcheck.py`
- [ ] T9: bump `version` ใน `pack/pack.toml` เป็น 0.20.0
- [ ] T10: เพิ่มบรรทัดใน `ci/client-test.txt` (มอดมีฝั่ง client)
- [ ] T11: รัน `tools/agent_check.sh` ให้ผ่าน

## ไฟล์ที่จะแตะ

- `mods.csv`, `tools/mod_info.tsv` — เพิ่ม 3 แถว
- `pack/kubejs/data/forbidden_arcanus/forbidden_arcanus/hephaestus_forge/ritual/*.json` — ไฟล์ใหม่ ประมาณ 13 ไฟล์ (upgrade 4, eternal_stella 1, draco 4, tyr 4)
- `pack/kubejs/data/forbidden_arcanus/tags/entity_type/boss_catcher_blacklisted.json` — generated
- `tools/gen_quests.py` — เขียนไฟล์ tag จากตารางบอส, รางวัล Act 6
- `tools/quest_chapters_new.py`, `tools/quest_text_th.py`, `tools/quest_text_en.py` — เควส 8 ข้อ
- generated: `pack/config/ftbquests/quests/**`, `pack/kubejs/server_scripts/dragonfall_selfcheck.js`, `docs/MODLIST.md`, `pack/mods/*.pw.toml`, `pack/index.toml`
- `pack/pack.toml` (version), `ci/client-test.txt`
- `docs/THEME.md` — เพิ่มย่อหน้าสั้นเรื่องสาย Forge

ไม่แตะ: `scripts/**`, `.github/workflows/**`, `server/**`, `compat/**`, สคริปต์ skill tree และ boss scaling

## กระทบโลก/เซิร์ฟเวอร์เดิม

- เพิ่ม worldgen: แร่ หิน และต้นไม้ของมอดเกิดเฉพาะ chunk ที่สร้างใหม่ โลกเดิมยังเปิดได้ แต่พื้นที่ที่สำรวจแล้วจะไม่มีของ
- v0.19.12 ถูกส่งเข้าเซิร์ฟเวอร์จริงแล้ว ถ้ามีคนเริ่มโลกบนเซิร์ฟเวอร์ ต้องแจ้งก่อน push เข้า `main`
- ไม่ลบมอด ไม่เปลี่ยน loader

## ความเสี่ยง

- R1: ยังไม่เคยบูตมอดนี้ร่วมกับมอด 286 ตัวของเรา อาจชน mixin หรือ worldgen กับมอดอื่น ต้องให้ CI smoke test และ client test ยืนยัน
- R2: ค่าเกราะของ Draco Arcanus และ Tyr ยังไม่ได้เทียบกับตารางขั้นของบอส ถ้าแรงเกินต้องปรับด้วย KubeJS startup script (เพิ่มเป็น task ตอน build หลังเห็นค่าในเกม ไม่อยู่ในแผนนี้)
- R3: Eternal Stella ทำให้ของไม่พังถาวร ลดความหมายของระบบซ่อมและตลาด จึงวางไว้หลัง Act 6
- R4: Soulbound อาจซ้ำหรือชนกับระบบเก็บของตอนตายของมอดอื่นในแพ็ก ต้องตรวจในเกม
- R5: Lost Soul เกิดเพิ่มในโลกปกติ อาจกวนฟาร์มหรือเมือง MineColonies
- R6: Blacksmith Gavel มีโอกาส 30% ได้แร่สองเท่า กระทบเศรษฐกิจเหรียญเล็กน้อย
- R7: Valhelsia Furniture ยังไม่ได้เปิดดูในเกม ต้องตรวจว่าเฟอร์นิเจอร์ใช้ไม้ของมอดอื่นได้แค่ไหน และไม่ชนกับ Create: Interiors (ที่นั่ง)

## คำถาม Q (คนต้องตอบก่อน approved)

- Q1: วิธีล็อกระดับ Forge: (ก) ใช้ของดรอปบอสจบ Act เป็นวัตถุดิบ ritual [แนะนำ ไม่มีไอเทมใหม่] หรือ (ข) ทำไอเทม "ตรา Act" ใหม่ให้เป็นรางวัลเควสจบ Act
- Q2: เกราะ Draco Arcanus: (ก) คงค่าเดิม Dragon Scale มาจาก Ender Dragon และกล่อง End City เท่านั้น ชุดนี้จึงได้จริงตอน Act 7 หรือ (ข) ให้มังกร Ice and Fire ดรอป Dragon Scale ด้วย เพื่อให้สายล่ามังกรได้ชุดนี้หลัง Act 6 [แนะนำ ข เข้ากับธีมมังกรของแพ็ก]
- Q3: Eternal Stella: (ก) คราฟต์ได้ที่ Forge ระดับ 4 และแจก 1 ชิ้นเป็นรางวัลจบ Act 6 [แนะนำ] (ข) ปิดสูตร ได้จากรางวัลเควสอย่างเดียว (ค) ขายในตลาดด้วยเหรียญ
- Q4: Quantum Catcher และ Boss Catcher: (ก) เปิดไว้แต่ใช้กับบอสไม่ได้ด้วย tag [แนะนำ ยังใช้ย้ายสัตว์และชาวบ้านได้] หรือ (ข) ปิดสูตรทั้งสองตัว
- Q5: ผูก Lost Soul กับเผ่า Necromancer และ Darkness (นับการเก็บวิญญาณเป็น XP หน้าเผ่า) ในแผนนี้เลย หรือแยกเป็นแผนต่อไป [แนะนำ แยก เพราะต้องแก้สคริปต์ skill tree ที่เพิ่งทดสอบผ่าน]
- Q6: อนุมัติเพิ่มมอดที่มี worldgen (scope อ่อนไหว) และยืนยันว่ายังไม่มีโลกจริงบนเซิร์ฟเวอร์ที่ต้องรักษา

## บันทึก build (จะเพิ่มตอน /build)
