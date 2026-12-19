# PLAN-20261218-02: สายสร้าง (อาณาจักร + เทคโนโลยี) แบบกลุ่ม Tech ของ Ascendra

สถานะ: testing (0.17.0, push 2026-12-19 ตามคำสั่ง "push ทั้งหมด") (approved โดย Sacottish 2026-12-19 01:26 น. "อนุมัติ 1 2"; build ต่อบน branch ของ PR #29 เพราะ PR ยังไม่ merge)
วันที่: 2026-12-18
ผู้ขอ: Sacottish (คุยในเธรด "ศึกษา UI และระบบเควสของ Ambient Odyssey" แล้วส่งต่อมาเธรดเควส)
branch: ต่อจาก PR #29 (`claude/project-thread-i777hq`) หลัง PR #29 merge เข้า `dev/sacottish` แล้วจะแตก branch `claude/**` ใหม่จาก `dev/sacottish` แล้วเปิด PR กลับเข้าไป
เวอร์ชันเป้าหมาย: 0.17.0 (ต่อจาก PLAN-20261218-05 ที่เป็น 0.16.0)
อ้างอิง: [`docsAgent/context/IDEA-20261218_quest-phases-kingdom-tech.md`](../context/IDEA-20261218_quest-phases-kingdom-tech.md), PLAN-20261213-05 (0.15.x)

## สิ่งที่คนตัดสินแล้ว (ข้อความของ Sacottish 2026-12-18)

1. สายผจญภัย (Act 1-6) เหมือนเดิม
2. สายสร้างให้เหมือนสาย Tech ของ Ascendra: หนึ่งบทต่อหนึ่งระบบ เควสส่วนใหญ่คือ "ทำไอเท็มนี้" เรียงเป็นต้นไม้ เปิดได้ตั้งแต่เริ่มเกม
3. "บทเทคโนโลยีจะเปิดอิสระโดยไม่ต้องมีเมือง ให้เทคโนโลยีกับเมืองแยกกัน จะสร้างเมืองอย่างเดียวหรือทำโรงงานอย่างเดียวก็ได้"

## ปัญหาของตอนนี้

- บท Kingdom 1-7 (`era1_founding` ถึง `era8_space`) ต่อกันเป็นสายเดียว (`chain='kingdom'`) บทถัดไปเปิดเมื่อเควสสุดท้ายของบทก่อนเสร็จ และเควสสุดท้ายของ Kingdom 1-4 คือ Town Hall ระดับ 2-5 แปลว่าอยากทำ Create ก็ต้องสร้างเมืองก่อน
- ในแต่ละบท MineColonies, Create และ Iron's Spells ปนกันอยู่
- เควสแรก `supply` ผูกกับ `welcome` ของ Act 1

## สิ่งที่จะทำ

### T1 ปรับ generator ให้บทสายสร้างไม่ล็อกกัน
- เปลี่ยน `era()` ใน `tools/gen_quests.py` เป็น `branch()` ไม่มี `chain` ทุกบทเปิดตั้งแต่ต้น ลำดับยังคงอยู่ภายในบทผ่าน deps
- ลบ dep `supply` → `welcome`
- `TH(level)` ยังมีอยู่ แต่เป็นเควสใน MineColonies เท่านั้น เลิกใช้คำว่า "บทถัดไปจะเปิด" ในคำอธิบาย
- กลุ่มใหม่ `building` ("สายสร้าง: อาณาจักรและเทคโนโลยี") แทน `kingdom` ส่วนบท Realms (NPC Kingdoms), Bounty และ Market ยังอยู่ในกลุ่มเดิม

### T2 จัดบทใหม่ 7 บท (key เดิมไม่เปลี่ยน ความคืบหน้าผู้เล่นไม่หาย เพราะ id ของเควสคำนวณจาก key อย่างเดียว)

| บท (ไฟล์) | เควสเดิมที่ย้ายมา | เพิ่มใหม่ (ประมาณ) | รวม |
|---|---|---|---|
| `build_colony` MineColonies: สร้างเมือง | supply, townhall, builder, food, wood, guard, warehouse, stonemason, university, university2, smeltery, tavern, barracks, th2-th5 | บ้าน, ชาวประมง, คนเลี้ยงสัตว์, Sawmill, Blacksmith, Crusher, Library, Hospital, Baker, Archery, Combat Academy, Enchanter, Alchemist, Plantation ฯลฯ | ~40 |
| `build_army` กองทัพและการปกครอง | coin (+ เควส Recruits ที่มีอยู่ ถ้าย้ายได้) | ทหารคนแรก, ผู้บัญชาการ, กองร้อย, ทหารม้า, ลาดตระเวน, เสบียง; เควสท้ายชี้ไปบท Realms | ~15 |
| `build_create` Create: พื้นฐาน | alloy, wheel, press, mixer, millstone, belt, blaze, cogs_done | Wrench/Goggles, กังหันลม, Saw, Drill, Deployer, Funnel, Chute, Fan, Basin, Gearbox ฯลฯ | ~30 |
| `build_brass` Create: ทองเหลือง ไอน้ำ รถไฟ | brass, precision, tube, steam, crafter, rail, train | Mechanical Arm, Item Vault, Fluid Tank, สถานีและตารางเดินรถ ฯลฯ | ~25 |
| `build_sky` Aeronautics: เรือเหาะ | sky_intro, first_balloon, propulsion, waystone, jetpack, cannon | ท่าจอด, Landing Legs, Cardan Shaft (มอดใหม่ kingdoms.48) | ~15 |
| `build_power` ไฟฟ้าและน้ำมัน | generator, wire, motor, oil, diesel, magnet, reactor, electric_done | แบตเตอรี่, โรงกลั่น ฯลฯ | ~15 |
| `build_space` อวกาศ | space_intro … mars, kingdom_end | - | ~12 |

- เควสเวทใน Kingdom 3 เดิม (essence, ink, inscription, spellbook) ย้ายไปบท `magic_spells` (บทใหม่จาก 0.15.0)
- `barracks` อยู่ในบทเมือง ไม่ใช่บทเรือเหาะ
- รวมสายสร้าง ~150 เควส (ตอนนี้ 63) เพิ่มใหม่ ~87 เควส ทั้งหมดมีข้อความไทย/อังกฤษ และ subtitle บอกกิ่ง เช่น "พลังงาน", "ขนของ", "อาหาร"

### T3 รูปแบบเควสและรางวัล
- เควสส่วนใหญ่คือ item task (ทำ/ถือไอเท็ม) คำอธิบาย 1-2 บรรทัด ระดับ Town Hall ใช้ checkmark ตามเดิม
- รางวัล: XP และวัสดุของขั้นถัดไป ส่วน Blessing point ตอนจบบทจะทำพร้อมระบบรางวัลของ PLAN-20261213-05 ส่วนที่ 2 (0.15.4) ถ้าส่วนนั้นยังไม่เสร็จ บทนี้จะใช้ XP/LV ไปก่อน
- ทุก id ใหม่ตรวจจาก jar แบบออฟไลน์ก่อน และ CI selfcheck (item/entity) ตรวจซ้ำ

### T4 ข้อความในเกม
- แก้ข้อความ `welcome` / `act_intro` ที่บอกว่า "Kingdom side chapters ... ปลดล็อกทีละบท" ให้ตรงกับแบบใหม่
- `docs/THEME.md`: อัปเดตส่วนสายอาณาจักร

### T5 ตรวจ
- `tools/agent_check.sh` ผ่าน
- สคริปต์เช็กว่า key เดิมของ 63 เควสยังอยู่ครบ (ไม่มีเควสเก่าหาย)
- CI server smoke test เขียว, selfcheck 0 missing

## โลกเดิม

- id ของเควสเดิมไม่เปลี่ยน ความคืบหน้าจึงอยู่ครบ บทเก่าจะหายไปจากสมุด แต่เควสข้างในย้ายมาอยู่บทใหม่
- บทที่ผู้เล่นยังไม่เคยเปิดจะเปิดทันที (ไม่มีอะไรหาย)
- ไม่ได้เพิ่มหรือลบมอด

## คำถามที่ต้องให้คนตอบ

- ~~Q1: หัวกลุ่ม ต้นเกม/กลางเกม/เลทเกม~~ คนตอบแล้ว (2026-12-18 22:59 น.): ใส่ ย้ายไปทำใน PLAN-20261218-05 T6
- Q2: เควส Recruits ในบท Races/Armory ตอนนี้ ย้ายมาบทกองทัพด้วยไหม **ข้อเสนอ: ย้าย** (key เดิม)
- Q3: ลำดับงาน: merge PR #29 ก่อน แล้วค่อย build แผนนี้ **ข้อเสนอ: ใช่** จะได้ไม่ต้องแก้ `gen_quests.py` สองที่พร้อมกัน

## ความเสี่ยง

- เควสใหม่ ~87 ข้อ อาจมี id ผิดบางตัว (รอบ 0.15.0 เจอ 3 ตัวจาก ~420) CI จะจับได้และแก้ใน branch ก่อน merge
- งานอื่นบน `dev/sacottish` ที่แก้ `gen_quests.py` ระหว่างนี้ (เช่นเหรียญ boss bounty) ต้อง merge เข้ามาก่อน build

## Build log (2026-12-19)

- `tools/quest_building.py` ใหม่: 7 บท (root + กิ่ง), เควสเดิม 63 ข้อใช้ key เดิม (59 ข้ออยู่ในสายสร้าง, essence/ink/inscription/spellbook ย้ายไปบท Magic and Spells), เควสใหม่ 113 ข้อ ไทย/อังกฤษ รวมสายสร้าง 173 ข้อ (ทั้งสมุด 784)
- จำนวนต่อบท: เมือง 46, กองทัพและการปกครอง 14, Create พื้นฐาน 35, ทองเหลือง/ไอน้ำ/รถไฟ 27, เรือเหาะ 21, ไฟฟ้าและน้ำมัน 18, อวกาศ 12 (คงเดิม)
- ไม่มี `chain` ระหว่างบท ทุกบทเปิดตั้งแต่ต้น; `supply` ไม่ผูกกับ `welcome`; เควส `recruits` ย้ายมาเป็นจุดเริ่มบทกองทัพ (Q2)
- รวมกลุ่มใหม่ `building`; จัดบทหลัง `add_economy` เพื่อให้รางวัลเดิม (และ id รางวัล) ของเควสเดิมไม่เปลี่ยน เควสใหม่ให้ XP อย่างเดียว (Blessing point รอคนปรับ)
- id ไอเท็มใหม่ทั้ง 116 ตัวตรวจจาก jar แล้ว (Create, MineColonies, Recruits, Aeronautics/Simulated, Landing Legs, Cardan Shafts, Big Cannons, New Age, Crafts & Additions, Diesel Generators, Enchantment Industry, Numismatics, Slice and Dice)
- ยังคงเดิม: มิติอวกาศ (creatingspace) ยังล็อกจนจบ Act 4 ตาม dimension lock เดิม
- `tools/agent_check.sh origin/dev/sacottish`: ALL PASSED
