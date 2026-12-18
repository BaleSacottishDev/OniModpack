# Test script: Onitensei Empires 0.14.0-kingdoms.44

ทดสอบ build `Onitensei-Empires-0.14.0-kingdoms.44.mrpack` (pre-release จาก dev/sacottish)
ในตัวมี: Kingdoms add-on ถึง kingdoms.40 (ทดสอบแล้วในเธรด Kingdoms) + มอดใหม่ 24 ตัว + อัปเดตย่อย 13 ตัว + แก้ 2 จุด (Neo Origins, แท็ก whisper_staff)

ใช้เวลาประมาณ 45-60 นาที ทำตามลำดับ ทุกข้อมีช่อง ✅ / ❌ ถ้า ❌ ให้ถ่ายรูปหรือส่ง `logs/latest.log` มา

---

## 0. เตรียม (5 นาที)

1. Prism Launcher → Add Instance → Import → เลือก `Onitensei-Empires-0.14.0-kingdoms.44.mrpack`
2. RAM 8 GB, Java 21
3. เปิดเกม → Singleplayer → Create New World: Creative, Allow Commands ON
4. ⬜ เข้าโลกได้ ไม่ crash
5. ⬜ ตอนเข้าโลก **ไม่มี** ข้อความแดง "KubeJS errors found" ในแชท (ข้อนี้ตรวจจุดแก้แท็ก whisper_staff)
6. ⬜ กด F3 ดู FPS ยืนนิ่ง ๆ ไม่ต่ำกว่าเดิมชัด ๆ (Entity Culling 1.12.3)

## 1. จุดที่แก้ใน build นี้ (5 นาที)

| # | ทำ | คาดหวัง | ผล |
|---|---|---|---|
| F1 | ทอยลูกเต๋า Origin/Class ตอนเข้าโลกครั้งแรก (หรือ `/origin` เลือกเผ่า) | ลูกเต๋าหมุนได้ เลือกเผ่าได้ ไม่ crash (Neo Origins คงไว้ 2.2.44 ให้เข้ากับลูกเต๋า) | ⬜ |
| F2 | กด Z / X / C / Y (สกิลเผ่า) | สกิลทำงานเหมือนเดิม | ⬜ |
| F3 | `/give @s darkermagic:whisper_staff` | ได้ไม้เท้า Whisper Staff ถือได้ มีโมเดล | ⬜ |

## 2. อาวุธใหม่ (10 นาที)

| # | ทำ | คาดหวัง | ผล |
|---|---|---|---|
| W1 | `/give @s celestisynth:crescentia` แล้ว `/give @s celestisynth:breezebreaker` | ได้อาวุธ Celestisynth | ⬜ |
| W2 | `/summon minecraft:zombie ~ ~ ~5` ตีด้วยคลิกซ้าย แล้วลองคลิกขวา / Shift+คลิกขวา | ท่าพิเศษเล่นได้ ไม่ค้าง ไม่ชนท่าของ Better Combat จนตัวละครบิด | ⬜ |
| W3 | `/give @s simplymore:iron_great_katana` และ `simplymore:diamond_khopesh` (ของ adamantite ต้องมี Mythic Metals ซึ่งแพ็กไม่มี) | ได้อาวุธ Simply More ตีได้ | ⬜ |
| W4 | วางเมาส์บนอาวุธ Simply More | tooltip ของ Simply Tooltips ขึ้น อ่านได้ | ⬜ |
| W5 | `/give @s magistuarmoryaddon:avant_chestplate` หรือ JEI ค้น `@Epic Knights: Addon` (JEI ค้นตามชื่อมอด ไม่ใช่ mod id) | ใส่ได้ โมเดลแสดง (Epic Knights Addon) | ⬜ |

## 3. เวท Iron's Spells (10 นาที)

| # | ทำ | คาดหวัง | ผล |
|---|---|---|---|
| M1 | `/give @s irons_jewelry:jewelcrafting_station` วางแล้วคลิกขวา | เปิดหน้าทำเครื่องประดับได้ | ⬜ |
| M2 | JEI ค้น `@irons_jewelry` หยิบแหวน (ring) ใส่ช่อง Curios (เปิดกระเป๋าแล้วกดไอคอน Curios) | ใส่ได้ | ⬜ |
| M3 | JEI ค้น `@apprenticecodex` หยิบ `apprentice_desk` วางและคลิกขวา, หยิบเสื้อ `apprentice_mage_torso` ใส่ | ใช้ได้ ไม่ crash | ⬜ |
| M4 | `/give @s darkermagic:volume_of_the_deep` วางเมาส์บนเล่ม (กด Shift) ดูรายชื่อเวท แล้วใส่ช่อง Spellbook ใน Curios กด V เปิดวงล้อเวท | มีเวทอัญเชิญ Sculk (Warden, Shattered, Centipede, Snapper) | ⬜ |
| M5 | (ถ้าสะดวก) เป็นแวมไพร์ด้วย `/vampirism level vampirism:vampire 5` (ต้องมี `vampirism:` นำหน้า) แล้วร่ายเวทสาย Blood | ใช้เลือดลดคูลดาวน์ได้ (Vampirism ISS compat) | ⬜ |

## 4. บอส Cataclysm (10 นาที)

| # | ทำ | คาดหวัง | ผล |
|---|---|---|---|
| B1 | `/give @s cataclysm:altar_of_fire` กับ `cataclysm:burning_ashes` วางแท่นบนพื้นโล่ง คลิกขวาด้วย Burning Ashes (cutscene ไม่เล่นกับ `/summon` เพราะมอดผูกกับแท่น/ป้ายหลุมศพ) | มีฉากเปิดตัว Ignis (Cinematic Cataclysm) | ⬜ |
| B2 | ดูหลอดเลือดบอสด้านบนจอ | หลอดเลือดแบบใหม่ (Enhanced Boss Bars) | ⬜ |
| B3 | คลิกขวาแท่น Altar of Fire (หรือ Altar of Abyss / Cursed Tombstone) ก่อนใส่ของ | เปิดหน้าข้อมูลบอส มีประวัติ ของรางวัล ของที่ต้องใช้ แล้วกดยืนยัน (Cataclysmic Boss UI) | ⬜ |
| B4 | `/kill @e[type=cataclysm:ignis]` | - | |
| B5 | JEI ค้น `@lendersdelight` หยิบอาหาร 1-2 อย่าง กิน | กินได้ | ⬜ |
| B6 | กด **Alt+9** | เปิดหน้าสถิติผู้เล่นของ Cataclysm Delight | ⬜ |
| B7 | กด **G** | ยังเป็น dodge roll เหมือนเดิม (ไม่เปิดหน้าสถิติ) | ⬜ |
| B8 | JEI ค้น `@mowzies_cataclysm` | มีไอเท็ม eye 4 แบบ ไม่ error | ⬜ |

## 5. UI และ tooltip (5 นาที)

| # | ทำ | คาดหวัง | ผล |
|---|---|---|---|
| U1 | วางเมาส์บนของ rare/epic (เช่นอาวุธ Celestisynth หรือของ Apotheosis) | กรอบ tooltip สวยตามความหายาก (Legendary Tooltips) ไม่ซ้อนกับ tooltip อื่นจนอ่านไม่ออก | ⬜ |
| U2 | JEI ค้นเอฟเฟกต์ เช่น "Regeneration" แล้วกด U | มีหน้าอธิบายเอฟเฟกต์ (JEED) | ⬜ |
| U3 | เปิดหน้าเควส FTB Quests | มีอนิเมชันตอนเปิด/เลื่อน (Certain Questing Additions) และหน้าตายังเข้ากับธีม | ⬜ |
| U4 | กด F5 เข้ามุมกล้องบุคคลที่สาม แล้วกด O (ถ้าโปรไฟล์เดิมไม่ได้รับปุ่มของแพ็ก) หรือ Alt+O สลับไหล่ เช็กใน Options > Controls > Shoulder Surfing | กล้องอยู่เหนือไหล่และสลับซ้ายขวาได้ | ⬜ |

## 6. Gateways to Eternity (5 นาที)

| # | ทำ | คาดหวัง | ผล |
|---|---|---|---|
| G1 | เปิด Creative tab ของ Gateways หยิบ Gate Pearl แบบใดก็ได้ | ได้ไข่มุก | ⬜ |
| G2 | คลิกขวาที่พื้นโล่ง | ประตูเปิด มอนสเตอร์ออกเป็นคลื่น ฆ่าครบแล้วได้รางวัล | ⬜ |

## 7. Create / Aeronautics (10 นาที)

| # | ทำ | คาดหวัง | ผล |
|---|---|---|---|
| C1 | `/give @s linearbearing:linear_bearing` ต่อเข้ากับยาน Aeronautics ง่าย ๆ หมุนแกน | ส่วนที่ติดแบริ่งเลื่อนเป็นเส้นตรง | ⬜ |
| C2 | `/give @s sablefloaters:wooden_floater` ติดใต้ยาน ปล่อยลงน้ำ | ยานลอย | ⬜ |
| C3 | ทำรถไฟ Create สั้น ๆ เปลี่ยนแบบโบกี้ (เมนูเลือกโบกี้แบบ Steam 'n' Rails) | มีโบกี้แบบใหม่ของ Blocks & Bogies วิ่งได้ | ⬜ |
| C4 | วาง Deployer + Extra Gauges ใช้งานตามปกติ | ไม่ crash (Deployer 1.2.0, Extra Gauges 2.3.0) | ⬜ |

## 8. มอดอื่นที่อัปเดต (สังเกตระหว่างเล่น)

- ⬜ Guard Villagers: `/summon guardvillagers:guard` เดินและตีได้
- ⬜ Friends & Foes: `/summon friendsandfoes:copper_golem` ไม่ crash
- ⬜ Not Enough Animations: ท่าถือแผนที่/กินอาหารในมุมบุคคลที่สามปกติ
- ⬜ Echo Warrior: เจอ/summon ได้ตามปกติ (ถ้ารู้จักมอดนี้)

## 9. Kingdoms (สั้น ๆ เพราะทดสอบแล้วในเธรด Kingdoms)

- ⬜ กด `\` เปิดหน้าบริหารอาณาจักร และ `;` เปิดหน้ากองทัพได้
- ⬜ กระดานประกาศในเมืองแสดงราคาตลาดตามฤดูกาล (kingdoms.40)

## 10. ปิดเกม

- ⬜ Save and Quit ได้ไม่ค้าง แล้วเข้าโลกเดิมซ้ำได้

---

ส่งผลกลับมาแบบนี้ก็พอ: `ผ่าน: 0-10 ทั้งหมด ยกเว้น W2 ท่าค้าง, B3 หาไม่เจอ` พร้อมรูปหรือ log ของข้อที่ไม่ผ่าน

## ผลรอบ kingdoms.43 (2026-12-18, Sacottish, CurseForge app)

- ผ่าน: 0.1-0.6, F1-F3, W1-W2, M1-M3, B2, B4-B8, U1-U3, G1-G2
- W3/W4: สคริปต์ผิด ใช้ id ของ adamantite ซึ่งต้องมี Mythic Metals แก้เป็น iron/diamond แล้ว
- W5: สคริปต์ผิด JEI `@` ค้นตามชื่อมอด แก้แล้ว (มอดโหลดปกติตาม log)
- M4: เพิ่มวิธีดูเวทแล้ว
- M5: สคริปต์ผิด ชื่อฝ่ายต้องเป็น `vampirism:vampire` พอพิมพ์ผิด Vampirism ส่งข้อความ error ที่ส่งผ่านเน็ตไม่ได้ เลยเด้งออกจากเซฟ (บั๊กของ Vampirism 1.10.13 ไม่ใช่มอดชุดนี้)
- B1/B3: สคริปต์ผิด สองมอดนี้ทำงานผ่านแท่นเรียกบอส ไม่ใช่ `/summon` แก้แล้ว
- U4: ปุ่ม default ของแพ็กใช้กับโปรไฟล์ใหม่เท่านั้น เพิ่มวิธีเช็กแล้ว
- C1-C3: ยังไม่ทดสอบ
- เจอจาก log: `dragonfall_coins.js#192` เรียก `level.players()` ไม่ได้ ทำให้ไม่จ่ายเหรียญบอส (บั๊กเดิมตั้งแต่ 2026-12-07 ไม่เกี่ยวกับมอดชุดนี้)
- เจอจาก log: Elytra Slot 9.0.2 กับ Deeper and Darker 1.4.1 ใช้บูสต์ Soul Elytra ในช่อง elytra ไม่ได้ (บั๊กเดิม ใส่ช่องเกราะอกใช้ได้)
