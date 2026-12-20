# PLAN-20261220-02 — งานออกแบบ UI ชุดใหญ่ (ฝั่ง yermirr)

สถานะ: draft
วันที่: 2026-12-20
ผู้ขอ: Sacottish (ส่งเอกสาร `UIchange.pdf` 12 หน้า ในเธรด "วางแผนงานออกแบบ UI ให้ yermirr")
ผู้ทำ: yermirr (กับ Codex) บน `dev/yermirr` ตาม `docsAgent/context/WORK-SPLIT-20261219_system-ui.md`
เวอร์ชันเป้าหมาย: pre-release `0.20.0-ui.N` บน `dev/yermirr` (N เพิ่มทีละงาน) ปล่อยจริงเมื่อเสร็จทุก task (Q2 ตอบแล้ว) ปัจจุบัน `dev/sacottish` และ `dev/yermirr` = 0.19.12 (T0 เสร็จแล้ว)

## เริ่มที่นี่สำหรับ Codex ของ yermirr

1. ทำงานบน `dev/yermirr` (ทันกับ `dev/sacottish` 0.19.12 แล้ว ดู T0) แตก branch ย่อย `dev/yermirr-<เรื่อง>` ได้ PR เข้า `dev/yermirr`
2. อ่าน `docsAgent/AGENT_RULES.md` และ `AGENTS.md` แล้วอ่านแผนนี้ทั้งไฟล์ คำถามทุกข้อตอบแล้ว (ดูหัวข้อคำถาม Q)
3. build ได้เฉพาะกลุ่มที่ตาราง "สถานะอนุมัติรายกลุ่ม" ท้ายไฟล์เขียนว่า approved เปลี่ยนสถานะเป็น approved ได้เฉพาะ Sacottish
4. สิทธิ์: แก้โค้ด UI ได้เต็มที่ ห้ามกระทบระบบ (Q3) เพิ่มมอดสาย UI เองได้ (Q4) เวอร์ชัน `0.20.0-ui.N` ปล่อยจริงเมื่อเสร็จทุก task (Q2)
5. ภาพอ้างอิงทุกภาพ (PDF และภาพที่ส่งเพิ่ม) ไม่อยู่ใน repo เพราะไม่ทราบเจ้าของสิทธิ์ อยู่ในโฟลเดอร์ไฟล์ของโปรเจกต์ `agent-plans/ui-yermirr/` (`UIchange.pdf`, `refs/mainmenu_ref.jpg`, `refs/act3_ref.jpg`, `refs/theme_buttons_ref.png`) ขอจาก Sacottish ได้ แผนนี้บรรยายภาพเป็นข้อความไว้แล้ว ห้ามใส่ภาพอ้างอิงลงแพ็ก
6. ทุกงานต้องมีภาพก่อน-หลังให้ Sacottish ดู และบอกเสมอว่าอะไรต้องตรวจในเกม

## ที่มา

Sacottish รวบรวมสิ่งที่อยากเปลี่ยนไว้ใน `UIchange.pdf` (ไฟล์อยู่ในโฟลเดอร์ไฟล์ของโปรเจกต์ `agent-plans/ui-yermirr/UIchange.pdf` ไม่ได้ใส่ใน repo เพราะมีภาพอ้างอิงที่ไม่ทราบเจ้าของสิทธิ์ และ repo เป็นสาธารณะ) สรุปทีละหน้า:

| หน้า | สิ่งที่ขอ | ชนิดงาน |
|---|---|---|
| 1 | หาข้อมูลแอนิเมชันตอนร่ายเวท (วงเวทหมุนรอบตัว + แถบเวลาร่าย "1.2s") แบบใน Raven's High Fantasy **แล้วนำมาใช้ในแพ็กของเรา** (Sacottish 2026-12-20: อยากให้มีวงเวทคล้ายแบบนั้นตอนร่ายเวท) | ศึกษา แล้วทำจริง (U6) |
| 1 | หาข้อมูลแอนิเมชันบทสนทนาของ NPC (ชื่อ + หลอดเลือด + ข้อความลอยเหนือหัว "You said that last week too.") แบบใน Raven's | ศึกษาแล้ว (ด้านล่าง) ทำจริงใน U7 |
| 2-8 | พื้นหลังสมุดเควสรายกลุ่ม เรียง Act 1-6, Build, Other (+ Start Here) พร้อมภาพอ้างอิงทุกบท | ทำจริง |
| 3 | ออกแบบหน้ารายชื่อบท (Start Here, Early Game, ... Building) ให้แต่ละกลุ่มมีหน้าตาของตัวเอง | ทำจริง |
| 9 | ออกแบบ "วง" (รูปทรง/การวาง) ของต้นไม้สกิลใหม่ ตอนนี้เป็นเสาตรงหลายเสาบนพื้นสีเรียบ | ทำจริง |
| 10 | หน้าจอบริหาร (Manage: "No towns yet") ออกแบบใหม่ | ทำจริง |
| 10-11 | หน้าจัดการทหาร (Army: Groups and uniforms / Soldier roster) ออกแบบใหม่ | ทำจริง |
| 11 | ธีมเมนูในเกม (Game Menu ตอนกด Esc) | ทำจริง |
| 12 | เมนูหลักทำแอนิเมชันใหม่ ให้ออกแนว medieval fantasy | ทำจริง |
| 12 | A-1 หาข้อมูลเสียงบรรยากาศแบบ Ascendra แล้วเอามาใช้กับแพ็กเรา (Sacottish 2026-12-20) | ศึกษาแล้ว ทำจริงใน U8 |
| 12 | A-2 หาข้อมูลแอนิเมชันตัวละคร (ท่าวิ่ง ท่าหยิบของ) แล้วเอามาใช้ (Sacottish 2026-12-20) | ศึกษาแล้ว ทำจริงใน U9 |

แผนนี้รวมงานทั้งหมดไว้ที่เดียวเพื่อให้ yermirr หยิบไปทำทีละข้อ แต่ละข้อ build, ทดสอบ และปล่อยแยกกัน

## ผลศึกษาเบื้องต้น (Claude 2026-12-20)

ที่มา: เปิดไฟล์แพ็ก Raven's High Fantasy 0.4.4 (CurseForge file 10403981) ดูรายชื่อมอดใน `config/crash_assistant/modlist.json`, config และ resource pack ของแพ็ก ไม่ได้เปิดเกม ข้อมูลมอดจาก Modrinth API และหน้า Modpack Index

| เรื่อง | Raven's ใช้อะไร | เรามีแล้ว | ต้องเพิ่ม |
|---|---|---|---|
| วงเวทตอนร่าย (S1) | **Neo Magic Circles - ISAS Addon** 1.0.2 (CurseForge, ผู้ทำ Xmat5 พอร์ตจาก Magic Circles ของ NoEndMan): มอด client วาดวงเวทตอนร่ายเวทของ Iron's Spells ขนาดตามเวลาร่าย สีตามสำนักเวท เวทที่ร่ายทันทีไม่มีวง รองรับ Iris shader | Iron's Spells 3.x | Neo Magic Circles (client) ตัวเดียว ลายวงเปลี่ยนได้ด้วย resource pack ของเราเอง |
| บทสนทนา NPC (S2) | **RPG Dialogue** 1.1.4 (ห้องสมุดบทสนทนา: หน้าต่างคุยพร้อมรูปผู้พูด ตัวเลือกตอบมีเลข หลายเวอร์ชันต่อบท และ "murmur" ข้อความลอยเหนือหัว NPC ทั้งหมดเขียนเป็น datapack ไม่ต้องมี Java) + **RPG Villagers** 1.3.3 (ชื่อชาวบ้าน เช่น "Hilda the Mason", บทคุย, ชาวบ้านคุยกันเอง, murmur ตอนเดินผ่าน, ร้านเหล้าในทุกหมู่บ้าน) ทั้งคู่ของ Pixel Dream Studios ARR แต่อนุญาตให้ใส่ในแพ็กได้ ต้องลงทั้ง client และ server | `towntalk`, NPC ของ `dragonfall-kingdoms` | RPG Dialogue (บังคับ) และ RPG Villagers (เลือกได้) |
| เสียงบรรยากาศ (S3) | **AmbientSounds** 6.3.12 (CreativeMD, LGPL, client) + resource pack ของแพ็กเองที่ `assets/ambientsounds/basic/regions` และ `features` + **Reactive Music** 1.3.5 (เพลงเปลี่ยนตามสถานการณ์ มีเพลงแนวแฟนตาซี/เคลติก GPL) Ascendra ก็ใช้ AmbientSounds 6 | `sound-physics-remastered` | AmbientSounds + CreativeCore, Reactive Music |
| ท่าวิ่ง ท่าหยิบของ (S4) | **Entity Model Features + Entity Texture Features** (client) + resource pack **Fresh Animations** และส่วนขยายท่าผู้เล่นของ FreshLX + ชุด **EMF Compat** (stradat, GPL) ให้ท่าใหม่ทำงานกับ Not Enough Animations, Better Combat, Iron's Spells, Create, Carry On | `not-enough-animations`, `playeranimator`, `carry-on`, Better Combat | EMF, ETF, Fresh Animations (+ Player extension), EMF Compat: Core และตัวที่ตรงกับมอดเรา |

## เป้าหมาย

หน้าตาของแพ็กทั้งหมดเป็นแนว medieval fantasy ชุดเดียวกัน (สี ฟอนต์ กรอบ) ตั้งแต่เมนูหลักจนถึงหน้าจอที่แพ็กทำเอง และมีเอกสารศึกษา 4 เรื่องให้ Sacottish เลือกว่าจะทำต่อไหม

### กติกาที่ใช้ทุกข้อ

- **ภาพอ้างอิงใน PDF เป็นแรงบันดาลใจเท่านั้น** ห้ามใส่ไฟล์ภาพเหล่านั้นลงแพ็กหรือ repo ทุกภาพในแพ็กต้องวาดเอง สร้างจากโค้ด หรือมีสัญญาอนุญาตที่ให้ใช้ซ้ำได้ (เก็บที่มาไว้ข้างไฟล์)
- ห้ามคัดลอก texture, layout FancyMenu, shader หรือ config จาก Raven's High Fantasy, Ascendra, Ambient Odyssey (สงวนสิทธิ์ทั้งหมด) ใช้ได้แค่แนวคิด
- ทุกข้อเป็นฝั่ง client ยกเว้นที่ระบุ จึงไม่กระทบโลก
- ไฟล์ generated ห้ามแก้มือ (ดูตารางใน `AGENTS.md`) ถ้าต้องเปลี่ยนสิ่งที่ generator เขียน ให้แก้ generator หรือขอฝั่งระบบ

## งานแยกเป็น 4 กลุ่ม

### กลุ่ม S: ศึกษา (ไม่แตะแพ็ก เขียนแค่ `docsAgent/context/`)

- [ ] S1: วงเวทและแถบเวลาร่าย: Raven's ใช้มอดอะไร (เปิด zip ของแพ็ก ดู `mods/` และ config) เทียบกับของที่เรามีแล้ว (Iron's Spells มีแถบร่ายของตัวเอง, `playeranimator`) บอกว่าเพิ่มได้ไหม มอดเข้ากับ 1.21.1 NeoForge ไหม กระทบ FPS แค่ไหน
  - S1 ไม่ใช่แค่ศึกษา: ผลต้องเลือกวิธีที่จะทำจริงใน U6 พร้อมภาพร่างวงเวทของเราเอง (ห้ามใช้ texture วงเวทของ Raven's)
- [ ] S2: บทสนทนา NPC ลอยเหนือหัว: Raven's ใช้มอดอะไร เทียบกับ `towntalk` และ NPC ของ `dragonfall-kingdoms` (`KingdomNpcRenderer.java`) ว่าทำเองใน compat ได้ไหม (ถ้าต้องแตะ compat ต้องประสานฝั่งระบบ)
- [ ] S3 (A-1): เสียงบรรยากาศแบบ Ascendra (ตาม biome/เวลา/ในถ้ำ) มอดหรือ resource ที่ใช้, ขนาดไฟล์, สิทธิ์ใช้เสียง เทียบกับ `sound-physics-remastered` ที่มีแล้ว
- [ ] S4 (A-2): แอนิเมชันตัวละคร (วิ่ง หยิบของ) เทียบกับ `not-enough-animations` และ `playeranimator` ที่มีแล้ว มีมอดอื่นที่ชนกันไหม (Better Combat, Epic Knights)
- ผลลัพธ์: `docsAgent/context/STUDY-YYYYMMDD_<เรื่อง>.md` เรื่องละไฟล์ แต่ละไฟล์จบด้วยตัวเลือก ก/ข/ค ให้ Sacottish เลือก ถ้าเลือกเพิ่มมอดจะเปิดแผนใหม่ (การเพิ่มมอดเป็นงานฝั่งระบบตาม WORK-SPLIT ดู Q4)

### กลุ่ม Q: สมุดเควส (ต่อจาก PLAN-20261218-03 ที่ approved แล้ว)

- [ ] Q-a: พื้นหลัง 8 ชุดตามลำดับใน PDF: `act1` … `act6`, `build`, `default` (ใช้กับ Other และ Start Here) ใน namespace `dragonfall` วิธีทำและเครื่องมือดูตัวอย่างอยู่ที่ `docsAgent/context/quest-backgrounds/README.md` (shader ของ Certain Questing Additions วาดจากโค้ด หรือภาพ PNG วางเป็น `images` ของบท)
- [ ] Q-b: หน้ารายชื่อบท (PDF หน้า 3): แต่ละกลุ่มมีไอคอน สีหัวข้อ หรือแถบพื้นของตัวเอง ทำได้เท่าที่ FTB Quests + CQA รองรับ (ไอคอนกลุ่ม, สีข้อความ, ธีม `ftbquests` resource) ต้องเช็กก่อนว่าปรับอะไรได้บ้าง ส่วนที่อยู่ใน `.snbt` ต้องขอฝั่งระบบให้ `tools/gen_quests.py` เขียน
- [ ] ชื่อบทล่าสุดหลัง PLAN-20261218-05 (Act เส้นเดียว) ต้องยืนยันกับฝั่งระบบว่า `act1`-`act6` ผูกกับบทไหน (README บอกว่าอาจย้ายภาพมังกร/หลุมดำ)
- ข้อสังเกต: PDF ให้ Act 3 เป็นกังหันลมฤดูใบไม้ร่วง แต่บท Act 3 เป็นเรื่องใต้ดิน ดู Q5

### กลุ่ม T: ต้นไม้สกิล (PDF หน้า 9)

- ต้นไม้ทุกหน้าสร้างโดย `tools/gen_blessings.py` (มอด Pufferfish's Skills `skills` 0.19.2) ตำแหน่งของแต่ละโหนดคำนวณในฟังก์ชันวาง layout (`x`/`y` ประมาณบรรทัด 391-460) พื้นหลังคือ `bg` ของแต่ละหน้า (ตอนนี้เป็น texture บล็อก vanilla เช่น `amethyst_block`)
- [ ] T-a: ออกแบบรูปทรงใหม่ (เช่น วงกลมรอบราก, กิ่งแผ่ออกเป็นพัด, หรือรูปทรงต่างกันตามสาย Class / เผ่า / เวท) วาดเป็นภาพร่างก่อน ให้ Sacottish เลือก
- [ ] T-b: แก้เฉพาะส่วนคำนวณตำแหน่งใน `tools/gen_blessings.py` (ไม่แตะค่าพลัง ชื่อ id หรือเงื่อนไขปลดล็อก) แล้วรัน generator ตาม Q3 (ก)
- [ ] T-c: พื้นหลังต้นไม้วาดเอง ต่อหน้าหรือต่อสาย วางที่ `pack/kubejs/assets/dragonfall/textures/skills/` แล้วเปลี่ยน `bg` ใน generator

### กลุ่ม U: หน้าจอและเมนู

- [ ] U1: ชุดธีมกลาง: พาเลต กรอบ nine-slice ปุ่ม 3 สถานะ แถบเลื่อน ช่องไอเท็ม ตรามังกร ให้ U2-U5 ใช้ร่วมกัน ใช้ร่างทิศทางเดิมของ PLAN-20261216-01 (A Iron Forge, B Kingdom Ledger, C Dragon Scale, ไฟล์ `agent-plans/ui-theme/variants_sheet.png` ในโฟลเดอร์ไฟล์ของโปรเจกต์) เป็นจุดเริ่ม ดู Q1
- [ ] U2: ธีม Game Menu (Esc): ปุ่มและพื้นหลังผ่าน sprite `textures/gui/sprites/widget/button*` ใน `pack/kubejs/assets/minecraft/` (ไม่ต้องเพิ่มมอด) หรือผ่าน FancyMenu ถ้าทำ U3 ต้องเช็กก่อนว่าปุ่มม่วงตอนนี้มาจากมอดตัวไหน
- [ ] U3: เมนูหลักแนว medieval fantasy พร้อมแอนิเมชัน: เพิ่ม FancyMenu (+ Konkrete, Melody) และอาจเพิ่ม Drippy Loading Screen ให้หน้าโหลดเข้าชุดกัน ภาพพื้นหลังซ้อนชั้น (ปราสาท ธง เปลวไฟ หมอก ใบไม้ปลิว) เป็น APNG หรือหลายชั้นเลื่อนต่างความเร็ว โลโก้วาดใหม่เป็นคำว่า Onitensia (Q6)
- [ ] U6: วงเวทตอนร่ายเวท (ต่อจาก S1, Sacottish 2026-12-20): ตอนผู้เล่นร่ายเวทของ Iron's Spells ให้มีวงเวทลวดลายรูนหมุนรอบตัว/ใต้เท้า และแถบเวลาร่าย ทางเลือกที่ S1 ต้องเทียบ: (ก) เพิ่มมอดที่ Raven's ใช้ถ้าเข้ากับ Iron's Spells ได้ (ข) ทำเองด้วย KubeJS client script วาดวงจาก texture วาดเอง ฟังตอนเริ่ม/จบการร่าย (ค) resource pack ทับ texture/particle ของ Iron's Spells ถ้ามอดมีวงเวทอยู่แล้ว สีวงตามสำนักเวท (ไฟ น้ำแข็ง สายฟ้า ฯลฯ) ถ้าทำได้ ต้องเช็ก FPS ตอนร่ายพร้อมกันหลายคน
- [ ] U7: บทสนทนา NPC: เพิ่ม RPG Dialogue แล้วเขียนบทคุยเป็น datapack ใน `pack/kubejs/data/` ให้ NPC ของเรา (ชาวบ้าน, NPC ประจำเมืองของ kingdoms) มี murmur ลอยเหนือหัวและหน้าต่างคุยภาษาไทย/อังกฤษ ปิด `example_content` ของมอด ส่วน RPG Villagers ดู Q8 (yermirr เพิ่มมอดเองได้ตาม Q4) เพราะเพิ่มร้านเหล้าในหมู่บ้าน (worldgen) และอาจซ้ำกับ `towntalk` และระบบตั้งชื่อเดิม
- [ ] U8: เสียงบรรยากาศ: เพิ่ม AmbientSounds (+ CreativeCore) และ Reactive Music ทำชุดเสียงของเราเอง (ป่า ทะเลทราย หิมะ ถ้ำ เมือง Nether/Aether ตามบท) ใน `pack/kubejs/assets/ambientsounds/` ห้ามเอาไฟล์เสียงจาก resource pack ของ Raven's/Ascendra ใช้เสียงที่มีสัญญาอนุญาตเปิด (CC0/CC-BY พร้อมเครดิต) หรือเสียงในตัวมอด
- [ ] U9: ท่าตัวละคร: เพิ่ม EMF, ETF, EMF Compat (Core, Not Enough Animations, Better Combat, Iron's Spells, Create, Carry On) และ resource pack Fresh Animations + Player extension จาก Modrinth/CurseForge (packwiz ดาวน์โหลดเอง ไม่แจกไฟล์ซ้ำ) เปิดเป็นค่าเริ่มต้นผ่าน `pack/config/defaultoptions` ต้องเช็ก FPS และว่าชนกับ Epic Knights / Better Combat / ชุดเกราะไหม
- [ ] U4: หน้าจอบริหาร (Manage) และ U5: หน้าจัดการทหาร (Army ทั้งแท็บ Groups and uniforms และ Soldier roster): ทั้งคู่เป็นโค้ด Java ใน `compat/dragonfall-kingdoms` (`MilitaryScreen.java`, หน้าจอบริหารที่ใช้ข้อความ `manage.*` ผ่าน `Manage.java`/`BoardScreen.java`) สีและขนาดเขียนตรงในโค้ด งานนี้แยกเป็น
  - ฝั่ง yermirr: ภาพ mockup แต่ละหน้าจอ (Figma หรือ PNG) + texture กรอบ/ปุ่ม/ไอคอนช่องเกราะ
  - yermirr (Codex) แก้โค้ดวาดหน้าจอ Java เองได้ตาม Q3 (ก) ไม่แตะ packet/logic ฝั่ง server, build ต้องผ่าน CI และ jar ต้องตรงกันทั้ง client และ server
  - ข้อที่เห็นจาก PDF ที่ควรแก้ไปด้วย: ข้อความตัดท้าย ("Click a slot to pick, right-…"), ปุ่ม Issue ที่ปิดอยู่ดูเหมือนปุ่มกดได้, ช่อง New group name ล้นปุ่ม, หน้าว่าง "No towns yet" มีพื้นที่ว่างใหญ่ด้านขวา

## Tasks รวม (ทำทีละกลุ่ม ลำดับแนะนำ)

- [x] T0 (เสร็จ 2026-12-20, merge commit 9aea4cf ตามที่ Sacottish เลือก): ทำ `dev/yermirr` ให้ทัน `dev/sacottish` (0.12.5 → 0.19.12) ก่อนเริ่ม ไม่งั้นไฟล์เควส ต้นไม้สกิล และ compat จะชนกันหนัก ให้ Sacottish หรือ yermirr merge `dev/sacottish` เข้า `dev/yermirr` (agent ไม่ merge เอง)
- [ ] T1: กลุ่ม S (S1-S4) ผลเบื้องต้นอยู่ด้านบนแล้ว เหลือเช็กเวอร์ชันล่าสุด dependency และสิทธิ์ใช้ แล้วทำ U6-U9 (เพิ่มมอดเป็นรอบเดียวกันได้ ฝั่ง client ส่วนใหญ่ ยกเว้น RPG Dialogue/Villagers)
- [ ] T2: U1 ธีมกลาง + ภาพตัวอย่างให้ Sacottish เลือก
- [ ] T3: กลุ่ม Q (พื้นหลังสมุดเควส) งานที่มีแผน approved อยู่แล้ว
- [ ] T4: U2 Game Menu และ U3 เมนูหลัก
- [ ] T5: กลุ่ม T ต้นไม้สกิล และ U6 วงเวท (หลังผล S1)
- [ ] T6: U4, U5 หน้าจออาณาจักร (ต้องมี mockup ที่ Sacottish อนุมัติก่อน)
- [ ] ทุกงานที่ปล่อยให้ผู้เล่น: รัน generator ที่เกี่ยวข้อง (`gen_quests.py`, `gen_blessings.py`, `gen_modlist.py`, `scripts/sync-mods.sh`) ให้ไม่มี diff, bump `version` ใน `pack/pack.toml`, เพิ่มบรรทัดใน `ci/client-test.txt` (ทุกข้อเป็นฝั่ง client), `tools/agent_check.sh` ผ่าน
- [ ] ทุกงาน: ภาพก่อน-หลังใน `docsAgent/context/ui-redesign/` ให้ Sacottish ดูก่อนปล่อย

## ไฟล์ที่จะแตะ (รวมทุกกลุ่ม)

- `docsAgent/context/STUDY-*.md`, `docsAgent/context/ui-redesign/**` (ใหม่)
- `pack/kubejs/assets/dragonfall/shaders/core/*`, `pack/kubejs/assets/dragonfall/textures/quests/*` (กลุ่ม Q)
- `pack/kubejs/assets/dragonfall/textures/skills/*`, `tools/gen_blessings.py` (เฉพาะส่วนตำแหน่งและ `bg`) และ output ของมัน `pack/kubejs/data/dragonfall/puffish_skills/**` (generated)
- `pack/kubejs/assets/minecraft/textures/gui/**` (ธีมปุ่ม/sprite)
- `mods.csv`, `tools/mod_info.tsv`, `pack/mods/*.pw.toml` (generated), `docs/MODLIST.md` (generated) ถ้าเพิ่ม FancyMenu ฯลฯ
- `pack/config/fancymenu/**`, `pack/config/drippyloadingscreen/**` (ใหม่)
- `compat/dragonfall-kingdoms/src/main/java/dev/dragonfall/kingdoms/client/*` และ `assets/dragonfall_kingdoms/textures/gui/*` (U4, U5 ตาม Q3)
- `pack/pack.toml` (version), `ci/client-test.txt`, `docsAgent/STATE.md`

## กระทบโลก/เซิร์ฟเวอร์เดิม

- กลุ่ม S, Q, U1-U3 ไม่กระทบโลก (client เท่านั้น มอดใหม่ side=client ไม่ลงเซิร์ฟเวอร์)
- กลุ่ม T: ถ้าเปลี่ยนแค่ตำแหน่งโหนดและพื้นหลัง แต้มที่ผู้เล่นลงไว้ไม่หาย (id ของสกิลไม่เปลี่ยน) ต้องเช็กในเกมว่าโลกเดิมยังเห็นสกิลที่ปลดแล้วครบ
- U4, U5: jar ของ compat ต้องตรงกันทั้ง client และ server เหมือนทุกครั้ง

## ความเสี่ยง

- R1: `dev/yermirr` ตามหลังมาก ถ้าไม่ทำ T0 ก่อน การ merge กลับจะชนทั้ง `gen_quests.py`, `gen_blessings.py` และ compat
- R2: งาน UI กับงานระบบแตะไฟล์เดียวกัน (`gen_blessings.py`, `gen_quests.py`, compat) ต้องตกลงขอบเขตก่อน (Q3) ไม่งั้นทับกัน
- R3: FancyMenu เพิ่มเวลาเปิดเกม และอาจชนกับมอดที่แต่งเมนูหลักอยู่แล้ว (เมนูหลักตอนนี้มีโลโก้ Aquamirae และปุ่มข้างที่มาจากมอดอื่น) ต้องไล่ดูว่ามาจากมอดไหน
- R4: `kubejs/assets` อาจโดน resource pack ของมอดอื่นทับ texture vanilla ต้องเช็กในเกม
- R5: พื้นหลังเควสที่สว่าง (Act 1-3, Build) อาจทำให้ไอคอนเควสอ่านยาก ต้องลดความสว่างหรือใส่ vignette
- R6: Agent เปิดเกมไม่ได้ ทุกข้อต้องตรวจในเกมโดยคน

## คำถาม Q (คนต้องตอบก่อน approved)

- Q1: ธีมกลางใช้ทิศทางไหน: A เหล็กดำ (Iron Forge), B ไม้เข้มกับกระดาษ (Kingdom Ledger, ตรงกับบอร์ดอาณาจักรตอนนี้), C หินชนวนเกล็ดมังกร หรือให้ yermirr เสนอใหม่ แผน PLAN-20261216-01 (ร่างธีม UI เดิม ยังไม่อนุมัติ) ให้ถือว่าแผนนี้แทนที่ไหม
  - **ตอบแล้ว (Sacottish 2026-12-20, ส่งภาพอ้างอิง):** ไม่ใช้ A/B/C เดิม ใช้แนวตามภาพอ้างอิงหน้า Options: ปุ่มสี่เหลี่ยมพื้นน้ำตาลเทาเข้ม (ราว `#3A342C`) ขอบเข้มบาง 1 px มีเงาด้านในเล็กน้อย ตัวอักษร pixel สีครีม (ราว `#E8E0CC`) จัดกลาง ปุ่มที่ hover/เลือกอยู่มีลายเถาวัลย์สีทอง (ราว `#C8961E`) ที่มุมซ้ายบนกับมุมขวาล่าง เรียบ ไม่มันวาว ไม่มีไล่สี ใช้ภาษาภาพนี้กับ U1-U5 ทั้งหมด (สีที่ระบุเป็นค่าประมาณจากภาพ ปรับได้)
- Q2: เลขเวอร์ชัน: แนะนำให้ `dev/yermirr` ใช้ pre-release `0.20.0-ui.N` (N เพิ่มทีละงาน) แล้วปล่อยจริงพร้อมกันตอน merge เข้า main ตกลงไหม
  - **ตอบแล้ว (Sacottish 2026-12-20):** ใช้ `0.20.0-ui.N` บน `dev/yermirr` และปล่อยจริงเมื่อเสร็จทุก task เท่านั้น
- Q3: ขอบเขตไฟล์ที่ใช้ร่วมกับฝั่งระบบ: (ก) yermirr แก้ได้เฉพาะส่วนตำแหน่ง/พื้นหลังใน `gen_blessings.py` และโค้ดวาดหน้าจอใน `compat/dragonfall-kingdoms/.../client/` เอง หรือ (ข) yermirr ทำแค่ภาพและ mockup แล้วฝั่ง Sacottish + Claude เป็นคนแก้โค้ด (แนะนำ ก สำหรับต้นไม้สกิล, ข สำหรับ compat เพราะเป็น scope อ่อนไหว)
  - **ตอบแล้ว (Sacottish 2026-12-20): ก** Codex ของ yermirr แก้โค้ดได้เต็มที่ เฉพาะส่วนที่เป็น UI (การวาด ตำแหน่ง สี texture layout ข้อความที่แสดง) ทั้งใน `tools/gen_blessings.py` และ `compat/dragonfall-kingdoms/.../client/` ห้ามกระทบระบบที่วางไว้แล้ว: ค่าพลัง เงื่อนไขปลดล็อก id ของสกิล packet/ข้อมูลที่ส่งระหว่าง client กับ server logic ฝั่ง server และรูปแบบข้อมูลที่บันทึกในโลก ถ้างาน UI ต้องการข้อมูลใหม่จากฝั่ง server ให้ขอฝั่ง Sacottish ทุก build ของ compat ต้องผ่าน CI และ jar ตรงกันทั้ง client และ server
- Q4: การเพิ่มมอดที่มาจากงาน UI (FancyMenu, Konkrete, Melody, Drippy และมอดจากผลศึกษา S1-S4) ให้ yermirr เพิ่มเองใน `mods.csv` ได้ไหม หรือส่งให้ฝั่งระบบ (WORK-SPLIT ระบุว่ามอดเป็นงานระบบ)
  - **ตอบแล้ว (Sacottish 2026-12-20):** yermirr เพิ่มมอดที่มาจากงาน UI เองได้ (แถวใน `mods.csv` + `tools/mod_info.tsv` + dependency ครบ + `scripts/sync-mods.sh`) ตามกติกาเดิมใน `AGENTS.md` ส่วนการลบมอดหรือมอดที่เปลี่ยน worldgen ยังต้องขออนุมัติแยก
- Q5: Act 3 ใช้ภาพกังหันลมฤดูใบไม้ร่วงตาม PDF จริงไหม เพราะเนื้อเรื่อง Act 3 เป็นใต้ดิน (The Deep Below) และหลังแผน Act เส้นเดียว ภาพมังกร/หลุมดำผูกกับบทไหน
  - **ตอบแล้ว (Sacottish 2026-12-20):** Act 3 ใช้ภาพกังหันลมตาม PDF, ภาพหลุมดำใช้กับ Act สุดท้าย
  - Q5b (ใหม่): บน `dev/sacottish` ตอนนี้สายหลักมี 7 Act (`tools/gen_quests.py`): 1 The Wanderer, 2 Beasts of the Wild, 3 The Deep Below, 4 Skies and Stars (Aether), 5 The Burning Depths (Nether), 6 The Gathering Dark, 7 The End of Days แต่ PDF มีภาพ 6 Act ข้อเสนอ: Act 1-3 ตาม PDF, Act 4 วาดใหม่เป็นเกาะลอยฟ้า/ดวงดาว, Act 5 ใช้ภาพผาภูเขาไฟ (PDF Act 4), Act 6 ใช้ภาพมังกรเหนือปราสาท (PDF Act 5), Act 7 หลุมดำ ไฟล์พื้นหลังจึงเป็น `act1`-`act7` + `build` + `default` (ต้องให้ฝั่งระบบผูก `act7` ใน `gen_quests.py`)
  - **ตอบแล้ว (Sacottish 2026-12-20, ส่งภาพอ้างอิง Act 3 ใหม่):** Act 3 เปลี่ยนเป็นภาพอ้างอิงใหม่: ซากโถงโค้งแบบโกธิกในร่ม เสาหินแตกมีมอส รากไม้/หนวดสีแดงเข้มเลื้อยพันเสา แสงฟ้าลอดหน้าต่างโค้งแหลม พื้นหินแผ่นแตกมีหญ้าขึ้น ลายเส้นการ์ตูนลงสีเรียบ (แทนกังหันลมใน PDF) Act ที่ไม่มีภาพอ้างอิงให้ใช้ภาพ Other (เนบิวลา, ไฟล์ `default`) ไปก่อน ตารางที่ใช้:

| Act | ไฟล์ | ภาพ |
|---|---|---|
| 1 The Wanderer | `act1` | ทุ่งหญ้าเขียว ยอดเขาแหลม (PDF Act 1) |
| 2 Beasts of the Wild | `act2` | เทือกเขาหิมะ หุบเขา ลำธาร (PDF Act 2) |
| 3 The Deep Below | `act3` | ซากโถงโกธิกมีรากพัน (ภาพอ้างอิงใหม่) |
| 4 Skies and Stars | `default` | Other ไปก่อน |
| 5 The Burning Depths | `act5` | ผาภูเขาไฟในหมอกทอง (PDF Act 4) |
| 6 The Gathering Dark | `act6` | มังกรแดงเหนือปราสาท (PDF Act 5) |
| 7 The End of Days | `act7` | หลุมดำ (PDF Act 6, Act สุดท้าย) |
| สายสร้าง | `build` | ซากสะพานส่งน้ำกับหอคอย |
| Start Here และบทอื่น | `default` | เนบิวลา (Other) |

  ถ้า Sacottish ต้องการให้ Act 5-6 ใช้ Other ด้วย แก้ตารางนี้ได้ ฝั่งระบบต้องผูก `act7` ใน `gen_quests.py`
- Q6: เมนูหลัก: เก็บโลโก้ "Onitensei Empires / Oni Empires" แบบตอนนี้ไว้ หรือวาดใหม่ และอยากได้ฉากแบบไหน (ปราสาทกลางคืน, หมู่บ้านในหุบเขา, มังกรบินผ่าน)
  - **ตอบแล้ว (Sacottish 2026-12-20):** เปลี่ยนใหม่หมด โลโก้วาดใหม่ใช้คำว่า **Onitensia** (ไม่ใช้ "Onitensei Empires / Oni Empires" แล้ว) ฉากพื้นหลังให้ yermirr เสนอภาพร่างแนว medieval fantasy ให้เลือก
  - ภาพอ้างอิงฉากเมนูหลัก (Sacottish 2026-12-20): ภาพวาดสไตล์สีน้ำ/แอนิเมชันอบอุ่น ทุ่งข้าวสาลีสีทองตอนบ่าย เนินเขาใหญ่ด้านหลังโทนเขียวไล่เป็นส้มทอง หมู่บ้านหลังคาแดงกับหอคอยเล็กทางขวา ท้องฟ้าฟ้าอมเขียวมีเมฆชมพู ม้ากับนักเดินทางกลางทุ่ง ใบไม้กรอบภาพมุมขวาบน แอนิเมชันที่เข้ากัน: ข้าวสาลีไหว เมฆลอย ใบไม้ไหว แสงอาทิตย์ระยิบ ภาพอ้างอิงเป็นแฟนอาร์ตตัวละครของเกมอื่น ห้ามวาดตัวละครเหล่านั้น ใช้แค่บรรยากาศ
  - ขอบเขต: แผนนี้เปลี่ยนเฉพาะโลโก้และข้อความบนเมนูหลัก/หน้าโหลด ชื่อแพ็กใน `pack/pack.toml`, README และหน้า CurseForge ไม่เปลี่ยน เว้นแต่ Sacottish สั่งเพิ่ม
- Q8: RPG Villagers: เอาด้วยไหม ได้ชื่อชาวบ้าน บทคุย ชาวบ้านคุยกันเอง แต่เพิ่มร้านเหล้าในหมู่บ้านใหม่ (worldgen, ไม่กระทบหมู่บ้านที่สร้างไปแล้ว) และต้องเช็กว่าชนกับ `towntalk` และ NPC ของ kingdoms ไหม ถ้าไม่เอา ใช้ RPG Dialogue ตัวเดียวแล้วเขียนบทเอง
  - **ตอบแล้ว (Sacottish 2026-12-20):** ใช้ตามความเหมาะสม แต่ต้องตรวจก่อนว่าตัวไหนใช้แล้วไม่กระทบ ก่อนเพิ่ม RPG Villagers ใน U7 ให้ตรวจและบันทึกผลในบันทึก build: (1) ชนกับ `towntalk`, `villager-recruits`, MineColonies และ NPC ของ `dragonfall-kingdoms` ไหม (ชื่อ บทคุย การคลิกขวา) (2) ปิดร้านเหล้า/worldgen ได้ไหมด้วย config หรือ datapack ถ้าปิดไม่ได้ ต้องแจ้ง Sacottish ก่อน (3) smoke test ฝั่ง server ไม่มี error ถ้าเจอผลกระทบที่แก้ไม่ได้ ใช้ RPG Dialogue ตัวเดียวแล้วเขียนบทเอง
- Q7: แผนนี้อนุมัติทีละกลุ่มได้ไหม (เช่น อนุมัติกลุ่ม S และ Q ก่อน แล้ว U กับ T รอ mockup)
  - **ตอบแล้ว (Sacottish 2026-12-20):** อนุมัติทีละกลุ่มได้ สถานะรายกลุ่มอยู่ในตารางด้านล่าง กลุ่มที่ยังไม่ approved ห้าม build

## สถานะอนุมัติรายกลุ่ม

| กลุ่ม | งาน | สถานะ |
|---|---|---|
| S + U6-U9 | ศึกษา และเพิ่มวงเวท บทพูด NPC เสียง ท่าตัวละคร | draft |
| Q | พื้นหลังสมุดเควส (รอ Q5b) | draft |
| T | ต้นไม้สกิล | draft (รอ mockup) |
| U1-U5 | ธีมกลาง เมนูเกม เมนูหลัก หน้าจอบริหาร/ทหาร (รอ Q1) | draft |

## บันทึก build (จะเพิ่มตอน /build)
