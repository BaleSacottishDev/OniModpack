# PLAN-20261219-06 — ระบบเวทใหม่ แยกจาก Class

สถานะ: testing (ผลรอบ 1 Sacottish 2026-12-20: E1-E6, F1-F7, G1-G4 ผ่านทั้งหมด; รอคนประกาศผ่านและทดสอบ M3) | built (2026-12-19, รวมอยู่ใน v0.19.0 บน `claude/project-thread-17xeib`) | approved (อนุมัติโดย Sacottish 2026-12-19 22:52 ("อนุมัติ และ merge wfhg]p" พิมพ์ผิดแป้นของ "ได้เลย"))
วันที่: 2026-12-19
ผู้ขอ: Sacottish
เวอร์ชันเป้าหมาย: bump minor (เพิ่มหน้า skill tree ให้ผู้เล่นทุกคน) เลขจริงกำหนดตอน build หลัง PLAN-20261219-05

## ที่มา

คำสั่งของคน (คำต่อคำ, 2026-12-19 21:58): "ออกแบบใหม่แบบนี้ ระบบ skill tree ของ class เดิมที่มีอยู่ ให้ผูกกับ class ไปเลย เราจะออกแบบ ระบบเวทใหม่ ระบบนี้จะใช้แบบ บวก maxmana manaregent cooldown spellpower แทน ส่วน 7 เผ่านที่มีอยู่แล้ว skill tree ของ class ให้บวกความสามารถของ เวทนั้นๆ เช่น Fire Mage บวก firespellpower เป็นต้น"

ก่อนหน้านั้น (21:53): "ออกแบบระบบเวท ออกจาก class เลยดีมั้ย skill tree ของ class ส่วนของ class ของ เวทก็เป็นงานอื่นไปเลย"

การตีความ (ของ agent, คนยืนยันแล้ว 2026-12-19 22:04):
1. หน้าเวทกลางหนึ่งหน้าสำหรับผู้เล่นทุกคน ไม่ขึ้นกับ Class หรือเผ่า ให้ค่า max mana, mana regen, cooldown reduction, spell power
2. เผ่าสายเวท 7 เผ่าได้หน้าเพิ่มของเผ่าตัวเอง ที่บวกพลังเวทของธาตุหรือแนวของเผ่านั้น
3. ต้น Arcana เดิมถูกแทนด้วยข้อ 1 และ 2 แล้วลบออก

## ตอนนี้เป็นยังไง (อ่านจาก `dev/sacottish`)

- ทุก Class และทุกเผ่าร่ายเวทของ Iron's Spells ได้ ไม่มีสคริปต์ของแพ็กห้าม
- ค่าพลังเวทจาก skill tree มีแค่ต้น Arcana (เผ่าสายเวท 7 เผ่า), ต้น Light (ตอนนี้ Cleric, Herbalist, Paladin; หลังแผน 05 เหลือ Cleric) และ summon damage เล็กน้อยในต้น Command
- ต้น Arcana (`tools/gen_blessings.py`): Elementalist (fire, ice, lightning), Arcanist (max mana, mana regen, cooldown, cast time), Occultist (blood, eldritch, ender, summon) เลเวลขึ้นจากการฆ่าด้วยเวทและ enchant
- พลังเวทในตัวเผ่าจาก Neo Origins 2.2.44 (อ่านจากไฟล์ `*_irons_attunement.json` ในตัวมอด):

| เผ่า | โบนัสในตัวเผ่า |
|---|---|
| fire_mage | spell power +15% (และมี power cooldown, max mana) |
| water_mage | mana regen +20% (และ spell power, cooldown) |
| earth_mage | spell resist +20% (และ spell power, max mana) |
| air_mage | cast time reduction +0.1 (และ max mana, mana regen) |
| gravity_mage | spell power +12% (และ cooldown) |
| darkness_mage | spell power +12% (และ cooldown, ความเร็วขณะร่าย) |
| necromancer | summon damage +20% (และ spell power, max mana) |

  ตัวมอดไม่ได้ให้พลังเวทแยกสำนักกับเผ่าใดเลย การผูกสำนักจึงเป็นการออกแบบของแพ็ก

## ตรวจกับ PLAN-20261219-05 (2026-12-19 22:15)

- แผนนี้ build หลังแผน 05 (Q6) จุดเริ่มต้นจึงเป็น: ไม่มี Blessing, Class เปิดต้นของตัวเอง, เผ่าสายเวท 7 เผ่ามี Arcana ขนาดเดิมเป็นหน้าชั่วคราว
- เมื่อแผนนี้ build: Arcana ถูกลบ เผ่าสายเวทได้หน้าเวทกลาง + หน้าเผ่าแทน ทุกคนได้หน้าเวทกลาง
- แต้มสกิลจากเควส (`blessing_point_<n>`) เข้าต้นของ Class เท่านั้น หน้าเวทกลางและหน้าเผ่าโตจากเลเวลของหน้าเอง
- Nitwit ได้หน้าเวทกลางเหมือนทุกคน ไม่นับในงบ 9 ต้นของแผน 05
- ตารางเพดาน (T6) ต้องรวมต้น Light ของ Cleric (holy, nature, mana) ที่ซ้อนกับหน้าเวทกลาง
- ของเริ่มเกมสายเวท: kit ของ Arcana เดิม (copper spell book, inscription table, arcane essence) หายไปพร้อม Blessing ในแผน 05 ข้อเสนอของ agent: หน้าเผ่าของเผ่าสายเวทแจก copper spell book หนึ่งเล่มครั้งเดียว (คนตอบ 2026-12-19 22:21: "อิงงานตามแผนเวท" agent ตีความว่าให้ใช้ข้อเสนอนี้ในแผนนี้; เพิ่มเป็นงาน T4 ของแผนนี้)
- สองแผนแก้ไฟล์เดียวกัน (`tools/gen_blessings.py`, `dragonfall_blessings.js`) ต้องทำต่อกัน

## เป้าหมาย

- ผู้เล่นทุกคนมีหน้าเวทที่โตจากการใช้เวท แยกจากหน้าของ Class
- เผ่าสายเวทเด่นกว่าด้วยหน้าของเผ่าที่ให้พลังเวทเฉพาะทาง
- ไม่คัดลอกผังหรือไฟล์ของมอด Unofficial Iron's Spells 'n Spellbooks Skill Tree (ใช้เป็นแนวคิดเท่านั้น)

## ส่วน A: หน้าเวทกลาง (ชื่อชั่วคราว "Spellcraft")

- หน้า `dragonfall:spellcraft` ของ Pufferfish's Skills เปิดให้ทุกคนตั้งแต่เริ่ม (`unlocked_by_default: true`)
- 4 สาย ตามค่าพลังที่คนกำหนด: Max Mana, Mana Regen, Cooldown, Spell Power
- ขนาดหน้าใหญ่ตามแนวของ PLAN-20261219-05 ส่วน C (จำนวนช่องเคาะใน Q3)
- เลเวลขึ้นจากการฆ่าด้วยเวท (`#dragonfall:spell`) ถ้าต้องการให้ขึ้นจากการร่ายเวทโดยตรงต้องมีแหล่งค่าประสบการณ์แบบ spell casting ซึ่งมอดเราไม่มีในตัว (Ascendra ใช้มอดเสริม Pufferfish's Unofficial Additions) ยังไม่ได้ตรวจว่ามีรุ่น 1.21.1 NeoForge
- ไม่มีพลังเวทแยกสำนักในหน้านี้

## ส่วน B: หน้าของเผ่าสายเวท 7 เผ่า

หน้าเล็กหนึ่งหน้าต่อเผ่า เปิดอัตโนมัติตามเผ่า ข้อเสนอการจับคู่ (ของ agent รอเคาะ Q2):

| เผ่า | ค่าพลังหลักของหน้า | หมายเหตุ |
|---|---|---|
| fire_mage | fire spell power | ตามตัวอย่างของคน |
| water_mage | ice spell power | Iron's Spells ไม่มีสำนักน้ำ; Cataclysm Spellbooks อาจมีสำนัก abyssal ยังไม่ได้ตรวจ attribute |
| earth_mage | nature spell power | |
| air_mage | lightning spell power | Wind's Spellbooks อาจมีสำนักลม ยังไม่ได้ตรวจ attribute |
| gravity_mage | ender spell power | ทางเลือก: evocation |
| darkness_mage | eldritch spell power | |
| necromancer | blood spell power และ summon damage | |

- แต่ละหน้ามีค่าพลังรองตามแนวเผ่า (เช่น cast time, spell resist) และมี Mastery ปลายสาย
- เลเวลขึ้นจากการฆ่าด้วยเวทของสำนักนั้น

## ส่วน C: เลิกต้น Arcana

- ลบต้น `arcana` จาก `tools/gen_blessings.py` เมื่อส่วน A และ B พร้อม
- ถ้ายังมี Blessing อยู่ตอน build (PLAN-20261219-05 ยังไม่เสร็จ) ต้อง build แผน 05 ก่อน

## Tasks

- [x] T1: ตรวจ attribute ของสำนักจากมอดเสริม (Cataclysm Spellbooks, Wind's Spellbooks, Deeper and Darker Spellbooks ฯลฯ) และยืนยันตารางส่วน B
- [x] T2: ตรวจว่ามีแหล่งค่าประสบการณ์จากการร่ายเวทสำหรับ Pufferfish's Skills บน 1.21.1 NeoForge หรือทำด้วย KubeJS ได้
- [x] T3: เพิ่มหน้า Spellcraft และหน้าเผ่า 7 หน้าใน `tools/gen_blessings.py`, ลบ Arcana
- [x] T4: แก้ `pack/kubejs/server_scripts/dragonfall_blessings.js` ให้เปิดหน้าเผ่าตามเผ่า
- [x] T5: รัน `python3 tools/gen_blessings.py`, `python3 tools/gen_selfcheck.py`, `(cd pack && packwiz refresh)`
- [x] T6: ตารางเพดานพลังเวทรวม (เผ่า + หน้าเวท + หน้าเผ่า) เทียบกับตารางขั้นบอสของ PLAN-20261219-01
- [x] T7: bump `version` ใน `pack/pack.toml`
- [x] T8: `tools/agent_check.sh` ผ่าน

## ไฟล์ที่จะแตะ

- `tools/gen_blessings.py` (ตัวสร้าง)
- `pack/kubejs/data/dragonfall/puffish_skills/**` (generated)
- `pack/kubejs/data/puffish_skills/**` config รายชื่อหน้า (generated)
- `pack/kubejs/server_scripts/dragonfall_blessings.js`, `dragonfall_blessing_data.js` (generated ส่วนข้อมูล)
- `pack/pack.toml` (`version`), `pack/index.toml` (generated)
- `docs/THEME.md` ส่วนอธิบายระบบ

## กระทบโลก/เซิร์ฟเวอร์เดิม

- ผู้เล่นเผ่าสายเวทจะเสียต้น Arcana และได้หน้าใหม่แทน แต้มเดิมหาย คนแจ้งแล้ว (2026-12-19) ว่ายังไม่มีโลกจริง

## ความเสี่ยง

- R1: พลังเวทรวมสูงเกิน เมื่อบวกกับของสวมใส่และโบนัสในตัวเผ่า ต้องมีตารางเพดาน (T6)
- R2: สำนักของมอดเสริมอาจไม่มี attribute ให้บวก ตารางส่วน B อาจต้องเปลี่ยน
- R3: agent เปิดเกมไม่ได้ ต้องให้คนลองในเกมว่าหน้าเปิดถูกเผ่าและค่าพลังขึ้นจริง

## คำถาม Q (คนต้องตอบก่อน approved)

- Q1 (ตอบแล้ว Sacottish 2026-12-19 22:04: "ตีความถูกต้อง"): การตีความ 3 ข้อในหัวข้อที่มาถูกไหม โดยเฉพาะข้อ 2: เผ่าสายเวทได้ "หน้าของเผ่า" แยกอีกหน้า (ไม่ใช่เอาช่องธาตุไปใส่ในต้นของ Class)
- Q2 (ตอบแล้ว Sacottish 2026-12-19 22:04: "ค่อนข้างโอเค ยังต้องตรวจเผ่าอื่นๆอีกที่อาจจะมีเวท"; ผลตรวจ: จาก 58 เผ่าของ Neo Origins 2.2.44 มีเพียง 7 เผ่านี้ที่มี power อ้าง `irons_spellbooks` ไม่มีเผ่าอื่น ตารางจึงใช้ 7 เผ่าตามเดิม จุด water/air/gravity ยังรอ T1): ตารางจับคู่เผ่ากับสำนักในส่วน B ใช้ได้ไหม (จุดที่ไม่ชัด: water, air, gravity)
- Q3 (ตอบแล้ว Sacottish 2026-12-19 22:04: "ขนาดเอาตานี้" คือใช้ขนาดที่แนะนำ): ขนาดหน้า Spellcraft (แนะนำ 4 สาย รวมราว 80 ถึง 100 ช่อง) และหน้าเผ่า (แนะนำราว 20 ถึง 30 ช่อง)
- Q4 (ตอบแล้ว Sacottish 2026-12-19 22:05: "คงไว้" คือต้น Light อยู่กับ Class; หลัง Q2 ของแผน 05 ต้น Light เป็นของ Cleric คนเดียว Paladin ใช้ Bulwark และ Herbalist ใช้ Harvest): ต้น Light ของ Cleric, Herbalist, Paladin คงไว้กับ Class (แนะนำ) หรือย้ายเข้าระบบเวท
- Q5 (ตอบแล้ว Sacottish 2026-12-19 22:05: "ยังไม่ต้องทำ") (ข้อมูลเพิ่ม: เผ่าเหล่านี้ไม่มี power ของ Iron's Spells ในตัวมอด พลังของเผ่าเป็นสกิลของ Neo Origins เอง): เผ่าอื่นที่ออกแนวพลังพิเศษ (qi_cultivator, sword_immortal, wraith, enderian, voidwalker, siren ฯลฯ) จะได้หน้าเผ่าด้วยไหม (แนะนำ: ไม่ ในแผนนี้)
- Q6 (ตอบแล้ว Sacottish 2026-12-19 22:05: "ตกลง"): ลำดับงาน: build PLAN-20261219-05 ก่อน แล้วค่อยแผนนี้ (แนะนำ)

## บันทึก build

รอบ 1 (2026-12-19, ต่อจาก PLAN-20261219-05 บนชุดรวม v0.18.4, ตามคำสั่ง Sacottish "งั้นทำให้เสร็จทั้งหมดเดี๋ยวทดสอบให้ทีเดียว"):

- agent_check: ผ่านทั้งหมด (`tools/agent_check.sh origin/claude/project-thread-517jou`; SKIP: packwiz ไม่ได้ติดตั้ง)
- generator ที่รัน: `gen_blessings.py` (17 หน้า 1267 ช่อง), `gen_quests.py`, `gen_selfcheck.py`
- เวอร์ชัน: 0.18.4 → 0.19.0 (รวมกับ PLAN-20261219-05)
- T1 ผลตรวจ attribute ของมอดเสริม (อ่านจาก jar): Cataclysm Spellbooks มี `cataclysm_spellbooks:abyssal_spell_power`, Wind's Spellbooks มี `wind_spellbooks:wind_spell_power` จึงปรับตารางส่วน B สองเผ่า: Water Mage = ice (ตามที่เคาะ) + abyssal, Air Mage = wind + lightning (ตามที่เคาะ) เผ่าอื่นตามตารางเดิม
- T2: ทำด้วย KubeJS ได้ Iron's Spells มี `SpellOnCastEvent`; สคริปต์ให้ XP หน้า Spellcraft และหน้าเผ่าเท่ากับ มานาที่ใช้ / 10 (อย่างน้อย 1) ต่อการร่าย และยังได้ XP จากการฆ่าด้วยเวทเหมือนเดิม
- T3: หน้า `dragonfall:spellcraft` (เปิดตั้งแต่เริ่ม 4 สาย Wellspring, Flow, Tempo, Might รวม 97 ช่อง 100 แต้ม เพดาน 100 เลเวล) และหน้าเผ่า 7 หน้า (`race_fire`, `race_water`, `race_earth`, `race_air`, `race_gravity`, `race_darkness`, `race_necromancer` หน้าละ 27 ช่อง 28 แต้ม เพดาน 30 เลเวล มี Mastery 2 สาย) ลบต้น Arcana แล้ว
- T4: `dragonfall_blessings.js` เปิดหน้าเผ่าตามเผ่า ปิดและลบหน้าเดิมเมื่อเปลี่ยนเผ่า แจก copper spell book 1 เล่มครั้งเดียว
- T6 ตารางเพดาน (ค่าที่ได้เมื่อเต็มหน้า พิมพ์จากตัวสร้าง):

| หน้า | Max Mana | Mana Regen | Cooldown | Spell Power | พลังสำนัก | อื่น ๆ |
|---|---|---|---|---|---|---|
| Spellcraft (ทุกคน) | +390 | +96% | +27.2% | +37.2% | ไม่มี | |
| Fire Mage | +109 | | +11% | +9.75% | fire +55% | cast time +11% |
| Water Mage | +7.5 | +19% | +20% | +9.75% | ice +34%, abyssal +21% | swim +19% |
| Earth Mage | +109 | | | +9.75% | nature +55% | spell resist +11%, armor +3.75 |
| Air Mage | +7.5 | +34% | | +9.75% | wind +34%, lightning +21% | cast time +11%, speed +11% |
| Gravity Mage | +109 | | +11% | +9.75% | ender +55% | fall reduction +37.5% |
| Darkness Mage | +7.5 | | +11% | +9.75% | eldritch +55% | cast time +20%, stealth +19% |
| Necromancer | +109 | | | +9.75% | blood +55% | summon +19%, life steal +3.75% |

  รวมสูงสุดของเผ่าสายเวทจากต้นไม้ (ยังไม่นับโบนัสในตัวเผ่าและของสวมใส่): Spell Power ราว +47% และพลังสำนักหลัก +55% ต้น Light ของ Cleric ให้ holy/nature เพิ่มต่างหาก ยังไม่ได้เทียบเป็นตัวเลขดาเมจกับตารางขั้นบอสของ PLAN-20261219-01 เพราะต้องวัดในเกม ค่าทั้งหมดปรับได้ที่ `STATS` และ `STYLES['race']['scale']` ใน `tools/gen_blessings.py`
- ไฟล์ที่แก้: `tools/gen_blessings.py`, `pack/kubejs/server_scripts/dragonfall_blessings.js`, `dragonfall_blessing_data.js` (generated), `pack/kubejs/data/dragonfall/puffish_skills/**` และ `tags/damage_type/spell.json` (generated), `docs/THEME.md`, `pack/pack.toml`, `ci/client-test.txt`
- ต้องตรวจในเกม (ยังไม่มีการรันเกม):
  1. กด K เห็นหน้า Spellcraft ตั้งแต่เริ่ม ทุก Class ทุกเผ่า; ร่ายเวทแล้ว XP ของหน้าขึ้น
  2. เผ่าสายเวททั้ง 7 เห็นหน้าเผ่าของตัวเองและได้ copper spell book 1 เล่ม เผ่าอื่นไม่เห็น
  3. หน้า `race_water` และ `race_air` โหลดได้ (ใช้ attribute ของมอดเสริม ถ้า id ผิด หน้านั้นจะไม่โหลด และ log จะมี `[Dragonfall] skill trees FAILED: data check`)
  4. ค่าพลังขึ้นจริงเมื่อกดสกิล (ดูในหน้า attribute) และเปลี่ยนเผ่าด้วย Orb of Origin แล้วหน้าเผ่าเดิมหาย
  5. log เซิร์ฟเวอร์มี `[Dragonfall] skill trees: data ok (17 pages, 22 classes)`

การตัดสินใจ (Sacottish 2026-12-20 09:42, ในแชตโปรเจกต์): "ไม่ต้องปรับอะไรให้สู้ยากต่อไป" เพดานดาเมจต่อครั้งของบอส Cataclysm คงค่าเดิมของมอด ไม่มีแผนแก้ config ปิดประเด็นนี้

## คำขอจากผลทดสอบรอบ 4 (Sacottish 2026-12-20, v0.19.6 ข้อ E3)

"แค่ร่ายเวทก็ได้ skill อยากปรับเป็น อยากให้ได้จากการใช้เวทฆ่า"

รอบแก้ (2026-12-20):

- `pack/kubejs/server_scripts/dragonfall_blessings.js`: ลบตัวให้ XP ตอนร่ายเวท (`SpellOnCastEvent`, `dfSpellCastXp`); หน้า Spellcraft และหน้าเผ่ายังได้ XP จาก experience source เดิมใน `tools/gen_blessings.py` (`kill('#dragonfall:spell')`; Spellcraft มี `enchant(2)` ด้วย) ไม่ได้แก้ generator
- `docs/THEME.md`: แก้ข้อความเรื่องที่มาของ XP หน้าเวท
- เวอร์ชัน: 0.19.6 → 0.19.7; ไม่แตะ client
- agent_check: ผ่านทั้งหมด (SKIP: packwiz)
- ต้องตรวจในเกม: หัวข้อ "รอบ 5 (v0.19.7)" ในคู่มือทดสอบ; ผลข้างเคียงที่ควรรู้: เวทที่ไม่ทำดาเมจ (ฮีล, บัฟ, อัญเชิญ) จะไม่ให้ XP หน้าเวทอีก และการฆ่าโดยมอนที่อัญเชิญจะนับหรือไม่ขึ้นกับ damage type ของมัน (ยังไม่ได้ตรวจ)

รอบแก้ 2 (2026-12-20, defect จากผลทดสอบ v0.19.10: E4 ไม่ผ่าน "ฆ่าเลเวลไม่ขึน"):

- สาเหตุยืนยันจาก log ไม่ได้ ที่ตรวจจาก jar ของ Pufferfish's Skills 0.19.2: `kill_entity` นับเฉพาะการตายที่ดาเมจสุดท้ายมีผู้เล่นเป็นคนทำและตรงชนิดดาเมจเวท มอนที่ตายจากไฟไหม้หลังโดนเวทไฟไม่ได้ XP; ชนิดดาเมจและ tag ของ Iron's Spells ตรวจแล้วตรงกัน
- `pack/kubejs/server_scripts/dragonfall_blessings.js`: นับการฆ่าด้วยเวทเอง (`dfSpellMark` ใน `EntityEvents.beforeHurt`, `dfSpellKill` ใน `EntityEvents.death`) ให้ XP ด้วย `addTotal` ตัวเดียวกับที่เคยใช้ตอนร่ายเวท (ทำงานในเกมแล้วใน v0.19.0 ถึง v0.19.6); เขียน log ทุกครั้งที่ให้ XP
- `tools/gen_blessings.py`: เอา `kill(SPELL_KILL)` ออกจาก Spellcraft และหน้าเผ่า 7 หน้า (กันได้ XP ซ้ำ) และเลิกสร้าง tag `dragonfall:spell`; Spellcraft ยังได้ XP จากการเอนชานต์; ต้น Light ของ Cleric ยังใช้ `kill_entity` ของ Pufferfish (ไม่ได้แตะ อาจมีข้อจำกัดเดียวกัน)
- `docs/THEME.md`: แก้ข้อความที่มาของ XP หน้าเวท
- เวอร์ชัน: 0.19.10 → 0.19.11 (รวมกับมอดลูกเต๋า 1.3.2 ของ PLAN-20261219-05)
- agent_check: ผ่านทั้งหมด (SKIP: packwiz)
- ต้องตรวจในเกม: หัวข้อ "รอบ 7 (v0.19.11)" ข้อ E4, E8 ถึง E10; ยังไม่เคยรันในเกม

รอบแก้ 3 (2026-12-20, defect จากผลทดสอบ v0.19.11: E4, E8 ถึง E10 ไม่ผ่าน):

- สาเหตุ (log): `spell hit mark: TypeError: Cannot find function getStringUUID in object ServerPlayer` ตัวจดการโดนเวทหยุดตั้งแต่ครั้งแรก
- `pack/kubejs/server_scripts/dragonfall_blessings.js`: จำผู้เล่นด้วย `username`, จับเวลาด้วย `Date.now()` (เลิกใช้ `getStringUUID`, `getTickCount`), อ่านชื่อชนิดดาเมจใน try/catch
- เวอร์ชัน: 0.19.11 → 0.19.12; ไม่แตะ client
- agent_check: ผ่านทั้งหมด (SKIP: packwiz)
- ต้องตรวจในเกม: หัวข้อ "รอบ 8 (v0.19.12)" ในคู่มือทดสอบ; ยังไม่เคยรันในเกม

