# PLAN-20261220-02 — งานออกแบบ UI ชุดใหญ่ (ฝั่ง yermirr)

สถานะ: draft
วันที่: 2026-12-20
ผู้ขอ: Sacottish (ส่งเอกสาร `UIchange.pdf` 12 หน้า ในเธรด "วางแผนงานออกแบบ UI ให้ yermirr")
ผู้ทำ: yermirr (กับ Codex) บน `dev/yermirr` ตาม `docsAgent/context/WORK-SPLIT-20261219_system-ui.md`
เวอร์ชันเป้าหมาย: แยกทีละงาน งานละ 1 pre-release บน `dev/yermirr` (ดู Q2) ปัจจุบัน `dev/sacottish` และ `dev/yermirr` = 0.19.12 (T0 เสร็จแล้ว)

## ที่มา

Sacottish รวบรวมสิ่งที่อยากเปลี่ยนไว้ใน `UIchange.pdf` (ไฟล์อยู่ในโฟลเดอร์ไฟล์ของโปรเจกต์ `agent-plans/ui-yermirr/UIchange.pdf` ไม่ได้ใส่ใน repo เพราะมีภาพอ้างอิงที่ไม่ทราบเจ้าของสิทธิ์ และ repo เป็นสาธารณะ) สรุปทีละหน้า:

| หน้า | สิ่งที่ขอ | ชนิดงาน |
|---|---|---|
| 1 | หาข้อมูลแอนิเมชันตอนร่ายเวท (วงเวทหมุนรอบตัว + แถบเวลาร่าย "1.2s") แบบใน Raven's High Fantasy **แล้วนำมาใช้ในแพ็กของเรา** (Sacottish 2026-12-20: อยากให้มีวงเวทคล้ายแบบนั้นตอนร่ายเวท) | ศึกษา แล้วทำจริง (U6) |
| 1 | หาข้อมูลแอนิเมชันบทสนทนาของ NPC (ชื่อ + หลอดเลือด + ข้อความลอยเหนือหัว "You said that last week too.") แบบใน Raven's | ศึกษา |
| 2-8 | พื้นหลังสมุดเควสรายกลุ่ม เรียง Act 1-6, Build, Other (+ Start Here) พร้อมภาพอ้างอิงทุกบท | ทำจริง |
| 3 | ออกแบบหน้ารายชื่อบท (Start Here, Early Game, ... Building) ให้แต่ละกลุ่มมีหน้าตาของตัวเอง | ทำจริง |
| 9 | ออกแบบ "วง" (รูปทรง/การวาง) ของต้นไม้สกิลใหม่ ตอนนี้เป็นเสาตรงหลายเสาบนพื้นสีเรียบ | ทำจริง |
| 10 | หน้าจอบริหาร (Manage: "No towns yet") ออกแบบใหม่ | ทำจริง |
| 10-11 | หน้าจัดการทหาร (Army: Groups and uniforms / Soldier roster) ออกแบบใหม่ | ทำจริง |
| 11 | ธีมเมนูในเกม (Game Menu ตอนกด Esc) | ทำจริง |
| 12 | เมนูหลักทำแอนิเมชันใหม่ ให้ออกแนว medieval fantasy | ทำจริง |
| 12 | A-1 หาข้อมูลเสียงบรรยากาศแบบ Ascendra | ศึกษา |
| 12 | A-2 หาข้อมูลแอนิเมชันตัวละคร (ท่าวิ่ง ท่าหยิบของ) | ศึกษา |

แผนนี้รวมงานทั้งหมดไว้ที่เดียวเพื่อให้ yermirr หยิบไปทำทีละข้อ แต่ละข้อ build, ทดสอบ และปล่อยแยกกัน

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
- [ ] T-b: แก้เฉพาะส่วนคำนวณตำแหน่งใน `tools/gen_blessings.py` (ไม่แตะค่าพลัง ชื่อ หรือเงื่อนไขปลดล็อก) แล้วรัน generator ดู Q3
- [ ] T-c: พื้นหลังต้นไม้วาดเอง ต่อหน้าหรือต่อสาย วางที่ `pack/kubejs/assets/dragonfall/textures/skills/` แล้วเปลี่ยน `bg` ใน generator

### กลุ่ม U: หน้าจอและเมนู

- [ ] U1: ชุดธีมกลาง: พาเลต กรอบ nine-slice ปุ่ม 3 สถานะ แถบเลื่อน ช่องไอเท็ม ตรามังกร ให้ U2-U5 ใช้ร่วมกัน ใช้ร่างทิศทางเดิมของ PLAN-20261216-01 (A Iron Forge, B Kingdom Ledger, C Dragon Scale, ไฟล์ `agent-plans/ui-theme/variants_sheet.png` ในโฟลเดอร์ไฟล์ของโปรเจกต์) เป็นจุดเริ่ม ดู Q1
- [ ] U2: ธีม Game Menu (Esc): ปุ่มและพื้นหลังผ่าน sprite `textures/gui/sprites/widget/button*` ใน `pack/kubejs/assets/minecraft/` (ไม่ต้องเพิ่มมอด) หรือผ่าน FancyMenu ถ้าทำ U3 ต้องเช็กก่อนว่าปุ่มม่วงตอนนี้มาจากมอดตัวไหน
- [ ] U3: เมนูหลักแนว medieval fantasy พร้อมแอนิเมชัน: เพิ่ม FancyMenu (+ Konkrete, Melody) และอาจเพิ่ม Drippy Loading Screen ให้หน้าโหลดเข้าชุดกัน ภาพพื้นหลังซ้อนชั้น (ปราสาท ธง เปลวไฟ หมอก ใบไม้ปลิว) เป็น APNG หรือหลายชั้นเลื่อนต่างความเร็ว โลโก้ Onitensei Empires เดิมใช้ต่อหรือวาดใหม่ ดู Q4 (เพิ่มมอด) และ Q6
- [ ] U6: วงเวทตอนร่ายเวท (ต่อจาก S1, Sacottish 2026-12-20): ตอนผู้เล่นร่ายเวทของ Iron's Spells ให้มีวงเวทลวดลายรูนหมุนรอบตัว/ใต้เท้า และแถบเวลาร่าย ทางเลือกที่ S1 ต้องเทียบ: (ก) เพิ่มมอดที่ Raven's ใช้ถ้าเข้ากับ Iron's Spells ได้ (ข) ทำเองด้วย KubeJS client script วาดวงจาก texture วาดเอง ฟังตอนเริ่ม/จบการร่าย (ค) resource pack ทับ texture/particle ของ Iron's Spells ถ้ามอดมีวงเวทอยู่แล้ว สีวงตามสำนักเวท (ไฟ น้ำแข็ง สายฟ้า ฯลฯ) ถ้าทำได้ ต้องเช็ก FPS ตอนร่ายพร้อมกันหลายคน
- [ ] U4: หน้าจอบริหาร (Manage) และ U5: หน้าจัดการทหาร (Army ทั้งแท็บ Groups and uniforms และ Soldier roster): ทั้งคู่เป็นโค้ด Java ใน `compat/dragonfall-kingdoms` (`MilitaryScreen.java`, หน้าจอบริหารที่ใช้ข้อความ `manage.*` ผ่าน `Manage.java`/`BoardScreen.java`) สีและขนาดเขียนตรงในโค้ด งานนี้แยกเป็น
  - ฝั่ง yermirr: ภาพ mockup แต่ละหน้าจอ (Figma หรือ PNG) + texture กรอบ/ปุ่ม/ไอคอนช่องเกราะ
  - ฝั่งไหนแก้ Java ดู Q3 (compat เป็น scope อ่อนไหว ต้อง build ผ่าน CI และ jar ต้องตรงกันทั้ง client และ server)
  - ข้อที่เห็นจาก PDF ที่ควรแก้ไปด้วย: ข้อความตัดท้าย ("Click a slot to pick, right-…"), ปุ่ม Issue ที่ปิดอยู่ดูเหมือนปุ่มกดได้, ช่อง New group name ล้นปุ่ม, หน้าว่าง "No towns yet" มีพื้นที่ว่างใหญ่ด้านขวา

## Tasks รวม (ทำทีละกลุ่ม ลำดับแนะนำ)

- [x] T0 (เสร็จ 2026-12-20, merge commit 9aea4cf ตามที่ Sacottish เลือก): ทำ `dev/yermirr` ให้ทัน `dev/sacottish` (0.12.5 → 0.19.12) ก่อนเริ่ม ไม่งั้นไฟล์เควส ต้นไม้สกิล และ compat จะชนกันหนัก ให้ Sacottish หรือ yermirr merge `dev/sacottish` เข้า `dev/yermirr` (agent ไม่ merge เอง)
- [ ] T1: กลุ่ม S (S1-S4) ทำคู่ขนานได้ ไม่กระทบแพ็ก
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
- Q2: เลขเวอร์ชัน: แนะนำให้ `dev/yermirr` ใช้ pre-release `0.20.0-ui.N` (N เพิ่มทีละงาน) แล้วปล่อยจริงพร้อมกันตอน merge เข้า main ตกลงไหม
- Q3: ขอบเขตไฟล์ที่ใช้ร่วมกับฝั่งระบบ: (ก) yermirr แก้ได้เฉพาะส่วนตำแหน่ง/พื้นหลังใน `gen_blessings.py` และโค้ดวาดหน้าจอใน `compat/dragonfall-kingdoms/.../client/` เอง หรือ (ข) yermirr ทำแค่ภาพและ mockup แล้วฝั่ง Sacottish + Claude เป็นคนแก้โค้ด (แนะนำ ก สำหรับต้นไม้สกิล, ข สำหรับ compat เพราะเป็น scope อ่อนไหว)
- Q4: การเพิ่มมอดที่มาจากงาน UI (FancyMenu, Konkrete, Melody, Drippy และมอดจากผลศึกษา S1-S4) ให้ yermirr เพิ่มเองใน `mods.csv` ได้ไหม หรือส่งให้ฝั่งระบบ (WORK-SPLIT ระบุว่ามอดเป็นงานระบบ)
- Q5: Act 3 ใช้ภาพกังหันลมฤดูใบไม้ร่วงตาม PDF จริงไหม เพราะเนื้อเรื่อง Act 3 เป็นใต้ดิน (The Deep Below) และหลังแผน Act เส้นเดียว ภาพมังกร/หลุมดำผูกกับบทไหน
- Q6: เมนูหลัก: เก็บโลโก้ "Onitensei Empires / Oni Empires" แบบตอนนี้ไว้ หรือวาดใหม่ และอยากได้ฉากแบบไหน (ปราสาทกลางคืน, หมู่บ้านในหุบเขา, มังกรบินผ่าน)
- Q7: แผนนี้อนุมัติทีละกลุ่มได้ไหม (เช่น อนุมัติกลุ่ม S และ Q ก่อน แล้ว U กับ T รอ mockup)

## บันทึก build (จะเพิ่มตอน /build)
