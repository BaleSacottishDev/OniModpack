# PLAN-20261210-06 — ต้นไม้สกิลของ Class (22 ต้นเล็ก)

สถานะ: draft
วันที่: 2026-12-10
ผู้ขอ: Sacottish
เวอร์ชันเป้าหมาย: 0.12.x หรือ 0.13.0 (ตัดสินหลัง PLAN-20261210-05 ออก)
ขึ้นกับ: PLAN-20261210-05 (ระบบ Blessing, สคริปต์ sync Pufferfish, เอา Default Skill Trees ออก) ต้อง `done` ก่อนเริ่ม build

## เป้าหมาย

ทุก class ของ Neo Origins (22 class รวม Farmer/Rancher ที่ PLAN-05 เปิด) มีต้นไม้สกิลเล็กของตัวเอง ปลดอัตโนมัติตาม class ที่ผู้เล่นได้ ผู้เล่นทุกคนจึงมี 2 ต้น: ต้น class + ต้นพร

## รูปแบบต้นไม้ (ต่อ class ~8 ช่อง)

- **พรสวรรค์** 3–4 ช่อง: ขยายความสามารถเดิมของ class (Miner ขุดเร็วขึ้นอีก, Archer ลูกธนูเร็วขึ้น, Rogue stealth ดีขึ้น)
- **แก้จุดอ่อน** 1–2 ช่อง: ลดข้อเสีย (Berserker หิวช้าลง, Titan เดินช้าน้อยลง, Berserker เกราะติดลบน้อยลง)
- **ช่องปลาย** 1 ช่อง: ความสามารถเด่นของ class
- XP มาจากกิจกรรมของ class (Miner ขุด, Cook ทำอาหาร, Warrior ฆ่ามอน, Merchant ค้าขาย ฯลฯ)
- **Nitwit**: ต้นใหญ่กว่า (~14 ช่อง) ค่าทั่วไปเลือกได้อิสระ ชดเชยที่ไม่มีความสามารถติดตัวและไม่มีพรสายตรง

## Tasks

- [ ] T1: ต้นไม้ 22 ต้นใน `pack/kubejs/data/dragonfall/puffish_skills/categories/class_<ชื่อ>/` + เพิ่มใน `config.json`
- [ ] T2: ขยาย `dragonfall_blessings.js` ให้ sync ต้น class (unlock ต้นของ class ปัจจุบัน, lock+erase เมื่อเปลี่ยน class)
- [ ] T3: generator / selfcheck / version / client-test / docs ตามแบบ PLAN-05
- [ ] T4: `tools/agent_check.sh` ผ่าน

## ความเสี่ยง

- R1: ค่าบางอย่างที่อยากขยาย (เช่น ระยะเวลาก่อนล่องหนของ Rogue, ผลผลิต Farmer) เป็นค่าภายในของ power ใน Neo Origins ไม่ใช่ attribute อาจต้องใช้ KubeJS หรือทำเป็น power เพิ่มของ datapack
- R2: ค่าที่ซ้อนกับต้นพรต้องคุมเพดานรวม

## คำถาม Q

- Q1: รายละเอียดต่อ class จะร่างให้ดูเป็นตารางก่อน build (หลัง PLAN-05 ผ่านทดสอบ)

## บันทึก build (จะเพิ่มตอน /build)
