# PLAN-20261218-05: Act 1-6 เป็นลำดับบอสเส้นเดียวแบบ Raven's High Fantasy

สถานะ: testing (อยู่ใน 0.17.0, push 2026-12-19 ตามคำสั่ง "push ทั้งหมด") (approved โดย Sacottish 2026-12-19 01:26 น. "อนุมัติ 1 2"; build ต่อบน branch ของ PR #29 เพราะ PR ยังไม่ merge)
วันที่: 2026-12-18
ผู้ขอ: Sacottish (คุยในเธรด "ศึกษา UI และระบบเควสของ Ambient Odyssey" แล้วส่งต่อมาเธรดเควส)
branch: ต่อจาก PR #29 หลัง merge เข้า `dev/sacottish` แตก `claude/**` ใหม่จาก `dev/sacottish`
เวอร์ชันเป้าหมาย: 0.16.0 (ทำก่อนสายสร้าง PLAN-20261218-02 ซึ่งเลื่อนเป็น 0.17.0)
อ้างอิง: [`docsAgent/context/STUDY-20261218_ravens-high-fantasy.md`](../context/STUDY-20261218_ravens-high-fantasy.md)

## สิ่งที่คนบอก (2026-12-18)

- "ช่วงต้นเกมค่อนข้างเคว้ง ไม่รู้ว่าต้องทำอะไรก่อนหรือหลัง ในขณะที่ภาพกลางเกมและไปเลทเกมค่อนข้างชัด"
- ตอนนี้ทำตามเงื่อนไขแล้วตีบอสตัวไหนก็ได้ อยากให้ทำตามลำดับ แบบ Raven's ที่ฆ่าบอสตั้งแต่ตัวแรกไปจนตัวสุดท้าย

## ตอนนี้เป็นยังไง

ในแต่ละ Act มีหลายกิ่งเปิดพร้อมกัน แล้วไปรวมที่เควสจบ Act เช่น Act 1 มี 3 กิ่ง (Bonescaller, Mutant Zombie, Wroughtnaut), Act 2 มี 5 กิ่ง, Act 3 มี 5 กิ่ง บอสจึงทำลำดับไหนก็ได้ และไม่มีอะไรบอกว่าควรไปตัวไหนก่อน

## สิ่งที่จะทำ

### T1 เส้นหลักเส้นเดียวต่อ Act (ใช้ key เดิม ความคืบหน้าไม่หาย)

ลำดับที่เสนอ (เรียงจากง่ายไปยากตามคู่มือบอส แก้ได้ตอนอนุมัติ):

| Act | เส้นหลัก (ทำตามลำดับ) | เควสข้าง (ไม่บังคับ แขวนจากเส้นหลัก) |
|---|---|---|
| 1 | welcome → origin → path → hunt_start → chaos_night → **bonescaller** → graveyard → **mutant** → compass → first_dungeon → **wroughtnaut** → act1_done | - |
| 2 | wild_intro → umvuthana → **umvuthi** → yeti → **frostmaw** → **sandworm** → pirates → **kraken** → act2_done | lich, corrupted_champion, cornelia, maze_mother, dino_* |
| 3 | depths_intro → dwarf_city → **skeleton_king** → undergarden → **forgotten_guardian** → **void_blossom** → warden → otherside → **stalker** → act3_done | mythril_pick, ancient_remnant, maledictus |
| 4 | fire_sky_intro → aether → **slider** → **valkyrie_queen** → **sun_spirit** → helvar → **ashlord** → **netherite_monstrosity** → gauntlet → **ignis** → act4_done | eye_storm, wither, wildfire |
| - | (Dragon Hunt ออกจากเส้นหลัก ดู T8) | ทั้งบท era6_dragons เป็นบทข้าง ไม่บังคับ |
| 5 (เดิม 6) | hunt_end_intro → **pumpkinhead** → **doppelganger** → **harbinger** → **leviathan** → **scylla** → **maledictus** → **ender_dragon** → **ender_guardian** → slayer | obsidilith |

- เควสข้างยังทำได้ แต่ไม่ขวางเส้นหลัก และเควสจบ Act ไม่ต้องใช้มัน
- Maledictus ย้ายจากเป็นเงื่อนไขของ `slayer` ข้าม Act มาอยู่ในเส้นของ Act 6

### T2 บอกทางแบบตามรอย
- คำอธิบายของแต่ละเควสบนเส้นหลักบอกสามอย่าง: ไปที่ไหน ใช้อะไรหา ทำไมต้องไป
- รางวัลของเควสก่อนบอสคือไอเท็มนำทางไปหาบอสตัวนั้น (มี `LOCATORS` ใน `tools/boss_guide.py` อยู่แล้ว เติมให้ครบทุกบอสบนเส้นหลักที่หา locator ได้)

### T3 ป้ายความพร้อม
- ต่อท้ายชื่อ Act ด้วยระดับอุปกรณ์ที่ควรมี เช่น "Act 1 | เกราะเหล็ก", "Act 3 | เกราะเพชร + ของ Rare" (เราไม่มีระบบเลเวลตัวละครแบบ Raven's)

### T4 ซ่อนเควสที่ยังไม่ถึง (ถ้าคนเลือก Q1)
- ตั้ง `hide_quest_until_deps_complete: true` ในบท Act ทำให้เห็นแค่เควสถัดไปทีละข้อเหมือน Raven's

### T7 ไอคอนรูปบอส (คนยืนยัน 2026-12-18 23:43 น.: เป็นรูปนิ่ง ไม่หมุน ไม่มีแอนิเมชัน ตั้งค่ารวมใน config ของ PLAN-20261218-03)
- ทุก kill task ของบอสบนเส้นหลักใส่ `entity_vis_use_as_quest_icon: true` (ฟิลด์ของ FTB Quests Entity Visualization บน task) โหมดอื่นของ task ปล่อยเป็น "USE_GLOBAL" แบบเดียวกับไฟล์ของ Raven's 0.4.4 ต้องตรวจกับมอด 1.13.1 ตอน build และเขียนค่า default ที่เหลือด้วยถ้าจำเป็น เพื่อไม่ให้ generator มี diff
- มอด FTB Quests Entity Visualization เป็นของ PLAN-20261218-03 ต้องเข้า mods.csv ก่อนหรือพร้อมแผนนี้

### T8 Dragon Hunt เป็นบทข้าง (คนตอบ Q2 2026-12-19 01:20 น.: "เควสนี้กินเวลานานเกินไป ยิ่งต้องทำชุดยิ่งนาน ให้เป็นเควสข้างก็ได้")
- บท `era6_dragons` ออกจากสายหลัก (`chain='main'`) เป็นบทข้างไม่บังคับ **เปิดตั้งแต่เริ่มเกม ไม่ผูกกับ Act ใด** (คนบอก 01:22 น.: มังกรสุ่มเกิดแทบทั้งโลก ผู้เล่นที่ไหวอาจฆ่าได้ตั้งแต่ Act แรก ๆ) เควสข้างในและ key เหมือนเดิม
- "The End of Days" เปิดหลังจบ Act 4 โดยตรง และเปลี่ยนชื่อเป็น Act 5 (สายหลักเหลือ 5 Act)
- HUD (`dragonfall_acts.js`) สร้างจาก generator จะเหลือ 5 Act เอง; แก้ข้อความที่พูดถึง "6 Acts" ใน welcome/act_intro, `docs/THEME.md`
- หัวกลุ่มเลทเกม: Act 5 + บท Dragon Hunt (ไม่บังคับ)

### T6 หัวกลุ่ม ต้นเกม / กลางเกม / เลทเกม (คนตอบแล้ว 2026-12-18 22:59 น.: ใส่)
- เพิ่ม chapter group 3 กลุ่มครอบ Act: ต้นเกม (Act 1-2), กลางเกม (Act 3-4), เลทเกม (Act 5 + Dragon Hunt ไม่บังคับ) ชื่อกลุ่มมีทั้งไทยและอังกฤษ

### T5 ตรวจ
- `tools/agent_check.sh` ผ่าน, สคริปต์ยืนยันว่า key เดิมของ 81 เควสใน Act ยังอยู่ครบ, CI smoke test เขียว
- HUD (`dragonfall_acts.js`) ยังใช้เควสจบ Act เดิม ไม่ต้องแก้

## โลกเดิม

- id เควสไม่เปลี่ยน เควสที่ทำไปแล้วยังสำเร็จอยู่ ผู้เล่นที่ข้ามลำดับไปแล้วอาจเห็นเควสถัดไปหลายข้อติ๊กแล้ว ส่วนเควสก่อนหน้าที่ยังไม่ได้ทำจะเปิดให้ทำตามปกติ
- ไม่เพิ่มหรือลบมอด

## คำตอบของคน (Sacottish 2026-12-19 01:20 น.)

- Q1: ให้เห็นทั้งเส้นแต่ล็อกไว้ (ไม่ทำ T4)
- Q2: ลำดับตามตาราง แต่เอา Act มังกรออกจากเส้นหลัก เป็นเควสข้าง (T8)
- Q3: บอสเสริมเป็นเควสข้าง ได้
- Q4 (ทำก่อนสายสร้าง): ยังไม่ได้ตอบ ใช้ตามข้อเสนอ

## ความเสี่ยง

- เส้นเดียวทำให้ผู้เล่นที่ติดบอสตัวหนึ่งไปต่อไม่ได้ ลดได้ด้วยคู่มือบอสที่มีอยู่และการลดความยากของบอสตามจำนวนผู้เล่น
- แผนพื้นหลังสมุดเควส (PLAN-20261218-03 ของเธรดศึกษา) แก้ `gen_quests.py` ด้วย ต้องทำทีละอันบนฐานเดียวกัน

## Build log (2026-12-19)

- `tools/quest_linear.py` ใหม่: LINE/SIDE/MOVE/READY, `apply()` ตั้ง deps และตำแหน่งใหม่ (key เดิมครบ 671 เควส)
- `tools/gen_quests.py`: เรียก quest_linear, มังกรออกจาก chain (เปิดตั้งแต่ต้น, ยังได้เหรียญ/รางวัลแบบ Act เดิมผ่าน `econ_main`), Act 6 เป็น Act 5, กลุ่ม early/mid/late, บรรทัด "Next:/ถัดไป:" บนเส้นหลัก และ "Optional/ไม่บังคับ" บนเควสข้าง, ป้ายความพร้อมในชื่อ Act (HUD ใช้ชื่อสั้น), End เปิดหลัง `act4_done` (เดิม `dragon_done`), bounty Shulker ผูกกับ `act4_done`
- T7 ไอคอนบอส: เขียน `entity_vis_use_as_quest_icon: true` เฉพาะเมื่อ `ftb-quests-entity-visualization` อยู่ใน mods.csv (ตอนนี้ยังไม่มี จึงยังไม่ออกในไฟล์เควส)
- T2 ไอเท็มนำทาง: ไม่ย้าย locator เดิมออกจากเควสเปิด Act (id ของรางวัลคิดจากลำดับ ย้ายแล้วรางวัลที่รับไปแล้วจะเพี้ยน) ใช้บรรทัด "ถัดไป" + คู่มือบอสหน้า 2 บอกทางแทน
- ไม่ทำ T4 (คนเลือกให้เห็นทั้งเส้น)
- คู่มือ Act (อังกฤษ/ไทย) และ `docs/THEME.md` แก้ลำดับให้ตรง
- `tools/agent_check.sh origin/dev/sacottish`: ALL PASSED
