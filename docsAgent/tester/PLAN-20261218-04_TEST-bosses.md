# ทดสอบบอสชุด AO (PLAN-20261218-04) บน v0.14.0-kingdoms.56 ขึ้นไป

ตั้ง RAM ใน Prism อย่างน้อย 10 GB. สร้างโลกใหม่แบบ Creative + เปิด cheats. ทุกข้อเรียกบอสด้วย `/summon` แล้วสลับเป็น Survival (`/gamemode survival`) ตีสัก 2-3 ที เพื่อดูว่าบอสโจมตี, มีแถบเลือด และเกมไม่เด้ง

| ข้อ | ทำอะไร | ผ่านเมื่อ |
|---|---|---|
| A1 | `/summon legendary_monsters:frostbitten_golem` | บอสขยับและโจมตี ตัวใหญ่กว่าม็อบปกติ |
| A2 | `/summon archaion:last_of_deepslate` | มี particle ของ AAA Particles และไม่เด้ง |
| A3 | `/summon cataclysm:ignited_revenant` และ `/summon iceandfire:hydra` | เลือดมากกว่าปกติ (มี scaling ตามจำนวนผู้เล่น) |
| B1 | `/summon unusualend:enderblob_queen` | บอสโผล่และสู้ได้ |
| B2 | `/summon alexsmobs:void_worm` | หนอนยาวหลายท่อนแสดงผลถูก ไม่เด้ง |
| B3 | `/summon ftboceanmobs:rift_weaver` ในน้ำ | บอสสู้ได้ |
| B4 | `/summon ars_nouveau:wilden_boss` | บอสสู้ได้ |
| B5 | เปิดเมนูหลัก ดูวิดีโอพื้นหลังของ Character Dice | วิดีโอยังเล่นได้ (แก้ให้ใช้ jcodec ของ Citadel) |
| C1 | `/summon astral_dimension:void_titan` | บอสสู้ได้ |
| C2 | `/summon theabyss:the_roka` | บอสสู้ได้ |
| C3 | `/summon remnants:ossukage` | บอสสู้ได้ |
| C4 | `/summon pasterdream:black_beetle_mother` | บอสสู้ได้ |
| C5 | `/summon the_bumblezone:cosmic_crystal_entity` | บอสสู้ได้ |
| C6 | `/execute in eternal_starlight:starlight run tp @s ~ 120 ~` | เข้ามิติได้ ไม่เด้ง (มิติอื่นทดสอบแบบเดียวกันได้ถ้ามีเวลา) |
| C7 | เล่นในโลกปกติ 10 นาที บินสำรวจด้วย Elytra | ไม่กระตุกหนักผิดปกติ ไม่เด้ง |

ถ้าข้อไหนพิมพ์ id ไม่ขึ้น ให้กด Tab หลัง `/summon <namespace>:` เพื่อดูชื่อที่มีจริง แล้วจดชื่อที่ใช้มาด้วย
