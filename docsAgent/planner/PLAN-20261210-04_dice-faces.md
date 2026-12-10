# PLAN-20261210-04 — ลูกเต๋ามีหน้าเท่าจำนวนจริง (Origin D56, Class D22 เปิดทุกคลาส)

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

"ทำให้การสุ่มมีโอกาสกันทุก class ไม่ควรปิด class ไหน" → เปิด Farmer กับ Rancher ให้เลือกและสุ่มได้ ลูกเต๋า Class เป็น D22
- Neo Origins ซ่อน `class_farmer`/`class_rancher` เพราะอยู่ในชุด CLASSIC_ONLY ที่ hard-code (config เปิดไม่ได้) แต่ toggle นี้ "ไม่กระทบ origin จาก datapack"
- วิธี: เพิ่ม datapack `dragonfall:class_farmer` และ `dragonfall:class_rancher` (คัดลอก JSON ของ Neo Origins 2.2.44 ใช้ power และชื่อ/คำอธิบาย lang key เดิม) แล้วเพิ่มเข้า layer `neoorigins:class` ผ่าน `pack/kubejs/data/dragonfall/origins/origin_layers/class.json` แบบเดียวกับ vampire_hunter
- ผล: หน้าเลือกคลาสและลูกเต๋าเห็น 22 คลาสเท่ากัน สุ่มได้โอกาส 1/22 เท่ากัน

## Tasks

- [ ] T0: เพิ่ม `pack/kubejs/data/dragonfall/origins/origins/class_farmer.json`, `class_rancher.json` และ `pack/kubejs/data/dragonfall/origins/origin_layers/class.json`; ใส่ทั้งสองคลาสในตาราง/ส่วนที่อ้างคลาสถ้ามี (เช่น gen_selfcheck)

- [ ] T1: `DiceMesh.of(int sides)` ใช้กับทั้งลูกเต๋า Origin และ Class: สร้าง convex hull จากจุดบนทรงกลม n = (sides+4)/2 จุด ได้ 2n−4 = sides หน้า (sides คู่) ถ้า sides คี่ ใช้ sides+1 หน้าแล้วหน้าที่เกินแสดงเลขซ้ำแบบวน; คำนวณ hull ครั้งเดียวต่อจำนวนหน้า (cache) ไม่ใช่ทุกเฟรม; ขนาดตัวเลขบนหน้าปรับตามจำนวนหน้า แทนเงื่อนไข `faces.length==54`
- [ ] T2: `FateScreen`: สร้าง originMesh ตาม `state.originCount()` เมื่อได้ผลจากเซิร์ฟเวอร์ และ classMesh ตาม `state.classCount()` (ก่อนทอยใช้ค่าเริ่มต้น 56 / 22); ให้ตัวเลขบนหน้าเรียง 1..sides ครบทุกหน้า โดยหน้าหน้าสุดเป็นผลที่ทอยได้
- [ ] T3: `compat/character-dice/README.md` และ `docsAgent/tester/PLAN-20261210-02_TEST.md`: แก้ 59 → 56 Origins (มังกร 3 ตัวต้องใช้ Dragon Survival) และ 20 → 22 Classes
- [ ] T4: companion version 1.2.1 → 1.2.2 (`neoforge.mods.toml`) และ bump `pack/pack.toml` เป็น 0.11.5
- [ ] T5: เพิ่มบรรทัดใน `ci/client-test.txt` (แตะมอดฝั่ง client)
- [ ] T6: `tools/agent_check.sh` ผ่าน; CI `character-dice-build.yml` build jar ใหม่

## ไฟล์ที่จะแตะ

- `compat/character-dice/src/main/java/dev/dragonfall/dice/DiceMesh.java`, `FateScreen.java`
- `compat/character-dice/src/main/resources/META-INF/neoforge.mods.toml`, `compat/character-dice/README.md`
- `pack/pack.toml`, `ci/client-test.txt`, jar ใน `pack/mods/` (CI build ให้)
- `docsAgent/tester/PLAN-20261210-02_TEST.md`
- `pack/kubejs/data/dragonfall/origins/origins/class_farmer.json`, `class_rancher.json`, `origin_layers/class.json` (ใหม่)

## กระทบโลก/เซิร์ฟเวอร์เดิม

- ลูกเต๋า: เปลี่ยนแค่การวาดฝั่ง client
- คลาสใหม่ 2 ตัว: ผู้เล่นที่เลือกคลาสไปแล้วไม่เปลี่ยน ผู้เล่นใหม่มีตัวเลือกเพิ่ม ถ้าภายหลังลบ datapack ออก คนที่ถือคลาสนี้ต้อง reset

## ความเสี่ยง

- R0: power `classic_*` อาจตั้งใจให้ใช้ในโหมด classic เท่านั้น ต้องเช็กในเกมว่า Farmer/Rancher ได้พลังจริง (Bountiful Harvest, Twin Births)

- R1: hull 56 หน้าตัวเลขจะเล็กลงเล็กน้อย ต้องดูในเกมว่ายังอ่านออก
- R2: แตะ `compat/**` (scope อ่อนไหว) แต่เป็นโค้ดของแพ็กเอง ไม่แตะ build/publish

## คำถาม Q (คนต้องตอบก่อน approved)

- Q1: อนุมัติแผนนี้ทั้งหมด (D56 + เปิด Farmer/Rancher เป็น D22) ไหม

## บันทึก build (จะเพิ่มตอน /build)
