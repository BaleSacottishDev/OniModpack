---
description: ดูสถานะแผนและ gate ทั้งหมด (อ่านอย่างเดียว)
---
# /status — ดูสถานะ (อ่านอย่างเดียว)

บทบาท: **อ่านและรายงานเท่านั้น** ห้ามแก้ไขอะไร

## ขั้นตอน

1. อ่าน `docsAgent/STATE.md` และ `docsAgent/BACKLOG.md`
2. อ่านแผนทุกไฟล์ที่สถานะไม่ใช่ `done` / `cancelled` จาก `docsAgent/planner/PLAN-*.md`
3. ดู `git branch --show-current`, `git status --short` และ `version` ใน `pack/pack.toml`
4. แสดงสรุป:

```
## สถานะโปรเจกต์ YYYY-MM-DD

Branch: …  เวอร์ชันแพ็ก: …  ไฟล์ที่ยังไม่ commit: N
Gate ปัจจุบัน: …
Active Plan: …

### แผนที่เปิดอยู่
| ID | ชื่อ | สถานะ | วันที่ |
|---|---|---|---|

### BACKLOG (รอ)
| ID | ชื่อ | หมายเหตุ |
|---|---|---|

### แผนเสร็จล่าสุด (5 รายการ)
| ID | ชื่อ | วันที่ done |
|---|---|---|
```

ห้ามเปลี่ยนแปลงไฟล์ใด ๆ และห้ามรัน generator หรือ script ที่เขียนไฟล์
