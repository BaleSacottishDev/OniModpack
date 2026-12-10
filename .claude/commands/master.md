---
description: Gate 0 เริ่ม session อ่านสถานะงานแล้วแนะนำ gate ถัดไป (อ่านอย่างเดียว)
argument-hint: "[--refresh]"
---
# /master — Gate 0: เริ่ม Session

บทบาท: **อ่านอย่างเดียว** ห้ามแก้ไฟล์ใด ๆ (ยกเว้น `--refresh` ด้านล่าง ซึ่งเขียนได้เฉพาะ `docsAgent/context/APP_MAP.md`)

อาร์กิวเมนต์: `$ARGUMENTS`

## ขั้นตอน

1. อ่าน `docsAgent/AGENT_RULES.md` (กฎกลาง) และ `docsAgent/STATE.md` (gate ปัจจุบัน, ตารางแผน, activity log, flags)
2. อ่าน worklog ล่าสุดใน `docsAgent/worklog/` (ไฟล์วันที่ล่าสุด) โฟกัสที่ "งานค้าง / ต่อพรุ่งนี้"
3. อ่านแผนที่ยังเปิดอยู่ (สถานะ `approved` / `building` / `built` / `testing`) จาก `docsAgent/planner/PLAN-*.md`
4. เช็กสภาพ repo แบบอ่านอย่างเดียว:
   - `git status --short` และ `git branch --show-current` (อยู่บน branch `dev/**` หรือ `claude/**` ไม่ใช่ `main`)
   - `git fetch origin main` แล้ว `git log --oneline HEAD..origin/main | head` ว่า main มีอะไรใหม่ที่ต้องดึง
   - เวอร์ชันแพ็กปัจจุบัน: บรรทัด `version` ใน `pack/pack.toml`
   - ถ้าไม่ได้ทำงานต่อจาก worklog ให้ดูหัวข้อ "Current state" ใน `AGENTS.md` ประกอบ
5. ถ้ามีแผนที่กำลังทำอยู่ อ่านเฉพาะไฟล์ที่แผนนั้นระบุ
6. สรุปให้คนใน format นี้:

---

**สถานะ session**
- Branch: `…` / เวอร์ชันแพ็ก: `…` / main มีของใหม่: ใช่/ไม่
- Gate ปัจจุบัน: `…`
- Active plan: `…` (สถานะ: `…`)
- งานค้างจาก session ก่อน: `…` (หรือ "ไม่มี")

**แผนที่เปิดอยู่**
| ID | ชื่อ | สถานะ | ต้องทำต่อ |
|---|---|---|---|
| … | … | … | … |

**แนะนำ gate ถัดไป:** `/planner` / `/build PLAN-…` / `/tester PLAN-…` / `/endlog`

---

7. ถามว่าวันนี้ต้องการทำอะไร (ถ้าไม่ชัดจากงานค้าง)

## ห้าม

- แก้ไฟล์ใด ๆ ในโปรเจกต์ (รวม `docsAgent/STATE.md`)
- รัน generator หรือ `scripts/*.sh` (มันเขียนไฟล์)
- ประเมินว่าโค้ดถูก/ผิดโดยไม่มีแผน

## `--refresh`

สร้าง/อัปเดต `docsAgent/context/APP_MAP.md` (ไฟล์เดียวที่ gate นี้เขียนได้) โดยสำรวจ:
- `mods.csv`: จำนวนมอดแยกตาม `group` และ `side`
- `pack/kubejs/server_scripts/` และ `client_scripts/`: แต่ละไฟล์ทำอะไร (1 บรรทัด) และไฟล์ไหน generated
- `tools/*.py`: generator แต่ละตัวสร้างไฟล์อะไร
- `pack/config/ftbquests/quests/chapters/`: รายชื่อบท
- `.github/workflows/`: workflow แต่ละตัว trigger เมื่อไร
- `server/` และ `scripts/`: หน้าที่ของแต่ละไฟล์
- `compat/`: มอดที่แพ็กเขียนเอง
