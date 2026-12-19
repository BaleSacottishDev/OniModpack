# PLAN-20261219-01 — เอาบอสใหม่จากมอดที่เพิ่มมาเติมเนื้อเรื่อง

สถานะ: testing (approved โดย Sacottish 2026-12-19 13:20 "อนุมัติ เริ่มงานได้เลย"; build เสร็จ 2026-12-19 เป็น 0.18.0 บน claude/project-thread-i777hq ยังไม่ push รอคนอนุมัติ)
วันที่: 2026-12-19
ผู้ขอ: Sacottish ("ตอนนี้มอดบอสถูกเพิ่มมาแล้ว วางแผนเอามอดเหล่านั้นมาเติมส่วนต่างๆของเนื้อเรื่อง")
ผู้เขียนแผน: Claude (เธรด "ศึกษา UI และระบบเควสของ Ambient Odyssey")
ผู้ build ที่เสนอ: เธรดเควส เพราะแก้ `tools/gen_quests.py` ชุดเดียวกับ PR #29 และ PLAN-20261218-05
เวอร์ชันเป้าหมาย (ฉบับ 4 เปลี่ยนเป็น 7 Act จึงเป็นงานใหญ่กว่าเดิม): 0.18.0 บน branch และ PR เดียวกับแผนเรียงบอส (PR #29) ก่อน PR นั้น merge คนเลือก Q5 ข (รวมกับแผนเรียงบอส) แต่ 0.16.0 กับ 0.17.0 ถูก push รวมเป็น v0.17.0 ไปแล้วตามคำสั่ง "push ทั้งหมด" ของคนในเธรดเควส (2026-12-19 11:24) จึงรวมได้ในระดับ PR ไม่ใช่เลขเวอร์ชัน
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

## คำตอบของคน รอบสอง (Sacottish 2026-12-19 12:22)

- Q7: **เพิ่ม Act ได้** ให้จำนวนบอสกับ Act ดูสมส่วนกัน
- Q8: **อยากให้หนักกว่านี้** และให้มีระดับความยากแบบ Ascendra แต่เป็นของเซิร์ฟเวอร์: เช็กว่าเซิร์ฟเวอร์ตั้งเป็นง่ายหรือยาก และมีระดับ Hardcore ที่ยากเท่าหรือมากกว่า Hardcore แต่**ไม่ใช่**โหมดตายแล้วตายเลย
- Q9: ตารางขั้นเป็น**ค่าขั้นต่ำ**
- Q10: เลือก (ก) **เก็บการฆ่าก่อนเวลา** และ "อย่างน้อยควรมีอะไรบอกว่าบอสนี้อยู่ Act ไหน"
- Q11: Mine Cells อยู่ **Act 1**

แผนฉบับนี้ (ฉบับ 4) แก้ตามคำตอบข้างบนแล้ว

## หลักการ (ฉบับ 4)

1. สายหลักเส้นเดียว **7 Act, 64 บอส** (เดิม 29 + ใหม่ 35) จำนวนต่อ Act คือ 8, 8, 11, 9, 9, 9, 10; เควสข้าง 28
2. **หนึ่งมิติ จบในรอบเดียว** เป็นค่าเริ่มต้น; **แบ่งสองภาคเฉพาะมิติที่ตัวมอดล็อกครึ่งหลังไว้เอง** (The Abyss, Astral Dimension, Bumblezone)
3. ทุกบอสมี**ขั้น T1-T14** Act ละ 2 ขั้น ลำดับบนสายหลักไล่ขั้นขึ้นอย่างเดียว
4. ตารางขั้นเป็น**ค่าขั้นต่ำ**: บอสได้ค่าที่มากกว่าระหว่างค่าของมอดกับค่าในตาราง (เลือด พลังโจมตีพื้นฐาน เกราะ) แล้วจึงคูณตามระดับความยากและจำนวนผู้เล่น
5. **ระดับความยากของเซิร์ฟเวอร์ 4 ระดับ**: Easy, Normal, Hard, Hardcore (ดูหัวข้อ "ระดับความยาก")
6. มิติใหม่เปิดด้วย**เควสประตู**บนสายหลัก ก่อนถึงบอสตัวแรกของมิตินั้น
7. **การฆ่าก่อนเวลาถูกเก็บไว้** (โหมด Flexible เฉพาะเควสฆ่าบอส) และเกมบอกผู้เล่นว่าบอสตรงหน้าอยู่ Act ไหน
8. บอส "ด่านหน้า" ใช้เลือดครึ่งหนึ่งของขั้น; มังกร Ice and Fire ไม่อยู่ในตาราง; รูปแบบเควสบอสตาม PLAN-20261218-05

## 7 Act

ชื่อ Act 4 ถึง 6 เป็นข้อเสนอ (Q12) Act เดิม "Fire and Sky" ถูกแยกเป็นท้องฟ้ากับไฟ และ "The End of Days" ถูกแยกเป็นช่วงโลกปกติปลายเกมกับช่วง The End

| Act | ชื่อ | บอส | ขั้น | เนื้อหา |
|---|---|---|---|---|
| 1 | The Wanderer | 8 | T1-T2 | โลกปกติ, Mine Cells |
| 2 | Beasts of the Wild | 8 | T3-T4 | โลกปกติ |
| 3 | The Deep Below | 11 | T5-T6 | ใต้ดิน, Undergarden, Otherside, The Abyss I |
| 4 | Skies and Stars | 9 | T7-T8 | Aether, Eternal Starlight, NeoPasterDream |
| 5 | The Burning Depths | 9 | T9-T10 | Nether, Astral Dimension I |
| 6 | The Gathering Dark | 9 | T11-T12 | บอสปลายเกมในโลกปกติ, Astral Dimension II |
| 7 | The End of Days | 10 | T13-T14 | Remnants, The Abyss II, The End |

## การจัดมิติใหม่ 7 มิติ

คำตัดสินมาจากการเปิดไฟล์มอด (ค่าเลือดพื้นฐานและสายความสำเร็จของมอด) ยังไม่ได้ลองในเกม รายละเอียดและแหล่งที่มาอยู่ในรายงานค้นคว้า

| มิติ | แบบ | อยู่ที่ | เหตุผล | เทียบฉบับ 2 |
|---|---|---|---|---|
| Mine Cells | รอบเดียว | Act 1 | บอสสองตัวแรงใกล้กัน (เลือดพื้นฐาน 400 กับ 300) อยู่ปลายสองกิ่งของดันเจี้ยนเดียว ไม่ล็อกกันเอง | เดิมแบ่ง Act 1 กับ 2 |
| Eternal Starlight | รอบเดียว | Act 4 | บอสในมิติเลือดใกล้กัน (120-200) ไม่มีประตูภายใน; The Gatekeeper อยู่โลกปกติ เป็นเควส "ตั๋วเข้า" ก่อนเข้ามิติ | เดิมแบ่ง Act 2 กับ 3 |
| NeoPasterDream | รอบเดียว | Act 4 | มีบอสจริงชุดเดียวคือ Aaroncos's Touch (2 x 500) Black Beetle Mother (100) เป็นด่านหน้า | เดิมวาง Black Beetle Mother เป็นบอส Act 2 |
| The Abyss | สองภาค | I: Act 3, II: Act 7 | Nightblade ต้องใช้ Eye of Abyss ซึ่งคราฟต์จากของดรอปของบอสสามตัวแรก และแรงกว่ามาก (1,024 กับ 200-400) | เดิมแบ่ง 3 ช่วง |
| Astral Dimension | สองภาค | I: Act 5, II: Act 6 | ครึ่งหลังอยู่ในมิติย่อย Setback ที่ต้องใช้ของจาก Void Visage และผู้สร้างมอดให้อัปเกรดเกราะก่อน | เดิมแบ่งตามขั้น ไม่ตรงกับ Setback |
| Remnants | รอบเดียว | Act 7 | บอสเรียกด้วยพิธีแยกกัน ไม่พึ่งของดรอปกัน เลือดใกล้กัน (520-720) | เหมือนเดิม |
| Bumblezone | สองภาค | I: สำรวจอิสระ, II: เควสข้างหลัง Ender Dragon | ไม่มีบอสปกติ Sempiternal Sanctum 6 ด่านเปิดหลังจบ Queen's Desire ซึ่งรวมการฆ่า Ender Dragon | เดิมวาง Cosmic Crystal Entity เป็นบอส Act 2 ซึ่งผิด |

## การวางบอสและตารางขั้น

ค่าเลือดเป้าเป็นข้อเสนอ ชื่อที่อยู่ของบอส Legendary Monsters อ่านจากชื่อโครงสร้างในไฟล์มอด และ id ที่มีหมายเหตุ "ต้องยืนยัน" ต้องเช็กตอน T1

### สายหลัก

**Act 1 The Wanderer** (8 บอส, ใหม่ 5)

| ลำดับ | บอส | มอด | ที่อยู่ | ขั้น | เลือดเป้า | ใหม่ |
|---|---|---|---|---|---|---|
| 1 | Supreme Bonescaller | Born in Chaos | โลกปกติ | T1 | 250 |  |
| 2 | Mutant Zombie | Mutant Monsters | โลกปกติ | T1 | 250 |  |
| 3 | Beheaded Knight (ด่านหน้า) | Legendary Monsters | โลกปกติ | T1 | 125 | ใหม่ |
| 4 | Resurrected Knight | Legendary Monsters | โลกปกติ | T2 | 400 | ใหม่ |
| 5 | Dead King | Iron's Spells | โลกปกติ | T2 | 400 | ใหม่ |
| 6 | Conjunctivius | Mine Cells | Mine Cells | T2 | 400 | ใหม่ |
| 7 | Concierge | Mine Cells | Mine Cells | T2 | 400 | ใหม่ |
| 8 | Ferrous Wroughtnaut | Mowzie's Mobs | โลกปกติ | T2 | 400 |  |

**Act 2 Beasts of the Wild** (8 บอส, ใหม่ 3)

| ลำดับ | บอส | มอด | ที่อยู่ | ขั้น | เลือดเป้า | ใหม่ |
|---|---|---|---|---|---|---|
| 1 | Overgrown Colossus | Legendary Monsters | โลกปกติ | T3 | 600 | ใหม่ |
| 2 | Umvuthi | Mowzie's Mobs | โลกปกติ | T3 | 600 |  |
| 3 | Frostbitten Golem | Legendary Monsters | โลกปกติ | T3 | 600 | ใหม่ |
| 4 | Frostmaw | Mowzie's Mobs | โลกปกติ | T3 | 600 |  |
| 5 | Yeti | Bosses'Rise | โลกปกติ | T3 | 600 |  |
| 6 | Dune Sentinel | Legendary Monsters | โลกปกติ | T4 | 900 | ใหม่ |
| 7 | Sandworm | Bosses'Rise | โลกปกติ | T4 | 900 |  |
| 8 | Kraken | Bosses'Rise | โลกปกติ | T4 | 900 |  |

**Act 3 The Deep Below** (11 บอส, ใหม่ 6)

| ลำดับ | บอส | มอด | ที่อยู่ | ขั้น | เลือดเป้า | ใหม่ |
|---|---|---|---|---|---|---|
| 1 | Skeleton Dwarf King | Dwarfs Tyranny | โลกปกติ | T5 | 1,300 |  |
| 2 | Possessed Paladin | Legendary Monsters | โลกปกติ | T5 | 1,300 | ใหม่ |
| 3 | Forgotten Guardian | Undergarden | Undergarden | T5 | 1,300 |  |
| 4 | Void Blossom | Bosses of Mass Destruction | โลกปกติ | T5 | 1,300 |  |
| 5 | Sculksaur | Archie's Dinos | โลกปกติ | T5 | 1,300 | ใหม่ |
| 6 | Warden | Minecraft | โลกปกติ | T5 | 1,300 |  |
| 7 | Stalker | Deeper and Darker | Otherside | T6 | 1,800 |  |
| 8 | Last of Deepslate | Archaion | โลกปกติ | T6 | 1,800 | ใหม่ |
| 9 | Elder (The Abyss I) | The Abyss | The Abyss | T6 | 1,800 | ใหม่ |
| 10 | The Roka (The Abyss I) | The Abyss | The Abyss | T6 | 1,800 | ใหม่ |
| 11 | Crystal Golem (The Abyss I) | The Abyss | The Abyss | T6 | 1,800 | ใหม่ |

**Act 4 Skies and Stars** (9 บอส, ใหม่ 6)

| ลำดับ | บอส | มอด | ที่อยู่ | ขั้น | เลือดเป้า | ใหม่ |
|---|---|---|---|---|---|---|
| 1 | Slider | The Aether | Aether | T7 | 2,500 |  |
| 2 | Valkyrie Queen | The Aether | Aether | T7 | 2,500 |  |
| 3 | Sun Spirit | The Aether | Aether | T7 | 2,500 |  |
| 4 | Cumulonimbus | Legendary Monsters | โลกปกติ | T7 | 2,500 | ใหม่ |
| 5 | The Gatekeeper (ตั๋วเข้า Eternal Starlight) | Eternal Starlight | โลกปกติ | T8 | 3,400 | ใหม่ |
| 6 | Starlight Golem | Eternal Starlight | Eternal Starlight | T8 | 3,400 | ใหม่ |
| 7 | Lunar Monstrosity | Eternal Starlight | Eternal Starlight | T8 | 3,400 | ใหม่ |
| 8 | Black Beetle Mother (ด่านหน้า) | NeoPasterDream | NeoPasterDream | T8 | 1,700 | ใหม่ |
| 9 | Aaroncos's Touch | NeoPasterDream | NeoPasterDream | T8 | 3,400 | ใหม่ |

**Act 5 The Burning Depths** (9 บอส, ใหม่ 4)

| ลำดับ | บอส | มอด | ที่อยู่ | ขั้น | เลือดเป้า | ใหม่ |
|---|---|---|---|---|---|---|
| 1 | Withered Abomination | Legendary Monsters | Nether | T9 | 4,500 | ใหม่ |
| 2 | Helvar | Bosses'Rise | Nether | T9 | 4,500 |  |
| 3 | Ashlord | Bosses'Rise | Nether | T9 | 4,500 |  |
| 4 | Netherite Monstrosity | Cataclysm | Nether | T10 | 6,000 |  |
| 5 | Gauntlet | Bosses of Mass Destruction | Nether | T10 | 6,000 |  |
| 6 | Ignited Revenant (ด่านหน้า) | Cataclysm | Nether | T10 | 3,000 | ใหม่ |
| 7 | Ignis | Cataclysm | Nether | T10 | 6,000 |  |
| 8 | Void Titan (Astral I) | Astral Dimension | Astral Dimension | T10 | 6,000 | ใหม่ |
| 9 | Void Visage (Astral I) | Astral Dimension | Astral Dimension | T10 | 6,000 | ใหม่ |

**Act 6 The Gathering Dark** (9 บอส, ใหม่ 3)

| ลำดับ | บอส | มอด | ที่อยู่ | ขั้น | เลือดเป้า | ใหม่ |
|---|---|---|---|---|---|---|
| 1 | Lord Pumpkinhead | Born in Chaos | โลกปกติ | T11 | 8,000 |  |
| 2 | Dark Doppelganger | Dark Doppelganger | โลกปกติ | T11 | 8,000 |  |
| 3 | The Harbinger | Cataclysm | โลกปกติ | T11 | 8,000 |  |
| 4 | The Leviathan | Cataclysm | โลกปกติ | T11 | 8,000 |  |
| 5 | Scylla | Cataclysm | โลกปกติ | T11 | 8,000 |  |
| 6 | Maledictus | Cataclysm | โลกปกติ | T11 | 8,000 |  |
| 7 | Tower of Malice (Astral II) | Astral Dimension | Astral Dimension | T12 | 10,500 | ใหม่ |
| 8 | Anomal (Astral II) | Astral Dimension | Astral Dimension | T12 | 10,500 | ใหม่ |
| 9 | Void Giant (Astral II) | Astral Dimension | Astral Dimension | T12 | 10,500 | ใหม่ |

**Act 7 The End of Days** (10 บอส, ใหม่ 8)

| ลำดับ | บอส | มอด | ที่อยู่ | ขั้น | เลือดเป้า | ใหม่ |
|---|---|---|---|---|---|---|
| 1 | Gravebound Warden | Remnants | Remnants | T13 | 13,500 | ใหม่ |
| 2 | Ossukage | Remnants | Remnants | T13 | 13,500 | ใหม่ |
| 3 | Forgotten Watcher | Remnants | Remnants | T13 | 13,500 | ใหม่ |
| 4 | Hollow Sovereign | Remnants | Remnants | T13 | 13,500 | ใหม่ |
| 5 | Nightblade (The Abyss II) | The Abyss | The Abyss | T13 | 13,500 | ใหม่ |
| 6 | Ender Dragon | Minecraft | The End | T14 | 17,000 |  |
| 7 | Endstone Golem | Unusual End | The End | T14 | 17,000 | ใหม่ |
| 8 | Ender Golem (ด่านหน้า) | Cataclysm | The End | T14 | 8,500 | ใหม่ |
| 9 | Ender Guardian | Cataclysm | The End | T14 | 17,000 |  |
| 10 | The Obliterator | Legendary Monsters | The End | T14 | 17,000 | ใหม่ |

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
| 3 | Ancient Remnant | Cataclysm | โลกปกติ | T5 |  |
| 3 | Ancient Ancient Remnant | Cataclysm: Spellbooks | โลกปกติ | T5 | ใหม่ |
| 3 | Ancient Guardian | Legendary Monsters | โลกปกติ | T5 | ใหม่ |
| 3 | Wilden Chimera (บท Magic) | Ars Nouveau | โลกปกติ | T5 | ใหม่ |
| 4 | Eye of the Storm | Deep Aether | Aether | T7 |  |
| 4 | Permafrost (เสริมใน Golem Forge) | Eternal Starlight | Eternal Starlight | T7 | ใหม่ |
| 5 | Wither | Minecraft | โลกปกติ | T9 |  |
| 5 | Wildfire | Friends and Foes | Nether | T9 |  |
| 5 | Lava Eater | Legendary Monsters | Nether | T9 | ใหม่ |
| 5 | Warped Fungussus | Legendary Monsters | Nether | T9 | ใหม่ |
| 5 | Tyros | Iron's Spells | โลกปกติ | T9 | ใหม่ |
| 5 | Jailor (ตำแหน่งต้องยืนยัน) | Astral Dimension | Astral Dimension | T9 | ใหม่ |
| 6 | Sir Pumpkinhead / Sir the Headless | Born in Chaos | โลกปกติ | T11 | ใหม่ |
| 6 | The Ascended One | Discerning the Eldritch | โลกปกติ | T11 | ใหม่ |
| 6 | Invoker | Illager Invasion | โลกปกติ | T11 |  |
| 6 | Angel (ตำแหน่งต้องยืนยัน) | Astral Dimension | Astral Dimension | T11 | ใหม่ |
| 7 | Obsidilith | Bosses of Mass Destruction | The End | T13 |  |
| 7 | Void Worm | Alex's Mobs Neo | The End | T13 | ใหม่ |
| 7 | Shulker Mimic | Legendary Monsters | The End | T13 | ใหม่ |
| 7 | Sempiternal Sanctum 6 ด่าน (Bumblezone II, หลัง Ender Dragon) | The Bumblezone | Bumblezone | T13 | ใหม่ |

### ตารางขั้น

| ขั้น | Act | เลือด | พลังโจมตีพื้นฐาน | เกราะ |
|---|---|---|---|---|
| T1 | 1 | 250 | 7 | 4 |
| T2 | 1 | 400 | 9 | 6 |
| T3 | 2 | 600 | 11 | 8 |
| T4 | 2 | 900 | 13 | 10 |
| T5 | 3 | 1,300 | 16 | 12 |
| T6 | 3 | 1,800 | 19 | 14 |
| T7 | 4 | 2,500 | 22 | 16 |
| T8 | 4 | 3,400 | 25 | 18 |
| T9 | 5 | 4,500 | 28 | 20 |
| T10 | 5 | 6,000 | 32 | 21 |
| T11 | 6 | 8,000 | 36 | 22 |
| T12 | 6 | 10,500 | 40 | 23 |
| T13 | 7 | 13,500 | 45 | 24 |
| T14 | 7 | 17,000 | 50 | 25 |

### มิติเปิดเมื่อไร

| มิติ | เปิดที่ | บอสตัวแรกในมิติ |
|---|---|---|
| Mine Cells | เควสประตูใน Act 1 ก่อนบอสลำดับ 6 | Conjunctivius |
| Bumblezone | เปิดตั้งแต่เริ่มเกม | - |
| Undergarden | เริ่ม Act 3 (จบ Act 2) | Forgotten Guardian |
| Otherside | เริ่ม Act 3 (จบ Act 2) | Stalker |
| The Abyss | เควสประตูใน Act 3 ก่อนบอสลำดับ 9 | Elder (The Abyss I) |
| Aether | เริ่ม Act 4 (จบ Act 3) | Slider |
| Eternal Starlight | เควสประตูใน Act 4 ก่อนบอสลำดับ 6 | Starlight Golem |
| NeoPasterDream | เควสประตูใน Act 4 ก่อนบอสลำดับ 8 | Black Beetle Mother |
| Nether | เริ่ม Act 5 (จบ Act 4) | Withered Abomination |
| Astral Dimension | เควสประตูใน Act 5 ก่อนบอสลำดับ 8 | Void Titan (Astral I) |
| The End | เริ่ม Act 7 (จบ Act 6) | Ender Dragon |
| Remnants | เริ่ม Act 7 (จบ Act 6) | Gravebound Warden |

ค่าในตารางขั้นคือค่าขั้นต่ำที่ระดับ Normal สำหรับผู้เล่นคนเดียว ก่อนคูณตามระดับความยากและจำนวนผู้เล่น เลือดขึ้นราว 1.25 ถึง 1.6 เท่าต่อขั้น และหนักกว่าฉบับ 3 ราว 1.7 เท่าที่ขั้นแรก (T1 จาก 150 เป็น 250) ถึง 3.4 เท่าที่ขั้นสุดท้าย (จาก 5,000 เป็น 17,000) เกราะหยุดที่ 25 เพราะเกราะของเกมมีเพดาน 30 "พลังโจมตีพื้นฐาน" คือค่า attribute ไม่รวมท่าพิเศษของมอด

## ระดับความยาก (Q8)

แนวเดียวกับ Ascendra (Easy x0.5 ถึง Nightmare เลือด x3.5) แต่เป็นค่าของทั้งเซิร์ฟเวอร์ ไม่ใช่รายคน ตัวคูณข้างล่างเป็นข้อเสนอ ยังไม่ได้ทดสอบ (Q13)

| ระดับ | ที่มา | เลือดบอส | ดาเมจบอส | หมายเหตุ |
|---|---|---|---|---|
| Easy | `difficulty=easy` (และ peaceful) | x0.6 | x0.7 | |
| Normal | `difficulty=normal` | x1.0 | x1.0 | ค่าในตารางขั้น |
| Hard | `difficulty=hard` | x1.5 | x1.3 | |
| Hardcore | `difficulty=hard` และเปิดสวิตช์ของแพ็ก | x2.5 | x1.8 | ไม่ใช่ `hardcore=true` ของเกม ตายแล้วเกิดใหม่ได้ตามปกติ |

- **ตั้งที่เซิร์ฟเวอร์ทั้งหมด** (คนกำหนดใน Q13) ผู้เล่นตั้งเองไม่ได้
- สามระดับแรกตั้งด้วยบรรทัด `difficulty=easy|normal|hard` ใน `server.properties` ซึ่งเซิร์ฟเวอร์ใช้กับโลกทุกครั้งที่เปิด สคริปต์ฝั่งเซิร์ฟเวอร์อ่านระดับความยากของโลกได้โดยตรง (ค่ามาตรฐานของเกม `Level.getDifficulty()`) จึงตรวจได้โดยไม่ต้องอ่านไฟล์ และถ้า op เปลี่ยนด้วย `/difficulty` ระหว่างเล่นก็ตรวจเจอเช่นกัน
- ระดับ Hardcore ตั้งในไฟล์ของเซิร์ฟเวอร์ `kubejs/config/dragonfall_difficulty.json` (`{"hardcore": true}`) ไฟล์นี้ไม่อยู่ในแพ็ก จึงไม่ถูกทับตอนอัปเดตอัตโนมัติ สคริปต์อ่านตอนเปิดเซิร์ฟเวอร์และตอน `/reload`; มีคำสั่ง `/dragonfall difficulty` สำหรับ op เพื่อดูระดับปัจจุบันและสลับ Hardcore โดยไม่ต้องแก้ไฟล์ด้วยมือ
- ไม่ใช้ `hardcore=true` ใน `server.properties` เพราะนั่นคือโหมดตายแล้วตายเลย ถ้าสคริปต์พบว่าเซิร์ฟเวอร์ตั้งค่านั้นไว้ จะเตือนใน log ด้วย `[Dragonfall]`
- ยังไม่ได้ทดสอบในเกมว่า KubeJS เรียกค่าระดับความยากของโลกด้วยชื่อ property ไหน (ต้องยืนยันตอน build ตามข้อควรระวังเรื่อง getter ใน AGENTS.md)
- ตัวคูณมีผลตอนบอสเกิด บอสที่เกิดแล้วไม่เปลี่ยน; ลำดับการคิด: มากกว่าระหว่างค่ามอดกับตาราง แล้วคูณระดับความยาก แล้วคูณจำนวนผู้เล่น (x1 ถึง x2.5 เดิม)
- เซิร์ฟเวอร์ประกาศระดับปัจจุบันตอนผู้เล่นเข้า และ HUD แสดงระดับ (งาน HUD ส่วนหน้าตาเป็นของฝั่ง UI ฝั่งระบบส่งค่าให้)

## บอกว่าบอสอยู่ Act ไหน (Q10)

- เมื่อผู้เล่นตีบอสครั้งแรก (ครั้งเดียวต่อผู้เล่นต่อบอสตัวนั้น) ขึ้นข้อความบน action bar เช่น "Ignis | Act 5 | T10" และถ้า Act ของบอสสูงกว่า Act ปัจจุบันของผู้เล่น ขึ้นคำเตือนเพิ่มว่า "บอสนี้อยู่ Act 5 คุณอยู่ Act 3 ฆ่าได้ จะนับให้เมื่อถึงคิว"
- ชื่อเควสบอสและ subtitle บอก Act และมิติ
- ข้อมูลมาจากตารางบอสกลางชุดเดียวกับเควส (`dragonfall_boss_data.js`) จึงไม่มีทางไม่ตรงกัน
- ไม่แก้ชื่อของ entity บอส เพราะบางมอดใช้ชื่อกับแถบเลือดและสคริปต์ของตัวเอง

## เอากลุ่ม Bounties and Market ออกจากสมุดเควส (คำสั่ง Sacottish 2026-12-19 12:26 และ 12:30)

คนสั่ง: "ระบบ market ของเควส เอาออก จะเอาระบบซื้อขายนี้ไปไว้ที่ addon kingdoms" แผนนี้ทำเฉพาะ**การเอาออก** ส่วนการซื้อขายใหม่ออกแบบและทำในเธรด "Build NPC kingdoms add-on" (`compat/dragonfall-kingdoms` ซึ่งมีพ่อค้า NPC ที่รับเหรียญ Numismatics และคิดราคาตามสต็อกอยู่แล้ว)

คำสั่งเพิ่ม 12:30: "เอา Bounties and Market ออกจากเควสเลย" ตีความ (ของ agent): เอาออก**ทั้งกลุ่ม** คือทั้งบท Bounty Board และบท Market และทำในแผนนี้เลย ไม่รอพ่อค้าของอาณาจักร (ตอบ Q15 เป็นข้อ ข) หัวข้อนี้แก้ตามนั้นแล้ว

สิ่งที่มีตอนนี้ (อ่านจาก `tools/gen_quests.py` บน branch ของ PR #29): บท `market` ในกลุ่ม "Bounties and Market" มีเควสแนะนำ `market_intro` กับสินค้า 18 รายการเป็นเควสทำซ้ำได้ที่จ่ายเหรียญแล้วรับของ

บท `bounty_board` ในกลุ่มเดียวกันมีเควสแนะนำ `bounty_intro` กับค่าหัวและงานส่งของทำซ้ำได้ 17 ข้อ (ซอมบี้ สเกเลตัน ครีปเปอร์ ไปจนถึง Shulker) จ่ายเป็นเหรียญ และเปิดเพิ่มตาม `act1_done` ถึง `act4_done`

สิ่งที่จะเอาออก:

- กลุ่มบท `trade` ("Bounties and Market") ทั้งกลุ่ม
- บท `market` ทั้งบท (`MARKET`, ฟังก์ชัน `buy`, เควส `market_intro` และ `buy_*` 18 ข้อ)
- บท `bounty_board` ทั้งบท (`BOUNTY`, ฟังก์ชัน `bounty`, เควส `bounty_intro` และ `bounty_*` 17 ข้อ)
- ข้อความไทย/อังกฤษของสองบทนี้ (`quest_text_en.py`, `quest_text_th.py` รวม `BOUNTY_TH`)
- ข้อความที่พูดถึง Bounty Board หรือ Market: หน้าคู่มือ `guide_coins` และข้อความบท Start Here ใน `tools/quest_chapters_new.py`, `docs/THEME.md` เปลี่ยนเป็นชี้ไปพ่อค้าและกระดานประกาศของอาณาจักร

สิ่งที่**ไม่**เอาออก: เหรียญ Numismatics, รางวัลเหรียญจากเควส, เหรียญที่บอสดรอป (`dragonfall_coins.js` ซึ่งใช้คำว่า bounty ในข้อความจ่ายเหรียญบอส ไม่เกี่ยวกับบทนี้), การแลกเหรียญในโต๊ะคราฟต์ และเควส "Kingdom Currency"

ผลที่ตามมา: รายได้เหรียญแบบทำซ้ำจากสมุดเควสหายไป เหลือรางวัลเควสครั้งเดียว เหรียญจากบอส และงานของอาณาจักร (มอด kingdoms มีกระดานประกาศที่จ่ายเหรียญอยู่แล้ว) เควสแนะนำ `bounty_intro` เคยให้ 2 Bevel แก่ผู้เล่นใหม่ ซึ่งจะหายไปด้วย

สินค้า 18 รายการที่ต้องมีที่ขายใหม่ (ส่งให้เธรด kingdoms ราคาเป็นเหรียญเดิม):

| สินค้า | ราคาเดิม | ประตูเดิม |
|---|---|---|
| Bread x16, Torches x64 | 2 Bevel | - |
| Arrows x64 | 3 Bevel | - |
| Name Tag, Saddle | 4 Bevel | - |
| Golden Apple, Ender Pearls x4, Bottles o' Enchanting x16, Arcane Essence x8, Nature's Compass | 1 Cog | - |
| Explorer's Compass, Diamonds x2 | 2 Cog | - |
| Waystone, Upgrade Orb | 3 Cog | - |
| Orb of Origin (เปลี่ยนเผ่า) | 4 Cog | - |
| Totem of Undying | 1 Crown | จบ Act 2 |
| Netherite Upgrade Template | 1 Crown | จบ Act 3 (ต้องย้ายตามประตู Nether ใหม่) |
| Enchanted Golden Apple | 2 Crown | จบ Act 4 |

ข้อควรระวัง: เมื่อเอาออกก่อนที่พ่อค้าของอาณาจักร (PLAN-20261219-02 ของเธรด kingdoms ยังไม่ build) จะขายของเหล่านี้ เหรียญจะไม่มีที่ใช้ชั่วคราว และของบางอย่างจะหาทางอื่นยาก (Orb of Origin, Explorer's Compass, Upgrade Orb) คนรับทราบจากข้อความก่อนหน้าแล้วและสั่งให้เอาออกเลย

## กันงงเรื่องกลับมิติเดิม และการฆ่าก่อนเวลา

ที่มาของข้อเท็จจริง: อ่านจากซอร์ส FTB Quests 2101.1.42 (แพ็กใช้ 2101.1.39) ยังไม่ได้ทดสอบในเกม ทุกข้อจึงมีงานทดสอบใน T12

- **ผู้เล่นตีบอสก่อนเควสได้ ถ้าเข้าถึงตัวบอสได้** เควสล็อกแค่ตัวเควส ไม่ได้ล็อกบอส ในโหมด Linear การฆ่าก่อนเควสเปิดจะไม่ถูกนับและไม่นับย้อนหลัง ในโหมด Flexible การฆ่าถูกเก็บไว้ แล้วเควสผ่านเองเมื่อเควสก่อนหน้าครบ
- **ชั้นกันที่ 1 ตำแหน่งบอส**: บอสของ Act หลังอยู่ในมิติที่ยังไม่เปิด หรืออยู่หลังประตูของมอดเอง (ตารางข้างบน) จึงข้ามได้น้อย เหลือแต่บอสในโลกปกติที่ล็อกด้วยมิติไม่ได้
- **ชั้นกันที่ 2 โหมด Flexible** ตั้งรายเควสเฉพาะเควสฆ่าบอส ไม่ตั้งทั้งบทหรือทั้งสมุด (คนเลือก Q10 ก; เธรดเควสยืนยันว่าตอนนี้ทั้งสมุดเป็น Linear จาก `data.snbt` และ Flexible ระดับบทจะทำให้เควสข้าม dependency ได้) ลำดับยังเป็นเส้นเดียวเหมือนเดิม: เควสจะ "ผ่าน" ตามลำดับเท่านั้น แค่ไม่ต้องฆ่าซ้ำ
- **ชื่อเควสของมิติสองภาค**: "The Abyss I" / "The Abyss II", "Astral Dimension I" / "Astral Dimension II" และไม่ใช้คำว่า "เคลียร์มิติ" หรือ "พิชิตมิติ" จนกว่าบอสตัวสุดท้ายของมิติตาย
- **เห็นภาค II ตั้งแต่รอบแรก**: ใน Act ของภาค I มี Quest Link ไปเควสภาค II แสดงแบบล็อก พร้อมข้อความว่าเปิดเมื่อไร (Quest Link ไม่ถูกนับในเปอร์เซ็นต์ของบท Act จึงจบได้ด้วยบอสของ Act นั้นเอง)
- **เควส "กลับสู่..."** เป็นข้อแรกของภาค II (Visit Dimension task) ให้ชัดว่าต้องกลับ และให้ไอเท็มนำทางของบอสภาค II
- **เควสจบภาค I** บอกตรง ๆ ว่ายังเหลืออะไรในมิตินี้ และทำไมยังทำไม่ได้ (เช่น ต้องมี Eye of Abyss)
- subtitle ของเควสบอสทุกข้อบอกชื่อมิติ

## ตรวจว่าเควสไม่ขัดกัน (Q3)

ตรวจกับตารางข้างบนด้วยสคริปต์แล้ว ผ่านทุกข้อ:

- บอสแต่ละตัวอยู่ในเควสเดียว ไม่ซ้ำ (92 รายการ: สายหลัก 64 + เควสข้าง 28) และบอสทุกตัวใน `dragonfall_boss_scaling.js` ถูกวางครบ
- ขั้นบนสายหลักไม่ย้อนลง และขั้นตรงกับ Act (Act n ใช้ T(2n-1) กับ T(2n) รวม 7 Act, T1-T14)
- บอสทุกตัวอยู่ในมิติที่เปิดแล้ว ณ ตำแหน่งนั้นของสายหลัก (รวมการล็อกเดิม: Undergarden กับ Otherside เปิดเมื่อจบ Act 2, Nether กับ Aether เมื่อจบ Act 3, The End เมื่อจบ Act 4)

- **กฎแบบผสม**: บอสของ Mine Cells, Eternal Starlight, NeoPasterDream, Remnants อยู่ติดกันเป็นช่วงเดียวใน Act เดียว; The Abyss (Act 3 กับ 7) และ Astral Dimension (Act 5 กับ 6) เป็นสองช่วงใน 2 Act พอดี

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

หมายเหตุเพิ่มเรื่อง 7 Act (เธรดเควส 2026-12-19 12:24):

- id ของเควสมาจาก key ของเควส จึงย้ายเควสข้ามไฟล์บทได้; id ของบทมาจากชื่อไฟล์ ให้คงไฟล์เดิม 5 ไฟล์ (`act1_wanderer`, `act2_wilds`, `act3_depths`, `act4_fire_sky`, `boss_hunt`) ไว้กับ Act ที่ได้เควสส่วนใหญ่ และเพิ่มไฟล์ใหม่ 2 ไฟล์สำหรับ Act ที่แยกออก
- key `act1_done` ถึง `act4_done` และ `slayer` ถูกใช้เป็นประตูทั่วสมุด (bounty, ตลาด, คลังอาวุธ, สาย vampire/hunter, ล็อก Nether กับอวกาศ, The End) ให้คง key เดิมและความหมายให้ใกล้เดิมที่สุด Act ใหม่ใช้ key ใหม่ (เช่น `act5_done`, `act6_done`) ตารางสุดท้ายต้องระบุว่า key เดิมแต่ละตัวจบ Act ไหน โลกที่ผ่าน `act4_done` ไปแล้วอาจได้ The End เปิดก่อนเวลา (คนยืนยันว่ามีแค่โลกทดสอบ)
- Nether ย้ายจาก `act3_done` ไปหลังจบ Act 4: bounty และของในตลาดที่อิง `act3_done` (Blaze, Wither Skeleton, Ghast, netherite template) ต้องย้ายตามประตู Nether ใหม่
- id ของรางวัลเรียงตามตำแหน่งในเควส ให้เพิ่มรางวัลต่อท้ายเควสเดิมเท่านั้น
- ที่ต้องแก้ตามจำนวน Act: `dragonfall_acts.js` (generated), ป้าย READY, กลุ่มต้น/กลาง/เลทเกม, `COIN_ACTS`, ชื่อไทยใน `quest_text_th.py`, การอ้าง Act ใน boss_guide, `docs/THEME.md`
- เมื่อคนตอบ Q12 ถึง Q14 แล้ว ส่งตารางรายบอสพร้อม key ประตูให้เธรดเควส

## key ประตูของ 7 Act (ข้อเสนอให้เธรดเควส ปรับได้ถ้าชนกับโค้ด)

| Act | เควสจบ Act | ใช้เปิดอะไร |
|---|---|---|
| 1 | `act1_done` (เดิม) | Act 2 |
| 2 | `act2_done` (เดิม) | Act 3, Undergarden, Otherside |
| 3 | `act3_done` (เดิม) | Act 4, Aether (Nether ย้ายออกจาก key นี้) |
| 4 | `act4_done` (เดิม) | Act 5, Nether, อวกาศ (เหมือนเดิม) |
| 5 | `act5_done` (ใหม่) | Act 6 |
| 6 | `act6_done` (ใหม่) | Act 7, The End (ย้ายจาก `act4_done`) |
| 7 | `slayer` (เดิม) | จบเนื้อเรื่อง |

ของที่เดิมอิง `act3_done` เพราะเป็นของ Nether (bounty ถูกเอาออกแล้ว, netherite template ย้ายไปฝั่ง kingdoms) ให้ตามประตู Nether คือ `act4_done`

## ข้อค้างตอนอนุมัติ

- Mine Cells: log ของคน (2026-12-19) ยืนยันว่าพอร์ตไม่มีภาพ โมเดล เสียง และข้อความ (`ORIGINAL_ASSETS_MISSING`) ต้องมี jar ต้นฉบับ (Fabric 1.21.1, Modrinth `minecells` 2.0.3 หรือ 2.0.4, All Rights Reserved) ใน `resourcepacks` คนยังไม่ได้รายงานผลการลอง ถ้าแก้ไม่ได้ ให้ย้าย Conjunctivius กับ Concierge ออกจากสายหลักของ Act 1 เป็นเควสข้าง (Act 1 จะเหลือ 6 บอส) การให้แพ็กดาวน์โหลดไฟล์นี้อัตโนมัติเป็นงานของเธรดมอด ไม่อยู่ในแผนนี้

## Tasks

- [x] T1: **วัดและยืนยันข้อมูลบอสทุกตัว** ให้ server smoke test พิมพ์ `[Dragonfall] boss <id> hp=<..> atk=<..> armor=<..>` จากค่าเริ่มต้นของ entity (สคริปต์ชั่วคราวหรือส่วนใน `tools/gen_selfcheck.py`); เปิด jar และไฟล์ worldgen ยืนยัน id, ที่อยู่, วิธีเข้ามิติ, วิธีเรียกบอส และเงื่อนไขลำดับของมอด; สรุปใน `docsAgent/context/` แล้วปรับตารางถ้าไม่ตรง
- [x] T2: เพิ่มตารางบอสกลาง (id, Act, ลำดับ, ขั้น, ชนิด, มิติ) เป็นข้อมูลชุดเดียวใน `tools/` ให้ทั้งเควสและ boss scaling อ่านจากที่เดียว
- [x] T3: `tools/quest_linear.py` แทรกบอสใหม่ 35 ตัว เควสประตูมิติ 6 ข้อ และเควส "กลับสู่..." 2 ข้อ (The Abyss II, Astral Dimension II)เข้าสายหลักตามตาราง (key ใหม่ ไม่แตะ key เดิม); `tools/gen_quests.py` และไฟล์ข้อความไทย/อังกฤษเพิ่มชื่อ คำอธิบาย รางวัล
- [x] T4: เพิ่มเควสข้างของบอสใหม่ 18 รายการ รวม Sempiternal Sanctum (Bumblezone II หลัง Ender Dragon) และ Wilden Chimera ในบท Magic
- [x] T5: `tools/boss_guide.py` เพิ่ม GUIDE และ LOCATORS ของบอสใหม่; เควสก่อนบอสให้ไอเท็มนำทาง
- [x] T6: ล็อกมิติใหม่ใน `DIM_LOCKS` ให้เปิดด้วยเควสประตูตามตาราง (Bumblezone ไม่ล็อก)
- [x] T7: generator เขียนตารางขั้นลงไฟล์ generated ใหม่ `pack/kubejs/server_scripts/dragonfall_boss_data.js` (โหลดก่อน `dragonfall_boss_scaling.js` ตามลำดับชื่อไฟล์); `dragonfall_boss_scaling.js` ยังเป็นไฟล์เขียนมือ แก้ให้อ่านตารางนั้นแล้วตั้งเลือด พลังโจมตีพื้นฐาน และเกราะตามขั้น แล้วคูณตามจำนวนผู้เล่นแบบเดิม; อัปเดต `docs/BOSS_SCALING.md`
- [x] T8: เหรียญบอส (`DF_BOSS_COINS`) และรางวัลตามขั้น
- [x] T9: ตัวตรวจใน generator (บอสซ้ำ, ขั้นย้อน, มิติยังไม่เปิด, key เดิมของ Act หายไหม)
- [x] T10: รัน `python3 tools/gen_quests.py`, `python3 tools/gen_selfcheck.py`, `(cd pack && packwiz refresh)`, bump `version`, เพิ่มบรรทัดใน `ci/client-test.txt`
- [x] T11: รัน `tools/agent_check.sh` ให้ผ่าน
- [x] T13: ระดับความยาก: `dragonfall_boss_scaling.js` อ่านระดับความยากของโลกและสวิตช์ Hardcore, ไฟล์ `kubejs/config/dragonfall_difficulty.json` (สร้างเมื่อยังไม่มี) และคำสั่ง `/dragonfall difficulty` สำหรับ op, ประกาศระดับตอนผู้เล่นเข้า, ส่งค่าให้ HUD; ใช้ค่ามากกว่าระหว่างค่ามอดกับตาราง (Q9)
- [x] T14: ข้อความบอก Act ของบอสตอนตีครั้งแรก และคำเตือนเมื่อ Act ของบอสสูงกว่าของผู้เล่น
- [x] T15: เปลี่ยนโครงสายหลักจาก 5 Act เป็น 7 Act ใน `tools/quest_linear.py` และ `gen_quests.py`: key เควสเดิมไม่เปลี่ยน, key จบ Act ใหม่ 2 ตัว, `dragonfall_acts.js` และ HUD แสดง 7 Act, ล็อกมิติย้ายตามตาราง (Nether เปิดเมื่อจบ Act 4, The End เมื่อจบ Act 6)
- [x] T16: เอากลุ่ม `trade` ออกทั้งกลุ่ม (บท `market` และ `bounty_board`) จาก `tools/gen_quests.py`, `tools/quest_text_en.py`, `tools/quest_text_th.py`; แก้ `tools/quest_chapters_new.py` (`guide_coins`, ข้อความ Start Here) และ `docs/THEME.md`; ตรวจว่าไม่มี dependency ไหนอ้าง `market_intro`, `buy_*`, `bounty_intro`, `bounty_*` เหลืออยู่ (ตัวตรวจใน T9)
- [x] T12: ตั้งเควสฆ่าบอสเป็นโหมด Flexible (ถ้าคนเลือกใน Q10), ชื่อ I/II, Quest Link ภาค II, เควส "กลับสู่..." และเขียนข้อทดสอบในเกมสำหรับ: ฆ่าก่อนเวลาแล้วเควสผ่านเองไหม, Quest Link ข้ามบทแสดงแบบล็อกไหม, เปอร์เซ็นต์บทไม่นับ Quest Link, ประตูของมอด (Eye of Abyss, Setback, Queen's Desire) ทำงานตามที่อ่านจากไฟล์ไหม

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
- **พลังบอสเดิมจะแข็งขึ้น**ตามตารางขั้น (เป็นค่าขั้นต่ำ ไม่มีบอสตัวไหนอ่อนลง)
- Nether เปิดช้าลงหนึ่ง Act (จากจบ Act 3 เป็นจบ Act 4) เพราะ Act 4 เป็นช่วงท้องฟ้า (Q14)
- บท Market และ Bounty Board หายจากสมุดเควส ความคืบหน้าของเควส `market_intro`, `buy_*`, `bounty_intro`, `bounty_*` ในโลกเดิมถูกทิ้ง (เป็นเควสทำซ้ำ ไม่มีเควสอื่นพึ่ง ยกเว้น `market_intro` ที่พึ่ง `bounty_intro` ซึ่งถูกเอาออกพร้อมกัน)
- จำนวน Act เปลี่ยนจาก 5 เป็น 7: ความคืบหน้า Act ของโลกทดสอบเดิมจะนับใหม่ตามเควสจบ Act ชุดใหม่

## ความเสี่ยง

- R1: สายหลักยาวมาก 64 บอสใน 7 Act (ฉบับก่อน Act 5 มี 19 ตัว แก้แล้ว) คนเคยบอกว่า Dragon Hunt นานเกินไป (ดู Q7)
- R2: ค่าในตารางขั้นยังไม่ได้ทดสอบกับอาวุธและเวทจริงของแพ็ก (Apotheosis, Iron's Spells) อาจต้องปรับหลายรอบหลังคนลองในเกม
- R3: การตั้งพลังโจมตีพื้นฐานไม่ครอบท่าพิเศษของบอสบางมอด บอสขั้นสูงบางตัวอาจตีเบากว่าที่ตารางตั้งใจ
- R4: เงื่อนไขภายในของมอดมิติยังไม่ได้ตรวจ (T1) อาจต้องสลับลำดับ
- R5: งานนี้ต่อท้าย PR #29 (ตอนนี้ v0.17.0) ทำให้ PR นั้นใหญ่ขึ้นและ merge ช้าลง ถ้าคนอยากได้เควสสองภาษากับสายสร้างก่อน ให้ merge PR #29 ที่ v0.17.0 แล้วทำแผนนี้เป็น PR ใหม่
- R7: คำตัดสินรายมิติและพฤติกรรมโหมด Flexible อ่านจากไฟล์และซอร์ส ยังไม่ได้ทดสอบในเกม (T12); ตำแหน่งของ Jailor, Angel, Pyrathis ใน Astral และที่เรียก Ossukage ยังไม่ทราบ จึงวาง Jailor กับ Angel เป็นเควสข้างไว้ก่อน
- R8: Mine Cells ที่ใช้เป็นพอร์ตไม่ทางการ ผลค้นคว้าพบว่าอาจต้องใส่ไฟล์มอดต้นฉบับเป็น resource pack เพื่อให้มีภาพ ถ้าในเกมภาพหาย Mine Cells ไม่ควรอยู่บนสายหลักของ Act 1 (ต้องเช็กในเกม)
- R9: id ของ Eternal Starlight, Mine Cells, Anomal และ Aaroncos's Touch ยังไม่อยู่ใน `dragonfall_boss_scaling.js` ต้องยืนยัน id จริงใน T1
- R10: ตารางขั้นใหม่หนักขึ้นมากและตัวคูณ Hardcore ทับอีกชั้น: บอส T14 ที่ Hardcore กับผู้เล่น 5 คนจะมีเลือดราว 17,000 x 2.5 x 2.5 คือเกิน 100,000 ยังไม่รู้ว่าอาวุธปลายเกมของแพ็กทำดาเมจได้เท่าไร ต้องให้คนลองแล้วปรับ
- R11: PR #29 (v0.17.0) สร้างสายหลัก 5 Act ไว้แล้ว การเปลี่ยนเป็น 7 Act เป็นงานแก้โครงของเธรดเควส ไม่ใช่แค่แทรกบอส
- R12: หลังเอากลุ่ม Bounties and Market ออก เหรียญจะไม่มีที่ใช้จนกว่าพ่อค้าใน `dragonfall-kingdoms` (PLAN-20261219-02) จะเข้า และรายได้เหรียญแบบทำซ้ำเหลือแต่ฝั่งอาณาจักร
- R6: agent เปิดเกมไม่ได้ ความยากจริงและการหาโครงสร้างต้องให้คนทดสอบ

## คำถาม Q (คนต้องตอบก่อน approved)

ตอบครบทุกข้อแล้ว รอคำว่า "อนุมัติ" จากคนเพื่อเปลี่ยนสถานะเป็น approved:

- Q12: ตอบแล้ว (2026-12-19 12:46) โครง 7 Act และชื่อ Act ใช้ได้
- Q13: ตอบแล้ว (2026-12-19 12:46) ตัวคูณใช้ได้ "แต่ระดับความยากมันต้องตั้งที่เซิร์ฟเวอร์ สามารถตรวจได้มั้ย" คำตอบ: ตรวจได้ ดูหัวข้อ "ระดับความยาก" ที่แก้แล้ว
- Q14: ตอบแล้ว (2026-12-19 12:46) อนุมัติ Nether เปิดเมื่อจบ Act 4 และ The End เมื่อจบ Act 6
- Q15: ตอบแล้ว (2026-12-19 12:30) เอา Bounties and Market ออกเลย

## บันทึก build (เธรดเควส 2026-12-19, 0.18.0)

ผล: `python3 tools/gen_quests.py` รายงาน "boss table ok: 64 main bosses, 28 side bosses, 93 entity ids, 12 dimension locks" และ "31 chapters, 812 quests, th_th 812/812"; id เควสเดิม 747 ข้อ (ไม่นับ Market/Bounty) อยู่ครบ เพิ่ม 65 ข้อ; `tools/agent_check.sh origin/dev/sacottish` ALL PASSED หลังรวม dev/sacottish kingdoms.58 ยังไม่ได้รัน CI และยังไม่ได้ทดสอบในเกม

ไฟล์ใหม่: `tools/boss_table.py` (ตารางบอสกลาง: ขั้น, สายหลัก, เควสข้าง, มิติ, ข้อความของเควสบอสใหม่), `pack/kubejs/server_scripts/dragonfall_boss_data.js` (generated), บท `act5_burning` และ `act6_dark`

T1 (ยืนยัน id จากไฟล์ jar ของมอด ไม่ได้วัดในเกม):
- Legendary Monsters: `beheaded_knight`, `resurrected_knight`, `posessed_paladin`, `overgrown_colossus`, `frostbitten_golem`, `dune_sentinel`, `cloud_golem` (ชื่อในเกม Cumulonimbus), `withered_abomination`, `the_obliterator`, `skeletosaurus`, `ancient_guardian`, `lava_eater`, `warped_fungussus`, `shulker_mimic`
- Eternal Starlight ตัวที่ 4 คือ `permafrost` (เควสข้าง Act 4); Astral มี `anomal` เพิ่ม; NeoPasterDream Aaroncos ใช้ `aaroncos_lefthand_0` และ `aaroncos_righthand_0`; Mine Cells มี `conjunctivius` และ `concierge`
- Born in Chaos: `pumpkinhead`, `sir_pumpkinhead`, `sir_the_headless` อยู่ในเควสเดียว (Pumpkinhead) นับตัวไหนก็ได้
- ค่าเลือด/โจมตี/เกราะของมอดยังไม่ได้วัด: สคริปต์เขียนบรรทัด `[Dragonfall] boss stats <id> ...` ลง log ตอนเปิดเซิร์ฟเวอร์ (เห็นใน CI) ให้เทียบกับตารางขั้นหลัง push

สิ่งที่ต่างจากแผน:
1. **เพดานเลือดของเกมคือ 1,024** (แพ็กไม่มีมอดยกเพดาน; Nightblade ของ The Abyss ก็ติด 1,024) ค่าขั้น T5 ขึ้นไปจึงตั้งเป็นเลือดจริงไม่ได้ สคริปต์เก็บส่วนเกินเป็นการลดดาเมจที่บอสได้รับแทน (`df_hp_div`) ผลรวมเท่ากับเลือดตามตาราง แต่ตัวเลขเลือดที่เห็นจะไม่เกิน 1,024 และการฟื้นเลือดของบอสแรงขึ้นตามสัดส่วน ถ้าอยากเห็นเลขเลือดจริงต้องเพิ่มมอดยกเพดาน (เช่น AttributeFix) ซึ่งเป็นงานของเธรดมอด
2. **Flexible ตั้งรายเควสฆ่าบอส** ตามที่ตกลง (`progression_mode: "flexible"` เฉพาะเควสที่มี kill task) ไม่ได้ตั้งทั้งบท
3. **ระดับความยากและตัวคูณจำนวนผู้เล่นใช้กับบอสทุกตัวที่สคริปต์ถือว่าเป็นบอส** (ตาราง + `BOSSES` + `#c:bosses`) ส่วนค่าขั้นใช้เฉพาะบอสในตาราง มังกร Ice and Fire ไม่อยู่ในตารางขั้น
4. **ข้อความบอก Act เป็นภาษาอังกฤษ** (เซิร์ฟเวอร์ไม่รู้ภาษาของผู้เล่น เหมือนข้อความล็อกมิติเดิม): action bar "ชื่อ | Act n | Tier n" และคำเตือนในแชตเมื่อ Act ของบอสสูงกว่า
5. **HUD**: ฝั่งระบบส่งค่าทาง channel `dragonfall_difficulty` (`{level, name}`) ตอนผู้เล่นเข้า ยังไม่มีส่วนแสดงผล (งานฝั่ง UI)
6. `/dragonfall difficulty` ดูระดับได้ทุกคน; `hardcore on|off` ต้องเป็น op
7. **เควสบอสใหม่ให้ XP และเหรียญ ไม่ให้ Blessing point** (รอคนปรับระบบ Blessing)
8. **หัวกลุ่ม**: ต้นเกม Act 1-2, กลางเกม Act 3-5, เลทเกม Act 6-7 + ล่ามังกร
9. **ไอเท็มนำทางไม่ได้ย้าย** (รางวัลผูกลำดับ ถ้าย้ายโลกเดิมเพี้ยน) ใช้ข้อความ "ถัดไป" และคู่มือบอสแทน
10. Invoker ยังอยู่บท Factions และ Wilden Chimera อยู่บท Magic and Spells (เควสข้างนอกบท Act)
11. key `act1_done`, `act2_done`, `act4_done`, `dragon_done` คงความหมายเดิมไว้ให้ addon kingdoms; key ใหม่ `act5_done`, `act6_done`; `slayer` จบ Act 7
12. `tools/boss_table.py` มีสวิตช์ `MINECELLS_MAIN` ถ้าตั้ง False บอส Mine Cells สองตัวจะย้ายเป็นเควสข้างโดยไม่ต้องแก้อย่างอื่น (ตอนนี้ True เพราะ kingdoms.58 ใส่ assets ของ Mine Cells แล้ว)
13. ไม่ได้เพิ่มล็อกมิติ setback แยก (ใช้ล็อก `astral_dimension:*` ตัวเดียว)
14. `tools/gen_selfcheck.py` ข้ามไฟล์ `dragonfall_boss_data.js` (id บอสถูกตรวจใน `dragonfall_boss_scaling.js` ตอนเปิดเซิร์ฟเวอร์ ถ้าไม่มีจะขึ้น `[Dragonfall] missing entity` และ CI แดง)

ความเสี่ยงที่พบหลัง build (2026-12-19, จากเธรดศึกษา): **ค่าเลือดในตารางขั้นยังไม่ถือเป็นค่าสุดท้าย**
- L_Ender's Cataclysm 3.33 มี damageCap, dpsCap, rangeCap และ natureHeal ในตัวสำหรับบอส 10 ตัว (Ignis, Harbinger, Leviathan, Netherite Monstrosity, Ancient Remnant, Maledictus, Scylla, Ender Guardian, Ender Golem, Clawdian) และแพ็กไม่ได้ override config จึงใช้ค่าเริ่มต้น ถ้ายกเลือดถึงค่าขั้นโดยไม่ปรับเพดานดาเมจ ไฟต์จะยาวมากไม่ว่าผู้เล่นตีแรงแค่ไหน
- ส่วนเลือดที่เกินเพดาน 1,024 สคริปต์เก็บเป็นการลดดาเมจ (`df_hp_div`) ซึ่งลดดาเมจก่อนถึงเพดานของ Cataclysm ผลรวมจึงยังยาวตามค่าขั้น และการฟื้นเลือดเอง (natureHeal) จะแรงขึ้นตามตัวหาร
- คนกังวลเรื่องความยาวไฟต์อยู่ ("บอสเราเลือดเป็นหมื่น ... อาจจะใช้เวลานานมากๆ") ยังไม่ได้ตัดสินใจทางแก้ ทางเลือก: ลดค่า `TIERS` ใน `tools/boss_table.py`, ปรับ/ปิด cap ใน config ของ Cataclysm, หรือยกเว้นบอสที่มี cap จากค่าขั้นเลือด มอดบอสอื่นยังไม่ได้ตรวจว่ามี cap ไหม
- ค่ามอดเทียบค่าขั้นของบอสทุกตัวอยู่ใน `docsAgent/context/BOSS-STATS-20261219_mod-vs-tier.txt`

ยังไม่ได้ยืนยันในเกม (อยู่ในคู่มือทดสอบ `docsAgent/tester/PLAN-20261219-01_TEST.md`): โหมด Flexible, Quest Link, ชื่อ getter ระดับความยากใน KubeJS, การอ่าน/เขียนไฟล์ด้วย JsonIO, ค่าขั้นกับบอสที่มอดตั้งเลือดเองตอนเกิด
