# PLAN-20261218-01 — เพิ่ม Create Cardan Shafts + Aeronautics Landing Legs

สถานะ: testing (CI ผ่าน; approved 2026-12-18 by Sacottish card; built as 0.14.0-kingdoms.48)
เจ้าของ: Claude (thread ตรวจสอบและเพิ่มมอด) · branch: claude/project-thread-71k8qv → dev/sacottish
ที่มา: Sacottish ส่งลิงก์ CurseForge 2 ตัว (2026-12-18) ต่อจากรูปมอด Create addon

## มอด (CurseForge, หาเลขด้วย `packwiz curseforge add <url>`)

| slug | project | file | jar | ต้องการ | ในแพ็ก |
|---|---|---|---|---|---|
| create-cardan-shafts | 1546625 | 8146378 | create_cardan_shafts-0.1.6.jar (modId `sable_kardanwelle`) | create [6.0.9,6.1.0), sable ≥1.2.1 | create 6.0.10, sable 2.0.6 ✓ |
| create-aeronautics-landing-legs | 1735173 | 9108516 | legworks-1.0.0+mc1.21.1.jar (modId `legworks`) | create [6.0.10,6.1.0), sable [2.0.5,2.1), aeronautics [1.3.2,1.4.0) | create 6.0.10, sable 2.0.6, aeronautics 1.3.3 ✓ |

- ไม่มี dependency ใหม่ ไม่มี worldgen ไม่มีปุ่มลัด (เปิด jar ดูแล้ว)
- ทั้งสองไฟล์ดาวน์โหลดผ่าน API ได้ (ไม่ได้ปิด third-party download) ใช้ได้กับ .mrpack/-full/-curseforge

## งาน

- [ ] T1: `mods.csv` เพิ่ม 2 แถว `curseforge,<slug>,<project>,<file>,both,create-addon,<version>`
- [ ] T2: `tools/mod_info.tsv` เพิ่มชื่อ/ผู้สร้าง/คำอธิบายไทย
- [ ] T3: `scripts/sync-mods.sh`, `gen_modlist.py`, `gen_selfcheck.py`, `packwiz refresh`
- [ ] T4: bump `version` เป็น kingdoms ถัดไปที่ว่าง (คาดว่า 0.14.0-kingdoms.48) + บรรทัดใหม่ใน `ci/client-test.txt`
- [ ] T5: `tools/agent_check.sh origin/dev/sacottish` ผ่าน, push ขึ้น dev/sacottish, CI server + client ผ่าน

## ทดสอบในเกม

- K1: `/give @s sable_kardanwelle:cardan_connector` ต่อเพลาระหว่างยาน Sable/Aeronautics กับบล็อกที่ไม่อยู่แนวเดียวกัน แล้วแรงหมุนส่งถึงกัน
- K2: `/give @s legworks:simple_leg_mount` + `legworks:short_limb` (หรือ `hydraulic_leg_mount` + `leg_controller`) ติดใต้ยาน Aeronautics แล้วยานจอดบนพื้นได้ ขาพับ/กางได้

## ความเสี่ยง

- ทั้งคู่เป็นมอดใหม่ เวอร์ชัน 0.x/1.0.0 อาจมีบั๊กกับ contraption; ถอดออกได้ง่ายเพราะไม่มี worldgen แต่บล็อกที่วางไว้จะหาย
