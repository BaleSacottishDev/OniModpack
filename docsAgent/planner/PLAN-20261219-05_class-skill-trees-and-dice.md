# PLAN-20261219-05 — ตัด Blessing ให้ Class เปิดต้นไม้สกิล และแยกลูกเต๋าเผ่ากับ Class

สถานะ: built (รอบ 5, 2026-12-20: แก้ defect ของรอบ 4 สคริปต์หยุดที่ `global` v0.19.6; รอ push และทดสอบซ้ำ)
วันที่: 2026-12-19
ผู้ขอ: Sacottish ("อยากตัดระบบ blessing ออก แต่ยังอยากเก็บ skill tree ไว้" และ "ปรับให้การทอยลูกเต๋าแบ่งเป็น เผ่ากับ class แยกกัน ถ้าอยากสุ่มกดทอยทีละลูกเอา เพิ่มการสุ่มของ class เป็น 4 ครั้ง")
ผู้เขียนแผน: Claude (เธรด "ศึกษา UI และระบบเควสของ Ambient Odyssey")
เวอร์ชันเป้าหมาย: bump minor (กระทบผู้เล่นทุกคนตอนสร้างตัวละคร) เลขจริงกำหนดตอน build ตาม branch ที่ต่อ (ตอนนี้ `dev/sacottish` อยู่ที่ 0.14.0-kingdoms.59 และ PR #29 อยู่สาย 0.18.x)
อ้างอิง: PLAN-20261210-05 (ระบบ Blessing เดิม, done), PLAN-20261210-06 (ต้นไม้สกิลของ class 22 ต้น, draft ค้าง จะถูกแทนด้วยแผนนี้), `compat/character-dice/README.md`

## ข้อสรุปที่ใช้ build (ฉบับ 2, 2026-12-19 22:15 หลังคนตอบ Q ครบ และตรวจกับ PLAN-20261219-06 แล้ว)

ส่วนนี้ชนะข้อความเก่าในส่วน A ถึง E ถ้าขัดกัน

1. เริ่มเกมเลือกเผ่ากับ Class ไม่มีชั้น Blessing (สร้างโลกใหม่ ไม่รองรับตัวละครเดิม)
2. Class เปิดต้นของตัวเองต้นเดียว พร้อม Mastery (Q3) การจับคู่:

| ต้นไม้ | Class |
|---|---|
| Blade | warrior, berserker |
| Bulwark | sentinel, titan, paladin |
| Hunt | archer, scout |
| Shadow | rogue |
| Light | cleric |
| Command | beastmaster, rancher |
| Forge | blacksmith, miner, mason, lumberjack |
| Harvest | farmer, cook, fisher, herbalist |
| Fortune | merchant, explorer |

3. Nitwit: เปิดได้ทั้ง 9 ต้นข้างบน งบแต้มที่ใช้รวมเท่ากับ Class อื่นหนึ่งต้น ไม่มี Mastery (Q8, Q12) ทางสำรองถ้าสคริปต์นับงบไม่ได้: เลือกได้ 2 ต้น
4. ต้น Arcana ในแผนนี้: ไม่แก้ ไม่ขยาย คงขนาดเดิม เปิดให้เผ่าสายเวท 7 เผ่าตามเผ่า พร้อม Mastery เป็นสถานะชั่วคราวจนกว่า PLAN-20261219-06 จะแทนที่ เผ่าสายเวทจึงมีสองหน้าในช่วงนี้ (ต้นของ Class กับ Arcana)
5. หน้าใหญ่ (ส่วน C) ใช้กับ 9 ต้นของ Class เท่านั้น: 3 สายทุกต้น ราว 100 ถึง 120 ช่อง (Q9) เต็มได้ปลายเกม (Q10: เพดานเลเวลราว 100 + แต้มเควสราว 15)
6. แต้มสกิลจากเควสเข้าต้นของ Class (Q4) สำหรับ Nitwit เข้างบรวม ไม่เข้า Arcana และจะไม่เข้าหน้าเวทของแผน 06
7. ไม่มีหน้าที่สองของ Class (Q11) ไม่มีหน้า Spellcraft ในแผนนี้ (ย้ายไปแผน 06)
8. ของเริ่มเกมผูกกับต้นของ Class แจกครั้งเดียว; kit ของ Arcana เดิม (หนังสือเวท โต๊ะ inscription) ไม่แจกในแผนนี้ ให้แผน 06 ตัดสินว่าเผ่าสายเวทได้ของเริ่มเกมสายเวทหรือไม่
9. ลูกเต๋า: สองลูก เผ่า 2 ครั้ง (Q5) Class 4 ครั้ง ผสมเลือกเองกับทอยได้ (Q6) แก้ `compat/character-dice` ได้ (Q7 อนุมัติแล้ว)
10. งานที่ใช้จริง: T1 ถึง T12 (T13 ยกเลิก)

ผลตรวจความขัดกันกับ PLAN-20261219-06 (2026-12-19 22:15):
- ไม่ขัด: ลำดับ build (05 ก่อน 06, Q6 ของแผน 06), หน้าแยกกันคนละ category ของ Pufferfish's Skills แต้มและเลเวลไม่ปนกัน, Nitwit ได้หน้าเวทกลางเหมือนทุกคนโดยไม่นับในงบ 9 ต้น
- แก้แล้ว: (ก) ส่วน A เคยเขียนว่า paladin และ herbalist ได้สองต้น ขัดกับคำตอบ Q2 (ข) ส่วน E และ Q4 ของแผน 06 เคยเขียนว่า Light เป็นของ Cleric, Herbalist, Paladin (ค) ส่วน C เคยขยาย Arcana ด้วย ซึ่งแผน 06 จะลบ จึงตัดออกไม่ให้ทำงานซ้ำ (ง) เป้าหมายข้อ 2 เคยเขียนว่าสกิลทุกอันคงเดิม ขัดกับส่วน C (จ) T13 หน้า Spellcraft ครึ่งค่าในแผนนี้ขัดกับหน้าเวทกลางเต็มค่าของแผน 06
- ต้องระวังตอน build แผน 06: ทั้งสองแผนแก้ `tools/gen_blessings.py` และ `dragonfall_blessings.js` ไฟล์เดียวกัน ต้องทำต่อกัน ไม่ทำคู่ขนาน; Cleric ได้พลังเวท holy จากต้น Light ซ้อนกับ spell power ของหน้าเวทกลาง ต้องรวมในตารางเพดานของแผน 06

จุดที่ต้องประสานกับงานอื่น (ตรวจ 2026-12-19 22:25 เทียบ `dev/sacottish` กับ branch ของเธรดเควส `claude/project-thread-i777hq` และเธรด kingdoms `claude/project-thread-517jou`):
- `tools/gen_selfcheck.py` อ่านไฟล์ `blessing_*.json` (ของเริ่มเกมและไอคอน) แผนฉบับก่อนไม่ได้ใส่ไฟล์นี้ในรายการไฟล์ที่จะแตะ: เพิ่มแล้ว ต้องแก้ให้อ่าน kit จากข้อมูล Class แทน
- ข้อความเควสที่พูดถึง Blessing อยู่ใน `tools/gen_quests.py`, `tools/quest_chapters_new.py`, `tools/quest_text_en.py`, `tools/quest_text_th.py` โดยสามไฟล์หลังมีเฉพาะบน branch ของเธรดเควส (PR 29 ยังไม่ merge) งาน T4 และ T11 จึงต้องให้เธรดเควสทำ หรือทำหลัง PR 29 merge
- `pack/mods/dragonfall_character_dice-1.2.2.jar` ถูก commit ซ้ำด้วยเนื้อไฟล์ต่างกัน (ขนาดเท่าเดิม) บนทั้งสอง branch ของเธรดอื่น จาก commit "sync packwiz metadata" เมื่อเปลี่ยนเป็น 1.3.0 จะเกิด conflict ของไฟล์ไบนารีตอน merge ได้ ต้องแจ้งสองเธรดให้ลบ 1.2.2 ตาม และตรวจว่าทำไม CI เขียน jar ซ้ำ
- มอด kingdoms (`compat/dragonfall-kingdoms`) ไม่อ้าง Blessing หรือ tag `df_blessing_` (grep แล้วไม่พบ)
- `docs/THEME.md` ถูกแก้บน branch ของเธรดเควสด้วย การแก้ส่วน Blessing ต้องทำต่อจากฉบับนั้น
- ค่าพลังรวมของต้นหน้าใหญ่ยังไม่ได้เทียบกับตารางขั้นบอสของ PLAN-20261219-01 ซึ่งตัวเลขยังไม่นิ่ง (R-C1)

## ตอนนี้เป็นยังไง (อ่านจาก `dev/sacottish`)

- เริ่มเกม Neo Origins ถาม 3 ชั้น: เผ่า (`neoorigins:origin`), Class (`neoorigins:class`), Blessing (`dragonfall:blessing`, 10 แบบ)
- ต้นไม้สกิล 10 ต้นของ Pufferfish's Skills (`dragonfall:blade`, `bulwark`, `hunt`, `shadow`, `arcana`, `light`, `command`, `forge`, `harvest`, `fortune`) สร้างจาก `tools/gen_blessings.py` ทุกต้นเริ่มแบบล็อก
- `dragonfall_blessings.js` เปิดต้นของ Blessing ที่เลือก, เปิด Sigil (ทางไปสกิล Mastery) เมื่อ Class หรือเผ่าตรงกับ Blessing, ใส่ tag `df_blessing_<id>` ให้ผู้เล่น และเด้งหน้าเลือก Blessing ซ้ำทุก 30 วินาทีถ้ายังไม่เลือก
- Blessing ให้ของเริ่มเกม (kit) ผ่าน power `blessing_<id>_kit_N`
- รางวัลเควสให้แต้มสกิลด้วย `function dragonfall:blessing_point_<n>` ซึ่งเติมแต้มเข้าต้นตาม tag
- Class ทุกตัวมีต้นคู่กันอยู่แล้วในข้อมูล affinity:

| ต้นไม้ | Class ที่คู่ |
|---|---|
| Blade | warrior, berserker |
| Bulwark | sentinel, titan, paladin |
| Hunt | archer, scout |
| Shadow | rogue |
| Light | cleric, herbalist, paladin |
| Command | beastmaster, rancher |
| Forge | blacksmith, miner, mason, lumberjack |
| Harvest | farmer, cook, fisher, herbalist |
| Fortune | merchant, explorer |
| Arcana | ไม่มี Class; คู่กับเผ่าสายเวท fire_mage, water_mage, earth_mage, air_mage, gravity_mage, darkness_mage, necromancer |

- ลูกเต๋า (`compat/character-dice` 1.2.2): โหมด Random ทอยครั้งเดียวได้ทั้งเผ่าและ Class เป็นคู่ มี 2 ครั้ง ครั้งที่สองแทนครั้งแรก เซิร์ฟเวอร์เป็นคนสุ่มและจำผล หลังรับผลแล้วสคริปต์ Blessing จะเด้งหน้าเลือก Blessing

## เป้าหมาย

1. เริ่มเกมเลือกแค่ **เผ่ากับ Class** ไม่มีชั้น Blessing
2. **Class เป็นตัวเปิดต้นไม้สกิล** พร้อม Mastery ต้นของ Class 9 ต้นขยายเป็นหน้าใหญ่ตามส่วน C (เดิมเขียนว่าสกิลทุกอันคงเดิม แก้ 22:15)
3. ลูกเต๋าแยกเป็น **ลูกเผ่า กับ ลูก Class** ทอยทีละลูก ลูก Class ทอยได้ **4 ครั้ง**

## ส่วน A: ตัด Blessing, Class เปิดต้นไม้

ข้อที่มี (Q) เป็นค่าที่แนะนำ รอคนยืนยัน

- เอาชั้น `dragonfall:blessing` และ origin `blessing_*` 10 ตัวออก (ไฟล์ generated ของ `tools/gen_blessings.py`)
- ต้นไม้ของผู้เล่น = ต้นที่คู่กับ Class ตามตารางข้างบน เปิดพร้อม Sigil เสมอ (ไม่มีกรณี "ไม่ตรง" อีก)
- Class ที่เคยคู่สองต้นใช้ต้นเดียว: paladin = Bulwark, herbalist = Harvest (Q2 ตอบแล้ว)
- เผ่าสายเวทได้ต้น Arcana เพิ่มเป็นต้นที่สอง เป็นสถานะชั่วคราวจนกว่า PLAN-20261219-06 จะแทนที่ (ดูข้อสรุปข้อ 4)
- ของเริ่มเกมย้ายมาผูกกับต้นหลักของ Class: สคริปต์แจกครั้งเดียวตอนได้ Class ครั้งแรก (จำใน persistent data) เพราะ Class ส่วนใหญ่เป็นของมอด Neo Origins เอง ถ้าตอน build พบว่าใส่ power `starting_equipment` ให้ Class ของมอดผ่าน datapack ได้ ให้ใช้ทางนั้นแทน
- แต้มสกิลจากเควส: คงชื่อ `function dragonfall:blessing_point_<n>` ไว้ (เควสเดิมอ้างชื่อนี้ และ id รางวัลเรียงตามตำแหน่ง) แต่ให้เติมเข้า**ต้นหลัก**ของผู้เล่น (Q4) ต้นหลัก = ต้นแรกของ Class ตามตาราง; ข้อความรางวัลเปลี่ยนเป็น "skill point"
- เปลี่ยน Class ด้วย Orb of Origin: ต้นเดิมถูกล้าง ต้นใหม่เปิด (พฤติกรรมเดียวกับการเปลี่ยน Blessing เดิม)
- เอาการเด้งหน้าเลือก Blessing ออก
- เควส `path` "Receive Your Blessing" คง key เดิม เปลี่ยนชื่อและข้อความเป็นเรื่องต้นไม้สกิลของ Class; ข้อความเควสต้อนรับและคู่มือที่พูดถึง Blessing แก้ตาม (ไฟล์เควสเป็นของเธรดเควส ดู "ใคร build")
- tag ผู้เล่น `df_blessing_<id>` เปลี่ยนเป็น `df_tree_<id>`

## ส่วน B: ลูกเต๋าแยกเผ่ากับ Class

- หน้า Random มีลูกเต๋า 2 ลูก แต่ละลูกมีปุ่มทอยและตัวนับของตัวเอง: **เผ่า 2 ครั้ง** (เท่าเดิม, Q5) **Class 4 ครั้ง**
- ทอยลูกไหนก็ได้ก่อน ผลของอีกลูกไม่เปลี่ยน การทอยซ้ำแทนผลเดิมของลูกนั้น และยังต้องกดยืนยันก่อนทอยซ้ำเหมือนเดิม
- ปุ่มรับผลใช้ได้เมื่อทั้งสองชั้นมีผลแล้ว
- ผสมได้ (Q6): ชั้นไหนไม่อยากสุ่มให้เลือกเองจากรายการของ Neo Origins ได้ ตราบใดที่ยังไม่ได้ทอยลูกของชั้นนั้น เมื่อทอยแล้วชั้นนั้นเลือกเองไม่ได้อีก (กันการทอยดูแล้วกลับไปเลือกเอง)
- เซิร์ฟเวอร์ยังเป็นคนสุ่มและจำผลกับจำนวนครั้งแยกสองชั้น (`rolls_origin`, `rolls_class`) รอดจากการหลุดและเข้าใหม่; ปฏิเสธการทอยเกินจำนวน
- ข้อมูลเดิม `rolls` ของตัวละครที่ทอยค้างไว้: คนยืนยันว่ายังไม่มีโลกจริง จึงไม่ทำตัวแปลง ผู้เล่นที่ค้างอยู่จะเริ่มหน้าทอยใหม่
- หลังรับผลไม่มีหน้า Blessing ตามมาแล้ว (ส่วน A)
- เวอร์ชันมอด 1.2.2 เป็น 1.3.0; jar ใหม่แทน `pack/mods/dragonfall_character_dice-1.2.2.jar`

## Tasks

- [x] T1: `tools/gen_blessings.py`: เลิกสร้างชั้นและ origin ของ Blessing กับ power kit; คงต้นไม้ 10 ต้น; สร้างข้อมูลจับคู่ Class/เผ่ากับต้นไม้และ kit ลง `dragonfall_blessing_data.js`; `blessing_point_<n>` เติมเข้าต้นหลักตาม tag ใหม่
- [x] T2: `pack/kubejs/server_scripts/dragonfall_blessings.js`: เปิดต้นตาม Class (และ Arcana ตามเผ่า), เปิด Sigil เสมอ, แจก kit ครั้งเดียว, ล้างต้นเมื่อเปลี่ยน Class, เอาการเด้งหน้า Blessing ออก; ทำตามข้อควรระวัง Rhino ใน AGENTS.md
- [x] T3: `compat/character-dice`: แยกสถานะและการทอยเป็นสองชั้น, Class 4 ครั้ง, หน้า `FateScreen` สองปุ่มทอยสองตัวนับ, เลือกเองได้รายชั้น (ถ้า Q6 ใช่), อัปเดต README; build ด้วย Java 21 แล้วเปลี่ยน jar ใน `pack/mods/`
- [x] T4: ข้อความเควส: `path` และข้อความที่พูดถึง Blessing ใน `tools/gen_quests.py`, `tools/quest_text_en.py`, `tools/quest_text_th.py`, `tools/quest_chapters_new.py`; ชื่อรางวัลของ `BP`
- [x] T5: `docs/THEME.md` และ `docsAgent/STATE.md` (ปิด PLAN-20261210-06 เป็น superseded)
- [x] T6: รัน `python3 tools/gen_blessings.py`, `python3 tools/gen_quests.py`, `python3 tools/gen_selfcheck.py`, `(cd pack && packwiz refresh)`
- [x] T7: bump `version` ใน `pack/pack.toml`; เพิ่มบรรทัดใน `ci/client-test.txt` (แตะมอดฝั่ง client)
- [x] T8: รัน `tools/agent_check.sh` ให้ผ่าน

## ไฟล์ที่จะแตะ

- `tools/gen_blessings.py`
- `tools/gen_selfcheck.py` (อ่าน kit จากข้อมูล Class แทน `blessing_*.json`) และ `pack/kubejs/server_scripts/dragonfall_selfcheck.js` (generated)
- generated: `pack/kubejs/data/dragonfall/origins/origin_layers/blessing.json` (ลบ), `pack/kubejs/data/dragonfall/origins/origins/blessing_*.json` (ลบ 10), `pack/kubejs/data/dragonfall/origins/powers/blessing_*_kit_*.json` (ลบ), `pack/kubejs/data/dragonfall/function/blessing_point_*.mcfunction`, `pack/kubejs/server_scripts/dragonfall_blessing_data.js`, `pack/kubejs/data/dragonfall/puffish_skills/**` (เฉพาะข้อความ Sigil ถ้าเปลี่ยน)
- `pack/kubejs/server_scripts/dragonfall_blessings.js`
- `compat/character-dice/src/**`, `compat/character-dice/build.gradle`, `compat/character-dice/README.md`
- `pack/mods/dragonfall_character_dice-1.2.2.jar` (ลบ), `pack/mods/dragonfall_character_dice-1.3.0.jar` (ใหม่)
- `tools/gen_quests.py`, `tools/quest_text_en.py`, `tools/quest_text_th.py`, `tools/quest_chapters_new.py` และไฟล์เควสที่ generator เขียน
- `docs/THEME.md`, `pack/index.toml` (generated), `pack/pack.toml` (`version`), `ci/client-test.txt`
- ไม่เพิ่มหรือลบมอดใน `mods.csv`

## ใคร build

- T1, T2, T3: เธรดนี้ (ไม่ชนกับไฟล์ของเธรดอื่น)
- T4: ไฟล์เควสเป็นของเธรด "ปรับปรุงและเพิ่มระบบเควส" ซึ่งกำลัง build PLAN-20261219-01 จะส่งรายการข้อความให้ทางนั้นทำ หรือทำหลัง PR ของทางนั้น merge เพื่อไม่ชนกัน

## กระทบโลก/เซิร์ฟเวอร์เดิม

- คนยืนยัน (2026-12-19 20:57): "ตอนนี้ยังไม่มีโลก ไม่ต้องกังวลผลกระทบ"
- ถ้ามีตัวละครเดิม: ชั้น Blessing หายไป ต้นไม้เปลี่ยนเป็นของ Class; ไม่ลบมอด ไม่เปลี่ยน worldgen

## ความเสี่ยง

- R1: ยังไม่ได้ทดสอบว่าเมื่อเอาชั้น `dragonfall:blessing` ออก Neo Origins จัดการผู้เล่นที่มีค่าในชั้นนั้นอย่างไร (ไม่มีโลกจริง จึงเสี่ยงต่ำ)
  - คน (Sacottish 2026-12-19 22:06): "สร้างโลกใหม่ไม่มีผลกระทบ" จะสร้างโลกใหม่ จึงไม่ต้องรองรับผู้เล่นที่มีค่าในชั้นเดิม
- R2: การแจก kit ด้วยสคริปต์ต้องกันการแจกซ้ำเมื่อเปลี่ยน Class ด้วย Orb of Origin (แจกเฉพาะครั้งแรกของตัวละคร)
- R3: ผู้เล่นที่ได้สองต้น (เฉพาะเผ่าสายเวท ชั่วคราวจนกว่าแผน 06 จะ build) แข็งกว่าคนอื่นเล็กน้อย เพราะต้นที่สองขึ้นเลเวลจากการเล่นได้ แม้แต้มเควสจะเข้าต้นหลักต้นเดียว
- R4: มอดลูกเต๋าแก้ทั้งฝั่ง client และ server และผูกกับ Neo Origins 2.2.44 ผ่าน mixin; agent เปิดเกมไม่ได้ จึง build และตรวจด้วย CI (server smoke test, client test) แล้วให้คนลองทอยจริง
- R5: `.github/workflows/compat-build.yml` build เฉพาะ `handson-apothic` jar ของลูกเต๋าจึงต้อง build ในเครื่อง agent แล้ว commit ลง `pack/mods/` เหมือนรุ่นก่อน

## ส่วน C: ขยายต้นไม้เป็นหน้าใหญ่ (เพิ่ม 2026-12-19 21:26 ตามคำขอ Sacottish)

คำขอ: "อยากทำแบบ หน้าใหญ่แบบของเขา สำหรับทุก class" อ้างอิงหน้า Magic ของ Ascendra (มอด Unofficial Iron's Spells 'n Spellbooks Skill Tree บน Pufferfish's Skills: 133 ช่อง, แบบสกิล 14 แบบวางซ้ำ, 33 เลเวล) ห้ามคัดลอกผังหรือไฟล์ของมอดนั้น ใช้เป็นแนวคิดเรื่องขนาดเท่านั้น

สภาพปัจจุบัน (จาก `tools/gen_blessings.py`): ต้นละ 2 ถึง 3 สาย สายละ 9 สกิล + sigil, `LEVEL_LIMIT = 25`, แต้มจากเควส 6, รวมหาได้ 31 แต้ม ต้น 3 สายใช้ราว 30 แต้ม

ต้น Arcana ปัจจุบัน: 3 สาย Elementalist (ไฟ น้ำแข็ง สายฟ้า), Arcanist (มานา ฟื้นมานา คูลดาวน์ เวลาร่าย), Occultist (เลือด eldritch ender ซัมมอน) เลเวลขึ้นจากการฆ่าด้วยเวทและการ enchant ครอบคลุมค่าพลังของหน้า Magic ของ Ascendra ครบแล้ว และมีพลังเวทแยกสำนักเพิ่ม จึงไม่ต้องลงมอดต้นไม้เวทเพิ่ม

ข้อเสนอ (ร่าง รอเคาะ Q9 ถึง Q11):
- แก้ที่ตัวสร้าง `tools/gen_blessings.py` อย่างเดียว ให้ 9 ต้นของ Class ใหญ่ขึ้นพร้อมกัน (ไม่รวม Arcana ซึ่งแผน 06 จะแทนที่)
- ทุกต้นมี 3 สาย (เพิ่มสายที่สามให้ Hunt, Command, Fortune)
- แต่ละสายยาวขึ้นด้วยช่องค่าพลังเล็กคั่นระหว่างสกิลหลัก และมีกิ่งแยกข้าง เป้าหมายราว 30 ถึง 40 ช่องต่อสาย รวมราว 100 ถึง 120 ช่องต่อต้น
- ช่องเล็กให้ค่าครึ่งหนึ่งของ minor ปัจจุบัน เพื่อไม่ให้พลังรวมเมื่อเต็มต้นสูงเกินไป (ต้องคำนวณเพดานรวมต่อค่าพลังในแผน build)
- เพิ่มเพดานเลเวลของต้นและแต้มจากเควสให้พอกับจำนวนช่อง
- จุดตรวจ `required_spent_points` ขยายตามสัดส่วน Mastery ยังอยู่ปลายสาย

งานเพิ่ม: T9 ออกแบบผังและตารางค่าพลังรวมต่อต้น, T10 แก้ `gen_blessings.py` แล้วรัน, T11 ปรับแต้มรางวัลเควส (ประสานเธรดเควส)

ความเสี่ยง: R-C1 พลังรวมสูงเกินจนบอสตามตารางขั้นง่ายลง ต้องเทียบกับ PLAN-20261219-01; R-C2 หน้าใหญ่ต้องลองในเกมว่าเลื่อนและอ่านได้ดี agent เปิดเกมไม่ได้

## ส่วน D: Nitwit และหน้าเวทของทุก Class (เพิ่ม 2026-12-19 21:45 ตามคำตอบ Sacottish)

คำตอบของคน (คำต่อคำ): "Q8 Nitwit ให้สิทธิพิเศษ เลือกอัพของ class ต้นไหนก็ได้ ทำได้แค่ไหน สาย Arcanist เปิดเป็นต้นที่สองของทุกสายเลยได้ มี maxmana manaregent cooldown spell power น้อยกว่าที่เป็นสายเวทจริงๆ คนที่ได้สายเวท บวกได้เยอะกว่า หรือควรออกแบบ สายเวทใหม่"

Nitwit (ข้อเสนอของ agent รอคนยืนยัน Q12):
- เปิดต้นของ Class ทั้ง 9 ต้นให้ Nitwit (ไม่รวม Arcana ซึ่งเป็นของเผ่า)
- ข้อจำกัดของมอด: Pufferfish's Skills เก็บเลเวลและแต้มแยกรายต้น และเพดานเลเวลตั้งรายต้น ไม่ใช่รายผู้เล่น ถ้าเปิด 9 ต้นเฉย ๆ Nitwit จะได้แต้มรวมมากกว่า Class อื่นหลายเท่า
- ทางแก้: สคริปต์นับแต้มที่ Nitwit ใช้รวมทุกต้น และไม่ให้เกินงบเท่ากับ Class อื่นหนึ่งต้น (แต้มเกินงบถูกดึงคืน) และ Nitwit ไม่ได้ sigil จึงไม่มี Mastery
- ยังไม่ได้ทดสอบว่าสคริปต์อ่านแต้มที่ใช้ไปรายต้นได้ตรง ๆ ต้องตรวจคำสั่ง/API ของ Pufferfish's Skills ก่อน build (งาน T12)

หน้าเวทของทุก Class (ข้อเสนอของ agent รอคนยืนยัน Q13):
- ไม่ออกแบบสายเวทใหม่ทั้งหมด มอดเปิดได้ทีละหน้า เปิดเฉพาะสายเดียวของหน้า Arcana ไม่ได้ จึงสร้างหน้าใหม่หนึ่งหน้าจากตัวสร้างเดิม ชื่อชั่วคราว "Spellcraft" ใช้ค่าพลังชุดเดียวกับสาย Arcanist: max mana, mana regen, cooldown, spell power
- ค่าต่อช่องครึ่งหนึ่งของ Arcana ไม่มีพลังเวทแยกสำนัก ไม่มี Mastery
- ทุก Class ได้หน้านี้เป็นหน้าที่สอง ยกเว้นเผ่าสายเวท 7 เผ่าที่ได้หน้า Arcana เต็ม (3 สาย พลังแยกสำนัก และ Mastery) แทน
- เลเวลของหน้า Spellcraft ขึ้นจากการฆ่าด้วยเวท เหมือน Arcana
- แทนข้อเสนอ "กิ่งมานาเล็กในทุกต้น" ที่เคยเสนอ

งานเพิ่ม: T12 ตรวจ API แต้มของ Pufferfish's Skills และเขียนงบแต้มของ Nitwit, T13 (ยกเลิก ย้ายไปแผน 06) เพิ่มหน้า Spellcraft ใน `gen_blessings.py`

## ส่วน E: แยกระบบเวทออกจากแผนนี้ (เพิ่ม 2026-12-19 21:58 ตามคำสั่ง Sacottish)

คำสั่งของคน (คำต่อคำ): "ออกแบบใหม่แบบนี้ ระบบ skill tree ของ class เดิมที่มีอยู่ ให้ผูกกับ class ไปเลย เราจะออกแบบ ระบบเวทใหม่ ระบบนี้จะใช้แบบ บวก maxmana manaregent cooldown spellpower แทน ส่วน 7 เผ่านที่มีอยู่แล้ว skill tree ของ class ให้บวกความสามารถของ เวทนั้นๆ เช่น Fire Mage บวก firespellpower เป็นต้น"

ผลกับแผนนี้:
- แผนนี้เหลือเฉพาะ: ต้นไม้ของ Class 9 ต้นผูกกับ Class (ส่วน A), ลูกเต๋า (ส่วน B), หน้าใหญ่ (ส่วน C), Nitwit (ส่วน D ครึ่งแรก)
- ต้น Arcana, หน้า Spellcraft ในส่วน D ครึ่งหลัง, Q1 และ Q13 ย้ายไป PLAN-20261219-06 (ระบบเวทใหม่) และถือว่ายกเลิกในแผนนี้
- ระหว่างที่ PLAN-20261219-06 ยังไม่ build: ต้น Arcana คงไว้ให้เผ่าสายเวท 7 เผ่าเหมือนเดิม (เปิดด้วยเผ่า ไม่ต้องเลือก Blessing) เพื่อไม่ให้เผ่าสายเวทเสียของ
- ต้น Light อยู่กับแผนนี้ (หลัง Q2: Cleric คนเดียว)

## คำถาม Q (คนต้องตอบก่อน approved)

- Q1 (ยกเลิก ย้ายไป PLAN-20261219-06): เผ่าสายเวทได้ต้น Arcana เพิ่มเป็นต้นที่สอง (แนะนำ) หรือให้ Arcana แทนต้นของ Class
- Q2 (ตอบแล้ว Sacottish 2026-12-19 22:07: "กำหนดให้ต้นเดียว" ใช้ Paladin = Bulwark, Herbalist = Harvest ตามตัวเลือกในข้อนี้; ผล: ต้น Light เหลือ Cleric คนเดียว): Paladin และ Herbalist ได้ทั้งสองต้น (แนะนำ) หรือกำหนดต้นเดียว (Paladin = Bulwark, Herbalist = Harvest)
- Q3 (ตอบแล้ว Sacottish 2026-12-19 22:08: "เปิดเฉพาะต้นของ class ตนเอง"): ใช้แบบ "Class เปิดต้นของตัวเอง" (แนะนำ) หรือแบบ "เปิดทั้ง 10 ต้นให้ทุกคน Class เปิดแค่ Mastery ของต้นตัวเอง"
- Q4 (ตอบแล้ว Sacottish 2026-12-19 22:08: "เข้าต้นหลัก"): แต้มสกิลจากเควสเข้าต้นหลักต้นเดียว (แนะนำ) หรือเข้าทุกต้นที่ผู้เล่นมี
- Q5 (ตอบแล้ว Sacottish 2026-12-19 22:06: "ถูกต้อง" ลูกเผ่าทอย 2 ครั้งเท่าเดิม): ลูกเผ่าทอยได้ 2 ครั้งเท่าเดิมไหม (คนระบุแค่ Class 4 ครั้ง)
- Q6 (ตอบแล้ว Sacottish 2026-12-19 22:08: "ผสมได้"): ให้ผสมได้ไหม คือเลือกเผ่าเองแล้วทอยแค่ Class หรือกลับกัน (แนะนำ ให้ได้)
- Q7 (ตอบแล้ว Sacottish 2026-12-19 22:07: "อนุมัติ" ให้แก้ compat/character-dice) (ขออนุมัติแยก scope อ่อนไหว): แก้ `compat/character-dice` ซึ่งเป็น Java mod ของแพ็กเอง และเปลี่ยน jar ใน `pack/mods/`
- Q8 (ตอบแล้ว 2026-12-19 21:45: ให้สิทธิพิเศษเลือกอัปต้นไหนก็ได้ ดูส่วน D และ Q12): Class `nitwit` ของ Neo Origins เป็น Class เดียวจาก 22 ตัวที่ไม่มีต้นไม้ (ตรวจจาก `class.json` ของ Neo Origins 2.2.44 เทียบกับ `dragonfall_blessing_data.js`) จะ (ก) ให้ใช้ต้น Fortune (แนะนำ) (ข) ปล่อยให้ไม่มีต้นไม้เป็น Class ท้าทาย หรือ (ค) ปิด Class นี้ไม่ให้เลือกและไม่ให้สุ่มได้
  - ข้อมูลประกอบ: อีก 21 Class มีต้นไม้ครบ โดยใช้ร่วมกันเป็นกลุ่ม 9 ต้น (Blade 2, Bulwark 3, Hunt 2, Shadow 1, Light 3, Command 2, Forge 4, Harvest 4, Fortune 2 นับ Paladin และ Herbalist สองครั้ง) ส่วน Arcana ผูกกับเผ่าสายเวท 7 เผ่า ไม่มี Class
- Q9 (ตอบแล้ว Sacottish 2026-12-19 22:08: "ขนาดนี้"): ขนาดต้นไม้ใหม่ ราว 100 ถึง 120 ช่องต่อต้น 3 สายทุกต้น (แนะนำ) หรือขนาดอื่น
- Q10 (ตอบแล้ว Sacottish 2026-12-19 22:09: "เต็มได้ปลายเกม"): ต้นเต็มได้เมื่อไร (ก) เต็มได้ปลายเกมด้วยการเล่นปกติ (แนะนำ: เพดานเลเวลราว 100 + แต้มเควสราว 15) หรือ (ข) ไม่มีทางเต็ม ต้องเลือกสาย
- Q11 (ตอบแล้ว Sacottish 2026-12-19 22:12: "ไม่ต้องมีหน้าที่สองแล้ว"): หลังขยายแล้ว ยังต้องการหน้าที่สอง (ต้นของ Class อื่น เปิดเมื่อได้ Mastery หนึ่งสายและจบ Act 4) อยู่ไหม หรือหน้าใหญ่หน้าเดียวพอ
- Q12 (ตอบแล้ว Sacottish 2026-12-19 22:07: "เอาที่แนะนำ"): Nitwit เปิดได้ทั้ง 9 ต้น ใช้แต้มรวมได้เท่ากับ Class อื่นหนึ่งต้น และไม่มี Mastery (แนะนำ) หรือให้แต้มมากกว่านั้น
- Q13 (ยกเลิก ย้ายไป PLAN-20261219-06): หน้าเวท Spellcraft ครึ่งค่าสำหรับทุก Class และ Arcana เต็มสำหรับเผ่าสายเวท ตามส่วน D ใช้ได้ไหม (แทน Q1 เดิมบางส่วน: เผ่าสายเวทได้ Arcana เป็นหน้าที่สอง)

## บันทึก build

รอบ 1 (2026-12-19, เธรด "ศึกษา UI และระบบเควสของ Ambient Odyssey", ฐาน `dev/sacottish` ที่ v0.14.0-kingdoms.64):

- agent_check: ผ่านทั้งหมด (`tools/agent_check.sh origin/dev/sacottish`; SKIP: packwiz ไม่ได้ติดตั้ง ให้ CI ตรวจ index)
- generator ที่รัน: `gen_blessings.py` (10 ต้น 1012 ช่อง: ต้นของ Class 9 ต้น ต้นละ 109 ช่อง ราคารวม 112 แต้ม, Arcana 31 ช่องเท่าเดิม), `gen_quests.py` (ไม่มี diff), `gen_selfcheck.py` (ไม่มี diff); ไม่ได้รัน `packwiz refresh` (ไม่มี packwiz ในเครื่อง, `pack/index.toml` ยังมีรายการไฟล์ Blessing ที่ลบไปแล้ว CI จะ refresh ให้)
- มอดลูกเต๋า: `gradle --no-daemon build` ผ่านบน Java 21 แล้วคัดลอก jar ลง `pack/mods/`
- เวอร์ชัน: 0.14.0-kingdoms.64 → 0.19.0 (ตั้งให้สูงกว่า PR 29 ที่ 0.18.3; ต้องปรับอีกทีถ้า PR 29 หรือเธรดอื่นขยับเลขก่อน push)
- ไฟล์ที่แก้ (ยังไม่ commit ไม่ push; สำเนา patch อยู่ที่ `/mnt/project-files/agent-builds/PLAN-20261219-05.patch`):
  - `tools/gen_blessings.py`, `tools/gen_selfcheck.py`
  - `pack/kubejs/server_scripts/dragonfall_blessings.js` (เขียนใหม่), `dragonfall_blessing_data.js` (generated)
  - `pack/kubejs/data/dragonfall/**` (generated: ลบ 49 ไฟล์ของชั้น Blessing, origin ของ Blessing และ power kit; แก้ต้นสกิล 10 ต้นและ `blessing_point_<n>.mcfunction`)
  - `compat/character-dice/` (DiceServer, DiceClient, DiceMod, FateScreen, mixin ChoiceGuard, `neoforge.mods.toml`, README), `pack/mods/dragonfall_character_dice-1.2.2.jar`
  - `docs/THEME.md`, `pack/pack.toml`, `ci/client-test.txt`
- สิ่งที่ทำต่างจากแผน:
  - ชื่อไฟล์ jar ยังเป็น `dragonfall_character_dice-1.2.2.jar` (ตัวมอดรายงานเวอร์ชัน 1.3.0) เพราะ `.github/workflows/build.yml` คัดลอก jar ด้วยชื่อนี้ และ workflow เป็น scope อ่อนไหวที่ไม่อยู่ในแผน ถ้าต้องการเปลี่ยนชื่อไฟล์ต้องขออนุมัติแก้ workflow แยก
  - ลำดับในหน้าลูกเต๋า: ต้องได้เผ่าก่อน (ทอยหรือเลือกเอง) จึงทอยหรือเลือก Class ได้ เพราะรายการ Class อาจขึ้นกับเผ่า; ถ้าทอยเผ่าใหม่แล้ว Class ที่ทอยไว้ใช้กับเผ่าใหม่ไม่ได้ ผลของ Class ถูกล้างและคืนสิทธิ์ทอยครั้งนั้น
  - "เลือก Class เอง" หลังทอยเผ่า จะยืนยันเผ่าที่ทอยได้ก่อน (ต้องกดซ้ำเพื่อยืนยัน) แล้วเปิดหน้าเลือกของ Neo Origins เฉพาะชั้น Class
  - ของเริ่มเกมย้ายจาก power ของ Neo Origins มาแจกโดยสคริปต์ 1 ครั้งต่อตัวละคร เมื่อมีทั้งเผ่าและ Class (Nitwit ได้ขนมปัง 16)
  - Nitwit: งบรวม = min(100, แต้มจากเลเวลของ 9 ต้นรวมกัน) + แต้มจากเควส; สคริปต์ปรับแต้มคงเหลือของทั้ง 9 ต้นทุก 1 วินาที ถ้าใช้เกินงบในช่วงนั้นจะรีเซ็ตสกิลทั้ง 9 ต้นและคืนแต้ม (ใช้ทางสำรองเลือก 2 ต้นไม่จำเป็นแล้ว)
- ยังไม่ได้ทำ: T4 (ข้อความเควสที่ยังพูดถึง Blessing) และ T11 (แต้มเควสรวมราว 15) เป็นของเธรดเควส ทำหลัง PR 29 merge; ปิด PLAN-20261210-06 เป็น superseded ใน STATE แล้ว
- ต้องตรวจในเกม (ยังไม่มีการรันเกมเลย):
  1. เข้าโลกใหม่: หน้าลูกเต๋าสองลูก ทอยเผ่า 2 ครั้ง ทอย Class 4 ครั้ง ปุ่มครั้งที่เกินถูกปิด กด Accept แล้วได้เผ่าและ Class ตามที่ทอย
  2. ผสม: เลือกเผ่าเอง + ทอย Class, และทอยเผ่า + เลือก Class เอง; หลังเลือกเองหน้าลูกเต๋าต้องกลับมาเองสำหรับชั้นที่เหลือ
  3. ชั้นที่ทอยแล้วเลือกเองไม่ได้ (ปุ่ม Choose myself หาย และเซิร์ฟเวอร์ปฏิเสธ); ออกเข้าใหม่ระหว่างทอย ผลและจำนวนครั้งต้องคงเดิม
  4. ต้นสกิล: Class เปิดต้นของตัวเองพร้อม Mastery, ต้นอื่นล็อก, ได้ของเริ่มเกมครั้งเดียว; ผังต้นใหญ่ 109 ช่องอ่านได้ ไม่ซ้อนกัน
  5. Nitwit: เปิด 9 ต้น ไม่มี Mastery แต้มคงเหลือเท่ากันทุกต้นและลดพร้อมกันเมื่อใช้ (จุดเสี่ยง: แต้มติดลบของ source `dragonfall:nitwit_adj` และการ sync ไป client ของ `setPointsSilently`)
  6. เผ่าสายเวท 7 เผ่าได้ต้น Arcana; เปลี่ยน Class ด้วย Orb of Origin แล้วต้นเดิมถูกลบและต้นใหม่เปิด
  7. log เซิร์ฟเวอร์ต้องมี `[Dragonfall] skill trees: data ok (10 trees, 22 classes)` และไม่มี `skill trees FAILED`
- หมายเหตุ: jar ของลูกเต๋าต่างไบต์กับ branch อื่นทุกครั้งที่ build (จุดชนที่รู้อยู่แล้วกับเธรดเควสและเธรด kingdoms)

รอบ 2 (2026-12-19, ตามคำสั่ง Sacottish 23:49 "งั้นทำให้เสร็จทั้งหมดเดี๋ยวทดสอบให้ทีเดียว"):

- ย้ายงานมาต่อบนชุดรวม `claude/project-thread-517jou` (v0.18.4 = PR 29 เควส 0.18.3 + dev/sacottish kingdoms.64 + NPC เมือง) แล้วรวมกับ PLAN-20261219-06 เป็น v0.19.0
- T4 (ตกลงกับเธรดเควสแล้วว่าเธรดนี้ทำ): เควส `path` เปลี่ยนเป็น "Your Class Skill Tree", ข้อความ `origin`, `guide_skills` และคำแปลไทยไม่พูดถึง Blessing แล้ว; ป้ายรางวัลเป็น "Class skill point"
- T11: แต้มสกิลจากเควสลดจาก 57 เหลือ 13 (เควส `path` +1 และเควสจบ Act หลัก 6 เควส เควสละ +2); ต้นของ Class ราคา 108 แต้ม ได้จากเลเวล 100 + เควส 13
- agent_check: ผ่านทั้งหมดเทียบกับ `origin/claude/project-thread-517jou` (SKIP: packwiz)
- jar ลูกเต๋า build ใหม่บนฐานนี้

## defect จาก round 1 (ผลทดสอบ Sacottish 2026-12-20, v0.19.0)

- D2/D3: งบแต้มรวมของ Nitwit ไม่ถูกกระจายให้ 9 ต้นทันเวลา แต้มของแต่ละต้นจึงไม่เท่ากันและไม่ลดตามกัน log มี `over budget (8 > 3), trees reset` ครั้งเดียวและไม่มี error ของสคริปต์
- สาเหตุ: ยังยืนยันไม่ได้ (ไม่มีรายละเอียดจากผู้ทดสอบและรันเกมเองไม่ได้) ข้อสันนิษฐานของ agent: ตัวจับเวลาเดิมอิง `player.tickCount % 20` ใน `PlayerEvents.tick` ซึ่งอาจไม่ตรงทุกวินาที

รอบ 3 (2026-12-20):

- แก้ `pack/kubejs/server_scripts/dragonfall_blessings.js`: ย้ายการปรับงบ Nitwit ไป `ServerEvents.tick` ด้วยตัวนับของสคริปต์เอง ทุก 5 tick (0.25 วินาที) วนผู้เล่นที่มี tag `df_tree_nitwit`; เพิ่ม log `Nitwit <ชื่อ> budget X, spent Y, left Z (N trees adjusted)` ทุกครั้งที่มีการปรับ เพื่อให้รอบทดสอบถัดไปชี้สาเหตุได้ถ้ายังไม่ผ่าน
- เวอร์ชัน: 0.19.0 → 0.19.1 (patch, แก้บั๊ก); ไม่แตะ client จึงไม่เพิ่มบรรทัดใน `ci/client-test.txt`
- agent_check: ผ่านทั้งหมด (`tools/agent_check.sh origin/claude/project-thread-17xeib`; SKIP: packwiz)
- ต้องตรวจในเกม: หัวข้อ "รอบ 2 (v0.19.1)" ในคู่มือทดสอบ

รอบ 3 เพิ่มเติม (2026-12-20 01:19, Sacottish เลือก "รวมเป็น v0.19.2" บนการ์ด): รวมตัวแก้ 2 ไฟล์ที่เธรดเควสเขียน (นอก scope ของแผนนี้ รวมตามคำอนุมัติของคน) เพื่อให้เหลือ build ทดสอบชุดเดียว

- `pack/kubejs/server_scripts/dragonfall_boss_scaling.js`: เลิกใช้ `q.level.equals(e.level)` (Rhino ไม่เปิด `equals`) เทียบด้วย id ของมิติแทน; error เดิมทำให้ตัวปรับพลังบอสปิดทั้ง session ในรอบทดสอบ v0.19.0
- `pack/kubejs/server_scripts/dragonfall_enchant_fx.js`: เลิกใช้ `menu.equals(player.inventoryMenu)` เทียบ `containerId` แทน
- เวอร์ชัน: 0.19.1 → 0.19.2; agent_check ผ่าน (SKIP: packwiz); ยังไม่มีการรันในเกม ต้องตรวจ: เข้าใกล้บอสแล้ว log ไม่มี `boss scaling failed`, เปิดโต๊ะเอนชานต์แล้วไม่มี `enchant fx failed`

รอบ 4 (2026-12-20, ตามคำขอในผลทดสอบรอบ 2 ที่ D3 "ปรับให้ลดแบบทันทีเลยได้มั้ยโดยไม่ต้องปิดเปิดใหม่"):

- `pack/kubejs/server_scripts/dragonfall_blessings.js`: ลงทะเบียน `SkillsAPI.registerSkillUnlockEvent` (Pufferfish's Skills 0.19.2; ตรวจจาก jar แล้วว่า event ยิงหลังบันทึกสกิล) ให้ปรับงบของ Nitwit ภายในการกดสกิลครั้งนั้นเลย ไม่รอ tick; ลงทะเบียนครั้งเดียวต่อ session ผ่าน `global` เพื่อไม่ซ้ำตอน `/reload`; ตัวปรับตาม tick ยังอยู่เป็นตัวสำรอง (แต้มจากคำสั่งหรือเลเวล)
- เวอร์ชัน: 0.19.2 → 0.19.4 (0.19.3 เป็นของเธรดเมือง: waystone กลางเมือง); ไม่แตะ client
- agent_check: ผ่านทั้งหมด (SKIP: packwiz)
- ต้องตรวจในเกม: หัวข้อ "รอบ 3 (v0.19.4)" ในคู่มือทดสอบ; จุดเสี่ยง: การส่ง JS function เป็น `Events$SkillUnlock` ผ่าน Rhino ยังไม่เคยรัน ถ้าลงทะเบียนไม่ได้ log จะมี `skill trees FAILED: unlock hook` และ smoke test ของ CI จะจับได้
- รวมใน v0.19.4 ตามการ์ดของ Sacottish (2026-12-20 10:48 "รวมทั้งหมด") นอก scope ของแผนนี้: `f64bb07` waystone กลางเมือง (เธรดเมือง v0.19.3), `pack/config/jade/jade.json` (`bossBarOverlapMode = HIDE_TOOLTIP` จากเธรดเควส; ตรวจชื่อค่ากับ jar ของ Jade 15.10.6 แล้ว), และ PLAN-20261220-01 AttributeFix + Bookshelf + Prickle (cherry-pick `2ec7927` จากเธรดมอด); เพิ่มบรรทัด `ci/client-test.txt` เพราะมี config ฝั่ง client และมอดใหม่

## defect จาก round 3 (ผลทดสอบ Sacottish 2026-12-20 11:43, v0.19.5)

- D7, D8 ไม่ผ่าน และ log มี `dragonfall_blessings.js#350: 'global' cannot be assigned to in client or server scripts`: โค้ดรอบ 4 เขียนลง `global` ใน server script ซึ่ง KubeJS 2101.7.2 ไม่ให้ทำ สคริปต์หยุดที่บรรทัดนั้น ตัวจับการกดสกิล, ตัวตรวจข้อมูล และ XP จากการร่ายเวท ไม่ถูกลงทะเบียนใน v0.19.4 และ v0.19.5
- CI ไม่จับ: `scripts/smoke-test-server.sh` ไม่ได้ตรวจ error รูปแบบ `server_scripts:<ไฟล์>#<บรรทัด>: ...` ตอนโหลดสคริปต์ (แก้ไฟล์นั้นเป็น scope อ่อนไหว ยังไม่ได้ขออนุมัติ)

รอบ 5 (2026-12-20):

- `pack/kubejs/server_scripts/dragonfall_blessings.js`: เลิกใช้ `global`; ย้ายการลงทะเบียน `registerSkillUnlockEvent` ไปท้ายไฟล์ในฟังก์ชันของตัวเองและ try/catch (ถ้าพังจะไม่หยุดส่วนอื่น); ตัว listener ห่อ try/catch; ลงทะเบียนทุกครั้งที่โหลดสคริปต์ (หลัง `/reload` จะมี listener เก่าค้างและทำงานซ้ำ ผลเท่าเดิม)
- เวอร์ชัน: 0.19.5 → 0.19.6; ไม่แตะ client
- agent_check: ผ่านทั้งหมด (SKIP: packwiz)
- ต้องตรวจในเกม: หัวข้อ "รอบ 4 (v0.19.6)" ในคู่มือทดสอบ; ยังไม่เคยรันในเกม: การส่ง JS function เป็น `Events$SkillUnlock`, และหน้าจอสกิลที่เปิดค้างจะอัปเดตตัวเลขของต้นอื่นทันทีหรือไม่

## defect จาก round 4 (ผลทดสอบ Sacottish 2026-12-20, v0.19.6 ข้อ B1)

"กดเลือกเผ่าเอง ไปหน้า origin มีแค่ปุ่ม confirm ไม่มีเลือก class" และ (13:35) "ทำไมไม่แก้ไปเลย"

รอบ 6 (2026-12-20):

- `compat/character-dice` (scope อ่อนไหว อนุมัติแล้วที่ Q7) `DiceServer.afterManualChoice`: หลังเลือกเผ่าเองในหน้าของ Neo Origins เซิร์ฟเวอร์เปิดหน้าเลือกของชั้น Class ต่อทันที ครั้งเดียวต่อตัวละคร (ธง `classOffered`) แทนการกลับหน้าลูกเต๋า; Back หรือ Random ในหน้านั้นกลับหน้าลูกเต๋าตามเดิม; มอดเป็น 1.3.1
- สาเหตุ: จาก log และโค้ด ไม่พบว่าหน้าลูกเต๋าไม่กลับมา (รอบ 1 ข้อ B1-B3 ผ่าน และ log v0.19.6 ผู้ทดสอบได้ Class) จึงแก้ตามความคาดหวังของผู้ทดสอบว่าเลือกเผ่าเองแล้วควรได้เลือก Class ต่อ; ถ้าอาการจริงคือหน้าลูกเต๋าไม่กลับมา ทางใหม่นี้ไม่พึ่งการกลับหน้าลูกเต๋าแล้ว
- เวอร์ชัน: 0.19.9 → 0.19.10; เพิ่มบรรทัดใน `ci/client-test.txt`
- gradle build ในเครื่อง agent: ผ่าน; agent_check: ผ่านทั้งหมด (SKIP: packwiz)
- ต้องตรวจในเกม: หัวข้อ "รอบ 6 (v0.19.10)" ในคู่มือทดสอบ; ยังไม่เคยรันในเกม

รอบ 7 (2026-12-20, defect จากผลทดสอบ v0.19.10: B5 ถึง B7 ไม่ผ่าน "กด choose myself แล้วมาหน้านี้ กด confirm แล้วไม่ได้เลือก class"):

- สาเหตุ (อ่านจาก jar ของ Neo Origins 2.2.44): หน้าเลือกที่เปิดเฉพาะชั้นเผ่าปิดตัวเองหลัง Confirm และ `PickerCloseBehaviour.onPickerClosed` ส่ง `neoorigins:class_nitwit` ให้ผู้เล่นที่มีเผ่าแต่ไม่มี Class ทันที ตัวแก้รอบ 6 จึงไม่ทันได้เปิดหน้า Class
- `compat/character-dice` 1.3.2 (`DiceServer`): action 3 เปิดหน้าเลือกสำหรับ `[origin, class]` ให้ Neo Origins พลิกหน้าเอง; `afterManualChoice` ไม่ส่งอะไรหลังเลือกเผ่าเมื่อยังไม่ได้ทอย Class; ถ้าทอย Class ไว้แล้วเปิดเฉพาะเผ่าเหมือนเดิม (guard กัน Nitwit อัตโนมัติ); ลบทางของรอบ 6 (`classOffered`)
- เวอร์ชัน: 0.19.10 → 0.19.11; เพิ่มบรรทัดใน `ci/client-test.txt`
- gradle build ในเครื่อง agent: ผ่าน; agent_check: ผ่านทั้งหมด (SKIP: packwiz)
- ต้องตรวจในเกม: หัวข้อ "รอบ 7 (v0.19.11)" ในคู่มือทดสอบ ข้อ B5 ถึง B8; ยังไม่เคยรันในเกม

