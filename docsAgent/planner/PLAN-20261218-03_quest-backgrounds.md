# PLAN-20261218-03 — พื้นหลังสมุดเควสรายบทในสไตล์ของเรา

สถานะ: approved (Sacottish 2026-12-18 23:43 "อนุมัตแผน")
วันที่: 2026-12-18
ผู้ขอ: Sacottish ("พื้นหลังของเควส Raven's แต่ละบทค่อนข้างมีเอกลักษณ์ อยากนำส่วนนี้มาปรับใช้ทำในสไตล์ของเรา")
branch: build บน `claude/**` ที่แตกจาก branch ของ PR 29 (เควสสองภาษา) หรือจาก `dev/sacottish` หลัง PR 29 merge
เวอร์ชันเป้าหมาย: patch ถัดจากเลขล่าสุดของสาย 0.15.x ณ ตอน build (ต้องเช็กกับเธรดเควสก่อน)
อ้างอิง: [`docsAgent/context/STUDY-20261218_ravens-high-fantasy.md`](../context/STUDY-20261218_ravens-high-fantasy.md)

## Raven's ทำอย่างไร (ดูจากไฟล์ 0.4.4)

- ใช้มอด **Certain Questing Additions** (เรามีแล้วใน `mods.csv`) เปิด `shader_background: true`
- resource pack ของเขามี `assets/certain_questing_additions/chapter_shaders.json` จับคู่ id ของบท → shader และมี fragment shader (GLSL) บทละไฟล์ 190-360 บรรทัด วาดด้วยโค้ดล้วน ไม่มีรูปภาพ: บท 1 อักษรรูนของลิช, บท 2 เมฆ, บท 3 ลาวา, บท 4 ซากเครื่องจักรโบราณ, บท 5 ไฟกับน้ำแข็ง, บท 6 ความว่างเปล่ากับสายฟ้า
- shader รับค่า `time`, `scrollOffset`, `zoom`, `size` จึงขยับตามเวลาและเลื่อนแบบ parallax ตอนลากแผนที่เควส
- ไอคอนเควสบอสเป็นโมเดล 3 มิติของบอสหมุนได้ จากมอด FTB Quests Entity Vis (เราไม่มี)
- shader ของ Raven's เป็น ARR **ห้ามคัดลอก** เราเขียนใหม่เองทั้งหมด

## เป้าหมาย

เปิดสมุดเควสแล้วแต่ละ Act มีพื้นหลังเคลื่อนไหวของตัวเอง เห็นแล้วรู้ว่าอยู่ช่วงไหนของเรื่อง บทอื่นใช้พื้นหลังกลางของแพ็ก

| บท | ธีมพื้นหลัง (ร่าง) |
|---|---|
| Act 1 The Wanderer | แผนที่กระดาษเก่า เส้นทางและเข็มทิศ โทนน้ำตาลทอง |
| Act 2 Beasts of the Wild | หญ้าสะวันนาไหวและพายุหิมะจาง ๆ โทนเขียวอมส้ม |
| Act 3 The Deep Below | ถ้ำมืด ผลึกและ sculk เรืองแสงเป็นจังหวะ โทนน้ำเงินเข้ม |
| Act 4 Fire and Sky | ครึ่งบนเมฆ Aether ครึ่งล่างลาวา Nether |
| Act 5 The Dragon Hunt | เกล็ดมังกร ไฟ น้ำแข็ง สายฟ้า สลับสามสี |
| Act 6 The End of Days | ท้องฟ้า End ดาวและรอยแยก โทนม่วงดำ |
| สายสร้าง (อาณาจักร/เทคโนโลยี) | พิมพ์เขียว เส้นกริดและเฟือง โทนน้ำเงินขาว |
| บทอื่นทั้งหมด | พื้นหลังกลาง: หนังสีเข้มกับลายตรามังกรของแพ็ก |

## เปลี่ยนขอบเขต (Sacottish 2026-12-19 01:07)

ตัวภาพพื้นหลังและแอนิเมชันส่งต่อให้ yermirr แผนนี้เหลือเฉพาะ**ระบบ** ข้อมูลส่งต่อ ร่าง shader 20 แบบ ภาพตัวอย่าง และเครื่องมือดูตัวอย่างอยู่ที่ `docsAgent/context/quest-backgrounds/` (อ่าน `README.md`)

- T2 และ T4 เดิม (เขียน shader และภาพตัวอย่าง) ทำเป็นร่างแล้ว ส่งต่อให้ yermirr ไม่ใช่งานของแผนนี้อีก
- ระบบจะอ้างพื้นหลังด้วยชื่อคงที่ `dragonfall:act1` … `act6`, `build`, `default` yermirr วางไฟล์ชื่อนี้แล้วใช้ได้เลย
- คำถามเปิด Q4: ระหว่างรอภาพจาก yermirr จะให้ระบบใช้อะไร (ก) ร่างของ Claude เป็นตัวชั่วคราว หรือ (ข) พื้นหลังเดิมของมอดทุกบท
- ถ้า yermirr เลือกทำเป็นรูปภาพ (PNG จาก Figma) ต้องเพิ่มงานใส่ `images` ของบทใน `tools/gen_quests.py` ซึ่งเป็นงานของเธรดเควส

- อาจเปลี่ยน (2026-12-19): แผนร่างของเธรดเควส PLAN-20261218-05 (ยังไม่อนุมัติ) จะย้ายบท Dragon Hunt ออกจากสายหลักเป็นบทเสริม และเปลี่ยน The End of Days เป็น Act 5 ถ้าอนุมัติ ชื่อไฟล์พื้นหลังจะผูกกับเนื้อหาบท ไม่ใช่เลข Act: ภาพมังกรไปกับบท Dragon Hunt ภาพหลุมดำไปกับ The End of Days ฝั่งระบบจะแจ้งชื่อไฟล์สุดท้ายอีกครั้ง

## Tasks

- [ ] T1: `pack/config/certain_questing_additions/…` หรือ `pack/defaultconfigs/…` เปิด `shader_background: true` (ตรวจตำแหน่งไฟล์ config จริงของ CQA 1.2.1.1 ตอน build)
- [x] T2 (ส่งต่อ yermirr, มีร่างแล้ว): เขียน fragment shader 8 ไฟล์ + json ใน `pack/kubejs/assets/dragonfall/shaders/core/` (เขียนเอง ใช้ noise แบบ public domain)
- [ ] T3: `tools/gen_quests.py` เขียน `pack/kubejs/assets/certain_questing_additions/chapter_shaders.json` จาก id ของบท (`qid('chapter', file)` ตัวพิมพ์เล็ก) เพื่อไม่ต้องพิมพ์ id ด้วยมือ
- [x] T4 (ส่งต่อ yermirr, มีร่างแล้ว): ดูตัวอย่าง shader นอกเกมด้วย WebGL ในเบราว์เซอร์ headless แล้วส่งภาพให้คนเลือกก่อนใส่แพ็ก
- [ ] T4b: ไอคอนบอส 3 มิติ: เพิ่มแถว `ftb-quests-entity-visualization` ใน `mods.csv` และ `tools/mod_info.tsv`, รัน `scripts/sync-mods.sh` และ `python3 tools/gen_modlist.py`; การใส่ไอคอนให้เควสฆ่าบอสใน `tools/gen_quests.py` ย้ายไปอยู่ใน PLAN-20261218-04 (เธรดเควส) รูปแบบคือฟิลด์ `entity_vis_use_as_quest_icon: true` บน task แบบ kill; ตั้งค่า `pack/config/ftbquestsentityvis/` ถ้าต้องต่างจากค่าเริ่มต้น
- [ ] T5: `(cd pack && packwiz refresh)`, bump `version`, เพิ่มบรรทัดใน `ci/client-test.txt`
- [ ] T6: รัน `tools/agent_check.sh` ให้ผ่าน

## ไฟล์ที่จะแตะ

- `pack/kubejs/assets/dragonfall/shaders/core/*.fsh`, `*.json` (ใหม่)
- `pack/kubejs/assets/certain_questing_additions/chapter_shaders.json` (generated โดย `gen_quests.py`)
- `tools/gen_quests.py` (เพิ่มส่วนเขียนไฟล์ข้างบน ต้องทำต่อจาก PR 29)
- `mods.csv`, `tools/mod_info.tsv`, `docs/MODLIST.md` (generated), `pack/mods/ftb-quests-entity-visualization.pw.toml` (generated)
- config ของ CQA 1 ไฟล์, `pack/index.toml` (generated), `pack/pack.toml` (`version`), `ci/client-test.txt`

## กระทบโลก/เซิร์ฟเวอร์เดิม

ไม่กระทบ เป็นของฝั่ง client ล้วน เซิร์ฟเวอร์ไม่ต้องทำอะไรนอกจากอัปเดตเวอร์ชันให้ตรง

## ความเสี่ยง

- R1: shader ที่หนักเกินทำให้หน้าเควสกระตุกบนการ์ดจอเก่า จำกัดจำนวนรอบ noise และทดสอบ FPS
- R2: shader คอมไพล์ไม่ผ่านบนบางการ์ดจอ (GLSL 330) หน้าเควสอาจดำ ต้องผ่าน client test และให้คนลองในเกม
- R3: รูปแบบไฟล์ `chapter_shaders.json` อ้างจากแพ็ก Raven's (CQA รุ่นเดียวกันหรือไม่ต้องเช็ก) ถ้าต่างรุ่นอาจต้องปรับ
- R4: agent เปิดเกมไม่ได้ ภาพตัวอย่างจาก WebGL อาจต่างจากในเกมเล็กน้อย

## คำถาม Q (คนต้องตอบก่อน approved)

- Q1: ธีมพื้นหลังตามตารางโอเคไหม อยากเปลี่ยน Act ไหน
  - ตอบ (Sacottish 2026-12-18): เอาตามตาราง
- Q2: อยากได้ไอคอนบอสเป็นโมเดล 3 มิติแบบ Raven's ด้วยไหม
  - ตอบ (Sacottish 2026-12-18): เอา
  - ตอบเพิ่ม (Sacottish 2026-12-18 23:34): เอาแค่ไอคอน ไม่ต้อง 3D ตีความ (ของ agent): ใช้มอดแสดงรูปบอสเป็นไอคอนนิ่ง ไม่หมุน ไม่เล่นแอนิเมชัน โดยตั้ง `mobsSpin = false`, `idleAnimation = false`, `walkAnimation = false`, `tiltDegrees = 0` ใน `pack/config/ftbquestsentityvis/` ยืนยันแล้ว (Sacottish 2026-12-18 23:43): ใช้เป็นรูปไอคอนนิ่ง ไม่หมุน ไม่เล่นแอนิเมชัน
  - ผลเช็ก: FTB Quests Entity Visualization มีบน Modrinth (`ftb-quests-entity-visualization`, project `5yC9BlYm`, รุ่น 1.13.1 id `QCmG3ZT4` สำหรับ NeoForge 1.21.1, MIT, ต้องมี Architectury) ระบุว่าต้องลงทั้ง client และ server
- Q3 (ใหม่ ขออนุมัติพิเศษเพราะเป็นการเพิ่มมอด): เพิ่มมอด FTB Quests Entity Visualization 1 ตัวในแผนนี้ ไม่มี worldgen ไม่มีบล็อกหรือไอเท็ม
  - ตอบ (Sacottish 2026-12-18 23:34): อนุมัติเพิ่มมอด

## บันทึก build (จะเพิ่มตอน /build)
