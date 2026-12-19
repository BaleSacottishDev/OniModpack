# PLAN-20261219-04 — เพิ่ม Kings & Monsters (The Dross เพิ่มไม่ได้)

สถานะ: approved (Sacottish 2026-12-19 ผ่านการ์ด)
เจ้าของ: เธรด "ตรวจสอบและเพิ่มมอดในแพ็ก" (Claude), ทำบน dev/sacottish

## ที่มา
Sacottish ส่งภาพ 2 มอดจากคลิป "Top RPG Mods": **The Dross** (Reg21meme) และ **Kings & Monsters** (Ares12)

## ผลตรวจ
- **The Dross**: ไม่มีใน Modrinth, ใน CurseForge มีแค่ **Forge 1.20.1** ไม่มีไฟล์ 1.21.1 NeoForge หรือ Fabric 1.21.1 → **เพิ่มไม่ได้** (ข้าม)
- **Kings & Monsters** 2.1.0: CurseForge project 1585531, file 9857190, `kingsandmonsters-2.1.0.jar` (19 MB), NeoForge 1.21.1 (ต้องการ NeoForge ≥ 21.1.230 ✓)
  - dependency ที่ต้องมี: GeckoLib ≥ 4.8 (มี 4.9.6 ✓), Curios ≥ 9.0 (มี 9.6.1 ✓) → ไม่ต้องเพิ่ม lib
  - optional ที่เรามีอยู่แล้ว: Better Combat, JEI, Jade, Patchouli
  - เนื้อหา: เผ่า Ogre (grunt, captain, mage, brute, trapper, archer, guard, merchant, plague ogre ฯลฯ), ป้อม/ค่าย/ด่าน Ogre ในโลกปกติ (worldgen structure 9 แบบ: outpost plains/swamp, camps, quarry, **Ogre King's Fort**), ระบบความโกรธของเผ่า, relic
  - บอส: **`kingsandmonsters:ogre_lord`** (ชื่อในเกม "Ogre King") หาได้โดยซื้อ Fort Map จาก Ogre Merchant แล้วไปปลุกในห้องโถงของป้อม ดรอป Crown และ Club. มอดไม่ได้ติดแท็ก `#c:bosses` → ต้องใส่ใน boss scaling เอง
  - ปุ่มลัดเริ่มต้นชนทั้ง 3 ปุ่ม: View Ogre Anger HUD = H (ชน Neo Origins class skill, Hazen, Familiars), Open Worn Backpack = B (ชน Neo Origins skill 4, Deeper and Darker), Summon Army = R (ชน Iron's Spells, Ice and Fire ฯลฯ) → ตั้งเป็นไม่มีปุ่ม ตามนโยบาย Q4 (ผู้เล่นตั้งเอง)

## สิ่งที่จะทำ
1. `mods.csv`: `curseforge,kings-and-monsters,1585531,9857190,both,bosses,2.1.0`; `tools/mod_info.tsv` แถวภาษาไทย ผู้สร้าง Ares12
2. `dragonfall_boss_scaling.js`: เพิ่ม `kingsandmonsters:ogre_lord`
3. `keybindings.txt` + `docs/KEYBINDS.md`: 3 ปุ่มของมอดเป็น `key.keyboard.unknown`
4. bump `0.14.0-kingdoms.59` (เลขที่เหลือของเธรดนี้), generator + `tools/agent_check.sh`, push dev/sacottish, client test
5. ส่ง id บอสให้เธรดเควส

## ทดสอบในเกม
- `/summon kingsandmonsters:ogre_lord` → บอสสู้ได้ เลือดมากกว่าปกติ
- `/locate structure kingsandmonsters:ogre_kings_fort` แล้ว tp ไป → ป้อมสร้างขึ้นจริง
- `/summon kingsandmonsters:ogre_merchant` → ซื้อ Fort Map ได้

## ความเสี่ยง
- เพิ่ม structure ในโลกปกติ: โลกเดิมจะเจอเฉพาะใน chunk ใหม่
- แพ็กใหญ่ขึ้น ~19 MB, RAM ยังแนะนำ 10 GB

## build log
- kingdoms.59: เพิ่ม Kings & Monsters 2.1.0, scaling ogre_lord, ปุ่มลัด 3 ปุ่มเป็น unknown. agent_check ผ่าน
