# PLAN-20261211-02 — Pre-generate โลกล่วงหน้า + world border ลดแล็กตอนบินสำรวจ

สถานะ: draft
วันที่: 2026-12-11
ผู้ขอ: Sacottish
เวอร์ชันเป้าหมาย: 0.12.5 (ปัจจุบัน 0.12.4 บน main, patch เพราะเพิ่มมอดฝั่งเซิร์ฟเวอร์ 1 ตัว + config + เอกสาร ไม่กระทบ gameplay) ถ้ามีแผนอื่นจอง 0.12.5 ไปก่อนให้เลื่อนเป็นเลขถัดไปตอน /build

## เป้าหมาย

ในแพ็กมี airship (Create Aeronautics), มังกร (Ice and Fire) และ elytra ทำให้ผู้เล่นบินเร็วเข้าพื้นที่ที่ยังไม่เคยสร้าง เซิร์ฟเวอร์ต้องสร้าง chunk ใหม่สด ๆ (แพ็กเรามี Biomes O' Plenty, YUNG's, When Dungeons Arise, Towns and Towers, Dungeons and Taverns ฯลฯ ทำให้แต่ละ chunk หนัก) จึงเกิด TPS ตกและ chunk โหลดไม่ทัน

แนวทาง:

1. **Pre-generate ล่วงหน้า** ด้วย Chunky (ฝั่งเซิร์ฟเวอร์อย่างเดียว) รันตอนกลางคืนหรือตอนไม่มีคน ทำต่อได้หลังรีสตาร์ต
2. **World border** ให้พอดีกับพื้นที่ที่ pre-gen ไว้ ผู้เล่นบินออกไปนอกพื้นที่ที่สร้างไว้ไม่ได้ จึงไม่มีการสร้าง chunk ใหม่ระหว่างเล่นอีกเลย (ยกเว้นมิติอื่นที่ยังไม่ได้ pre-gen)
3. **คู่มือแอดมิน** (ภาษาไทย) คำสั่งทีละขั้น ใช้เวลาประมาณเท่าไร ใช้ดิสก์เท่าไร ขยายขอบเขตทีหลังยังไง

ผลในเกม: บินมังกร/เรือเหาะไปไหนในเขต ~5,000 บล็อกจาก spawn ก็ไม่แล็กจาก worldgen; ขอบโลกเห็นเป็นกำแพงสีฟ้า

### ขนาดที่เสนอ (ปรับได้ใน Q1)

| มิติ | world border | Chunky pre-gen | chunk โดยประมาณ |
|---|---|---|---|
| Overworld | รัศมี 4,800 (กว้าง 9,600) รอบ spawn | รัศมี 5,000 (สี่เหลี่ยม) | ~390,000 |
| Nether | อัตโนมัติ = Overworld ÷ 8 → รัศมี 600 (vanilla ย่อ border ตาม coordinate scale เอง) | รัศมี 700 | ~7,700 |
| The End | เท่า Overworld (scale 1) | รัศมี 2,000 (เกาะรอบนอกพอสำหรับ elytra/shulker) | ~62,500 |
| Aether / Undergarden / Otherside | เท่า Overworld | ไม่ pre-gen ในรอบแรก (ดู Q3) | - |

- เผื่อ 200 บล็อกระหว่าง border กับขอบ pre-gen เพราะ view-distance 10 (=160 บล็อก) ผู้เล่นที่ยืนชิดขอบจะยังเห็น chunk ที่สร้างไว้แล้ว ไม่ไปกระตุ้นการสร้างใหม่
- ครอบวงเมือง MineColonies ที่วางแผนไว้ (~800-1,000, ~2,000, ~3,500 บล็อก) พร้อมเผื่อรอบเมืองชั้นนอก ~1,300 บล็อก
- เวลาโดยประมาณ (แพ็กหนัก 20-60 chunk/วินาที บนเครื่อง 8 GB): Overworld 2-6 ชั่วโมง, End < 1 ชั่วโมง, Nether ไม่กี่นาที เป็นตัวเลขประเมิน ต้องดูจริงจาก `/chunky progress`
- ดิสก์โดยประมาณ: Overworld 4-10 GB (มอด worldgen เยอะ ประเมินคร่าว ๆ) ดู R2 เรื่อง backup

## ม็อดที่ตรวจแล้ว (Modrinth API, 2026-12-11)

| ม็อด | เวอร์ชัน | project / version id | สถานะ | ตัดสิน |
|---|---|---|---|---|
| Chunky | 1.4.23 (NeoForge, 1.21/1.21.1) `Chunky-NeoForge-1.4.23.jar` | `fALzjamp` / `LuFhm4eU` | approved, อัปเดต 2026-11, ไม่มี dependency | **เพิ่ม** side `server` |
| Chunky Border | 1.2.18 | `s86X568j` / `Pj0tqKnE` | ตัวล่าสุดสำหรับ 1.21.1 ออก 2024-06 | ไม่เพิ่ม ใช้ `/worldborder` ของ vanilla พอ (Nether ย่อให้อัตโนมัติ) |
| Noisium | 2.3.0+mc1.21-1.21.1 | `KuNKN7d2` / `nJBE6tif` | **unlisted บน Modrinth** (ผู้พัฒนาเลิกทำ) อัปเดตล่าสุด 2025-06 | ไม่เพิ่มในแผนนี้ ดู Q2 |
| C2ME (NeoForge) | 0.4.0-alpha.0.124 | `COlSi5iR` | alpha | ไม่เพิ่ม เสี่ยงกับมอด worldgen/Create |
| Lithium (NeoForge) | mc1.21.1-0.15.4 | `gvQqBUqZ` / `DDUrRVCA` | release | ไม่อยู่ในแผนนี้ แยกเป็นแผนทดสอบต่างหาก เพราะเสี่ยงกับ Create/Aeronautics |

เหตุผลที่ไม่เอา Noisium: เมื่อ pre-gen + border แล้ว การสร้าง chunk ระหว่างเล่นแทบไม่เกิด Noisium ช่วยแค่ให้ pre-gen เร็วขึ้น (ซึ่งรันตอนกลางคืนอยู่แล้ว) แต่เป็นม็อดที่ถูกถอดจากรายการ ไม่มีคนดูแล และเปลี่ยนผลลัพธ์ worldgen ระดับ mixin

## Tasks

- [ ] T1: เพิ่มแถว Chunky ใน `mods.csv`: `modrinth,chunky,fALzjamp,LuFhm4eU,server,performance,1.4.23`
- [ ] T2: เพิ่มแถว `chunky` ใน `tools/mod_info.tsv` (ชื่อ, ผู้สร้าง pop4959, คำอธิบายไทย)
- [ ] T3: เพิ่ม `pack/config/chunky/config.json` ตั้ง `continueOnRestart: true` (เซิร์ฟเวอร์รีสตาร์ต/อัปเดตอัตโนมัติแล้ว pre-gen ทำต่อเอง) ค่าอื่นคงค่าเริ่มต้น ตอน build ต้องตรวจชื่อไฟล์และ key จริงจาก jar 1.4.23 ก่อน
- [ ] T4: เขียน `docs/PREGEN.md` (ไทย) คู่มือแอดมิน: ตั้ง border, คำสั่ง Chunky ทีละมิติ, ดูความคืบหน้า, หยุด/ทำต่อ, ขยายทีหลัง, เช็กดิสก์ก่อนเริ่ม, คำเตือนเรื่อง backup (R2), ทำไมไม่ใช้ Noisium/C2ME
- [ ] T5: ลิงก์ `docs/PREGEN.md` จาก `docs/ADMIN-PANEL.md` และเพิ่มหนึ่งบรรทัดใน section Server auto-update ของ `AGENTS.md`
- [ ] T6: รัน `scripts/sync-mods.sh` (สร้าง `pack/mods/chunky.pw.toml`, gen_selfcheck), `python3 tools/gen_modlist.py`, `(cd pack && packwiz refresh)`
- [ ] T7: bump `version` ใน `pack/pack.toml` เป็น 0.12.5
- [ ] T8: ไม่ต้องแก้ `ci/client-test.txt` (ม็อดฝั่งเซิร์ฟเวอร์ ไม่ลงใน client)
- [ ] T9: รัน `tools/agent_check.sh` ให้ผ่าน

คำสั่งที่จะใส่ในคู่มือ (ร่าง, รันใน console เซิร์ฟเวอร์ ใช้ได้ทั้งโลกใหม่และโลกเดิม):

```
/worldborder center <spawnX> <spawnZ>
/worldborder set 9600
/chunky world minecraft:overworld
/chunky spawn
/chunky shape square
/chunky radius 5000
/chunky start
/chunky progress          # ดูความคืบหน้า
/chunky pause | continue  # หยุด/ทำต่อ
# จบแล้วค่อยทำ minecraft:the_nether radius 700 และ minecraft:the_end radius 2000 (center 0 0)
```

## ไฟล์ที่จะแตะ

- `mods.csv` — เพิ่ม Chunky
- `tools/mod_info.tsv` — เพิ่มแถว chunky
- `pack/mods/chunky.pw.toml`, `pack/index.toml` — generated โดย sync-mods / packwiz refresh
- `pack/kubejs/server_scripts/dragonfall_selfcheck.js` — generated (ถ้า gen_selfcheck เปลี่ยน)
- `docs/MODLIST.md` — generated
- `pack/config/chunky/config.json` — ใหม่
- `docs/PREGEN.md` — ใหม่
- `docs/ADMIN-PANEL.md`, `AGENTS.md` — ลิงก์
- `pack/pack.toml` — version
- ไม่แตะ `server/server.properties`, `server/start.*` (เลี่ยง scope อ่อนไหว; border ตั้งด้วยคำสั่งครั้งเดียว ค่าจะถูกเก็บใน `level.dat`)

## กระทบโลก/เซิร์ฟเวอร์เดิม

- ไม่ใช่มอด worldgen ไม่เปลี่ยนรูปร่างโลก Chunky แค่สร้าง chunk ที่ยังไม่มีด้วย generator เดิม chunk ที่สร้างแล้วไม่ถูกแตะ
- World border: ถ้าโลกปัจจุบันมีสิ่งก่อสร้าง/ฐานอยู่นอกรัศมี 4,800 ผู้เล่นจะถูกกันออก ต้องเช็กก่อนตั้ง (Q4)
- ไฟล์โลกโตขึ้นหลาย GB ทันทีหลัง pre-gen

## ความเสี่ยง

- R1: Pre-gen กิน CPU/RAM หนัก ถ้ารันตอนมีคนเล่นจะแล็ก คู่มือให้รันตอนไม่มีคน และ `/chunky pause` ได้ทุกเมื่อ; -Xmx8G น่าจะพอ ให้ดู RAM/TPS จาก admin panel ระหว่างรัน
- R2: `server/start.sh`/`start.bat` backup โลกแบบ copy เต็มก่อนทุกอัปเดต เก็บ 3 ชุด ถ้าโลกโตเป็น ~8 GB จะกินดิสก์ ~32 GB (โลก + 3 backup) และอัปเดตแต่ละครั้งช้าลงตอน copy; แผนนี้แค่เตือนในคู่มือ ถ้าต้องการลดจำนวน backup หรือบีบอัด ทำเป็นแผนแยก (แตะ `server/start.*` = scope อ่อนไหว)
- R3: มอดบางตัวสร้าง structure/entity ตอน chunk ถูกสร้าง (ดันเจี้ยน, หมู่บ้าน, รังมังกร) Pre-gen จะสร้างไว้หมดแต่ไม่ tick จนกว่าผู้เล่นเข้าใกล้ ปกติปลอดภัย; ถ้ามี error ใน log ระหว่าง pre-gen ให้ pause แล้วเก็บ log
- R4: เวลาและขนาดดิสก์ในตารางเป็นตัวประเมิน ยังไม่ได้วัดกับแพ็กนี้จริง (agent เปิดเซิร์ฟเวอร์จริงไม่ได้) CI smoke test จะยืนยันแค่ว่าเซิร์ฟเวอร์บูตได้พร้อม Chunky
- R5: Chunky ไม่ได้ติดตั้งฝั่ง client จึงใช้ในโลก singleplayer ไม่ได้ (ไม่ได้ตั้งใจให้ใช้)

## คำถาม Q (คนต้องตอบก่อน approved)

- Q1: ขนาดโลก: Overworld border รัศมี 4,800 / pre-gen 5,000 โอเคไหม หรืออยากเล็กลง (เช่น 3,800/4,000 ประหยัดดิสก์ ~35%) หรือใหญ่ขึ้น? (แนะนำ 4,800/5,000 ครอบเมืองชั้นนอกที่ 3,500)
- Q2: ไม่ใส่ Noisium (unlisted/ไม่มีคนดูแล) ตามที่แนะนำ ใช่ไหม?
- Q3: มิติ Aether / Undergarden / Otherside ไม่ pre-gen รอบแรก (คนเข้าไม่บ่อย บินเร็วไม่ได้เท่า) ใส่เป็นขั้นตอน "ทางเลือก" ในคู่มือพอไหม?
- Q4: บนเซิร์ฟเวอร์จริงตอนนี้ มีใครสร้างฐานไกลเกิน 4,800 บล็อกจาก spawn ไหม? (ถ้ามี border ต้องขยาย)
- Q5: (scope อ่อนไหว) แผนนี้ไม่แก้ `server/start.*` ตกลงไหม ส่วนเรื่อง backup ที่ใหญ่ขึ้นค่อยทำแผนแยก?

## บันทึก build (จะเพิ่มตอน /build)
