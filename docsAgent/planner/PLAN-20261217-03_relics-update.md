# PLAN-20261217-03 — อัปเดต Relics 0.10 → 0.12 + เพิ่ม Reliquified Iron's Spells (ประเมินผลกระทบ)

สถานะ: testing (built as 0.14.0-kingdoms.45 on 2026-12-18, plus boss coin fix)
วันที่: 2026-12-17
ผู้ขอ: Sacottish (Q1 ของ PLAN-20261217-02: "ทำแยก และประเมินผลกระทบ")
เวอร์ชันเป้าหมาย: pre-release `0.14.0-mods.2` บน branch เดียวกับ PLAN-20261217-02 (build หลัง -01 ผ่านเทสต์) ไม่เข้าเซิร์ฟเวอร์จนกว่า merge เข้า main

## เป้าหมาย

เพิ่ม Reliquified Iron's Spells 'n Spellbooks 0.2.8 (relic เวท มีใน Ambient Odyssey) ซึ่งต้องใช้ Relics ≥ 0.12.3 จึงต้องอัปเดต Relics จาก 0.10.7.8 (release, 2026-02) เป็น 0.12.14 (beta, 2026-12-14)

## ประเมินผลกระทบ (ตรวจ 2026-12-17)

| เรื่อง | ผล |
|---|---|
| มอดอื่นที่พึ่ง Relics | ไม่มี (เช็ก dependency ของทุกมอด Modrinth ในแพ็ก) มีแค่ Reliquified ที่จะเพิ่ม |
| สคริปต์/เควส/config ของแพ็ก | ไม่มีการอ้าง `relics:` ใน `pack/kubejs`, `pack/config`, `tools/gen_quests.py`, `tools/boss_guide.py` |
| Library | Relics 0.12.14 ต้องการ octolib ≥ 0.6.3.3 (`shatterbyte-lib` เรามี 0.6.3.3 พอดี) และ curios ≥ 9.3.1 (มี 9.6.1) ไม่ต้องเพิ่ม/อัปเดต lib |
| Reliquified 0.2.8 | ต้องการ relics ≥ 0.12.3, octolib ≥ 0.5.0.1, curios ≥ 9.3.1 ครบหลังอัปเดต |
| สถานะ beta | สาย 0.12 ทั้งหมดเป็น beta (0.12.3-0.12.14, พ.ค.-ธ.ค. 2026) ไม่มี release ของ 0.12 |
| โลกเดิม | Relics เปลี่ยน major (0.10 → 0.12): relic ที่ผู้เล่นถืออยู่อาจถูกรีเซ็ตเลเวล/ability หรือ stat เปลี่ยน ไอเท็มไม่หาย (id เดิม) แต่ต้องทดสอบกับโลกสำรอง ไม่มี worldgen ใหม่ (relic มาจาก loot table) |
| มีของใหม่ | relic ใหม่หลายชิ้น (เช่น Astral Satchel), ระบบ aura รอบไอคอน |

สรุป: ความเสี่ยงหลักคือ beta และข้อมูล relic ของผู้เล่นเดิม ไม่มีมอดอื่นพัง

## Tasks

- [ ] T1: `mods.csv`: `relics-mod` → version_id `S9OA78Jl` (0.12.14); เพิ่ม `reliquified-irons-spells-n-spellbooks` (NFDUFVtK / B2CG5Jxx / 0.2.8, both, magic-addon)
- [ ] T2: `tools/mod_info.tsv` เพิ่มแถว Reliquified
- [ ] T3: ลบ config เดิมของ Relics ใน `pack/config` ถ้ามี (ตอนนี้ไม่มี) ให้มอดสร้างใหม่
- [ ] T4: รัน `scripts/sync-mods.sh`, `gen_modlist.py`, `gen_selfcheck.py`, `packwiz refresh`
- [ ] T5: bump `version` เป็น `0.14.0-mods.2`
- [ ] T6: `ci/client-test.txt` ตอน push
- [ ] T7: `tools/agent_check.sh` ผ่าน

## ไฟล์ที่จะแตะ

- `mods.csv`, `tools/mod_info.tsv`
- `pack/mods/relics-mod.pw.toml`, `pack/mods/reliquified-*.pw.toml`, `pack/index.toml` (generated)
- `docs/MODLIST.md`, `pack/kubejs/server_scripts/dragonfall_selfcheck.js` (generated)
- `pack/pack.toml` (`version` เท่านั้น), `ci/client-test.txt`

## กระทบโลก/เซิร์ฟเวอร์เดิม

- **อัปเดตข้าม major (scope อ่อนไหว)**: relic ที่มีอยู่ในโลกอาจรีเซ็ตเลเวล ต้องแจ้งผู้เล่นก่อนเข้า main
- เซิร์ฟเวอร์สำรองโลกอัตโนมัติตอนอัปเดต (`start.sh` เก็บ 3 ชุด) ถ้าพังย้อนกลับได้

## ความเสี่ยง

- R1: Relics 0.12 เป็น beta อาจมีบั๊ก/crash
- R2: ข้อมูล relic ของผู้เล่นเดิมเปลี่ยน
- R3: ต้องเช็กในเกม: relic เดิมในกระเป๋า, relic ใหม่จาก loot, relic เวทของ Reliquified กับ ISS

## คำตอบจากคน (2026-12-17)

- Q1: ยอมรับอัปเดตข้าม major (beta) ตอนนี้ยังไม่มีเซิร์ฟเวอร์หรือผู้เล่นจริง มีแค่การทดสอบตามแพตช์ จึงไม่มี relic ของผู้เล่นเดิมให้กระทบ
- Q2: ทดสอบบน build ของ `dev/sacottish` (pre-release) ไม่ต้องใช้สำเนาโลกเซิร์ฟเวอร์

## คำถาม Q (ที่เหลือ)

- ไม่มี รออนุมัติแผน

## บันทึก build (จะเพิ่มตอน /build)

## เพิ่ม (2026-12-18, Sacottish อนุมัติผ่านการ์ด "แก้ในเวอร์ชันถัดไป")

- แก้ `pack/kubejs/server_scripts/dragonfall_coins.js` บรรทัด ~192: `entity.level.players()` ใช้ไม่ได้ใน Rhino (`players` เป็น field ไม่ใช่ method) ทำให้ฆ่าบอสแล้วไม่จ่ายเหรียญ เปลี่ยนเป็นวนผู้เล่นจาก `entity.server.players` แล้วกรองมิติเดียวกันและระยะ 48 บล็อก
- เจอจาก log ของ kingdoms.43 (`dragonfall_coins.js#192: Error in 'EntityEvents.death'`) ทดสอบ: ฆ่าบอสใน `DF_BOSS_COINS` แล้วได้เหรียญ Numismatics + ข้อความ Bounty paid
