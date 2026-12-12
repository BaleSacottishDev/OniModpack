# PLAN-20261212-03 — CurseForge zip ไม่ยัด jar ของมอดคนอื่น (แก้ที่ CurseForge ปฏิเสธไฟล์)

สถานะ: testing
วันที่: 2026-12-12
ผู้ขอ: Sacottish
เวอร์ชันเป้าหมาย: 0.12.6 (ปัจจุบัน main 0.12.5, patch เพราะแก้ไฟล์ส่งออก CurseForge)
branch: `claude/project-thread-j0enbn` แยกจาก `main` (ไม่แตะ `dev/sacottish`) เปิด PR เข้า `main`

## เป้าหมาย

CurseForge ปฏิเสธไฟล์ `-curseforge.zip` เพราะมี jar ของมอดที่ห้ามแจกต่อใน `overrides/mods/`
(GlitchCore, Common Networking, TerraBlender, Sophisticated Backpacks, Serene Seasons)

สาเหตุ: `scripts/build.sh` โหลด jar จาก Modrinth แล้วใช้ `packwiz curseforge detect` จับคู่ด้วย fingerprint
แต่ jar บน Modrinth กับ CurseForge ของหลายมอดเป็นคนละ build (เวอร์ชันเดียวกันแต่ไบต์ไม่ตรง) เลยจับคู่ไม่ได้และถูกยัดเข้า zip
ใน v0.12.5 มี jar ถูกยัด 16 ตัว (14 ตัวเป็นมอดคนอื่น, 2 ตัวเป็นมอดของแพ็กเอง)

ผลที่ต้องการ: zip ของ CurseForge อ้างมอดทุกตัวเป็น project/file ใน `manifest.json`
เหลือใน overrides เฉพาะ jar ของแพ็กเอง (`dragonfall_character_dice`, `handson_apothic`)

## Tasks

- [x] T1: เพิ่ม `tools/cf_pins.tsv` (slug, CurseForge project id, file id, version) ของมอดที่ fingerprint ไม่ตรง
      ทุกแถวเป็นเวอร์ชันเดียวกับ `mods.csv` (ตรวจแล้วว่าไฟล์ชื่อเดียวกันมีบน CurseForge CDN)
- [x] T2: `scripts/build.sh` ส่วน CurseForge: ถ้า slug อยู่ใน `cf_pins.tsv` ใช้ `packwiz curseforge add --addon-id --file-id` แทนการโหลด jar
      และหลัง detect ถ้ายังมี jar ที่ไม่ใช่ของแพ็กเองเหลือ ให้ขึ้น `::warning::` บอกชื่อ (ให้เพิ่มลง cf_pins.tsv)
- [x] T3: มอด 2 ตัวที่เวอร์ชันใน mods.csv ไม่มีบน CurseForge ทำตามคำตอบ Q1
      - Serene Seasons 10.1.0.9 (บน CurseForge 1.21.1 ล่าสุดคือ 10.1.0.3)
      - Sophisticated Core 1.5.44.2506 (หาไม่เจอบน CurseForge; มี 1.5.42.2496 ที่ออกพร้อม Sophisticated Backpacks 3.26.23)
- [x] T4: bump `version` เป็น 0.12.6
- [x] T5: รัน `tools/agent_check.sh` ให้ผ่าน
- [ ] T6: หลัง CI build เปิด zip ตรวจว่า `overrides/mods/` เหลือแค่ jar ของแพ็กเอง

## ไฟล์ที่จะแตะ

- `tools/cf_pins.tsv` (ใหม่)
- `scripts/build.sh` (scope อ่อนไหว)
- `pack/pack.toml` (version)
- ถ้า Q1 = ลดเวอร์ชัน: `mods.csv` แถว serene-seasons + `pack/mods/serene-seasons.pw.toml` (generated โดย sync-mods.sh/CI)

## กระทบโลก/เซิร์ฟเวอร์เดิม

- T1/T2 ไม่กระทบ: `.mrpack`, server zip และ mirror ได้มอดเวอร์ชันเดิมทุกตัว
- Q1 ทาง A (ลด Serene Seasons ทั้งแพ็กเป็น 10.1.0.3): มอดเดิม ไม่ลบบล็อก แต่จะเสียแก้บั๊ก 10.1.0.7–10.1.0.9
  (กัน mixin stack overflow #613 และ config สีของ sub-season)

## ความเสี่ยง

- R1: ไฟล์บน CurseForge เป็นคนละ build กับ Modrinth (เวอร์ชันเดียวกัน) ควรทำงานเหมือนกัน แต่ต้องลองเปิดเกมด้วย CurseForge app
- R2: Q1 ทาง B ทำให้ client ที่ลงจาก CurseForge กับเซิร์ฟเวอร์ใช้ Serene Seasons คนละเวอร์ชัน
- R3: มอดใหม่ที่จะเพิ่มทีหลังอาจเจอปัญหาเดียวกัน: CI จะเตือนแทนที่จะปล่อยผ่านเงียบ ๆ

## คำถาม Q (คนต้องตอบก่อน approved)

- Q1: Serene Seasons และ Sophisticated Core ทำยังไง
  - A: ลดทั้งแพ็กเป็น SS 10.1.0.3 / Core 1.5.42 ให้ทุกที่ตรงกัน (เซิร์ฟเวอร์และ .mrpack เสียแก้บั๊ก)
  - B (แนะนำ): เฉพาะ zip CurseForge ใช้ SS 10.1.0.3 / Core 1.5.42 ที่อื่นคงเดิม (บั๊ก #613 เป็นฝั่ง client ใน MixinBiomeClient จึงกระทบแค่คนลงจาก CurseForge; ต้องลองเข้าเซิร์ฟเวอร์ด้วย client CurseForge ว่าไม่ถูกเตะเพราะเวอร์ชันต่างกัน)
- Q2: อนุมัติแก้ `scripts/build.sh` (scope อ่อนไหว) และ push branch นี้ให้ CI build v0.12.6 (pre-release, ไม่เข้า mirror เพราะไม่ใช่ main)

## บันทึก build (จะเพิ่มตอน /build)

2026-12-12 อนุมัติโดย Sacottish (การ์ดตัดสินใจ): Q1 = B (เฉพาะ zip CurseForge ใช้ Serene Seasons 10.1.0.3 / Sophisticated Core 1.5.42.2496), Q2 = อนุมัติแก้ build.sh และ push

- `tools/cf_pins.tsv` 15 แถว ทุก file id ตรวจด้วย `curl -sI mediafilez.forgecdn.net/...` ได้ 200
- `scripts/build.sh`: เขียน metadata `mode = "metadata:curseforge"` จาก cf_pins.tsv (sha1 จากไฟล์บน CurseForge CDN ไม่ต้องใช้ CurseForge API) และขึ้น `::warning::` ถ้ายังมี jar มอดคนอื่นค้างใน zip
- ทดสอบลูปในเครื่องกับสำเนา `pack/` ได้ metadata ถูกต้อง; `tools/agent_check.sh` ผ่าน (packwiz ไม่มีในเครื่อง, CI ตรวจ index)
