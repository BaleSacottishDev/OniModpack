# PLAN-20261220-01 — ปลดเพดานเลือด 1024 ด้วย AttributeFix

สถานะ: testing (build รวมใน v0.19.4, claude/project-thread-17xeib cccf5f9, PR 33)
เจ้าของ: เธรด "ตรวจสอบและเพิ่มมอดในแพ็ก" (Claude)

## ที่มา
เกมจำกัดเลือดสูงสุดไว้ที่ 1,024 บอสที่ scaling ให้เลือดเกินนั้น (ตั้งแต่ T5 ขึ้นไป เช่น T14 = 17,000) จึงแสดง 1024 แล้วเก็บส่วนเกินไว้เป็น "รับดาเมจน้อยลง" Sacottish อยากให้เห็นเลือดจริง (เช่น 17000/17000) จึงขอให้หามอดที่ยกเพดานนี้

## มอดที่จะเพิ่ม (Modrinth, NeoForge 1.21.1, side both)
| มอด | slug | version id | เวอร์ชัน | หมายเหตุ |
|---|---|---|---|---|
| AttributeFix (Darkhax) | attributefix | TyNITLDY | 21.1.3 | ยกเพดาน attribute; ค่าเริ่มต้น `generic.max_health` = 1,000,000 (อ่านจาก `RangeConfig` ใน jar) |
| Bookshelf | bookshelf-lib | 1sdJl7J1 | 21.1.81 | library ที่ AttributeFix ต้องใช้ (ช่วง 21.1.x) |
| Prickle | prickle | EE1FHDyD | 21.1.11 | library config ที่ AttributeFix ต้องใช้ (ช่วง 21.1.x) |

## เพดานพอไหม
เลือดสูงสุดที่ scaling ตั้งได้ = T14 17,000 × Hardcore 2.5 × ผู้เล่น 4 คน 2.5 = **106,250** น้อยกว่า 1,000,000 จึงไม่ต้องแก้ config

## ไฟล์ที่แก้
- `mods.csv`, `tools/mod_info.tsv` (3 แถว), `docs/MODLIST.md` (generator)
- **ไม่แก้** `dragonfall_boss_scaling.js`: สคริปต์แปลงเฉพาะส่วนที่เกินเพดานเป็น damage reduction พอเพดานเป็น 1,000,000 ส่วนนี้จะเป็น 1 (ไม่ลดดาเมจ) เอง CI self-test จะพิมพ์ `max health cap 1000000`
- bump เวอร์ชัน: ขอเลขจากเธรดที่ถือ build รวม (claude/project-thread-17xeib, ตอนนี้ 0.19.2) หรือเธรด NPC Kingdoms ถ้าทำบน dev/sacottish

## ผลกระทบ
- บอสที่เกิดไปแล้วในโลกเดิมยังเก็บ divisor เดิมไว้ (สคริปต์ตั้งครั้งเดียวตอนเจอบอส) บอสตัวใหม่จะได้เลือดจริง
- attribute อื่น (armor, attack damage) ก็ถูกยกเพดานตามค่าเริ่มต้นของ AttributeFix ไม่กระทบ scaling ที่ใช้อยู่

## ทดสอบ
- CI: server log ต้องมี `boss scaling tier self-test ok (max health cap 1000000)`
- ในเกม: `/summon` บอส T14 (เช่น Ender Guardian) แล้วดู Jade/แถบเลือด ต้องเห็นเลข 17000 ไม่ใช่ 1024
