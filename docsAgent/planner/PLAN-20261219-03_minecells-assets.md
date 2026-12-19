# PLAN-20261219-03 — ให้ Mine Cells มี texture/เสียงครบอัตโนมัติ

สถานะ: testing (build kingdoms.58, CI ผ่าน, รอยืนยันในเกม)
เจ้าของ: เธรด "ตรวจสอบและเพิ่มมอดในแพ็ก" (Claude), ทำบน dev/sacottish

## ปัญหา
- มอดที่ใส่ไว้คือ Mine Cells Unofficial NeoForge port (`mine-cells-unofficial` 2.0.3-neoforge.0.4, CurseForge 1800549) ซึ่ง**ไม่มี texture, model, เสียง, lang** มาในตัว
- log ของผู้เล่นมี `[minecells-port] ORIGINAL_ASSETS_MISSING`, missing model ~10,000 บรรทัดต่อ reload, เสียงหาย 156 รายการ, ชื่อ advancement เป็น key ดิบ
- ตัว port (class `OriginalAssetsLocator`) สแกนโฟลเดอร์ `resourcepacks/` หา jar ต้นฉบับ Mine Cells (Fabric) แล้วโหลดเฉพาะ asset ฝั่ง client จากไฟล์นั้น (ถ้ามีหลายไฟล์ใช้ตัวใหม่สุด) ไม่ต้องเปิดใน Resource Packs
- ต้นฉบับอยู่บน Modrinth: project `minecells` (9Qdvz1OV) ลิขสิทธิ์ **All Rights Reserved** → ห้ามฝัง jar ในไฟล์ที่แพ็กแจกเอง ต้องเป็นลิงก์ดาวน์โหลดจาก Modrinth เท่านั้น

## สิ่งที่จะทำ
1. `mods.csv`: เพิ่ม `modrinth,minecells-original-assets,9Qdvz1OV,fFPxpM1K,client,resourcepack-assets,2.0.3` (เวอร์ชัน 2.0.3 ให้ตรงกับ port 2.0.3)
2. `scripts/sync-mods.sh`: แถวที่ group = `resourcepack-assets` ให้สร้าง metafile ใน `pack/resourcepacks/` (`packwiz modrinth add --meta-folder resourcepacks`) แทน `mods/` ถ้า packwiz ไม่ยอมเพราะ loader เป็น Fabric จะเขียน metafile ด้วยมือจากข้อมูล Modrinth API (url, sha512, filename) ผ่านสคริปต์ ไม่แก้ไฟล์ generated ตรง ๆ
3. `scripts/build.sh`: ตอนทำ CurseForge zip ลบ metafile นี้ออกจาก `cfpack` เพราะ `packwiz curseforge export` จะดาวน์โหลดไฟล์ที่ไม่ใช่ของ CurseForge มาใส่ใน zip (ผิดลิขสิทธิ์ ARR). `.mrpack` ทั้งสองแบบเป็นแค่ลิงก์ Modrinth อยู่แล้ว, server zip ข้ามเพราะ side = client
4. `tools/mod_info.tsv` + `docs/MODLIST.md`: เพิ่มแถว "Mine Cells (asset ต้นฉบับ สำหรับ port)" ผู้สร้าง Mim1q
5. `docs/` (หน้าคู่มือผู้เล่น): บอกผู้ใช้ CurseForge app ให้โหลด `minecells-2.0.3.jar` จาก Modrinth ใส่โฟลเดอร์ `resourcepacks` เอง (Prism + .mrpack ได้อัตโนมัติ)
6. bump เป็นเวอร์ชันถัดไปที่ว่าง (.57-.59 ยังเป็นของเธรดนี้), รัน generator + `tools/agent_check.sh`, push dev/sacottish, รอ CI
7. CI client test: เพิ่มเช็ก log ว่ามี `ORIGINAL_ASSETS_FOUND` (ถ้าไม่มี = fail)

## ทดสอบในเกม
- เปิดเกมผ่าน Prism ด้วย .mrpack ใหม่ → `latest.log` ต้องมี `[minecells-port] ORIGINAL_ASSETS_FOUND`
- `/summon minecells:conjunctivius` และม็อบ Mine Cells อื่น → มี texture และเสียง ไม่เป็นกล่องม่วงดำ

## ความเสี่ยง
- ถ้าวันหนึ่ง Modrinth ลบไฟล์ 2.0.3 ลิงก์จะเสีย (ไม่ทำให้เกมเด้ง แค่กลับไปไม่มี texture)
- ผู้ใช้ CurseForge app ต้องทำมือ 1 ขั้น

## คำถาม
- Q1: ยอมให้ผู้ใช้ CurseForge app ต้องโหลดไฟล์เองไหม (แนะนำ: ยอม เพราะแพ็กแนะนำ Prism อยู่แล้ว)

## ผลทดสอบมือ (2026-12-19)
- Sacottish ใส่ jar ต้นฉบับใน resourcepacks เองแล้ว: "คาดว่าน่าจะครบเพราะไม่มีข้อความเตือนแล้วว่า Mine Cells ใช้ไม่ได้" ยืนยันว่าวิธีนี้ใช้ได้ แผนนี้แค่ทำให้เป็นอัตโนมัติ

## build log
- kingdoms.57: เพิ่มแถว csv (group resourcepack-assets) → `pack/resourcepacks/minecells.pw.toml` (side client, ลิงก์ cdn.modrinth.com), sync-mods.sh ใช้ `--meta-folder resourcepacks`, build.sh ลบ metafile นี้ออกจาก cfpack ก่อน export, README มีวิธีใส่เองสำหรับ CurseForge app
- ข้อ 7 (เช็ก ORIGINAL_ASSETS_FOUND ใน client-test.yml) ยังไม่ทำ เพราะเธรด NPC Kingdoms ขอให้งดแก้ไฟล์นั้นระหว่าง PLAN-20261219-02. จะ grep log ของ CI เองแทน
- kingdoms.58: เปลี่ยนเป็น 2.0.4 (Xd8BLi8C) ตามไฟล์ที่ Sacottish ทดสอบมือแล้วใช้ได้
- CI kingdoms.58: server + client ผ่าน. client log มี `[minecells-port] ORIGINAL_ASSETS_FOUND minecells-2.0.4.jar`. ตรวจไฟล์ release: .mrpack ทั้งสองแบบมีแค่ลิงก์ cdn.modrinth.com (client required, server unsupported), CurseForge zip และ server zip ไม่มี jar นี้
