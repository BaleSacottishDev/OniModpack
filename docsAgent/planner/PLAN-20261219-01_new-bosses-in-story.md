# PLAN-20261219-01 — เอาบอสใหม่จากมอดที่เพิ่มมาเติมเนื้อเรื่อง

สถานะ: draft
วันที่: 2026-12-19
ผู้ขอ: Sacottish ("ตอนนี้มอดบอสถูกเพิ่มมาแล้ว วางแผนเอามอดเหล่านั้นมาเติมส่วนต่างๆของเนื้อเรื่อง")
ผู้เขียนแผน: Claude (เธรด "ศึกษา UI และระบบเควสของ Ambient Odyssey")
ผู้ build ที่เสนอ: เธรดเควส เพราะแก้ `tools/gen_quests.py` ชุดเดียวกับ PR #29 และ PLAN-20261218-05
เวอร์ชันเป้าหมาย: ต่อจาก PLAN-20261218-05 (0.16.0) เป็น 0.16.1 ขึ้นไป หรือรวมกับ 0.16.0 ถ้าคนเลือก (Q5) กระทบผู้เล่น จึง bump
อ้างอิง: `docsAgent/planner/PLAN-20261218-04_ao-bosses.md` (มอดที่เพิ่ม, kingdoms.49-56), `docsAgent/context/STUDY-20261218_boss-compare.md`, PLAN-20261218-05 บน branch ของ PR #29 (ลำดับบอสเส้นเดียว)

## ตอนนี้เป็นยังไง

- มอดบอสเข้าครบ 3 เฟสแล้วบน `dev/sacottish` (0.14.0-kingdoms.56): Legendary Monsters, Archaion, Unusual End, Alex's Mobs Neo, FTB Ocean Mobs, Ars Nouveau, Astral Dimension, The Abyss, Eternal Starlight, Remnants, Mine Cells, NeoPasterDream, Bumblezone
- บอสใหม่ราว 50 ตัวมี boss scaling แล้ว แต่**ยังไม่มีเควส ไม่มีไอเท็มนำทาง ไม่มีเหรียญบอส และมิติใหม่ 7 มิติยังไม่ล็อก** ผู้เล่นจึงไม่รู้ว่ามีบอสเหล่านี้
- บอสเดิม 4 ตัวก็ยังไม่มีเควส: Sculptor, Dead King, Tyros, Sculksaur
- PLAN-20261218-05 (ร่าง) จะทำสายหลักเป็น 5 Act เส้นเดียว และย้าย Dragon Hunt เป็นบทข้าง แผนนี้วางบอสลงบนโครงนั้น

## หลักการวางบอส

1. **สายหลักไม่ยาวขึ้นมาก** (คนบอกว่า Dragon Hunt นานเกินไป) เพิ่มเฉพาะบอสที่เข้าธีมของ Act และอยู่ในที่ที่ Act นั้นพาไปอยู่แล้ว Act ละไม่เกิน 2-3 ตัว
2. **ต้นเกมได้ก่อน** (คนบอกว่าต้นเกมเคว้ง) Act 1 ได้บอสขั้นบันไดเพิ่ม
3. **มิติใหม่เป็นบทข้างของตัวเอง** กลุ่มใหม่ "ดินแดนอื่น (Hidden Dimensions)" หนึ่งบทต่อหนึ่งมิติ ข้างในเป็นเส้นเดียวจากบอสตัวแรกถึงตัวสุดท้ายของมิตินั้น เปิดเมื่อจบ Act ที่กำหนด (ใช้ dimension lock ที่มีอยู่)
4. **บอสที่เหลือเป็นเควสข้าง** แขวนจาก Act ที่ธีมตรงกัน ไม่ขวางสายหลัก
5. ทุกเควสบอสใหม่ใช้แบบเดียวกับ PLAN-20261218-05: บอกว่าไปที่ไหน ใช้อะไรหา ทำไมต้องไป และเควสก่อนหน้าให้ไอเท็มนำทาง

## ข้อเสนอการวาง (ยังแก้ได้ทั้งหมด)

ที่อยู่ของบอส Legendary Monsters อ่านจากชื่อโครงสร้างในไฟล์มอด ต้องยืนยันตอน build (T1)

### สายหลัก (เพิ่ม 11 ตัว)

| Act | เพิ่มบนสายหลัก | เหตุผล |
|---|---|---|
| 1 The Wanderer | **Beheaded Knight → Resurrected Knight** (Legendary Monsters, ซากหอคอยโบราณ) วางหลัง Mutant Zombie ก่อน Wroughtnaut | บอสอัศวินในซากปรักหักพัง เป็นขั้นบันไดก่อนบอสใหญ่ตัวแรก Raven's ก็ใช้คู่นี้เปิดเรื่อง |
| 2 Beasts of the Wild | **Overgrown Colossus** (วิหารมอส) ก่อน Umvuthi, **Dune Sentinel** (พีระมิดร้าง) ก่อน Sandworm | เป็นสัตว์ประหลาดประจำ biome เข้าธีมล่าสัตว์ร้าย |
| 3 The Deep Below | **Possessed Paladin** (Collapsed Kingdom ใต้ดิน) หลัง Skeleton Dwarf King, **Last of Deepslate** (Archaion, Ancient Keep) ก่อนจบ Act | ทั้งคู่อยู่ใต้ดินและเป็นอาณาจักรที่ล่มสลาย |
| 4 Fire and Sky | **Cumulonimbus** (วิหารเมฆ) ต่อจากบอส Aether, **Ignited Revenant** (ใน Burning Arena) ก่อน Ignis | ตัวแรกเป็นบอสฟ้า ตัวหลังเป็นด่านหน้าของ Ignis อยู่ในที่เดียวกัน |
| 5 The End of Days | **Ender Golem** (ใน Ruined Citadel) ก่อน Ender Guardian, **Endstone Golem** (Unusual End) หลัง Ender Dragon, **The Obliterator** (สถานีอวกาศใน End) เป็นบอสก่อนสุดท้าย | อยู่ใน End ทั้งหมด และ Ender Golem อยู่ในที่เดียวกับ Ender Guardian |

### บทข้างกลุ่มใหม่ "ดินแดนอื่น (Hidden Dimensions)" (7 บท ราว 23 บอส)

| บท (มิติ) | เปิดหลัง | เส้นบอสในบท |
|---|---|---|
| Mine Cells | Act 1 | Concierge → Conjunctivius |
| The Bumblezone | Act 1 | Cosmic Crystal Entity |
| Eternal Starlight | Act 2 | The Gatekeeper → Starlight Golem → Lunar Monstrosity → บอสตัวที่ 4 ของมอด |
| NeoPasterDream | Act 2 | Black Beetle Mother |
| The Abyss | Act 3 | Elder → The Roka → Crystal Golem → Nightblade |
| Astral Dimension | Act 4 | Void Titan → Jailor → Void Visage → Tower of Malice → Void Giant → Angel |
| Remnants: The Eclipsed Realm | Act 4 | Gravebound Warden → Ossukage → Forgotten Watcher → Hollow Sovereign |

- เควสแรกของแต่ละบทสอนวิธีเข้ามิติ (ประตู ไอเท็ม หรือพิธี) เควสสุดท้ายให้ skill point และของเลือก 1 อย่าง
- ลำดับ "เปิดหลัง Act" เรียงตามขั้นที่ Ambient Odyssey ใช้กับบอสเหล่านี้ (T3-T4 ต้นเกม, T6-T9 ปลายเกม) ซึ่งเป็นค่าที่ AO ปรับเอง ไม่ใช่ค่าจริงของมอด จึงต้องวัดจริงใน T1 ก่อนยืนยัน

### เควสข้างแขวนจาก Act (ราว 16 ตัว)

| Act | เควสข้าง |
|---|---|
| 1 | Dead King (Iron's Spells, สุสานใต้ดิน), Skeletosaurus (Legendary Monsters) |
| 2 | Frostbitten Golem (วิหารน้ำแข็ง คู่กับ Frostmaw), Hydra (Ice and Fire, หนองน้ำ), Rift Weaver (FTB Ocean Mobs, ทะเล คู่กับ Kraken), Sculptor (Mowzie's Mobs) |
| 3 | Sculksaur, Ancient Ancient Remnant (Cataclysm: Spellbooks ต่อจากเควสข้าง Ancient Remnant), Ancient Guardian (Legendary Monsters) |
| 4 | Withered Abomination, Lava Eater, Warped Fungussus (Legendary Monsters, Nether), Tyros (Iron's Spells) |
| 5 | Sir Pumpkinhead และ Sir the Headless (Born in Chaos ต่อจาก Pumpkinhead ที่อยู่บนสายหลักแล้ว), Void Worm (Alex's Mobs Neo), Shulker Mimic (Legendary Monsters), The Ascended One (Discerning the Eldritch) |
| บท Magic and Spells | Wilden Chimera (Ars Nouveau) |

รวม: สายหลัก +11, บทมิติราว 23, เควสข้างราว 17 ครอบบอสใหม่ทั้งหมดและบอสเดิม 4 ตัวที่ยังไม่มีเควส

## หมายเหตุจากเธรดเควส (2026-12-19)

- เธรดเควสจะเป็นผู้ build แผนนี้หลังคนอนุมัติ ร่างแผนซ้ำของทางนั้นถูกถอนแล้ว
- 0.16.0 (เรียงบอสเส้นเดียว) และ 0.17.0 (สายสร้าง) build ไว้ใน branch `claude/project-thread-i777hq` แล้ว ยังไม่ push สายหลักอยู่ใน `tools/quest_linear.py` (LINE/SIDE ต่อ Act) การเพิ่มบอสสายหลักคือการแทรก key ที่นั่น
- ลำดับ Act 5 ตอนนี้: pumpkinhead, doppelganger, harbinger, leviathan, scylla, maledictus, ender_dragon, ender_guardian, slayer; The End เปิดที่ act4_done; Dragon Hunt เปิดตั้งแต่เริ่ม
- ชื่อกลุ่มห้ามใช้ "Realms" เพราะชนกับบท "Kingdoms of the Realm" (ไฟล์ `realms`) จึงใช้ "Hidden Dimensions"
- ตัวเลือกลำดับล็อกมิติอีกแบบ (ของเธรดเควส) สำหรับ Q3: Bumblezone เปิดอิสระ; Mine Cells กับ NeoPasterDream หลัง Act 2; Eternal Starlight กับ The Abyss หลัง Act 3; Astral Dimension กับ Remnants หลัง Act 4

## Tasks

- [ ] T1: **วัดค่าจริงของบอสใหม่ทุกตัว** เพิ่มสคริปต์ชั่วคราวหรือส่วนใน `tools/gen_selfcheck.py` ให้ server smoke test พิมพ์ `[Dragonfall] boss <id> hp=<..> atk=<..> armor=<..>` จากค่าเริ่มต้นของ entity แล้วเทียบกับบอสเดิมของแต่ละ Act; เปิด jar/ไฟล์ worldgen ยืนยันว่าบอสแต่ละตัวอยู่โครงสร้างหรือมิติไหน และเรียกอย่างไร; สรุปเป็นตารางใน `docsAgent/context/` แล้วปรับการวางข้างบนถ้าค่าจริงไม่ตรง
- [ ] T2: `tools/gen_quests.py` เพิ่มเควสสายหลัก 11 ข้อเข้าเส้นของ PLAN-20261218-05 (key ใหม่ ไม่แตะ key เดิม) พร้อมข้อความไทยและอังกฤษ
- [ ] T3: `tools/gen_quests.py` เพิ่มกลุ่มบท "ดินแดนอื่น (Hidden Dimensions)" 7 บท ซ่อนไว้จนจบ Act ที่กำหนด
- [ ] T4: `tools/gen_quests.py` เพิ่มเควสข้างราว 17 ข้อ
- [ ] T5: `tools/boss_guide.py` เพิ่ม GUIDE และ LOCATORS ของบอสใหม่ (ที่อยู่ วิธีเรียก ของที่ควรเตรียม); เควสก่อนบอสให้ไอเท็มนำทาง ถ้ามอดไม่มีไอเท็มนำทาง ใช้เข็มทิศโครงสร้างที่แพ็กมีอยู่
- [ ] T6: ล็อกมิติใหม่ 7 มิติตาม Act ใน dimension lock (`DIM_LOCKS` ที่ generator เขียนให้ `pack/kubejs/server_scripts/dragonfall_*.js`)
- [ ] T7: เหรียญบอส (`DF_BOSS_COINS`) และรางวัล: บอสสายหลักได้เหรียญตาม Act, บอสสุดท้ายของแต่ละมิติ ได้ skill point
- [ ] T8: ปรับพลังบอสที่วางผิดขั้น (ถ้า T1 พบว่าแข็งหรืออ่อนเกิน Act ที่วาง) ใน `pack/kubejs/server_scripts/dragonfall_boss_scaling.js` เป็นตัวคูณรายตัว
- [ ] T9: รัน `python3 tools/gen_quests.py`, `python3 tools/gen_selfcheck.py`, `(cd pack && packwiz refresh)`, bump `version` ใน `pack/pack.toml`, เพิ่มบรรทัดใน `ci/client-test.txt`
- [ ] T10: รัน `tools/agent_check.sh` ให้ผ่าน

## ไฟล์ที่จะแตะ

- `tools/gen_quests.py`, `tools/quest_linear.py`, `tools/boss_guide.py`, `tools/gen_selfcheck.py`
- generated: `pack/config/ftbquests/quests/**`, `pack/kubejs/client_scripts/dragonfall_acts.js`, `pack/kubejs/server_scripts/dragonfall_selfcheck.js`, ไฟล์ dimension lock ที่ generator เขียน
- `pack/kubejs/server_scripts/dragonfall_boss_scaling.js`
- `pack/index.toml` (generated), `pack/pack.toml` (`version`), `ci/client-test.txt`
- ไม่เพิ่มหรือลบมอด

## กระทบโลก/เซิร์ฟเวอร์เดิม

- ไม่ลบมอด ไม่เปลี่ยน worldgen
- key เควสเดิมไม่เปลี่ยน ความคืบหน้าไม่หาย เควสใหม่บนสายหลักจะแทรกเข้ากลางเส้น ผู้เล่นที่ผ่านจุดนั้นไปแล้วจะเห็นเควสใหม่ค้างอยู่ก่อนเควสที่ทำไปแล้ว แต่ไม่ถูกย้อนความคืบหน้า
- **ล็อกมิติ**: ผู้เล่นที่เข้ามิติใหม่ไปแล้วก่อนจบ Act ที่กำหนดจะเข้าไม่ได้จนกว่าจะจบ Act นั้น ต้องแจ้งผู้เล่น

## ความเสี่ยง

- R1: ตารางวางบอสอิงธีมและขั้นของ AO ยังไม่ได้วัดค่าจริงของมอด บอสบางตัวอาจแข็งหรืออ่อนกว่า Act ที่วางมาก T1 ต้องทำก่อน T2-T4
- R2: ที่อยู่และวิธีเรียกบอสของมอดมิติ (Astral, Abyss, Remnants, PasterDream) ยังไม่ได้ตรวจ บางตัวอาจต้องเรียกด้วยไอเท็มหรือมีเงื่อนไขลำดับของมอดเอง
- R3: สายหลักยาวขึ้น 11 บอส ถ้าคนรู้สึกว่านานไป ย้ายบางตัวลงเควสข้างได้โดยไม่เสียงาน
- R4: แก้ `gen_quests.py` ชนกับ PR #29, PLAN-20261218-05 และ PLAN-20261218-02 ต้องทำบนฐานเดียวกันทีละแผน
- R5: agent เปิดเกมไม่ได้ การสู้จริง ความยาก และการหาโครงสร้างต้องให้คนทดสอบในเกม

## คำถาม Q (คนต้องตอบก่อน approved)

- Q1: บอสในมิติใหม่เป็นบทข้างไม่บังคับ (แนะนำ) หรืออยากให้บางมิติอยู่บนสายหลัก
- Q2: บอส 11 ตัวที่เสนอให้ขึ้นสายหลักโอเคไหม อยากเพิ่ม ลด หรือย้ายตัวไหน
- Q3: ลำดับเปิดมิติตามตาราง (Mine Cells กับ Bumblezone หลัง Act 1 ไปจนถึง Astral กับ Remnants หลัง Act 4) โอเคไหม
- Q4 (ขออนุมัติแยก เพราะกระทบผู้เล่นที่เข้ามิติไปแล้ว): ล็อกมิติใหม่ 7 มิติตาม Act
- Q5: ทำแผนนี้เมื่อไร (ก) ต่อจากแผนเรียงบอสเส้นเดียวทันที ก่อนสายสร้าง (แนะนำ) (ข) รวมเป็นเวอร์ชันเดียวกับแผนเรียงบอส (ค) หลังสายสร้าง
- Q6: จะทำตารางขั้นของบอสแบบ AO (กำหนดเลือดและดาเมจของบอสทุกตัวตามขั้นไว้ที่เดียว) ในแผนนี้ด้วยไหม หรือแยกเป็นแผนถัดไป (แนะนำแยก และใช้ผลวัดจาก T1 เป็นข้อมูลตั้งต้น)

## บันทึก build (จะเพิ่มตอน /build)
