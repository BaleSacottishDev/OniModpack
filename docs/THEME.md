# ธีม: Dragonfall Industry — อาณาจักรมังกรเหล็ก

> มังกรกลับมาครองฟ้า หมู่บ้านเก่าล่มสลาย คุณคือผู้ก่อตั้งอาณาจักรใหม่
> พัฒนาอาณาจักรจากค่ายเสบียง ผ่านยุคเครื่องจักร เวทมนตร์ เรือเหาะ และการล่ามังกร จนไปถึง **อวกาศ**

## เสาหลัก 4 อย่าง และสิ่งที่ผูกมันเข้าด้วยกัน

| เสาหลัก | บทบาท | จุดเชื่อม |
|---|---|---|
| MineColonies | อาณาจักร, แรงงาน, ทหารยาม | เควสบังคับให้ขยายอาณานิคมไปพร้อมโรงงาน (University, Blacksmith, Barracks, Town Hall ระดับ 5) |
| Create + addons | โรงงาน, พลังงาน, รถไฟ | ผลิตวัตถุดิบเวทของ Iron's และแปรรูปของจากมังกร |
| Create Aeronautics | เรือเหาะ, ปืนใหญ่บนเรือ | ทางเดียวที่จะไปถึงรังมังกรได้สะดวก; Waystones ติดบนเรือได้ |
| Ice and Fire CE | ศัตรูหลัก + ของรางวัล | เลือดมังกร → Blaze Powder, Rune ธาตุ; Dragonsteel เป็นเป้าหมายท้ายเกม |
| Iron's Spells | อาวุธเวทของผู้เล่น | Arcane Essence/หมึก ผลิตด้วย Create; Rune ธาตุผลิตจากเลือดมังกร |
| Creating Space | เป้าหมายท้ายเกม | จรวดสร้างด้วย contraption ของ Create, เชื้อเพลิงใช้ไฟฟ้าจากยุคที่ 7 |

## สูตรคราฟต์เชื่อมมอด (`pack/kubejs/server_scripts/dragonfall_recipes.js`)

| สูตร | เครื่อง | ผลลัพธ์ |
|---|---|---|
| Lapis + Amethyst Shard + Experience Nugget | Mixer (heated) | Arcane Essence x2 |
| Ink Sac + Arcane Essence + น้ำ 250mB | Mixer | Common Ink |
| Arcane Ingot + Amethyst Shard x4 | Compactor (heated) | Upgrade Orb |
| Fire Dragon Blood + Gunpowder | Mixer | Blaze Powder x4 |
| Ice Dragon Blood + น้ำ 1000mB | Mixer | Packed Ice x16 |
| Dragon Bone | Crusher | Bone Meal x12 + XP Nugget x2 |
| Sapphire Ore / Raw Silver (Ice and Fire) | Crusher | Sapphire x2 / Silver Nugget x18 |
| Blank Rune + เลือดมังกร (ไฟ/น้ำแข็ง/สายฟ้า) + Arcane Essence | Mixer | Fire / Ice / Lightning Rune |

สูตรเดิมของแต่ละมอดยังใช้ได้ครบ สูตรเหล่านี้เป็นทางเลือกแบบอุตสาหกรรมที่ทำให้มอดพึ่งพากัน

## เส้นทางเควส: 8 ยุคของอาณาจักร (FTB Quests, 79 เควส)

เนื้อหาหลักคือ **การพัฒนาอาณาจักรผ่านยุคต่าง ๆ** แต่ละยุคเปิดเมื่อจบเควสสุดท้าย (รูปหกเหลี่ยม) ของยุคก่อน
4 ยุคแรกปิดท้ายด้วยการอัปเกรด Town Hall ของ MineColonies เพื่อให้อาณาจักรโตไปพร้อมเทคโนโลยี

| ยุค | ธีม | มอดหลัก | ประตูไปยุคถัดไป |
|---|---|---|---|
| 1. ยุคก่อตั้ง | ค่ายเสบียง, Town Hall, Builder, ฟาร์ม, คลัง | MineColonies | Town Hall ระดับ 2 |
| 2. ยุคฟันเฟือง | Andesite, กังหันน้ำ, Press/Mixer, Blaze Burner | Create | Town Hall ระดับ 3 |
| 3. ยุคทองเหลืองและมนตรา | Brass, Precision Mechanism, Arcane Essence, สมุดเวท, University | Create + Iron's Spells | Town Hall ระดับ 4 |
| 4. ยุคไอน้ำและราง | Steam Engine, รถไฟ, Smeltery, เงินตรา Numismatics | Create, Steam 'n' Rails | Town Hall ระดับ 5 |
| 5. ยุคเรือเหาะ | บอลลูน, ใบพัด, Waystone บนเรือ, Jetpack, ปืนใหญ่ | Create Aeronautics, Big Cannons | Barracks |
| 6. ยุคล่ามังกร | ล่ามังกรเพลิง/น้ำแข็ง/สายฟ้า (เลือกลำดับเองได้) → Dragonforge → Dragonsteel | Ice and Fire CE | Dragonsteel ครบ 3 ธาตุ |
| 7. ยุคไฟฟ้า | Alternator, สายไฟ, มอเตอร์, น้ำมัน/ดีเซล, เตาปฏิกรณ์ (ทางเลือก) | Crafts & Additions, New Age, Diesel Generators | อาณาจักรติดไฟ |
| 8. ยุคอวกาศ (ตอนจบ) | ออกซิเจน/ไฮโดรเจนเหลว, เครื่องยนต์จรวด, ชุดอวกาศ, วงโคจร → ดวงจันทร์ → ดาวอังคาร | **Creating Space** | ปักธงอาณาจักรบนดาวอังคาร |

แก้เควสได้ 2 ทาง: แก้ `tools/gen_quests.py` แล้วรันใหม่ หรือแก้ในเกมด้วยโหมด editor ของ FTB Quests
(ถ้าแก้ในเกมแล้ว ให้ copy `config/ftbquests/quests` กลับมาที่ `pack/config/ftbquests/quests` และอย่ารัน gen_quests.py ทับ)

## ไอเดียต่อยอด (ยังไม่ได้ทำ)

- เควสบางอันของ Aeronautics ใช้ checkmark เพราะยังไม่ได้ยืนยันชื่อไอเท็มของ Aeronautics/Sable; ถ้าทดสอบในเกมแล้วเปลี่ยนเป็น item task ได้
- โครงสร้าง MineColonies สไตล์ steampunk (style pack) และ loading screen/เมนูธีมมังกร
