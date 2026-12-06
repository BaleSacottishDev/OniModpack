# ธีม: Dragonfall Industry — อาณาจักรมังกรเหล็ก

> มังกรกลับมาครองฟ้า หมู่บ้านเก่าล่มสลาย คุณคือผู้ก่อตั้งอาณาจักรใหม่
> พัฒนาอาณาจักรจากค่ายเสบียง ผ่านยุคเครื่องจักร เวทมนตร์ เรือเหาะ และการล่ามังกร จนไปถึง **อวกาศ**

## แนวคิด: แฟนตาซี × ไซไฟ

โลกนี้เริ่มต้นแบบแฟนตาซี (เผ่าต่าง ๆ, เวทมนตร์, มังกร) แล้วค่อย ๆ กลายเป็นไซไฟ (โรงงาน, ไฟฟ้า, นิวเคลียร์, จรวด)
สองฝั่งไม่ได้แยกกัน แต่ **ผสมกัน**: เวทผลิตด้วยเครื่องจักร, เรือเหาะติดปืนใหญ่ไปล่ามังกร, และตำนานบอกว่า
มังกรตกลงมาจากดวงดาว Dragonsteel คือโลหะจากอุกกาบาต การเดินทางสู่อวกาศจึงเป็นการตามหาต้นกำเนิดของมังกรด้วย

## เผ่าและฝ่ายต่าง ๆ

| ฝ่าย | มาจากมอด | บทบาท |
|---|---|---|
| **เผ่าของผู้เล่น** (มนุษย์, เอลฟ์, คนแคระ, แวมไพร์, ร่างสัตว์ ฯลฯ) + สายอาชีพ | Neo Origins | เลือกตอนเข้าเกมครั้งแรก แต่ละเผ่ามีพลังและจุดอ่อน |
| **ชาวอาณาจักร** | MineColonies | ประชาชน คนงาน ทหารของคุณ; ถูกโจรสลัด/บาร์บาเรียน/นอร์สแมน/อเมซอนบุกตามวัฒนธรรมของ MineColonies |
| **กองทัพอาณาจักร** | Villager Recruits | จ้างทหาร จัดทัพ ยึดดินแดน (เหมาะกับเล่นหลายคนแบบแข่งอาณาจักร) |
| **หมู่บ้านพันธมิตร** | Guard Villagers | หมู่บ้านทั่วไปมียามคุ้มกัน |
| **โคบอลด์** (พ่อค้าใต้พิภพ) | Kobolds | เผ่าค้าขายใต้ดิน ชอบ Amethyst |
| **เผ่า Umvuthana** (สะวันนา) | Mowzie's Mobs | เผ่าหน้ากากดุดัน หัวหน้า Umvuthi เป็นบอส |
| **จักรวรรดิอิลเลเจอร์** | Illager Invasion | ศัตรูหลักบนแผ่นดิน มีนักเวทหลายสาย บอส Invoker |
| **มังกรสามธาตุ** | Ice and Fire CE | เจ้าแห่งท้องฟ้า แหล่ง Dragonsteel |

ทั้งหมดนี้อยู่ในบทเควส **ภาคเสริม: เผ่าและฝ่ายต่าง ๆ** ซึ่งเปิดไปพร้อมกับยุคหลัก (เควสแต่ละอันรอยุคที่เหมาะสม)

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

### ภาคเสริม: ล่าบอส และคลังอาวุธ (v0.5.0)

- **ล่าบอส**: มอนสเตอร์ Born in Chaos, บอส 4 ตัวของ Bosses of Mass Destruction, ดันเจี้ยนบอสของ L_Ender's Cataclysm (Ignis, Harbinger, Leviathan, Scylla ฯลฯ) และ Dark Doppelganger แต่ละเควสรอระดับ Town Hall หรือยุคที่เหมาะสม
- **คลังอาวุธ เวท และผู้ช่วย**: เมด Touhou Little Maid (และเมดร่ายเวท), อาวุธและเกราะ Epic Knights / Simply Swords, ปืนสตีมพังก์ Create: Gunsmithing, สัตว์หุ่นยนต์ Create: Bionics และส่วนเสริม Iron's Spells (Hazen 'n Stuff, Cataclysm: Spellbooks, Magic From The East)
- การต่อสู้ใช้ **Better Combat** (ท่าโจมตีคอมโบ) พร้อมแพ็กเข้ากันได้สำหรับ Epic Knights, Cataclysm และ Cataclysm: Spellbooks

## เส้นทางเควส: 8 ยุคของอาณาจักร + ภาคเสริม 3 บท (FTB Quests, 128 เควส)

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
