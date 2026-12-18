# PLAN-20261219-01: เควสและการล็อกมิติสำหรับบอส AO ชุดใหม่

สถานะ: draft
วันที่: 2026-12-19
ผู้ขอ: Sacottish ("เอาบอสของ AO ทั้งหมดมาเลยได้มั้ย" 2026-12-19 01:23 น.; ตัวมอดทำแล้วใน PLAN-20261218-04 ของเธรดมอด ถึง dev/sacottish 0.14.0-kingdoms.56)
branch: `claude/project-thread-i777hq` (PR #29) ต่อจาก 0.17.0
เวอร์ชันเป้าหมาย: 0.18.0

## ปัญหา

บอสใหม่ 45 ตัวจาก 3 เฟสอยู่ในแพ็กแล้ว (อยู่ใน boss scaling / `#c:bosses`) แต่ยังไม่มีเควส ไม่มีเหรียญบอสผ่านเควส และมิติใหม่ 7 มิติยังไม่อยู่ใน dimension lock ผู้เล่นจึงเข้าได้ตั้งแต่ต้นเกม

รายชื่อ (จากเธรดมอด):
- เฟส A (โลกปกติ/มอดเดิม 12): cataclysm:ender_golem, cataclysm:ignited_revenant, iceandfire:hydra, born_in_chaos_v1:pumpkinhead, sir_pumpkinhead, sir_the_headless, discerning_the_eldritch:ascended_one, cataclysm_spellbooks:ancient_ancient_remnant, archaion:last_of_deepslate, legendary_monsters:the_obliterator, cloud_golem, posessed_paladin
- เฟส B (5): unusualend:endstone_golem, enderblob_queen, alexsmobs:void_worm, ftboceanmobs:rift_weaver, ars_nouveau:wilden_boss
- เฟส C (มิติใหม่ 21+): astral_dimension 6, theabyss 4, remnants 4, eternal_starlight 4, pasterdream 1, minecells 1, the_bumblezone 1

## ข้อเสนอ

### T1 เส้นหลักไม่เปลี่ยน
เส้นหลัก 5 Act เพิ่งเรียงใหม่ใน 0.16.0 บอสใหม่ทั้งหมดเป็น**เควสข้างไม่บังคับ** ไม่ขวางเส้นหลัก

### T2 บอสเฟส A และ B: แขวนเป็นเควสข้างใน Act ที่ระดับความยากตรงกัน
วางตาม HP/ที่อยู่ของบอส (ตรวจจาก jar ตอน build) เช่น บอสโลกปกติระดับต้นไป Act 2, บอส End (Unusual End, Ender Golem, Void Worm) ไป Act 5 ทุกข้อมีคู่มือบอสหน้า 2 (อยู่ที่ไหน สู้ยังไง พกอะไร) ไทย/อังกฤษ

### T3 บอสเฟส C: บทใหม่ "มิติเร้นลับ" ในกลุ่มเลทเกม
บทเดียว แบ่งกิ่งตามมิติ (Astral, Abyss, Eternal Starlight, Eclipsed Realm, Mine Cells, Paster Dream, Bumblezone) แต่ละกิ่ง: เควสเข้ามิติ (dimension task) → บอสตามลำดับ

### T4 Dimension lock
| มิติ | เปิดเมื่อ (ข้อเสนอ) |
|---|---|
| the_bumblezone | เปิดตั้งแต่ต้น (ไม่ล็อก) |
| minecells, pasterdream | จบ Act 2 |
| eternal_starlight, theabyss | จบ Act 3 |
| astral_dimension, remnants | จบ Act 4 |

### T5 เหรียญบอส
บอสใหม่จ่ายเหรียญตาม Act ที่เควสแขวนอยู่ (ใช้ `BOSS_COINS` เดิม) บอสมิติเร้นลับจ่ายระดับ Act 4-5

### T6 ตรวจ
entity id ทุกตัวตรวจจาก jar + CI selfcheck, `agent_check.sh`, CI server + client

## คำถามที่ต้องให้คนตอบ

- Q1: บอสใหม่ทั้งหมดเป็นเควสข้าง ไม่ขึ้นเส้นหลัก ใช่ไหม **ข้อเสนอ: ใช่**
- Q2: ตารางล็อกมิติใน T4 ใช้ได้ไหม หรือให้ทุกมิติใหม่เปิดอิสระ
- Q3: ทำเควสครบทั้ง 45 ตัว หรือเฉพาะตัวเด่น (เช่น 20 ตัว) ก่อน **ข้อเสนอ: ครบ**

## ความเสี่ยง

- ไม่เคยเห็นบอสพวกนี้ในเกม คู่มือเขียนจากข้อมูลใน jar และหน้ามอด อาจมีจุดที่ต้องแก้หลังเล่นจริง
- มิติใหม่ที่ล็อกไว้: ผู้เล่นที่เข้าไปแล้วในโลกทดสอบจะถูกดีดออกตามกติกา dimension lock เดิม
