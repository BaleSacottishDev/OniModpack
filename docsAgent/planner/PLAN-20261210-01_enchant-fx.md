# PLAN-20261210-01 — อนิเมชันหลังเอนชานต์ (ทุกโต๊ะที่ตั้งค่าไว้) แทน bridge ของ PR #3

สถานะ: done (ผู้ใช้ยืนยันทดสอบผ่าน อยู่บน main, 2026-12-17)
วันที่: 2026-12-10
ผู้ขอ: Sacottish
เวอร์ชันเป้าหมาย: 0.10.15 (เดิมจอง 0.10.13, #16 ได้ 0.10.14 ไปก่อน) เป็น patch เพราะเป็นเอฟเฟกต์กับ config ไม่ได้เพิ่มหรือลบมอด

## เป้าหมาย

เก็บหน้าจอ Apothic Enchanting ไว้ตามเดิม (แถบ Eterna/Quanta/Arcana ยังอยู่ครบ) แล้วเล่นอนิเมชันที่ตัวโต๊ะทุกครั้งที่ผู้เล่นกดเอนชานต์สำเร็จ
- เล่นเสียงกับอนุภาคตัวอักษรที่ลอยจากรอบโต๊ะเข้าหาโต๊ะ แล้วระเบิดแสงที่ตัวโต๊ะ คนรอบ ๆ เห็นด้วย
- เลือกได้ว่าจะขึ้นข้อความ action bar บอกเอนชานต์ที่ได้หรือไม่
- มีส่วน config บนหัวสคริปต์ ใช้กับโต๊ะของมอดไหนก็ได้ แค่เพิ่มบรรทัด `{ block, menu }`
- ทำฝั่งเซิร์ฟเวอร์ทั้งหมด (KubeJS) ผู้เล่นไม่ต้องลงอะไรเพิ่ม
- ปิด bridge "Hands-On Apothic" ที่ทำในเกมไม่ได้ ให้โต๊ะเปิดหน้าจอ Apothic ตามปกติ

นอก scope (ผู้ขอสั่งไม่ทำ): Blaze Enchanter ของ Create Enchantment Industry และเครื่องเอนชานต์อัตโนมัติที่ไม่มีหน้าจอ

## วิธีตรวจจับ (ไม่ผูกกับโค้ดข้างในของมอดไหน)

ใน `PlayerEvents.tick` ให้ดูเฉพาะผู้เล่นที่เปิดหน้าจออยู่ และ menu type id ของหน้าจอนั้นต้องอยู่ใน `tables[].menu`
1. สัญญาณหลัก: `player.enchantmentSeed` เปลี่ยน ค่านี้ vanilla `Player#onEnchantmentPerformed` สุ่มใหม่ทุกครั้งที่เอนชานต์สำเร็จ และ Apothic เป็น subclass ของเมนู vanilla
2. สัญญาณสำรอง: ไอเท็มในช่อง 0 มีจำนวนเอนชานต์เพิ่มขึ้น (หรือหนังสือกลายเป็นหนังสือเอนชานต์) ใช้กับมอดที่ไม่ได้เรียกเมธอดของ vanilla
3. หาตำแหน่งโต๊ะ: หาบล็อกที่อยู่ใน `tables[].block` ซึ่งใกล้ผู้เล่นที่สุดในระยะ 8 บล็อก ถ้าไม่เจอให้เล่นที่ตัวผู้เล่น
- ข้อมูลที่เก็บต่อผู้เล่นใช้ `persistentData` ชั่วคราว หรือ map ใน JS
- ทำตามหลุม Rhino ใน AGENTS.md: แยก try body เป็นฟังก์ชันที่มีชื่อ, ไม่ใช้ `const` แบบ block-scoped ใน handler ที่รันซ้ำ, ถ้าพังให้ log ครั้งเดียวแล้วหยุด

## Tasks

- [x] T1: สร้าง `pack/kubejs/server_scripts/dragonfall_enchant_fx.js` มีส่วน CONFIG (`enabled`, `tables`, `sound`, `particles`, `burstParticle`, `showMessage`, `range`) และค่าเริ่มต้นสำหรับ `minecraft:enchanting_table` กับ `apothic_enchanting:apothic_enchanting_table` ทั้งคู่ใช้ menu `apothic_enchanting:enchanting_table` พร้อม `minecraft:enchantment` เผื่อใช้ไม่มี Apothic
- [x] T2: ตอน `ServerEvents.loaded` ให้สคริปต์ตรวจ id ใน config เทียบกับ registry (BLOCK, MENU, SOUND_EVENT, PARTICLE_TYPE) ถ้า id ไหนไม่มี ให้ log `[Dragonfall] missing enchant_fx id: …` เพื่อให้ server smoke test ล้มเมื่อ id ผิด แบบเดียวกับ `dragonfall_boss_scaling.js`
- [x] T3: `tools/gen_selfcheck.py` ข้าม `dragonfall_enchant_fx.js` เพราะ id ในไฟล์นี้ไม่ใช่ไอเท็ม และสคริปต์ตรวจเองแล้วใน T2 จากนั้นรัน `python3 tools/gen_selfcheck.py`
- [x] T4: `pack/config/handson_vanilla.properties`: `enchanting_table=false` และแก้คอมเมนต์ที่อธิบายกลับด้านให้ถูก
- [x] T5: `docs/TESTING.md` เพิ่มข้อเช็กในเกม (เอนชานต์ที่โต๊ะธรรมดาและโต๊ะ Apothic แล้วมีเสียง อนุภาค และข้อความ, แถบ Eterna/Quanta/Arcana ยังอยู่)
- [x] T6: bump `version` ใน `pack/pack.toml` (ตาม Q1)
- [x] T7: เพิ่มบรรทัดใน `ci/client-test.txt` เพราะแตะ config ฝั่ง client (Hands-On)
- [x] T8: `(cd pack && packwiz refresh)` ถ้ามี packwiz ไม่มีก็ให้ CI ทำ แล้วรัน `tools/agent_check.sh` ให้ผ่าน

## ไฟล์ที่จะแตะ

- `pack/kubejs/server_scripts/dragonfall_enchant_fx.js` — ใหม่
- `tools/gen_selfcheck.py` — เพิ่มชื่อไฟล์ในรายการข้าม
- `pack/kubejs/server_scripts/dragonfall_selfcheck.js` — generated (จาก T3)
- `pack/config/handson_vanilla.properties` — ปิดโต๊ะเอนชานต์ของ Hands-On
- `docs/TESTING.md` — ข้อเช็กในเกม
- `pack/pack.toml` — version
- `ci/client-test.txt` — trigger client test
- `pack/index.toml` — generated (packwiz refresh หรือ CI)
- `docsAgent/STATE.md`, ไฟล์แผนนี้

## กระทบโลก/เซิร์ฟเวอร์เดิม

- ไม่เพิ่มหรือลบมอด ไม่มีบล็อกหาย โลกเดิมปลอดภัย
- jar `handson_apothic` ยังอยู่ในแพ็ก แต่ไม่ทำงานเพราะปิด `enchanting_table` แล้ว (ดู Q2)

## ความเสี่ยง

- R1: menu id ของ Apothic (`apothic_enchanting:enchanting_table`) เอามาจากโค้ดใน PR #3 ยังไม่ได้ยืนยันจาก jar จริง ถ้าผิด T2 จะทำให้ smoke test ขึ้น missing แล้วค่อยแก้ id
- R2: Apothic อาจไม่เรียก `onEnchantmentPerformed` ถ้าเป็นแบบนั้น สัญญาณสำรองในข้อ 2 จะทำงานแทน
- R3: ตอนหน้าจอเปิดอยู่ พื้นหลังจะเบลอ ผู้เล่นจะได้ยินเสียงทันที แต่จะเห็นอนุภาคชัดตอนปิดจอ (คนรอบ ๆ เห็นตามปกติ)
- R4: เพิ่มงานใน tick ของผู้เล่นทุกคน แต่จะ return ทันทีถ้าไม่ได้เปิดหน้าจอในรายการ น่าจะไม่หนัก
- R5: CI ไม่ได้กดเอนชานต์จริง ต้องให้คนทดสอบในเกม (สาเหตุเดียวกับที่ PR #3 หลุดไป)

## คำถาม Q (คนต้องตอบก่อน approved)

- Q1: เวอร์ชัน: เลขที่มีคนใช้แล้วคือ #11 v0.10.10, #14 v0.10.11 (Vampire → Vampirism), #15 v0.10.12 (Survive ต้านอุณหภูมิตามเผ่า), #12 v0.11.1 งานนี้จึงจองเป็น **v0.10.13** ถ้าตอน build มีเลขอื่นออกไปก่อนแล้ว ให้ใช้เลขถัดไป
- Q2: jar `handson_apothic` กับ `compat/handson-apothic` จะ **เก็บไว้เฉย ๆ (แนะนำ เพราะปิดอยู่แล้ว ไม่ต้องแตะ scope อ่อนไหว)** หรือลบออกในแผนแยก (เป็น scope อ่อนไหว `compat/**` และ workflow)
- Q3: ให้ผม **ปิด PR #3** บน GitHub พร้อมคอมเมนต์ว่าถูกแทนด้วยแผนนี้ หรือคุณจะปิดเอง
- Q4: ขึ้นข้อความ action bar (`showMessage`) เป็นค่าเริ่มต้น **เปิด** หรือ **ปิด**
- Q5: งานนี้ทำบน branch ใหม่ที่แตกจาก `main` หลัง merge PR #13 (แนะนำ) ใช่ไหม

## คำตอบ (2026-12-10, Sacottish)

- Q1: v0.10.13 (จองใน STATE)
- Q2: เก็บ jar ไว้ ปิดใช้งาน
- Q3: ให้ Claude ปิด PR #3 → ปิดแล้ว
- Q4: `showMessage` ค่าเริ่มต้นปิด
- Q5: branch ใหม่จาก `main`: `claude/enchant-fx` (บันทึก docsAgent อยู่บน PR #13 จนกว่าจะ merge)
- อนุมัติ: 2026-12-10 15:04 (ตอบ Q ครบพร้อม "ทำได้เลย")

## บันทึก build

รอบ 1 (2026-12-10) branch `claude/enchant-fx` (จาก main 0.10.9, ยังไม่ commit/push):
- agent_check: ผ่าน (SKIP: packwiz ไม่มีในเครื่อง agent, CI refresh index ให้)
- generator ที่รัน: `tools/gen_selfcheck.py` (ไม่มี diff ใน `dragonfall_selfcheck.js` เพราะไฟล์ใหม่ถูกข้าม)
- เวอร์ชัน: 0.10.9 → 0.10.13
- ไฟล์ที่แก้: `pack/kubejs/server_scripts/dragonfall_enchant_fx.js` (ใหม่), `tools/gen_selfcheck.py`, `pack/config/handson_vanilla.properties`, `docs/TESTING.md`, `pack/pack.toml`, `ci/client-test.txt`
- ตัดสินใจระหว่าง build: เสียง `sound` เปลี่ยนเป็น amethyst resonate เพราะโต๊ะเล่นเสียงเอนชานต์ของตัวเองอยู่แล้ว; error ตอนโหลดใช้ข้อความ `[Dragonfall] missing enchant_fx setup` เพื่อให้ smoke test ล้ม (smoke test ไม่ได้ grep คำอื่น และ `scripts/` เป็น scope อ่อนไหว ไม่แตะ)
- Java overload ใช้ signature เต็ม: `ServerLevel.sendParticles(...9 args)`, `Level.playSound(Player,double x3,SoundEvent,SoundSource,float,float)`
- ต้องตรวจในเกม: เอนชานต์ที่โต๊ะธรรมดา + โต๊ะ Apothic ขั้นสูง มีอนิเมชัน, หน้าจอ Apothic ยังเปิดปกติ, ไม่มี `[Dragonfall] enchant fx failed` ใน `logs/kubejs/server.log`
- หมายเหตุ: `tools/agent_check.sh` ยังอยู่แค่ใน PR #13 ตอน build ใช้สำเนาจาก branch นั้นรัน
