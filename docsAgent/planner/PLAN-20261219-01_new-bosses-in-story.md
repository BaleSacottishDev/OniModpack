# PLAN-20261219-01 — เอาบอสใหม่จากมอดที่เพิ่มมาเติมเนื้อเรื่อง

สถานะ: draft
วันที่: 2026-12-19
ผู้ขอ: Sacottish ("ตอนนี้มอดบอสถูกเพิ่มมาแล้ว วางแผนเอามอดเหล่านั้นมาเติมส่วนต่างๆของเนื้อเรื่อง")
ผู้เขียนแผน: Claude (เธรด "ศึกษา UI และระบบเควสของ Ambient Odyssey")
ผู้ build ที่เสนอ: เธรดเควส เพราะแก้ `tools/gen_quests.py` ชุดเดียวกับ PR #29 และ PLAN-20261218-05
เวอร์ชันเป้าหมาย: 0.18.0 บน branch และ PR เดียวกับแผนเรียงบอส (PR #29) ก่อน PR นั้น merge คนเลือก Q5 ข (รวมกับแผนเรียงบอส) แต่ 0.16.0 กับ 0.17.0 ถูก push รวมเป็น v0.17.0 ไปแล้วตามคำสั่ง "push ทั้งหมด" ของคนในเธรดเควส (2026-12-19 11:24) จึงรวมได้ในระดับ PR ไม่ใช่เลขเวอร์ชัน
อ้างอิง: `docsAgent/planner/PLAN-20261218-04_ao-bosses.md` (มอดที่เพิ่ม, kingdoms.49-56), `docsAgent/context/STUDY-20261218_boss-compare.md`, PLAN-20261218-05 บน branch ของ PR #29 (ลำดับบอสเส้นเดียว)

## ตอนนี้เป็นยังไง

- มอดบอสเข้าครบ 3 เฟสแล้วบน `dev/sacottish` (0.14.0-kingdoms.56): Legendary Monsters, Archaion, Unusual End, Alex's Mobs Neo, FTB Ocean Mobs, Ars Nouveau, Astral Dimension, The Abyss, Eternal Starlight, Remnants, Mine Cells, NeoPasterDream, Bumblezone
- บอสใหม่ราว 50 ตัวมี boss scaling แล้ว แต่**ยังไม่มีเควส ไม่มีไอเท็มนำทาง ไม่มีเหรียญบอส และมิติใหม่ 7 มิติยังไม่ล็อก** ผู้เล่นจึงไม่รู้ว่ามีบอสเหล่านี้
- บอสเดิม 4 ตัวก็ยังไม่มีเควส: Sculptor, Dead King, Tyros, Sculksaur
- PLAN-20261218-05 (ร่าง) จะทำสายหลักเป็น 5 Act เส้นเดียว และย้าย Dragon Hunt เป็นบทข้าง แผนนี้วางบอสลงบนโครงนั้น

## คำตอบของคน (Sacottish 2026-12-19 11:24)

- Q1: เอาบอสมิติใหม่มาเป็น**สายหลัก**
- Q2: 11 ตัวยังไม่พอ ให้**เพิ่มขึ้นอีก**
- Q3: ตรวจให้แน่ใจว่า**เควสไม่ขัดกันเอง**
- Q4: **อนุมัติ**ล็อกมิติใหม่ตาม Act ("ตอนนี้ยังไม่มีการสร้างโลกจริง ๆ มีแค่ทดสอบเท่านั้น")
- Q5: เลือก (ข) รวมเป็นเวอร์ชันเดียวกับแผนเรียงบอสเส้นเดียว
- Q6: ทำ**ตารางขั้นของบอส**ในแผนนี้เลย

แผนฉบับนี้แก้ตามคำตอบข้างบนแล้ว ร่างแรก (สายหลัก +11, มิติเป็นบทข้าง) ยกเลิก

## คำสั่งเพิ่ม (Sacottish 2026-12-19 12:10)

หลังอ่านผลค้นคว้าเรื่องลำดับการพิชิตมิติ (`docsAgent/context/STUDY-20261219_dimension-order.md`) และถามว่าผู้เล่นตีบอสของ Act ถัดไปก่อนได้ไหม คนสั่ง "ลองเขียนแผนมาดู" แผนฉบับนี้ (ฉบับ 3) จึงเปลี่ยนการจัดมิติเป็น**แบบผสม** ฉบับ 2 (แบ่งทุกมิติที่มีหลายบอสข้าม Act) ยกเลิก

## หลักการ (ฉบับ 3 แบบผสม)

1. บอสจริงเกือบทั้งหมดอยู่บน**สายหลักเส้นเดียว** รวมบอสในมิติใหม่ สายหลักมี 64 บอส (เดิม 29 + ใหม่ 35) เควสข้าง 28
2. **หนึ่งมิติ จบในรอบเดียว** เป็นค่าเริ่มต้น บอสของมิติเดียวกันอยู่ติดกันใน Act เดียว
3. **แบ่งเป็นสองภาคเฉพาะมิติที่ตัวมอดล็อกครึ่งหลังไว้เอง** (The Abyss, Astral Dimension, Bumblezone) ผู้เล่นจึงตีบอสภาค II ก่อนเวลาไม่ได้ และมีเหตุผลในเกมให้กลับไป
4. ทุกบอสมี**ขั้น T1-T10** Act ละ 2 ขั้น ลำดับบนสายหลักไล่ขั้นขึ้นอย่างเดียว ตารางขั้นเป็นตัวกำหนดพลัง (เลือด พลังโจมตีพื้นฐาน เกราะ) ผ่าน `dragonfall_boss_scaling.js`
5. มิติใหม่เปิดด้วย**เควสประตู**บนสายหลัก ก่อนถึงบอสตัวแรกของมิตินั้น
6. **การฆ่าก่อนเวลาถูกเก็บไว้** เควสบอสใช้โหมด Flexible ของ FTB Quests เพื่อไม่ต้องฆ่าซ้ำ (ดูหัวข้อ "กันงง" และ Q10)
7. บอส "ด่านหน้า" ใช้เลือดครึ่งหนึ่งของขั้น; มังกร Ice and Fire ไม่อยู่ในตาราง; รูปแบบเควสบอสตาม PLAN-20261218-05 (บอกที่ไป วิธีหา เหตุผล และเควสก่อนหน้าให้ไอเท็มนำทาง)

## การจัดมิติใหม่ 7 มิติ

คำตัดสินมาจากการเปิดไฟล์มอด (ค่าเลือดพื้นฐานและสายความสำเร็จของมอด) ยังไม่ได้ลองในเกม รายละเอียดและแหล่งที่มาอยู่ในรายงานค้นคว้า

| มิติ | แบบ | อยู่ที่ | เหตุผล | เทียบฉบับ 2 |
|---|---|---|---|---|
| Mine Cells | รอบเดียว | Act 1 | บอสสองตัวแรงใกล้กัน (เลือดพื้นฐาน 400 กับ 300) อยู่ปลายสองกิ่งของดันเจี้ยนเดียว ไม่ล็อกกันเอง | เดิมแบ่ง Act 1 กับ 2 |
| Eternal Starlight | รอบเดียว | Act 2 | บอสในมิติเลือดใกล้กัน (120-200) ไม่มีประตูภายใน; The Gatekeeper อยู่โลกปกติ เป็นเควส "ตั๋วเข้า" ก่อนเข้ามิติ | เดิมแบ่ง Act 2 กับ 3 |
| NeoPasterDream | รอบเดียว | Act 3 | มีบอสจริงชุดเดียวคือ Aaroncos's Touch (2 x 500) Black Beetle Mother (100) เป็นด่านหน้า | เดิมวาง Black Beetle Mother เป็นบอส Act 2 |
| The Abyss | สองภาค | I: Act 3, II: Act 5 | Nightblade ต้องใช้ Eye of Abyss ซึ่งคราฟต์จากของดรอปของบอสสามตัวแรก และแรงกว่ามาก (1,024 กับ 200-400) | เดิมแบ่ง 3 ช่วง |
| Astral Dimension | สองภาค | I: Act 4, II: Act 5 | ครึ่งหลังอยู่ในมิติย่อย Setback ที่ต้องใช้ของจาก Void Visage และผู้สร้างมอดให้อัปเกรดเกราะก่อน | เดิมแบ่งตามขั้น ไม่ตรงกับ Setback |
| Remnants | รอบเดียว | Act 5 | บอสเรียกด้วยพิธีแยกกัน ไม่พึ่งของดรอปกัน เลือดใกล้กัน (520-720) | เหมือนเดิม |
| Bumblezone | สองภาค | I: สำรวจอิสระ, II: เควสข้างหลัง Ender Dragon | ไม่มีบอสปกติ Sempiternal Sanctum 6 ด่านเปิดหลังจบ Queen's Desire ซึ่งรวมการฆ่า Ender Dragon | เดิมวาง Cosmic Crystal Entity เป็นบอส Act 2 ซึ่งผิด |

## การวางบอสและตารางขั้น

ค่าเลือดเป้าเป็นข้อเสนอ ชื่อที่อยู่ของบอส Legendary Monsters อ่านจากชื่อโครงสร้างในไฟล์มอด และ id ที่มีหมายเหตุ "ต้องยืนยัน" ต้องเช็กตอน T1

### สายหลัก

**Act 1 The Wanderer** (8 บอส, ใหม่ 5)

| ลำดับ | บอส | มอด | ที่อยู่ | ขั้น | เลือดเป้า | ใหม่ |
|---|---|---|---|---|---|---|
| 1 | Supreme Bonescaller | Born in Chaos | โลกปกติ | T1 | 150 |  |
| 2 | Mutant Zombie | Mutant Monsters | โลกปกติ | T1 | 150 |  |
| 3 | Beheaded Knight (ด่านหน้า) | Legendary Monsters | โลกปกติ | T1 | 75 | ใหม่ |
| 4 | Resurrected Knight | Legendary Monsters | โลกปกติ | T2 | 250 | ใหม่ |
| 5 | Dead King | Iron's Spells | โลกปกติ | T2 | 250 | ใหม่ |
| 6 | Conjunctivius | Mine Cells | Mine Cells | T2 | 250 | ใหม่ |
| 7 | Concierge | Mine Cells | Mine Cells | T2 | 250 | ใหม่ |
| 8 | Ferrous Wroughtnaut | Mowzie's Mobs | โลกปกติ | T2 | 250 |  |

**Act 2 Beasts of the Wild** (11 บอส, ใหม่ 6)

| ลำดับ | บอส | มอด | ที่อยู่ | ขั้น | เลือดเป้า | ใหม่ |
|---|---|---|---|---|---|---|
| 1 | Overgrown Colossus | Legendary Monsters | โลกปกติ | T3 | 400 | ใหม่ |
| 2 | Umvuthi | Mowzie's Mobs | โลกปกติ | T3 | 400 |  |
| 3 | Frostbitten Golem | Legendary Monsters | โลกปกติ | T3 | 400 | ใหม่ |
| 4 | Frostmaw | Mowzie's Mobs | โลกปกติ | T3 | 400 |  |
| 5 | Yeti | Bosses'Rise | โลกปกติ | T3 | 400 |  |
| 6 | Dune Sentinel | Legendary Monsters | โลกปกติ | T3 | 400 | ใหม่ |
| 7 | Sandworm | Bosses'Rise | โลกปกติ | T4 | 600 |  |
| 8 | Kraken | Bosses'Rise | โลกปกติ | T4 | 600 |  |
| 9 | The Gatekeeper (ตั๋วเข้า Eternal Starlight) | Eternal Starlight | โลกปกติ | T4 | 600 | ใหม่ |
| 10 | Starlight Golem | Eternal Starlight | Eternal Starlight | T4 | 600 | ใหม่ |
| 11 | Lunar Monstrosity | Eternal Starlight | Eternal Starlight | T4 | 600 | ใหม่ |

**Act 3 The Deep Below** (13 บอส, ใหม่ 8)

| ลำดับ | บอส | มอด | ที่อยู่ | ขั้น | เลือดเป้า | ใหม่ |
|---|---|---|---|---|---|---|
| 1 | Skeleton Dwarf King | Dwarfs Tyranny | โลกปกติ | T5 | 900 |  |
| 2 | Possessed Paladin | Legendary Monsters | โลกปกติ | T5 | 900 | ใหม่ |
| 3 | Forgotten Guardian | Undergarden | Undergarden | T5 | 900 |  |
| 4 | Void Blossom | Bosses of Mass Destruction | โลกปกติ | T5 | 900 |  |
| 5 | Sculksaur | Archie's Dinos | โลกปกติ | T5 | 900 | ใหม่ |
| 6 | Warden | Minecraft | โลกปกติ | T5 | 900 |  |
| 7 | Stalker | Deeper and Darker | Otherside | T6 | 1,300 |  |
| 8 | Last of Deepslate | Archaion | โลกปกติ | T6 | 1,300 | ใหม่ |
| 9 | Black Beetle Mother (ด่านหน้า) | NeoPasterDream | NeoPasterDream | T6 | 650 | ใหม่ |
| 10 | Aaroncos's Touch | NeoPasterDream | NeoPasterDream | T6 | 1,300 | ใหม่ |
| 11 | Elder (The Abyss I) | The Abyss | The Abyss | T6 | 1,300 | ใหม่ |
| 12 | The Roka (The Abyss I) | The Abyss | The Abyss | T6 | 1,300 | ใหม่ |
| 13 | Crystal Golem (The Abyss I) | The Abyss | The Abyss | T6 | 1,300 | ใหม่ |

**Act 4 Fire and Sky** (13 บอส, ใหม่ 5)

| ลำดับ | บอส | มอด | ที่อยู่ | ขั้น | เลือดเป้า | ใหม่ |
|---|---|---|---|---|---|---|
| 1 | Slider | The Aether | Aether | T7 | 1,800 |  |
| 2 | Valkyrie Queen | The Aether | Aether | T7 | 1,800 |  |
| 3 | Sun Spirit | The Aether | Aether | T7 | 1,800 |  |
| 4 | Cumulonimbus | Legendary Monsters | โลกปกติ | T7 | 1,800 | ใหม่ |
| 5 | Withered Abomination | Legendary Monsters | Nether | T7 | 1,800 | ใหม่ |
| 6 | Helvar | Bosses'Rise | Nether | T7 | 1,800 |  |
| 7 | Ashlord | Bosses'Rise | Nether | T7 | 1,800 |  |
| 8 | Netherite Monstrosity | Cataclysm | Nether | T8 | 2,500 |  |
| 9 | Gauntlet | Bosses of Mass Destruction | Nether | T8 | 2,500 |  |
| 10 | Ignited Revenant (ด่านหน้า) | Cataclysm | Nether | T8 | 1,250 | ใหม่ |
| 11 | Ignis | Cataclysm | Nether | T8 | 2,500 |  |
| 12 | Void Titan (Astral I) | Astral Dimension | Astral Dimension | T8 | 2,500 | ใหม่ |
| 13 | Void Visage (Astral I) | Astral Dimension | Astral Dimension | T8 | 2,500 | ใหม่ |

**Act 5 The End of Days** (19 บอส, ใหม่ 11)

| ลำดับ | บอส | มอด | ที่อยู่ | ขั้น | เลือดเป้า | ใหม่ |
|---|---|---|---|---|---|---|
| 1 | Lord Pumpkinhead | Born in Chaos | โลกปกติ | T9 | 3,500 |  |
| 2 | Dark Doppelganger | Dark Doppelganger | โลกปกติ | T9 | 3,500 |  |
| 3 | The Harbinger | Cataclysm | โลกปกติ | T9 | 3,500 |  |
| 4 | The Leviathan | Cataclysm | โลกปกติ | T9 | 3,500 |  |
| 5 | Scylla | Cataclysm | โลกปกติ | T9 | 3,500 |  |
| 6 | Maledictus | Cataclysm | โลกปกติ | T9 | 3,500 |  |
| 7 | Tower of Malice (Astral II) | Astral Dimension | Astral Dimension | T9 | 3,500 | ใหม่ |
| 8 | Anomal (Astral II) | Astral Dimension | Astral Dimension | T9 | 3,500 | ใหม่ |
| 9 | Void Giant (Astral II) | Astral Dimension | Astral Dimension | T9 | 3,500 | ใหม่ |
| 10 | Gravebound Warden | Remnants | Remnants | T10 | 5,000 | ใหม่ |
| 11 | Ossukage | Remnants | Remnants | T10 | 5,000 | ใหม่ |
| 12 | Forgotten Watcher | Remnants | Remnants | T10 | 5,000 | ใหม่ |
| 13 | Hollow Sovereign | Remnants | Remnants | T10 | 5,000 | ใหม่ |
| 14 | Nightblade (The Abyss II) | The Abyss | The Abyss | T10 | 5,000 | ใหม่ |
| 15 | Ender Dragon | Minecraft | The End | T10 | 5,000 |  |
| 16 | Endstone Golem | Unusual End | The End | T10 | 5,000 | ใหม่ |
| 17 | Ender Golem (ด่านหน้า) | Cataclysm | The End | T10 | 2,500 | ใหม่ |
| 18 | Ender Guardian | Cataclysm | The End | T10 | 5,000 |  |
| 19 | The Obliterator | Legendary Monsters | The End | T10 | 5,000 | ใหม่ |

### เควสข้าง (ไม่บังคับ ใช้ขั้นแรกของ Act นั้น)

| Act | บอส | มอด | ที่อยู่ | ขั้น | ใหม่ |
|---|---|---|---|---|---|
| 1 | Skeletosaurus | Legendary Monsters | โลกปกติ | T1 | ใหม่ |
| 2 | Night Lich | Bosses of Mass Destruction | โลกปกติ | T3 |  |
| 2 | Corrupted Champion | The Graveyard | โลกปกติ | T3 |  |
| 2 | Captain Cornelia | Aquamirae | โลกปกติ | T3 |  |
| 2 | Maze Mother | Aquamirae | โลกปกติ | T3 |  |
| 2 | Hydra | Ice and Fire | โลกปกติ | T3 | ใหม่ |
| 2 | Rift Weaver | FTB Ocean Mobs | โลกปกติ | T3 | ใหม่ |
| 2 | Sculptor | Mowzie's Mobs | โลกปกติ | T3 | ใหม่ |
| 2 | Permafrost (เสริมใน Golem Forge) | Eternal Starlight | Eternal Starlight | T3 | ใหม่ |
| 3 | Ancient Remnant | Cataclysm | โลกปกติ | T5 |  |
| 3 | Ancient Ancient Remnant | Cataclysm: Spellbooks | โลกปกติ | T5 | ใหม่ |
| 3 | Ancient Guardian | Legendary Monsters | โลกปกติ | T5 | ใหม่ |
| 3 | Wilden Chimera (บท Magic) | Ars Nouveau | โลกปกติ | T5 | ใหม่ |
| 4 | Eye of the Storm | Deep Aether | Aether | T7 |  |
| 4 | Wither | Minecraft | โลกปกติ | T7 |  |
| 4 | Wildfire | Friends and Foes | Nether | T7 |  |
| 4 | Lava Eater | Legendary Monsters | Nether | T7 | ใหม่ |
| 4 | Warped Fungussus | Legendary Monsters | Nether | T7 | ใหม่ |
| 4 | Tyros | Iron's Spells | โลกปกติ | T7 | ใหม่ |
| 4 | Jailor (ตำแหน่งต้องยืนยัน) | Astral Dimension | Astral Dimension | T7 | ใหม่ |
| 5 | Obsidilith | Bosses of Mass Destruction | The End | T9 |  |
| 5 | Sir Pumpkinhead / Sir the Headless | Born in Chaos | โลกปกติ | T9 | ใหม่ |
| 5 | Void Worm | Alex's Mobs Neo | The End | T9 | ใหม่ |
| 5 | Shulker Mimic | Legendary Monsters | The End | T9 | ใหม่ |
| 5 | The Ascended One | Discerning the Eldritch | โลกปกติ | T9 | ใหม่ |
| 5 | Invoker | Illager Invasion | โลกปกติ | T9 |  |
| 5 | Angel (ตำแหน่งต้องยืนยัน) | Astral Dimension | Astral Dimension | T9 | ใหม่ |
| 5 | Sempiternal Sanctum 6 ด่าน (Bumblezone II, หลัง Ender Dragon) | The Bumblezone | Bumblezone | T9 | ใหม่ |

### ตารางขั้น

| ขั้น | Act | เลือด | พลังโจมตีพื้นฐาน | เกราะ |
|---|---|---|---|---|
| T1 | 1 | 150 | 6 | 4 |
| T2 | 1 | 250 | 8 | 6 |
| T3 | 2 | 400 | 10 | 8 |
| T4 | 2 | 600 | 12 | 10 |
| T5 | 3 | 900 | 15 | 12 |
| T6 | 3 | 1,300 | 18 | 14 |
| T7 | 4 | 1,800 | 22 | 16 |
| T8 | 4 | 2,500 | 26 | 18 |
| T9 | 5 | 3,500 | 32 | 20 |
| T10 | 5 | 5,000 | 40 | 22 |

### มิติเปิดเมื่อไร

| มิติ | เปิดที่ | บอสตัวแรกในมิติ |
|---|---|---|
| Mine Cells | เควสประตูใน Act 1 ก่อนบอสลำดับ 6 | Conjunctivius |
| Bumblezone | เปิดตั้งแต่เริ่มเกม | - |
| Eternal Starlight | เควสประตูใน Act 2 ก่อนบอสลำดับ 10 | Starlight Golem |
| Undergarden | เริ่ม Act 3 (จบ Act 2) | Forgotten Guardian |
| Otherside | เริ่ม Act 3 (จบ Act 2) | Stalker |
| NeoPasterDream | เควสประตูใน Act 3 ก่อนบอสลำดับ 9 | Black Beetle Mother |
| The Abyss | เควสประตูใน Act 3 ก่อนบอสลำดับ 11 | Elder (The Abyss I) |
| Nether | เริ่ม Act 4 (จบ Act 3) | Withered Abomination |
| Aether | เริ่ม Act 4 (จบ Act 3) | Slider |
| Astral Dimension | เควสประตูใน Act 4 ก่อนบอสลำดับ 12 | Void Titan (Astral I) |
| The End | เริ่ม Act 5 (จบ Act 4) | Ender Dragon |
| Remnants | เควสประตูใน Act 5 ก่อนบอสลำดับ 10 | Gravebound Warden |

ค่าในตารางขั้นคือค่าสำหรับผู้เล่นคนเดียว ก่อนคูณตามจำนวนผู้เล่น เลือดขึ้นราว 1.4 ถึง 1.6 เท่าต่อขั้น "พลังโจมตีพื้นฐาน" คือค่า attribute ไม่รวมท่าพิเศษของมอด

## กันงงเรื่องกลับมิติเดิม และการฆ่าก่อนเวลา

ที่มาของข้อเท็จจริง: อ่านจากซอร์ส FTB Quests 2101.1.42 (แพ็กใช้ 2101.1.39) ยังไม่ได้ทดสอบในเกม ทุกข้อจึงมีงานทดสอบใน T12

- **ผู้เล่นตีบอสก่อนเควสได้ ถ้าเข้าถึงตัวบอสได้** เควสล็อกแค่ตัวเควส ไม่ได้ล็อกบอส ในโหมด Linear การฆ่าก่อนเควสเปิดจะไม่ถูกนับและไม่นับย้อนหลัง ในโหมด Flexible การฆ่าถูกเก็บไว้ แล้วเควสผ่านเองเมื่อเควสก่อนหน้าครบ
- **ชั้นกันที่ 1 ตำแหน่งบอส**: บอสของ Act หลังอยู่ในมิติที่ยังไม่เปิด หรืออยู่หลังประตูของมอดเอง (ตารางข้างบน) จึงข้ามได้น้อย เหลือแต่บอสในโลกปกติที่ล็อกด้วยมิติไม่ได้
- **ชั้นกันที่ 2 โหมด Flexible** สำหรับเควสฆ่าบอสทุกข้อ (Q10) ลำดับยังเป็นเส้นเดียวเหมือนเดิม: เควสจะ "ผ่าน" ตามลำดับเท่านั้น แค่ไม่ต้องฆ่าซ้ำ
- **ชื่อเควสของมิติสองภาค**: "The Abyss I" / "The Abyss II", "Astral Dimension I" / "Astral Dimension II" และไม่ใช้คำว่า "เคลียร์มิติ" หรือ "พิชิตมิติ" จนกว่าบอสตัวสุดท้ายของมิติตาย
- **เห็นภาค II ตั้งแต่รอบแรก**: ใน Act ของภาค I มี Quest Link ไปเควสภาค II แสดงแบบล็อก พร้อมข้อความว่าเปิดเมื่อไร (Quest Link ไม่ถูกนับในเปอร์เซ็นต์ของบท Act จึงจบได้ด้วยบอสของ Act นั้นเอง)
- **เควส "กลับสู่..."** เป็นข้อแรกของภาค II (Visit Dimension task) ให้ชัดว่าต้องกลับ และให้ไอเท็มนำทางของบอสภาค II
- **เควสจบภาค I** บอกตรง ๆ ว่ายังเหลืออะไรในมิตินี้ และทำไมยังทำไม่ได้ (เช่น ต้องมี Eye of Abyss)
- subtitle ของเควสบอสทุกข้อบอกชื่อมิติ

## ตรวจว่าเควสไม่ขัดกัน (Q3)

ตรวจกับตารางข้างบนด้วยสคริปต์แล้ว ผ่านทุกข้อ:

- บอสแต่ละตัวอยู่ในเควสเดียว ไม่ซ้ำ (92 รายการ: สายหลัก 64 + เควสข้าง 28) และบอสทุกตัวใน `dragonfall_boss_scaling.js` ถูกวางครบ
- ขั้นบนสายหลักไม่ย้อนลง และขั้นตรงกับ Act (Act n ใช้ T(2n-1) กับ T(2n))
- บอสทุกตัวอยู่ในมิติที่เปิดแล้ว ณ ตำแหน่งนั้นของสายหลัก (รวมการล็อกเดิม: Undergarden กับ Otherside เปิดเมื่อจบ Act 2, Nether กับ Aether เมื่อจบ Act 3, The End เมื่อจบ Act 4)

- **กฎแบบผสม**: บอสของ Mine Cells, Eternal Starlight, NeoPasterDream, Remnants อยู่ติดกันเป็นช่วงเดียวใน Act เดียว; The Abyss และ Astral Dimension เป็นสองช่วงใน 2 Act พอดี

ยังตรวจไม่ได้จากเอกสาร ต้องทำตอน build (T1, T9):

- เงื่อนไขภายในของมอดมิติ เช่น ต้องฆ่าบอสตัวหนึ่งก่อนถึงจะเรียกหรือเข้าถึงอีกตัวได้ ถ้ามอดบังคับลำดับที่สวนกับตาราง ต้องสลับตำแหน่ง
- `born_in_chaos_v1:pumpkinhead`, `sir_pumpkinhead`, `sir_the_headless` อาจเป็นร่างต่าง ๆ ของการสู้เดียวกับ Lord Pumpkinhead ถ้าใช่จะรวมเป็นเควสเดียว
- ชื่อ id ของบอส Legendary Monsters ที่ไม่มี tag บอส (เช่น `overgrown_colossus`, `dune_sentinel`) และบอสตัวที่ 4 ของ Eternal Starlight ต้องยืนยันว่าเป็นบอสจริงและมีในรุ่นที่เราใช้
- T9 เพิ่มตัวตรวจถาวรใน generator: ถ้ามีบอสซ้ำ ขั้นย้อน หรือบอสอยู่ในมิติที่ยังไม่เปิด `gen_quests.py` จะหยุดพร้อมข้อความ เพื่อกันการแก้ภายหลังทำให้ขัดกัน

## หมายเหตุจากเธรดเควส (2026-12-19)

- เธรดเควสจะเป็นผู้ build แผนนี้หลังคนอนุมัติ ร่างแผนซ้ำของทางนั้นถูกถอนแล้ว
- 0.16.0 (เรียงบอสเส้นเดียว) และ 0.17.0 (สายสร้าง) build ไว้ใน branch `claude/project-thread-i777hq` แล้ว ยังไม่ push สายหลักอยู่ใน `tools/quest_linear.py` (LINE/SIDE ต่อ Act) การเพิ่มบอสสายหลักคือการแทรก key ที่นั่น
- ลำดับ Act 5 ตอนนี้: pumpkinhead, doppelganger, harbinger, leviathan, scylla, maledictus, ender_dragon, ender_guardian, slayer; The End เปิดที่ act4_done; Dragon Hunt เปิดตั้งแต่เริ่ม
- ชื่อกลุ่มห้ามใช้ "Realms" เพราะชนกับบท "Kingdoms of the Realm" (ไฟล์ `realms`) จึงใช้ "Hidden Dimensions"
- ตัวเลือกลำดับล็อกมิติอีกแบบ (ของเธรดเควส) สำหรับ Q3: Bumblezone เปิดอิสระ; Mine Cells กับ NeoPasterDream หลัง Act 2; Eternal Starlight กับ The Abyss หลัง Act 3; Astral Dimension กับ Remnants หลัง Act 4

## Tasks

- [ ] T1: **วัดและยืนยันข้อมูลบอสทุกตัว** ให้ server smoke test พิมพ์ `[Dragonfall] boss <id> hp=<..> atk=<..> armor=<..>` จากค่าเริ่มต้นของ entity (สคริปต์ชั่วคราวหรือส่วนใน `tools/gen_selfcheck.py`); เปิด jar และไฟล์ worldgen ยืนยัน id, ที่อยู่, วิธีเข้ามิติ, วิธีเรียกบอส และเงื่อนไขลำดับของมอด; สรุปใน `docsAgent/context/` แล้วปรับตารางถ้าไม่ตรง
- [ ] T2: เพิ่มตารางบอสกลาง (id, Act, ลำดับ, ขั้น, ชนิด, มิติ) เป็นข้อมูลชุดเดียวใน `tools/` ให้ทั้งเควสและ boss scaling อ่านจากที่เดียว
- [ ] T3: `tools/quest_linear.py` แทรกบอสใหม่ 35 ตัว เควสประตูมิติ 6 ข้อ และเควส "กลับสู่..." 2 ข้อ (The Abyss II, Astral Dimension II)เข้าสายหลักตามตาราง (key ใหม่ ไม่แตะ key เดิม); `tools/gen_quests.py` และไฟล์ข้อความไทย/อังกฤษเพิ่มชื่อ คำอธิบาย รางวัล
- [ ] T4: เพิ่มเควสข้างของบอสใหม่ 18 รายการ รวม Sempiternal Sanctum (Bumblezone II หลัง Ender Dragon) และ Wilden Chimera ในบท Magic
- [ ] T5: `tools/boss_guide.py` เพิ่ม GUIDE และ LOCATORS ของบอสใหม่; เควสก่อนบอสให้ไอเท็มนำทาง
- [ ] T6: ล็อกมิติใหม่ใน `DIM_LOCKS` ให้เปิดด้วยเควสประตูตามตาราง (Bumblezone ไม่ล็อก)
- [ ] T7: generator เขียนตารางขั้นลงไฟล์ generated ใหม่ `pack/kubejs/server_scripts/dragonfall_boss_data.js` (โหลดก่อน `dragonfall_boss_scaling.js` ตามลำดับชื่อไฟล์); `dragonfall_boss_scaling.js` ยังเป็นไฟล์เขียนมือ แก้ให้อ่านตารางนั้นแล้วตั้งเลือด พลังโจมตีพื้นฐาน และเกราะตามขั้น แล้วคูณตามจำนวนผู้เล่นแบบเดิม; อัปเดต `docs/BOSS_SCALING.md`
- [ ] T8: เหรียญบอส (`DF_BOSS_COINS`) และรางวัลตามขั้น
- [ ] T9: ตัวตรวจใน generator (บอสซ้ำ, ขั้นย้อน, มิติยังไม่เปิด, key เดิมของ Act หายไหม)
- [ ] T10: รัน `python3 tools/gen_quests.py`, `python3 tools/gen_selfcheck.py`, `(cd pack && packwiz refresh)`, bump `version`, เพิ่มบรรทัดใน `ci/client-test.txt`
- [ ] T11: รัน `tools/agent_check.sh` ให้ผ่าน
- [ ] T12: ตั้งเควสฆ่าบอสเป็นโหมด Flexible (ถ้าคนเลือกใน Q10), ชื่อ I/II, Quest Link ภาค II, เควส "กลับสู่..." และเขียนข้อทดสอบในเกมสำหรับ: ฆ่าก่อนเวลาแล้วเควสผ่านเองไหม, Quest Link ข้ามบทแสดงแบบล็อกไหม, เปอร์เซ็นต์บทไม่นับ Quest Link, ประตูของมอด (Eye of Abyss, Setback, Queen's Desire) ทำงานตามที่อ่านจากไฟล์ไหม

## ไฟล์ที่จะแตะ

- `tools/gen_quests.py`, `tools/quest_linear.py`, `tools/quest_text_en.py`, `tools/quest_text_th.py`, `tools/boss_guide.py`, `tools/boss_guide_th.py`, `tools/gen_selfcheck.py`, ไฟล์ตารางบอสกลางใหม่ใน `tools/`
- generated: `pack/config/ftbquests/quests/**`, `pack/kubejs/client_scripts/dragonfall_acts.js`, `pack/kubejs/server_scripts/dragonfall_selfcheck.js`, ไฟล์ dimension lock ที่ generator เขียน
- `pack/kubejs/server_scripts/dragonfall_boss_scaling.js`, `docs/BOSS_SCALING.md`
- `pack/kubejs/server_scripts/dragonfall_boss_data.js` (ใหม่, generated)
- `tools/quest_building.py` ไม่แตะ
- `pack/index.toml` (generated), `pack/pack.toml` (`version`), `ci/client-test.txt`
- ไม่เพิ่มหรือลบมอด

## กระทบโลก/เซิร์ฟเวอร์เดิม

- ไม่ลบมอด ไม่เปลี่ยน worldgen; คนยืนยันว่าตอนนี้ยังไม่มีโลกจริง มีแค่โลกทดสอบ
- key เควสเดิมไม่เปลี่ยน
- ล็อกมิติใหม่ (คนอนุมัติ Q4): คนที่เข้ามิติไปก่อนถึงเควสประตูจะเข้าไม่ได้จนกว่าจะถึงเควสนั้น
- **พลังบอสเดิมจะเปลี่ยน**ตามตารางขั้น บอสบางตัวจะแข็งขึ้นหรืออ่อนลงจากที่เคยเจอ

## ความเสี่ยง

- R1: สายหลักยาวมาก 64 บอส โดย Act 5 มี 19 ตัว คนเคยบอกว่า Dragon Hunt นานเกินไป (ดู Q7)
- R2: ค่าในตารางขั้นยังไม่ได้ทดสอบกับอาวุธและเวทจริงของแพ็ก (Apotheosis, Iron's Spells) อาจต้องปรับหลายรอบหลังคนลองในเกม
- R3: การตั้งพลังโจมตีพื้นฐานไม่ครอบท่าพิเศษของบอสบางมอด บอสขั้นสูงบางตัวอาจตีเบากว่าที่ตารางตั้งใจ
- R4: เงื่อนไขภายในของมอดมิติยังไม่ได้ตรวจ (T1) อาจต้องสลับลำดับ
- R5: งานนี้ต่อท้าย PR #29 (ตอนนี้ v0.17.0) ทำให้ PR นั้นใหญ่ขึ้นและ merge ช้าลง ถ้าคนอยากได้เควสสองภาษากับสายสร้างก่อน ให้ merge PR #29 ที่ v0.17.0 แล้วทำแผนนี้เป็น PR ใหม่
- R7: คำตัดสินรายมิติและพฤติกรรมโหมด Flexible อ่านจากไฟล์และซอร์ส ยังไม่ได้ทดสอบในเกม (T12); ตำแหน่งของ Jailor, Angel, Pyrathis ใน Astral และที่เรียก Ossukage ยังไม่ทราบ จึงวาง Jailor กับ Angel เป็นเควสข้างไว้ก่อน
- R8: Mine Cells ที่ใช้เป็นพอร์ตไม่ทางการ ผลค้นคว้าพบว่าอาจต้องใส่ไฟล์มอดต้นฉบับเป็น resource pack เพื่อให้มีภาพ ถ้าในเกมภาพหาย Mine Cells ไม่ควรอยู่บนสายหลักของ Act 1 (ต้องเช็กในเกม)
- R9: id ของ Eternal Starlight, Mine Cells, Anomal และ Aaroncos's Touch ยังไม่อยู่ใน `dragonfall_boss_scaling.js` ต้องยืนยัน id จริงใน T1
- R6: agent เปิดเกมไม่ได้ ความยากจริงและการหาโครงสร้างต้องให้คนทดสอบ

## คำถาม Q (คนต้องตอบก่อน approved)

- Q7: Act 5 ยังมี 19 บอส (จำนวนต่อ Act ตอนนี้ 8/11/13/13/19) จะ (ก) คงไว้ Act เดียว (ข) แบ่งเป็น Act 5 กับ Act 6 โดย Act 6 เป็นช่วง The End ล้วน (แนะนำ) หรือ (ค) ย้ายบางตัวลงเควสข้าง
- Q8: ตัวเลขในตารางขั้น (เลือด 150 ที่ T1 ถึง 5,000 ที่ T10 สำหรับผู้เล่นคนเดียว) ใช้เป็นค่าเริ่มต้นแล้วปรับหลังทดสอบได้ไหม หรืออยากให้หนักหรือเบากว่านี้
- Q9: ให้ตารางขั้น**แทน**ค่าพลังของมอดทุกตัว (แนะนำ ตามแนว AO) หรือใช้เป็นแค่ค่าขั้นต่ำ คือบอสที่มอดให้มาแข็งกว่าตารางอยู่แล้วไม่ถูกลด
- Q10: การฆ่าก่อนเวลา จะ (ก) จัดมิติตามแผนนี้และตั้งเควสบอสเป็น Flexible ให้เก็บการฆ่าไว้ (แนะนำ) หรือ (ข) จัดมิติตามแผนนี้อย่างเดียว คงโหมด Linear ลำดับเข้มแบบ Raven's และยอมฆ่าซ้ำเมื่อข้ามลำดับ
- Q11: Mine Cells ทั้งมิติอยู่ Act 1 (แนะนำ เข้าธีมอัศวินและคุก และให้ต้นเกมมีที่ไปชัด) หรือย้ายไปต้น Act 2

## บันทึก build (จะเพิ่มตอน /build)
