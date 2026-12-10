---
description: Gate 4 บันทึกจบวันลง docsAgent/worklog และอัปเดต STATE.md เพื่อส่งต่อ session ถัดไป
---
# /endlog — Gate 4: บันทึกจบวัน

บทบาท: **บันทึกสรุปงานของวัน** เพื่อให้ session ถัดไป (ของเรา ของเพื่อน หรือ Codex) ทำต่อได้ทันที แก้ได้เฉพาะ `docsAgent/`

## ขั้นตอน

1. อ่าน `docsAgent/STATE.md` และแผนทั้งหมดที่แตะวันนี้
2. อ่าน worklog ล่าสุด (ถ้ามี) เพื่อความต่อเนื่อง
3. ดู `git status --short`, `git log --oneline -10` และเวอร์ชันใน `pack/pack.toml`
4. สร้าง/อัปเดต `docsAgent/worklog/YYYY-MM-DD.md`:

```markdown
# Worklog YYYY-MM-DD

ผู้ทำ: … (คน / agent)  branch: …  เวอร์ชันแพ็ก: …

## สรุปงานวันนี้

| แผน | งาน | สถานะ |
|---|---|---|
| PLAN-… | … | done / built / testing |

## ผลลัพธ์สำคัญ

- … (release/PR ที่ออก, ผล CI)

## งานค้าง / ต่อพรุ่งนี้

- [ ] …  ← สิ่งที่ต้องทำต่อ session ถัดไป

## Flags / ต้องระวัง

- … (ไฟล์ที่ยังไม่ commit, การเปลี่ยนที่กระทบโลกเดิม, PR ที่รอ merge)

## หมายเหตุ
```

5. อัปเดต `docsAgent/STATE.md`:
   - Activity Log เพิ่มแถววันนี้
   - "งานค้าง / ต้องติดตาม" ให้ตรงกับ worklog
   - Gate ปัจจุบัน / Active plan
6. แผนที่ค้าง `approved`/`built` นาน หรือถูกแทนแล้ว → เปลี่ยนเป็น `blocked (→ BL-xx)` และย้ายเหตุผลไป `docsAgent/BACKLOG.md`
7. แจ้งคนว่า session พร้อมปิด และ session ถัดไปควรเริ่มด้วยอะไร (ปกติคือ `/master`)

## หมายเหตุ

- endlog ไม่ได้แปลว่างานจบ แต่เป็นจุดส่งต่อ
- commit ไฟล์ใน `docsAgent/` เฉพาะเมื่อคนสั่ง (ถามถ้าไม่แน่ใจ) ด้วยอีเมล noreply ข้อความ `docs(agent): worklog YYYY-MM-DD`
  การ push ที่แตะแค่ `docsAgent/` ไม่ trigger build/release
