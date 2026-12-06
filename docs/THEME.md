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

- **ล่าบอส**: มอนสเตอร์ Born in Chaos, บอส 4 ตัวของ Bosses of Mass Destruction, ดันเจี้ยนบอสของ L_Ender's Cataclysm (Ignis, Harbinger, Leviathan, Scylla ฯลฯ) และ Dark Doppelganger (ตั้งแต่ v0.8.0 ย้ายเข้าเส้นทางหลักแล้ว)
- **คลังอาวุธ เวท และผู้ช่วย**: เมด Touhou Little Maid , อาวุธและเกราะ Epic Knights / Simply Swords, ปืนสตีมพังก์ Create: Gunsmithing, สัตว์หุ่นยนต์ Create: Bionics และส่วนเสริม Iron's Spells (Hazen 'n Stuff, Cataclysm: Spellbooks, Magic From The East)
- การต่อสู้ใช้ **Better Combat** (ท่าโจมตีคอมโบ) พร้อมแพ็กเข้ากันได้สำหรับ Epic Knights, Cataclysm และ Cataclysm: Spellbooks

## เส้นทางเควส (v0.8.0): ผจญภัยเป็นหลัก + อาณาจักรเป็นเควสเสริม (FTB Quests, 168 เควส)

**เส้นทางหลัก = 6 องก์ผจญภัยและปราบบอส** แต่ละองก์เปิดเมื่อจบเควสหกเหลี่ยมขององก์ก่อน

| องก์ | ธีม | บอส/เป้าหมายหลัก |
|---|---|---|
| 1. The Wanderer | เลือกเผ่า, เข้ากิลด์นักล่า, Explorer's Compass, ดันเจี้ยนแรก | Supreme Bonescaller, Mutant Zombie, Ferrous Wroughtnaut |
| 2. Beasts of the Wild | รังบอสบนโลกปกติ, ไดโนเสาร์ | Umvuthi, Frostmaw, Skor the Yeti, Sirok the Sandworm, Kraken, Captain Cornelia, Night Lich |
| 3. The Deep Below | เมืองคนแคระ (Dwarf's Tyranny), Undergarden, Deep Dark, Otherside | Skeleton Dwarf King, Forgotten Guardian, Warden, Stalker, Void Blossom, Maledictus |
| 4. Fire and Sky | Aether และ Nether | Slider, Valkyrie Queen, Sun Spirit, Eye of the Storm, Ignis, Helvar, Ashlord, Wither |
| 5. The Dragon Hunt | Ice and Fire | มังกร 3 ธาตุ → Dragonforge → Dragonsteel |
| 6. The End of Days | บอสสุดท้าย | Harbinger, Leviathan, Scylla, Ender Dragon, Ender Guardian, Lord Pumpkinhead, Dark Doppelganger |

**เควสเสริม (ไม่บังคับ)**
- **Kingdom 1–7**: สายสร้างอาณาจักรเดิม (MineColonies → Create → ทองเหลือง/เวท → รถไฟ → เรือเหาะ → ไฟฟ้า → อวกาศ) ยังต่อกันเป็นสายของตัวเอง เปิดได้ตั้งแต่จบเควสแรก
- **Races and Factions** และ **Armory, Magic and Companions**: ตอนนี้ปลดล็อกตามองก์ผจญภัยแทนระดับ Town Hall

ID ของเควสเดิมยังเหมือนเดิม ความคืบหน้าในเซฟเก่าจึงไม่หาย

แก้เควสได้ 2 ทาง: แก้ `tools/gen_quests.py` แล้วรันใหม่ หรือแก้ในเกมด้วยโหมด editor ของ FTB Quests
(ถ้าแก้ในเกมแล้ว ให้ copy `config/ftbquests/quests` กลับมาที่ `pack/config/ftbquests/quests` และอย่ารัน gen_quests.py ทับ)

## ไอเดียต่อยอด (ยังไม่ได้ทำ)

- เควสบางอันของ Aeronautics ใช้ checkmark เพราะยังไม่ได้ยืนยันชื่อไอเท็มของ Aeronautics/Sable; ถ้าทดสอบในเกมแล้วเปลี่ยนเป็น item task ได้
- โครงสร้าง MineColonies สไตล์ steampunk (style pack) และ loading screen/เมนูธีมมังกร
