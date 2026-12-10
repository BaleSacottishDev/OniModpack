# PLAN-20261210-04 — ลูกเต๋ามีหน้าเท่าจำนวนจริง (Origin D56, Class ตามจำนวนคลาสจริง)

สถานะ: draft
วันที่: 2026-12-10
ผู้ขอ: Sacottish
เวอร์ชันเป้าหมาย: 0.11.5 (ปัจจุบัน 0.11.4, patch เพราะแก้หน้าตาลูกเต๋าใน companion mod) companion 1.2.1 → 1.2.2

## สิ่งที่ตรวจพบ (2026-12-10)

- เผ่าที่เลือกได้จริง = 56: layer `neoorigins:origin` มี 58 รายการ (Neo Origins 2.2.44) แต่ Cave/Forest/Sea Dragon มี `"required_mods": ["dragonsurvival"]` ซึ่งแพ็กไม่มี (ผู้ใช้เลือกไม่เพิ่ม) + `dragonfall:vampire_hunter` = 56
- คลาส = 20: layer `neoorigins:class` มี 22 แต่ `class_farmer`, `class_rancher` เป็น classic-only (ซ่อนเมื่อ `classic_mode=false`) ลูกเต๋า Class เป็น D20 (icosahedron) ตรงพอดี
- ผลสุ่มยุติธรรมอยู่แล้ว: `DiceServer.pool()` ใช้ตัวกรองเดียวกับหน้าเลือก แล้วสุ่ม `nextInt(origins.size())` ครบทั้ง 56 และป้ายขึ้น "Origin · D56"
- **ปัญหา:** รูปทรง 3D ของลูกเต๋า Origin ถูก hard-code เป็น 54 หน้า (`DiceMesh.origin()`, เหลือจากเพดาน 54 เดิม) จึงมีแค่ 54 หน้าทั้งที่ป้ายบอก D56 ตัวเลขบนหน้าเลื่อนวนตามผล (หน้าหน้าสุดเป็นเลขที่ทอยได้เสมอ) แต่มี 2 เลขที่ไม่อยู่บนลูกเต๋าในแต่ละครั้ง

## เพิ่มจากผู้ขอ (2026-12-10)

ผู้ขอต้องการให้ทุกคลาสสุ่มได้เท่ากัน (รวม Farmer, Rancher = 22 คลาส) งานเปิดคลาสทำในอีก thread (skill tree) แผนนี้แค่ทำให้ลูกเต๋า Class มีหน้าตามจำนวนจริงจากเซิร์ฟเวอร์ (20 ตอนนี้, 22 เมื่อเปิดแล้ว)
- หมายเหตุสำหรับงานเปิดคลาส: ใน Neo Origins 2.2.44 `isBuiltInDisabled` คืน `CLASSIC_ONLY.contains(id)` เมื่อ classic_mode=false โดยไม่ดู toggle ใน content.toml ดังนั้นแก้ config อย่างเดียวเปิด Farmer/Rancher ไม่ได้ ต้องใช้ datapack copy (toggle ไม่กระทบ datapack origin) หรือ mixin

## Tasks


- [ ] T1: `DiceMesh.of(int sides)` ใช้กับทั้งลูกเต๋า Origin และ Class: สร้าง convex hull จากจุดบนทรงกลม n = (sides+4)/2 จุด ได้ 2n−4 = sides หน้า (sides คู่) ถ้า sides คี่ ใช้ sides+1 หน้าแล้วหน้าที่เกินแสดงเลขซ้ำแบบวน; คำนวณ hull ครั้งเดียวต่อจำนวนหน้า (cache) ไม่ใช่ทุกเฟรม; ขนาดตัวเลขบนหน้าปรับตามจำนวนหน้า แทนเงื่อนไข `faces.length==54`
- [ ] T2: `FateScreen`: สร้าง originMesh ตาม `state.originCount()` เมื่อได้ผลจากเซิร์ฟเวอร์ และ classMesh ตาม `state.classCount()` (ก่อนทอยใช้ค่าเริ่มต้น 56 / 22); ให้ตัวเลขบนหน้าเรียง 1..sides ครบทุกหน้า โดยหน้าหน้าสุดเป็นผลที่ทอยได้
- [ ] T3: `compat/character-dice/README.md` และ `docsAgent/tester/PLAN-20261210-02_TEST.md`: แก้ 59 → 56 Origins (มังกร 3 ตัวต้องใช้ Dragon Survival) และเขียน Classes ตามจำนวนจริงจากเซิร์ฟเวอร์
- [ ] T4: companion version 1.2.1 → 1.2.2 (`neoforge.mods.toml`) และ bump `pack/pack.toml` เป็น 0.11.5
- [ ] T5: เพิ่มบรรทัดใน `ci/client-test.txt` (แตะมอดฝั่ง client)
- [ ] T6: `tools/agent_check.sh` ผ่าน; CI `character-dice-build.yml` build jar ใหม่

## ไฟล์ที่จะแตะ

- `compat/character-dice/src/main/java/dev/dragonfall/dice/DiceMesh.java`, `FateScreen.java`
- `compat/character-dice/src/main/resources/META-INF/neoforge.mods.toml`, `compat/character-dice/README.md`
- `pack/pack.toml`, `ci/client-test.txt`, jar ใน `pack/mods/` (CI build ให้)
- `docsAgent/tester/PLAN-20261210-02_TEST.md`

## กระทบโลก/เซิร์ฟเวอร์เดิม

- ลูกเต๋า: เปลี่ยนแค่การวาดฝั่ง client

## ความเสี่ยง

- R0: ต้องทดสอบรวมกับงานเปิดคลาสของอีก thread ว่าลูกเต๋า Class ขึ้น D22

- R1: hull 56 หน้าตัวเลขจะเล็กลงเล็กน้อย ต้องดูในเกมว่ายังอ่านออก
- R2: แตะ `compat/**` (scope อ่อนไหว) แต่เป็นโค้ดของแพ็กเอง ไม่แตะ build/publish

## คำถาม Q (คนต้องตอบก่อน approved)

- Q1: อนุมัติแผนนี้ไหม (ลูกเต๋าทั้งสองลูกมีหน้าตามจำนวนจริง: Origin D56, Class D20 ตอนนี้ / D22 หลังเปิดคลาส)

## บันทึก build (จะเพิ่มตอน /build)
