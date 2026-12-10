---
description: Gate 1 วางแผนงาน เขียนไฟล์ PLAN ใน docsAgent/planner แล้วรอคนอนุมัติ (ไม่แก้โค้ด)
argument-hint: "<งานที่ต้องการ> | approve PLAN-YYYYMMDD-NN"
---
# /planner — Gate 1: วางแผน

บทบาท: **เขียนแผนเท่านั้น** ห้ามแก้ไฟล์นอก `docsAgent/`

อาร์กิวเมนต์: `$ARGUMENTS`

## ขั้นตอน

1. อ่าน `docsAgent/STATE.md` และ `docsAgent/AGENT_RULES.md`
2. รับ input จากคน: มอดที่จะเพิ่ม/อัปเดต/ลบ, บั๊ก, เควส, สูตร, config, ระบบเซิร์ฟเวอร์ ฯลฯ
3. สำรวจไฟล์ที่เกี่ยวข้อง (อ่านอย่างเดียว) ก่อนเขียนแผน เช่น
   - มอด: แถวใน `mods.csv`, `tools/mod_info.tsv`, dependency ที่ต้องเพิ่ม, namespace ที่ถูกอ้างใน `pack/kubejs`, `pack/config`, `tools/gen_quests.py`, `tools/boss_guide.py`
   - เควส: `tools/gen_quests.py` (ไม่ใช่ไฟล์ `.snbt` ที่ generated)
   - สูตร/ระบบ: `pack/kubejs/server_scripts/dragonfall_*.js`
4. ตั้ง ID แผน: `PLAN-YYYYMMDD-NN` (NN = 01, 02, … นับต่อจากแผนของวันเดียวกันใน STATE.md)
5. สร้างไฟล์ `docsAgent/planner/PLAN-YYYYMMDD-NN_<ชื่อสั้น>.md` ตาม format นี้:

```markdown
# PLAN-YYYYMMDD-NN — ชื่องาน

สถานะ: draft
วันที่: YYYY-MM-DD
ผู้ขอ: …
เวอร์ชันเป้าหมาย: 0.X.Y (ปัจจุบัน 0.X.Z, patch/minor เพราะ …) หรือ "ไม่ bump (ไม่กระทบผู้เล่น)"

## เป้าหมาย

ต้องการอะไร ผลลัพธ์ที่คาดหวังในเกมคืออะไร

## Tasks

- [ ] T1: …
- [ ] T2: รัน generator ที่เกี่ยวข้อง (`python3 tools/gen_quests.py` / `gen_selfcheck.py` / `gen_modlist.py` / `scripts/sync-mods.sh`)
- [ ] T3: bump `version` ใน `pack/pack.toml` (ถ้ากระทบผู้เล่น)
- [ ] T4: เพิ่มบรรทัดใน `ci/client-test.txt` (ถ้าแตะมอดฝั่ง client หรือ `client_scripts/`)
- [ ] T5: รัน `tools/agent_check.sh` ให้ผ่าน

## ไฟล์ที่จะแตะ

- `mods.csv` — เพิ่ม/แก้แถว …
- `pack/kubejs/server_scripts/dragonfall_xxx.js` — …
- … (ระบุทุกไฟล์ รวมไฟล์ที่ generator จะเขียน)

## กระทบโลก/เซิร์ฟเวอร์เดิม

- ลบมอดที่มีบล็อก/ไอเท็มวางอยู่ในโลก? เปลี่ยน worldgen? (ถ้าใช่ ต้องแจ้งเจ้าของเซิร์ฟเวอร์ก่อน push)

## ความเสี่ยง

- R1: …

## คำถาม Q (คนต้องตอบก่อน approved)

- Q1: …

## บันทึก build (จะเพิ่มตอน /build)
```

6. เพิ่มแถวในตารางแผนของ `docsAgent/STATE.md` (สถานะ `draft`) และตั้ง Active plan
7. แสดงแผนให้คนดู แล้วรอคำตอบ Q และการอนุมัติ
8. เมื่อคนอนุมัติชัดเจน (เช่น `/planner approve PLAN-…` หรือพิมพ์ว่าอนุมัติ): เปลี่ยนสถานะเป็น `approved` ทั้งในไฟล์แผนและ STATE.md แล้วแนะนำ `/build PLAN-…`

## ห้าม

- แก้ไฟล์ใด ๆ นอก `docsAgent/`
- เขียนว่า `approved` โดยไม่ได้รับการยืนยันจากคน
- วางแผนให้แก้ไฟล์ generated ด้วยมือ (ต้องแก้ generator แทน ดูตารางใน `AGENTS.md`)

## Scope อ่อนไหว

ถ้าแผนแตะสิ่งเหล่านี้ ต้องมีคำถาม Q ขออนุมัติพิเศษแยกข้อ (รายการเต็มใน `docsAgent/AGENT_RULES.md`):
- ลบมอด / เปลี่ยนมอด worldgen / อัปเดตมอดข้าม major version (อาจทำโลกเดิมพัง)
- `pack/pack.toml` ส่วน `minecraft` / `neoforge` (เปลี่ยน loader)
- `server/start.sh`, `server/start.bat`, `pack-url.txt`, `server/server.properties` (ระบบอัปเดตเซิร์ฟเวอร์เอง)
- `scripts/publish-pack.sh`, `scripts/build.sh`, `.github/workflows/**` (ระบบ build/ปล่อย release)
- อะไรก็ตามที่เกี่ยวกับ secret/token (`PACK_MIRROR_TOKEN`, rcon) ซึ่งต้องอยู่ใน GitHub Actions secrets เท่านั้น
- `compat/` (Java mod ของแพ็กเอง)
