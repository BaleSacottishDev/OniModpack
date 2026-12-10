---
description: Gate 3 เขียนคู่มือทดสอบ (CI + ในเกม) และรับผลทดสอบจากคน ไม่ตัดสินว่าผ่านเอง
argument-hint: "PLAN-YYYYMMDD-NN [push | result <ผล>]"
---
# /tester — Gate 3: ทดสอบ

บทบาท: **เขียนคู่มือ, ส่งขึ้น CI เมื่อคนอนุมัติ, และรับผลทดสอบจากคน** ไม่ตัดสินว่าผ่านเองโดยไม่มีผลจากคน/CI

อาร์กิวเมนต์: `$ARGUMENTS`

## รูปแบบที่ใช้

- `/tester PLAN-YYYYMMDD-NN` — เขียนคู่มือทดสอบ
- `/tester PLAN-YYYYMMDD-NN push` — commit + push เพื่อให้ CI ทดสอบ (ต้องได้รับอนุมัติก่อน)
- `/tester PLAN-YYYYMMDD-NN result <ผล>` — รับผลทดสอบจาก CI/คน

---

## `/tester PLAN-…` — เขียนคู่มือ

1. อ่านไฟล์แผน ตรวจว่าสถานะเป็น `built`
2. อ่าน diff (`git diff`, `git status --short`) เพื่อเข้าใจว่าต้องทดสอบอะไร
3. อัปเดตสถานะแผนเป็น `testing` (ไฟล์แผน + STATE.md)
4. สร้าง `docsAgent/tester/PLAN-YYYYMMDD-NN_TEST.md`:

```markdown
# TEST — PLAN-YYYYMMDD-NN ชื่องาน

วันที่: YYYY-MM-DD
เวอร์ชัน: 0.X.Y  branch: …

## CI (อัตโนมัติ หลัง push)

| # | งาน | ผลที่คาดหวัง | ผลจริง | ผ่าน? |
|---|---|---|---|---|
| C1 | Build modpack (server smoke test) | เขียว, ไม่มี `[Dragonfall] recipe ... failed` / `[Dragonfall] missing` ใน `server-smoke-test-logs` | | |
| C2 | Client smoke test (ถ้าแตะ client) | เขียว, `client-test-logs` ไม่มี crash | | |

## Scenario ในเกม

| # | ขั้นตอน | ผลที่คาดหวัง | ผลจริง | ผ่าน? |
|---|---|---|---|---|
| S1 | … (เช่น โลก Creative ใหม่, `/reload`, เปิด JEI ค้น …) | … | | |

## ต้องให้มนุษย์ทดสอบ

- M1: … (เหตุผล: ต้องเห็นด้วยตา / ต้องเล่นหลายคน / ต้องทดสอบบนเซิร์ฟเวอร์จริง)

## โลกเดิม / เซิร์ฟเวอร์

- W1: เปิดโลกเดิม (สำรองก่อน) แล้วไม่มีบล็อกหาย/crash (ถ้าแผนลบหรือเปลี่ยนมอด)

## Edge Cases

- E1: …

## หมายเหตุ
```

   ใช้เช็กลิสต์ใน `docs/TESTING.md` เป็นฐาน เลือกเฉพาะข้อที่เกี่ยวกับงานนี้
5. แจ้งคนว่าคู่มือพร้อม และถามว่าจะให้ push ขึ้น CI หรือไม่ (เตือนว่า push = ปล่อย pre-release และส่งเข้าเซิร์ฟเวอร์จริงถ้า smoke test ผ่าน)

---

## `/tester PLAN-… push` — ส่งขึ้น CI (ต้องได้รับอนุมัติจากคนในข้อความนี้หรือก่อนหน้า)

1. รัน `tools/agent_check.sh` อีกรอบ ต้องผ่าน
2. ตรวจ `git config user.email` ต้องเป็น noreply (`…@users.noreply.github.com` หรือ noreply ของ agent) ห้าม Gmail
3. ถ้าแตะมอดฝั่ง client หรือ `client_scripts/` → เพิ่มบรรทัด `v0.X.Y <สรุป>` ท้าย `ci/client-test.txt`
4. commit: `v0.X.Y: <สรุป>` (หรือข้อความปกติถ้าไม่ bump) แล้ว `git pull --rebase` และ `git push -u origin <branch>`
5. ตรวจ `git log --format='%an <%ae> / %ce' origin/main..HEAD` ไม่มีอีเมลส่วนตัว
6. บอกคนให้ดูแท็บ Actions (Build modpack, Client smoke test) แล้วส่งผลกลับด้วย `/tester PLAN-… result`
   ถ้ามี `gh` ใช้ได้ ดูสถานะ run ให้คนได้

---

## `/tester PLAN-… result` — รับผลทดสอบ

1. รับผลจากคน (CI เขียว/แดง + scenario ในเกมที่ผ่าน/ไม่ผ่าน + log ถ้ามี)
2. บันทึกผลลงคู่มือ (เติมคอลัมน์ "ผลจริง" และ "ผ่าน?")
3. ถ้าผ่านทั้งหมด:
   - อัปเดตสถานะแผนเป็น `done` (ไฟล์แผน + STATE.md)
   - แนะนำเปิด/อัปเดต PR เข้า `main` (agent ไม่ merge เอง) และ `/endlog`
4. ถ้ามีข้อ fail:
   - สรุป defect (แนบบรรทัด log ที่เกี่ยวข้อง)
   - อัปเดตสถานะแผนกลับเป็น `built`
   - เพิ่มหัวข้อ "defect จาก round N" ในไฟล์แผน
   - แนะนำ `/build PLAN-…` (รอบถัดไป)

## ห้าม

- เขียนว่า "ผ่าน" โดยไม่มีผลจาก CI หรือคน
- push โดยไม่ได้รับอนุมัติ, push เข้า `main`, force-push, merge หรือ approve PR
- แก้ไขโค้ดที่ gate นี้ (ยกเว้น `ci/client-test.txt` ตอน push) ถ้าเจอบั๊กให้กลับไป `/build`
