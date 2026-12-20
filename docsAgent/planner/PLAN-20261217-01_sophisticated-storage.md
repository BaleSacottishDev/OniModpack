# PLAN-20261217-01 — เพิ่มมอดกล่องเก็บของ Sophisticated Storage

สถานะ: built
วันที่: 2026-12-13
ผู้ขอ: Sacottish
branch: `claude/project-thread-nff09x` (แยกจาก `dev/sacottish` 0.14.0-kingdoms.23, PR เข้า `dev/sacottish`)
เวอร์ชันเป้าหมาย: 0.14.0-kingdoms.38 (ผู้ใช้สั่ง 2026-12-17 ให้รวมกับ kingdoms addon เพื่อทดสอบในเวอร์ชันเดียว: merge `claude/project-thread-517jou` (PR #27, kingdoms.37) เข้ามา)

## เป้าหมาย

ผู้เล่นอยากได้ "กล่องใหญ่ที่เชื่อมหลายกล่องเข้าด้วยกันได้"

เลือก **Sophisticated Storage** (P3pp3rF1y, ผู้ทำเดียวกับ Sophisticated Backpacks ที่อยู่ในแพ็กแล้ว):
- หีบ/ถัง/shulker อัปเกรดระดับได้ (ทองแดง → เหล็ก → ทอง → เพชร → เนเธอไรต์) ช่องเยอะสุด ~180 ช่อง และมี stack upgrade เก็บได้มากกว่า 64 ต่อช่อง
- **Storage Controller + Storage Link**: เชื่อมหีบหลายใบเป็นเครือข่ายเดียว เปิดจากจุดเดียว ใส่ของเข้าแล้วกระจายเองตามของที่มีอยู่
- อัปเกรดแบบเดียวกับกระเป๋า (pickup, filter, compacting, void, smelting ฯลฯ) ผู้เล่นคุ้นอยู่แล้ว
- ใช้ Sophisticated Core ตัวเดิม ไม่ต้องอัปเดตไลบรารี

เพิ่ม **Sophisticated Storage Create Integration** ด้วย เพื่อให้หีบ Sophisticated ขึ้นเรือเหาะ/contraption ของ Create ได้ (แพ็กมี Create + Create Aeronautics และมี integration ของ Backpacks อยู่แล้ว)

### ตัวเลือกที่ดูแล้วไม่เลือก

| มอด | เหตุผล |
|---|---|
| Tom's Simple Storage | ดีสำหรับ terminal ค้นหาของ แต่ไม่ได้ทำกล่องใหญ่ ต้องใช้หีบเดิม |
| Storage Drawers | ลิ้นชักเก็บของชนิดเดียวต่อช่อง ไม่ใช่หีบใหญ่ |
| Iron Chests | หีบใหญ่ แต่เชื่อมกันไม่ได้ |
| Refined Storage / AE2 | ระบบดิจิทัลใหญ่ ซับซ้อนเกินที่ขอ และหลุดธีมยุคกลาง |

## Tasks

- [x] T1: เพิ่ม 2 แถวใน `mods.csv`
  - `modrinth,sophisticated-storage,hMlaZH8f,Nvhhh8x5,both,gameplay,1.21.1-1.6.24.2256` (เวอร์ชันล่าสุดที่รับ Sophisticated Core `[1.5.44,)` ตรงกับตัวในแพ็ก; ตั้งแต่ 1.6.27 ต้อง core 1.5.45+)
  - `modrinth,sophisticated-storage-create-integration,MJ0hdevs,5zj70a5y,both,create-addon,1.21.1-0.1.25.260` (ต้อง storage `[1.6.23,)`, Create `[6.0.7,)`; แพ็กมี Create 6.0.10)
- [x] T2: เพิ่ม 2 แถวใน `tools/mod_info.tsv` (ชื่อ ผู้ทำ คำอธิบายไทย)
- [x] T3: รัน `scripts/sync-mods.sh` (สร้าง `.pw.toml`, `gen_selfcheck.py`), `python3 tools/gen_modlist.py`, `(cd pack && packwiz refresh)`
- [x] T4: bump `version` ใน `pack/pack.toml` เป็น 0.14.0-kingdoms.38
- [x] T5: เพิ่มบรรทัดใน `ci/client-test.txt` (มอดมี render ฝั่ง client)
- [x] T6: รัน `tools/agent_check.sh` ให้ผ่าน

## ไฟล์ที่จะแตะ

- `mods.csv`, `tools/mod_info.tsv`, `pack/pack.toml` (version เท่านั้น), `ci/client-test.txt`
- generated: `pack/mods/sophisticated-storage*.pw.toml`, `pack/index.toml`, `docs/MODLIST.md`, `pack/kubejs/server_scripts/dragonfall_selfcheck.js` (ถ้า generator เปลี่ยน)
- `docsAgent/STATE.md`, แผนนี้

## กระทบโลก/เซิร์ฟเวอร์เดิม

- เพิ่มมอดอย่างเดียว ไม่มี worldgen ไม่ลบมอด โลกเดิมใช้ต่อได้
- ผู้เล่นต้องอัปเดต client เวอร์ชันเดียวกับเซิร์ฟเวอร์ พร้อมเซิร์ฟเวอร์ (มอด both)

## ความเสี่ยง

- R1: License บน Modrinth เป็น All Rights Reserved เหมือน Sophisticated Backpacks ที่อยู่ในแพ็กแล้ว packwiz/.mrpack ดาวน์โหลดจาก CDN ของ Modrinth ไม่ได้แจกจ่าย jar เอง และบน CurseForge มอดนี้อนุญาตให้ใช้ในแพ็ก (ค่าเริ่มต้นของ CurseForge) ส่วน CurseForge zip จะลิงก์มอดตาม PR #25
- R2: ไม่ได้ใช้เวอร์ชันล่าสุด (1.6.28) เพื่อไม่ต้องอัปเดต Sophisticated Core/Backpacks พร้อมกัน ถ้าต้องการล่าสุดค่อยอัปทั้งตระกูลในแผนแยก
- R3: เปิด JEI/สูตรใน Storage Controller ต้องตรวจในเกม (agent เปิดเกมไม่ได้)

## คำถาม Q (คนต้องตอบก่อน approved)

- Q1: เลือก Sophisticated Storage + Create Integration ตามนี้ไหม
- Q2: version 0.12.7 (ถ้า PR #25 ไม่ merge ก่อน อาจเลื่อนเป็น 0.12.6)

## บันทึก build (จะเพิ่มตอน /build)

- 2026-12-13: ผู้ใช้กดอนุมัติแล้วสั่งพักไว้ก่อน (กลัวกระทบคนที่กำลังเล่น)
- 2026-12-17: ผู้ใช้ยืนยันให้เพิ่มเข้า `dev/sacottish` (status `approved` → `built`); ย้าย branch มาฐาน `dev/sacottish`
- เพิ่ม 2 แถวใน `mods.csv` + `tools/mod_info.tsv`, รัน `scripts/sync-mods.sh`, `gen_modlist.py`, `packwiz refresh`, เพิ่มบรรทัดใน `ci/client-test.txt`
- ตรวจ jar: storage 1.6.24 ต้อง sophisticatedcore `[1.5.44,)` (แพ็กมี 1.5.44), create integration 0.1.25 ต้อง sophisticatedstorage `[1.6.23,)` และ create `[6.0.7,)` (แพ็กมี 6.0.10)
- `tools/agent_check.sh origin/dev/sacottish` ผ่าน
- ยังต้องตรวจในเกม: คราฟหีบ/อัปเกรด, Storage Controller + Link เปิดดูของรวมได้, หีบขึ้น contraption ของ Create
- 2026-12-17: ผู้ใช้สั่งรวมเข้าเวอร์ชันเดียวกับ kingdoms addon: merge `origin/claude/project-thread-517jou` (kingdoms.37), version → 0.14.0-kingdoms.38
- 2026-12-17: เปลี่ยน ID จาก PLAN-20261213-03 เป็น PLAN-20261217-01 (ID ชนกับแผนถนนเข้าตึกบน branch kingdoms)
