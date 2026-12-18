# PLAN-20261218-05: Act 1-6 เป็นลำดับบอสเส้นเดียวแบบ Raven's High Fantasy

สถานะ: draft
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
| 5 | dragon_intro → fire (slay → loot → forge → steel) → ice (…) → lightning (…) → dragon_done | dragon_book |
| 6 | hunt_end_intro → **pumpkinhead** → **doppelganger** → **harbinger** → **leviathan** → **scylla** → **maledictus** → **ender_dragon** → **ender_guardian** → slayer | obsidilith |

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

### T6 หัวกลุ่ม ต้นเกม / กลางเกม / เลทเกม (คนตอบแล้ว 2026-12-18 22:59 น.: ใส่)
- เพิ่ม chapter group 3 กลุ่มครอบ Act: ต้นเกม (Act 1-2), กลางเกม (Act 3-4), เลทเกม (Act 5-6) เนื้อหา Act ไม่เปลี่ยน ชื่อกลุ่มมีทั้งไทยและอังกฤษ

### T5 ตรวจ
- `tools/agent_check.sh` ผ่าน, สคริปต์ยืนยันว่า key เดิมของ 81 เควสใน Act ยังอยู่ครบ, CI smoke test เขียว
- HUD (`dragonfall_acts.js`) ยังใช้เควสจบ Act เดิม ไม่ต้องแก้

## โลกเดิม

- id เควสไม่เปลี่ยน เควสที่ทำไปแล้วยังสำเร็จอยู่ ผู้เล่นที่ข้ามลำดับไปแล้วอาจเห็นเควสถัดไปหลายข้อติ๊กแล้ว ส่วนเควสก่อนหน้าที่ยังไม่ได้ทำจะเปิดให้ทำตามปกติ
- ไม่เพิ่มหรือลบมอด

## คำถามที่ต้องให้คนตอบ

- Q1: ซ่อนเควสที่ยังไปไม่ถึง (เห็นทีละข้อแบบ Raven's) หรือให้เห็นทั้งเส้นแต่ล็อกไว้ **ข้อเสนอ: เห็นทั้งเส้นแต่ล็อกไว้** ผู้เล่นจะได้รู้ว่าทางข้างหน้ายาวแค่ไหน
- Q2: ลำดับบอสในตาราง T1 ใช้ได้ไหม หรืออยากสลับตัวไหน
- Q3: บอสข้าง (Night Lich, Corrupted Champion, Cornelia, Maze Mother, Maledictus/Obsidilith ฯลฯ) ให้เป็นเควสข้างตามตาราง หรืออยากให้ทุกตัวอยู่บนเส้นหลัก **ข้อเสนอ: เป็นเควสข้าง** เส้นหลักจะได้ไม่ยาวเกิน
- Q4: ทำแผนนี้ก่อนสายสร้าง (PLAN-20261218-02) **ข้อเสนอ: ใช่** เพราะคนบอกว่าต้นเกมเคว้งเป็นปัญหาหลัก

## ความเสี่ยง

- เส้นเดียวทำให้ผู้เล่นที่ติดบอสตัวหนึ่งไปต่อไม่ได้ ลดได้ด้วยคู่มือบอสที่มีอยู่และการลดความยากของบอสตามจำนวนผู้เล่น
- แผนพื้นหลังสมุดเควส (PLAN-20261218-03 ของเธรดศึกษา) แก้ `gen_quests.py` ด้วย ต้องทำทีละอันบนฐานเดียวกัน
