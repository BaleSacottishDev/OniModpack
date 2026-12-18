# ไอเดียโครงเควส: สายผจญภัยเดิม + สายสร้าง (แบบกลุ่ม Tech ของ Ascendra)

- วันที่: 2026-12-18 (ฉบับแก้ครั้งที่ 2 ตามที่คนแก้: "สายผจญภัยเหมือนเดิม สายสร้างก็เหมือนสาย tech ของ Ascendra")
- ผู้ขอ: Sacottish
- สถานะ: ไอเดียสำหรับคุยกัน ยังไม่ใช่แผน ไม่มีการแก้ไฟล์ของแพ็ก
- ฉบับแรก (ตาราง 3 ช่วง x 3 สาย, ประตูตาม Act, เควส "ราชโองการ") ถูกยกเลิก

## 1. กลุ่ม Tech ของ Ascendra ทำงานอย่างไร (ดูจากไฟล์ V9.2)

- เป็น chapter group เดียวชื่อ Tech แยกจากเส้นหลัก มี 2 บท: Create (29 เควส) และ Mekanism (29 เควส) **หนึ่งบทต่อหนึ่งระบบ**
- เปิดให้ทำตั้งแต่ต้น ไม่ผูกกับบอสหรือเส้นหลัก (โหมด flexible)
- ในบทเป็นต้นไม้: เริ่มจากวัตถุดิบแรก (Andesite Alloy, Osmium) แล้วแตกกิ่งเป็นหัวข้อ เช่น Machines, Moving Items, Power Source, Steam Power, Storage
- เกือบทุกเควสคือ "ทำ/ถือไอเท็มนี้" คำอธิบายบรรทัดเดียวว่าของนี้คืออะไร
- รางวัลเล็ก: ของชิ้นถัดไปในสาย หรือสุ่มจากตาราง `create`

## 2. โครงของเรา

```
ต้นเกม        : Act 1 The Wanderer, Act 2 Beasts of the Wild      (เหมือนเดิม)
กลางเกม       : Act 3 The Deep Below, Act 4 Fire and Sky          (เหมือนเดิม)
เลทเกม        : Act 5 The Dragon Hunt, Act 6 The End of Days      (เหมือนเดิม)
สายสร้าง       : อาณาจักร 2 บท + เทคโนโลยี 5 บท                  (แทนบท Kingdom 1-7)
เผ่าและเวท     : Races, Armory, Bloodline, Realms                  (เหมือนเดิม)
ตลาดและค่าหัว  : Bounty Board, Market                              (เหมือนเดิม)
```

- **สายผจญภัยไม่แตะเนื้อหา**: เควส ลำดับ การปลดล็อกของ 6 Act เหมือนเดิมทุกอย่าง แค่ใส่หัวกลุ่ม ต้นเกม / กลางเกม / เลทเกม ให้เห็นว่าอยู่ช่วงไหน
- **สายสร้าง = กลุ่ม Tech ของ Ascendra** แต่ของเรามีสองหมวด: อาณาจักร (Colonies) และเทคโนโลยี
- สายสร้างเปิดตั้งแต่เริ่มเกม ไม่ผูกกับ Act และไม่มีเควสข้ามสาย

## 3. บทในสายสร้าง

ตอนนี้บท Kingdom 1-7 เรียงเป็นยุคและปน MineColonies กับ Create ไว้ด้วยกัน เสนอให้จัดใหม่เป็น **หนึ่งบทต่อหนึ่งระบบ** แบบ Ascendra เควสเดิม (ในวงเล็บ) ใช้ key เดิม ความคืบหน้าของผู้เล่นไม่หาย

### หมวดอาณาจักร

| บท | เควสเดิมที่ย้ายมา | เพิ่ม | รวม |
|---|---|---|---|
| **MineColonies: สร้างเมือง** | supply, townhall, builder, food, wood, guard, warehouse, stonemason, university, university2, smeltery, tavern, barracks, th2-th5 | บ้านและประชากร, ชาวประมง, คนเลี้ยงสัตว์, เหมือง, ร้านอาหาร, Courier, Sawmill, Blacksmith, Crusher, Library, Hospital, Baker, Guard Tower, Archery, Combat Academy, Enchanter, Alchemist, Plantation | ~40 |
| **กองทัพและการปกครอง** (Villager Recruits + NPC Kingdoms) | recruits, coin | จ้างทหารคนแรก, ผู้บัญชาการ, กองร้อย, ทหารม้า, ลาดตระเวน, เสบียงทหาร, คลังเสบียง, โรงกษาปณ์ แล้วชี้ไปบท Realms ที่มีอยู่ | ~15 |

หัวข้อ (กิ่ง) ในบท MineColonies: เริ่มต้น / อาหาร / วัสดุ / ช่าง / ความรู้ / ป้องกัน / Town Hall 1-5

### หมวดเทคโนโลยี

| บท | เควสเดิมที่ย้ายมา | เพิ่ม | รวม |
|---|---|---|---|
| **Create: พื้นฐาน** | alloy, wheel, press, mixer, millstone, belt, blaze, cogs_done | Wrench และ Goggles, กังหันลม, Saw, Drill, Deployer, Funnel, Chute, Fan, Basin, Gearbox, Mechanical Extruder, ครัวอัตโนมัติ (Slice and Dice) | ~30 |
| **Create: ทองเหลือง ไอน้ำ รถไฟ** | brass, precision, tube, steam, crafter, rail, train | Mechanical Arm, Item Vault, Fluid Tank, Packager, Stock Ticker, Frogport, Enchantment Industry, สถานีและตารางเดินรถ | ~25 |
| **Create Aeronautics: เรือเหาะ** | sky_intro, first_balloon, propulsion, waystone, jetpack, cannon | ท่าจอด, ขาลงจอด, Cardan Shaft, ปืนใหญ่ Big Cannons | ~15 |
| **ไฟฟ้าและน้ำมัน** | generator, wire, motor, oil, diesel, magnet, reactor, electric_done | แบตเตอรี่, โรงกลั่น, เครื่องปั่นไฟดีเซล | ~15 |
| **อวกาศ** (Creating Space) | space_intro, oxygen, fuel, engine, suit, rocket, orbit, moon, moon_base, advanced_suit, mars, kingdom_end | - | ~12 |

เควสเวทที่อยู่ใน Kingdom 3 ตอนนี้ (essence, ink, inscription, spellbook) ย้ายไปบทเวทในกลุ่ม "เผ่าและเวท"

รวมสายสร้าง ~150 เควส ใน 7 บท (ตอนนี้ ~63 เควสใน 7 บท)

## 4. รูปแบบเควส (ตาม Ascendra แต่แก้จุดอ่อน)

- งานหลักคือทำ/ถือไอเท็มของอาคารหรือเครื่องจักร ระดับ Town Hall ใช้ checkmark (มี `TH()` อยู่แล้ว)
- คำอธิบาย 1-2 บรรทัด: ของนี้คืออะไร ใช้ทำอะไร
- subtitle บอกหัวข้อในบท เช่น "พลังงาน", "ขนของ", "อาหาร" (ไม่ใช้ "[Click to open]" แบบ Ascendra)
- รางวัลเล็ก: XP + วัสดุของขั้นถัดไป เควสท้ายกิ่งได้สุ่มจากตารางวัสดุ เควสจบบทได้ Blessing point 1
- ในบทเป็นต้นไม้ มีลำดับภายในบท แต่ **บทไม่ล็อกกันเอง**

## 5. ที่คนตัดสินแล้ว (2026-12-18)

- **เทคโนโลยีกับเมืองแยกกัน เปิดอิสระ**: บทเทคโนโลยีไม่ต้องมีเมือง จะสร้างเมืองอย่างเดียวหรือทำโรงงานอย่างเดียวก็ได้ → เอาการล็อกด้วยระดับ Town Hall ระหว่างบทออก เควส `th2`-`th5` ยังอยู่ในบท MineColonies เป็นขั้นของเมืองเอง ไม่เป็นประตูของบทอื่น
- สายผจญภัยเหมือนเดิม สายสร้างทำแบบกลุ่ม Tech ของ Ascendra

ยังไม่ได้ยืนยัน: หัวกลุ่ม ต้นเกม / กลางเกม / เลทเกม ครอบ Act 1-6 (ร่างไว้ตามข้อ 2)

การลงมือทำ: เควสสองภาษาอยู่ใน PR 29 ต้องทำต่อจาก branch นั้น ไม่แก้ `tools/gen_quests.py` บน `dev/sacottish` คู่ขนาน
