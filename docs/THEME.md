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
| **เผ่าของผู้เล่น** (มนุษย์, เอลฟ์, คนแคระ, ร่างสัตว์ ฯลฯ) + สายอาชีพ | Neo Origins | เลือกตอนเข้าเกมครั้งแรก แต่ละเผ่ามีพลังและจุดอ่อน เผ่า Vampire ไม่มีพลังพื้นฐานของ Neo Origins (มีแค่โบนัส Evolution จากการฆ่าม็อบ: ขั้น 1 ตี +3 วิ่ง +20%, ขั้น 3 ตี +4 กันไฟถาวร) เลือกแล้ว (เลือกเองหรือทอยลูกเต๋าได้) จะกลายเป็นแวมไพร์ของ Vampirism เลเวล 1 ทันที (`kubejs/data/neoorigins/origins/origins/vampire.json`, `kubejs/server_scripts/dragonfall_vampire_origin.js`) |
| **ทนร้อน/หนาวตามเผ่า** | Neo Origins + Survive | ทุกเผ่ายกเว้นมนุษย์ทนร้อน/หนาวในระบบอุณหภูมิของ Survive ไม่เท่ากัน (มนุษย์ใช้ค่าปกติ ทนได้ ±2°C) เช่น Frostborn ทนหนาว 7 / ร้อน 1, Blazeling/Strider ทนร้อน 7 / หนาว 1, Dwarf ทนร้อน 4 / หนาว 3, Golem ทนร้อน 1 / หนาว 4 แวมไพร์ไม่โดนอุณหภูมิเลย ตารางค่าอยู่ใน `kubejs/server_scripts/dragonfall_origin_temperature.js` แก้ได้ทีละแถว ทุกเผ่าทอยลูกเต๋าได้ รวมมังกร 3 เผ่าที่ Neo Origins ห้ามสุ่มไว้ (`kubejs/data/neoorigins/origins/origin_layers/origin.json`) |
| **แวมไพร์และนักล่าแวมไพร์** | Vampirism | แวมไพร์ทุกตัวเป็นของ Vampirism: เลือกเผ่า Vampire ตั้งแต่เกิด หรือโดนแวมไพร์กัด/ฉีด Sanguinare ทีหลัง ส่วนนักล่าเลือกเผ่า **Vampire Hunter** (มนุษย์ที่เป็นนักล่า Vampirism เลเวล 1 ตั้งแต่เกิด ทนร้อน/หนาวแบบมนุษย์) หรือสาบานตนกับ Hunter Trainer ทีหลัง มีเลเวล สกิล และแพ้แดด แพ็คตั้งให้แวมไพร์ไม่หิวน้ำ ไม่สนอุณหภูมิ และ stamina เต็มเสมอ (มอด Survive) บทเควสเสริม **สายเลือดราตรี** แยกสายแวมไพร์กับสายนักล่า เลือกได้สายเดียว |
| **ชาวอาณาจักร** | MineColonies | ประชาชน คนงาน ทหารของคุณ; ถูกโจรสลัด/บาร์บาเรียน/นอร์สแมน/อเมซอนบุกตามวัฒนธรรมของ MineColonies |
| **กองทัพอาณาจักร** | Villager Recruits | จ้างทหาร จัดทัพ ยึดดินแดน (เหมาะกับเล่นหลายคนแบบแข่งอาณาจักร) ทัพลาดตระเวนยังเกิดตามปกติ แต่ปิดคาราวานไว้เพราะบั๊กของมอดทำเกมล่ม (`kubejs/server_scripts/dragonfall_recruits_patrols.js`) |
| **หมู่บ้านพันธมิตร** | Guard Villagers | หมู่บ้านทั่วไปมียามคุ้มกัน |
| **โคบอลด์** (พ่อค้าใต้พิภพ) | Kobolds | เผ่าค้าขายใต้ดิน ชอบ Amethyst |
| **เผ่า Umvuthana** (สะวันนา) | Mowzie's Mobs | เผ่าหน้ากากดุดัน หัวหน้า Umvuthi เป็นบอส |
| **จักรวรรดิอิลเลเจอร์** | Illager Invasion | ศัตรูหลักบนแผ่นดิน มีนักเวทหลายสาย บอส Invoker |
| **มังกรสามธาตุ** | Ice and Fire CE | เจ้าแห่งท้องฟ้า แหล่ง Dragonsteel |
| **อาณาจักร NPC 4 แห่ง** (ทดสอบ, v0.14.0-kingdoms) | Dragonfall Kingdoms (มอดของแพ็ก) + MineColonies + Recruits | ดูหัวข้อ "อาณาจักร NPC" ด้านล่าง |

ทั้งหมดนี้อยู่ในบทเควส **ภาคเสริม: เผ่าและฝ่ายต่าง ๆ** ซึ่งเปิดไปพร้อมกับยุคหลัก (เควสแต่ละอันรอยุคที่เหมาะสม)

## อาณาจักร NPC (Addon ทดสอบ v0.14.0-kingdoms, PLAN-20261211-03 เฟส 1)

มอดของแพ็ก `compat/dragonfall-kingdoms` สร้างอาณาจักร NPC 4 แห่งจากสิ่งปลูกสร้างของ MineColonies (ไม่ใช่ colony จริง) ชื่อทั้งหมดเป็นชื่อชั่วคราว

| อาณาจักร | สไตล์ตึก | ระยะจากจุดเกิด | ท่าที | หมายเหตุ |
|---|---|---|---|---|
| ราชอาณาจักรอัลเดรีย (มนุษย์) | medievaloak | 800-1,000 | มิตร | มนุษย์และนักล่าแวมไพร์ได้ชื่อเสียงเริ่มต้นสูง แวมไพร์ต่ำ |
| สหพันธ์ช่างคนแคระแห่งยอดเขาเหล็ก | truedwarven | 1,800-2,200 | กลาง | ชอบภูเขา เผ่าคนแคระได้ชื่อเสียงเริ่มต้นสูง |
| ราชวงศ์ราตรี (แวมไพร์) | medievaldarkoak | 3,300-3,700 | ศัตรู แต่เข้าร่วมได้ | แวมไพร์เริ่มเป็นคนแปลกหน้า เข้าเป็นพลเมืองได้ นักล่าเป็นศัตรู |
| ชนเผ่าอิลเลเจอร์แห่งป่าหมอก | nordic | 2,500-3,500 | ภัยคุกคามร่วม | ไม่รับพลเมือง ทหารเป็นอิลเลเจอร์ (Illager Invasion) |

- ทิศสุ่มตาม seed แต่ละเมืองห่างกันอย่างน้อย 1,500 บล็อก โลกใหม่วางให้อัตโนมัติ โลกเดิมแอดมินสั่ง `/kingdoms place`
- ดินแดน 3 ชั้น: ใจกลาง (รัศมี ~100 ห้ามสร้าง/ทุบ กันระเบิด), เขตปกครอง (~250), ชายแดน (+200) ห้ามวาง Town Hall ของ MineColonies ในดินแดน ตั้งที่ชายแดนได้แต่ชื่อเสียงลด
- NPC จริงไม่เกิน ~30 ตัวต่อเมือง (ชาวเมืองใช้หน้าตาพลเมือง MineColonies, ทหารเป็น Recruits) ส่วนประชากรและกองทัพเป็นตัวเลขหลักร้อยถึงพันที่โตขึ้นทุกวันในเกม
- สถานะ: ศัตรู / คนแปลกหน้า / พลเมือง / ขุนนาง / ผู้ปกครอง ชื่อเสียงเริ่มต้นขึ้นกับเผ่า (Neo Origins) และฝ่าย Vampirism ฆ่าหรือทำร้ายชาวเมืองชื่อเสียงลด ค้าขายชื่อเสียงขึ้น ชื่อเสียงถึง 50 สาบานเป็นพลเมืองได้ด้วย `/kingdoms join`
- พ่อค้าซื้อขายด้วยเหรียญ Numismatics ราคาตามสถานะ (ศัตรูไม่ค้าด้วย ทหารไล่โจมตี)
- มังกร Ice and Fire ที่เชื่องแล้วไม่ทำดาเมจโดยตรงกับเจ้าของ ทีม/faction ของเจ้าของ และสัตว์เลี้ยงหรือทหาร Recruits ของเจ้าของ (ไฟที่ติดค้างบนพื้นยังโดนได้)
- Illager Siege Weapons: ปรับให้อาวุธล้อมเมืองทั้ง 6 แบบเกิดจากชุดเดียว ราว 1 แห่งต่อ 1,500 บล็อก (`kubejs/data/illager_siege_weapons/worldgen/structure_set/`)
- คู่มือแอดมิน (คำสั่ง, config): `docs/KINGDOMS.md`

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

### ภาคเสริม: สายเลือดราตรี (v0.10.8)

- แวมไพร์ทุกตัวเป็นของ **Vampirism** เผ่า Vampire ของ Neo Origins ถูกเปลี่ยนให้ไม่มีพลังของตัวเอง (เดิมสองระบบซ้อนกัน: แวมไพร์จากเผ่าไม่ถูก Vampirism นับ และโดนแดดเผาสองชั้น) เลือกเผ่านี้แล้วจะเป็นแวมไพร์ Vampirism เลเวล 1 ทันที ถ้าเป็นนักล่าอยู่จะเลือกไม่ได้ (ได้ Orb คืน) เปลี่ยนไปเผ่าอื่นด้วย Orb จะกลับเป็นคน ถ้ารักษาหายด้วยวิธีของ Vampirism ป้ายเผ่ายังเป็น Vampire (เผ่าคือ "เกิดมาเป็น")
- บท **Side Chapter: Bloodline of the Night** อยู่ในกลุ่ม "Races, Armory and Magic" เปิดหลังเควสเลือกเผ่า เลือกได้สายเดียว
  - **สายแวมไพร์**: เลือกเผ่า Vampire หรือรับคำสาป Sanguinare → ขวดเลือด / โลง → เขี้ยวแวมไพร์ → Altar of Inspiration → Altar of Infusion → ปราบ Vampire Baron → เป็น Lord
  - **สายนักล่า**: สาบานตนเป็น Hunter → กระเทียม / Hunter Table → หลักไม้ / หน้าไม้ → ล่าแวมไพร์ 10 ตัว → ปราบ Vampire Baron → Master Hunter

## เส้นทางเควส (v0.8.0): ผจญภัยเป็นหลัก + อาณาจักรเป็นเควสเสริม (FTB Quests, 168 เควส)

**เส้นทางหลัก = 5 องก์ผจญภัยและปราบบอส** แต่ละองก์เปิดเมื่อจบเควสหกเหลี่ยมขององก์ก่อน

ตั้งแต่ v0.16.0 แต่ละองก์เป็นเส้นเดียว: บอสเรียงตามลำดับ ตัวถัดไปเปิดเมื่อปราบตัวก่อนหน้า (ลำดับอยู่ใน `tools/quest_linear.py`) บอสเสริมเป็นเควสข้างไม่บังคับ สมุดเควสแบ่งหัวกลุ่ม ต้นเกม (องก์ 1-2) / กลางเกม (องก์ 3-4) / เลทเกม (องก์ 5 + ล่ามังกร) การล่ามังกรเป็นบทไม่บังคับที่เปิดตั้งแต่เริ่มเกม และ End เปิดหลังจบองก์ 4

| องก์ | ธีม | บอส/เป้าหมายหลัก |
|---|---|---|
| 1. The Wanderer | เลือกเผ่า, เข้ากิลด์นักล่า, Explorer's Compass, ดันเจี้ยนแรก | Supreme Bonescaller, Mutant Zombie, Ferrous Wroughtnaut |
| 2. Beasts of the Wild | รังบอสบนโลกปกติ, ไดโนเสาร์ | Umvuthi, Frostmaw, Skor the Yeti, Sirok the Sandworm, Kraken, Captain Cornelia, Night Lich |
| 3. The Deep Below | เมืองคนแคระ (Dwarf's Tyranny), Undergarden, Deep Dark, Otherside | Skeleton Dwarf King, Forgotten Guardian, Warden, Stalker, Void Blossom, Maledictus |
| 4. Fire and Sky | Aether และ Nether | Slider, Valkyrie Queen, Sun Spirit, Eye of the Storm, Ignis, Helvar, Ashlord, Wither |
| (ไม่บังคับ) The Dragon Hunt | Ice and Fire | มังกร 3 ธาตุ → Dragonforge → Dragonsteel |
| 5. The End of Days | บอสสุดท้าย | Lord Pumpkinhead, Dark Doppelganger, Harbinger, Leviathan, Scylla, Maledictus, Ender Dragon, Ender Guardian |

**เควสเสริม (ไม่บังคับ)**
- **สายสร้าง (v0.17.0)**: 7 บท บทละระบบ แบบกลุ่ม Tech ของ Ascendra: อาณาจักร 2 บท (MineColonies สร้างเมือง, กองทัพและการปกครอง) และเทคโนโลยี 5 บท (Create พื้นฐาน, ทองเหลือง/ไอน้ำ/รถไฟ, เรือเหาะ, ไฟฟ้าและน้ำมัน, อวกาศ) ทุกบทเปิดตั้งแต่เริ่มเกมและไม่ล็อกกัน จะสร้างเมืองอย่างเดียวหรือโรงงานอย่างเดียวก็ได้ (โครงอยู่ใน `tools/quest_building.py`)
- **Races and Factions** และ **Armory, Magic and Companions**: ตอนนี้ปลดล็อกตามองก์ผจญภัยแทนระดับ Town Hall

ID ของเควสเดิมยังเหมือนเดิม ความคืบหน้าในเซฟเก่าจึงไม่หาย

แก้เควสได้ 2 ทาง: แก้ `tools/gen_quests.py` แล้วรันใหม่ หรือแก้ในเกมด้วยโหมด editor ของ FTB Quests
(ถ้าแก้ในเกมแล้ว ให้ copy `config/ftbquests/quests` กลับมาที่ `pack/config/ftbquests/quests` และอย่ารัน gen_quests.py ทับ)

## ไอเดียต่อยอด (ยังไม่ได้ทำ)

- เควสบางอันของ Aeronautics ใช้ checkmark เพราะยังไม่ได้ยืนยันชื่อไอเท็มของ Aeronautics/Sable; ถ้าทดสอบในเกมแล้วเปลี่ยนเป็น item task ได้
- โครงสร้าง MineColonies สไตล์ steampunk (style pack) และ loading screen/เมนูธีมมังกร

## ระบบเควสแบบ Ascendra (v0.10.0)

ได้แรงบันดาลใจจากมอดแพ็ค Ascendra: ทำเควสแล้วได้ของ มีเงิน มีสายอาชีพ และโลกค่อย ๆ เปิดตามเนื้อเรื่อง

- **Blessing (พร)** (v0.12.0, องก์ 1 ต่อจากเลือกเผ่า): หลังเลือกเผ่าและ Class แล้ว Neo Origins ถามชั้นที่ 3 คือ Blessing 10 แบบ: Blade, Bulwark, Hunt, Shadow, Arcana, Light, Command, Forge, Harvest, Fortune เลือกเองต่อคน (ไม่ผูกทีม) ได้ของเริ่มเกมและต้นไม้สกิลของพรนั้น (Pufferfish's Skills, ต้นละ 2–3 สายย่อย) ทุก Class เลือกพรไหนก็ได้ แต่ถ้า Class (หรือเผ่าสายเวท สำหรับ Arcana) ตรงกับพร จะได้ Sigil ที่เปิดสกิล Mastery ปลายแต่ละสาย เปลี่ยนพรด้วย Orb of Origin ได้ แต่ต้นไม้เดิมรีเซ็ต ข้อมูลทั้งหมดสร้างจาก `tools/gen_blessings.py` ส่วนการปลด/ล็อกต้นไม้อยู่ใน `kubejs/server_scripts/dragonfall_blessings.js` (Default Skill Trees ที่มี Combat/Mining ถูกเอาออก)
- **เหรียญ** (Create: Numismatics): ทุกเควสให้เหรียญ (XP → Bevel, เลเวล → Cog, จบองก์ → Crown) บอสเนื้อเรื่องหลักจ่าย Cog/Crown ให้ผู้เล่นในระยะ 48 บล็อก มอนทั่วไปมีโอกาส 15% ดรอป Spur แลกเหรียญขึ้นลงได้ในโต๊ะคราฟต์ (`dragonfall_coins.js`)
- **กระดานค่าหัว** (Bounty Board) เควสล่ามอน/ส่งของ ทำซ้ำได้ ได้เหรียญ ค่าหัวใหม่ปลดล็อกตามองก์
- **ตลาด** (Market) เอาเหรียญแลกของ (ทำซ้ำได้): อาหาร, เข็มทิศ, Waystone, Upgrade Orb, Orb of Origin, Totem ฯลฯ
- **แต้มสกิล** (Pufferfish's Skills): ต้นไม้ของพรได้ XP จากการเล่นตามพร (ฆ่าประชิด, ยิง, เวท, ฮีล, ขุดแร่, ทำอาหาร ฯลฯ) 1 แต้มต่อเลเวล เพดาน 25 เลเวล และเควสต์ให้แต้มเพิ่มในต้นของพรตัวเอง: รับพร +1, บอสหลัก (รางวัลเลเวล 10+) +1, จบองก์ +3, จบยุคอาณาจักร +1 (`function dragonfall:blessing_point_<n>`)
- **ล็อกมิติ** (`dragonfall_dimension_lock.js`): Undergarden/Otherside เปิดหลังจบองก์ 2, Nether/Aether หลังจบองก์ 3, อวกาศ (Creating Space) หลังจบองก์ 4, The End หลังจบองก์ 5 เช็กจากความคืบหน้าเควสของทีมโดยตรง (เซฟเก่าที่ผ่านองก์ไปแล้วเข้าได้เลย) ผู้เล่น creative ไม่โดนล็อก
- ย้าย Wildfire (อยู่ใน Nether) ไปองก์ 4 และ Obsidilith (อยู่ใน The End) ไปองก์ 6; Void Blossom ไม่ต้องรอ Obsidilith แล้ว
- หมวดในสมุดเควส: เนื้อเรื่องหลักอยู่บนสุด ส่วนเสริมแยกเป็นกลุ่ม "Bounties and Market", "Races, Armory and Magic", "Kingdom (Optional)"
- รางวัลใหม่ต่อท้ายรางวัลเดิมเสมอ ID เดิมไม่เปลี่ยน เซฟเก่ากดรับเหรียญ/แต้มสกิลย้อนหลังของเควสที่ทำไปแล้วได้
