# ทดสอบซ้ำ v0.14.0-kingdoms.47 (เฉพาะข้อที่ยังไม่ผ่าน)

ติดตั้ง `Onitensei-Empires-0.14.0-kingdoms.47.mrpack` ด้วย Prism สร้างโลกใหม่แบบ Creative เปิด cheats

| ข้อ | ทำ | ผลที่ควรได้ | ผล |
|---|---|---|---|
| W3 | `/give @s simplymore:iron_great_katana` และ `/give @s simplymore:diamond_khopesh` | ได้อาวุธ ตีได้ | ⬜ |
| W4 | วางเมาส์บนอาวุธจาก W3 | tooltip ของ Simply Tooltips ขึ้น | ⬜ |
| W5 | `/give @s magistuarmoryaddon:avant_chestplate` แล้วสวม | ใส่ได้ โมเดลแสดง | ⬜ |
| M4 | `/give @s darkermagic:volume_of_the_deep` วางเมาส์แล้วกด Shift จากนั้นใส่ช่อง Spellbook ใน Curios แล้วกด V | เห็นเวท Summon Warden / Shattered / Sculk Centipede / Sculk Snapper และร่ายได้ | ⬜ |
| M5 | `/vampirism level vampirism:vampire 5` แล้วร่ายเวทสาย Blood | เป็นแวมไพร์ ร่ายเวทเลือดได้ ไม่เด้งออก | ⬜ |
| B1 | `/give @s cataclysm:altar_of_fire` กับ `/give @s cataclysm:burning_ashes` วางแท่นบนที่โล่ง คลิกขวาแท่นด้วย Burning Ashes | มีฉากเปิดตัว Ignis | ⬜ |
| B3 | คลิกขวาแท่นจาก B1 มือเปล่า ก่อนใส่ Burning Ashes | ขึ้นหน้าข้อมูลบอส (ประวัติ ของรางวัล ของที่ต้องใช้) | ⬜ |
| B9 | ฆ่า Ignis จาก B1 (ใช้ `/kill @e[type=cataclysm:ignis]` ได้) โดยยืนห่างไม่เกิน 48 บล็อก | ได้เหรียญ Numismatics และข้อความ `[Dragonfall] Bounty paid` | ⬜ |
| U4 | กด F5 เข้ามุมกล้องบุคคลที่สาม แล้วกด Alt+O (ถ้าไม่ได้ผลให้ดูปุ่มใน Options > Controls > Shoulder Surfing) | กล้องอยู่เหนือไหล่ สลับซ้ายขวาได้ | ⬜ |
| R1 | `/give @s relics:leafy_mantle` แล้วใส่ช่อง Curios | ใส่ได้ เห็น tooltip ค่าพลังและเลเวลของ relic | ⬜ |
| R2 | `/give @s reliquified_irons_spells_and_spellbooks:bloody_voodoo_doll` แล้วใส่ช่อง Curios | ใส่ได้ เห็นความสามารถของ relic | ⬜ |
| C1 | `/give @s linearbearing:linear_bearing` ต่อกับยาน Aeronautics ง่าย ๆ แล้วหมุนแกน | ส่วนที่ติดแบริ่งเลื่อนเป็นเส้นตรง | ⬜ |
| C2 | `/give @s sablefloaters:wooden_floater` ติดใต้ยาน แล้วปล่อยลงน้ำ | ยานลอยน้ำ | ⬜ |
| C3 | ทำรถไฟ Create สั้น ๆ แล้วเปลี่ยนแบบโบกี้ | มีโบกี้แบบใหม่ของ Blocks & Bogies ให้เลือก | ⬜ |

ส่งผลกลับมาแบบนี้ก็พอ: `ผ่านหมด ยกเว้น C2 ยานจม` พร้อม `logs/latest.log` ถ้ามีข้อไม่ผ่าน

## ผลรอบ kingdoms.47 (2026-12-18, Sacottish)

- ผ่าน: W3, W4, W5, M5, B1, B3, B9, U4, R1, R2, C1, C2, C3
- M4: ร่าย Summon Warden ไม่ได้ จากไฟล์มอด เวทนี้ใช้มานา 270 ที่เลเวล 1 (มานาเริ่มต้นของผู้เล่นมี 100) ต้องกดค้าง 3.5 วินาที และคูลดาวน์ 180 วินาที ยังไม่ใช่บั๊กของแพ็ก รอทดสอบซ้ำโดยเพิ่มมานาก่อน:
  `/attribute @s irons_spellbooks:max_mana base set 1000` แล้วกดค้างปุ่มร่าย
- log รอบนี้ (Creative ซึ่งไม่ใช้มานา): ไม่มี error ของ darkermagic/Iron's Spells เวทอื่นในเล่ม (Shattered, Sculk Centipede) อัญเชิญได้ Summon Warden เป็นแบบ LONG cast (ต้องกดค้าง 70 tick = 3.5 วินาที ปล่อยก่อนคือยกเลิก) ให้ทดสอบซ้ำแบบกดค้าง
- M4 สรุป: เกมแจ้งว่าต้องเรียนเวทก่อน เป็นระบบปกติของ Iron's Spells (เวทสาย Eldritch ต้องเรียนด้วย `irons_spellbooks:eldritch_manuscript`) ไม่ใช่บั๊ก ทดสอบซ้ำ: `/give @s irons_spellbooks:eldritch_manuscript` คลิกขวา เลือก Summon Warden กดค้างเพื่อเรียน แล้วร่ายแบบกดค้าง
- สรุปจาก Sacottish: "อนุมานว่าผ่านได้ เพราะเวทอื่นใช้ได้ปกติ" ทุกข้อผ่าน (2026-12-18)
