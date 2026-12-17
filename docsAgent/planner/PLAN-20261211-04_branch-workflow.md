# PLAN-20261211-04 — Branch ต่อผู้พัฒนา (dev/sacottish, dev/yermirr) และ mirror จาก main เท่านั้น

สถานะ: done (ผู้ใช้ยืนยันทดสอบผ่าน อยู่บน main, 2026-12-17)
วันที่: 2026-12-11
ผู้ขอ: Sacottish
เวอร์ชันเป้าหมาย: ไม่ bump (ไม่กระทบผู้เล่น แตะแค่ workflow และเอกสาร)

## เป้าหมาย

- มี branch รวมงานถาวร 2 ตัว: `dev/sacottish` (งานของ Sacottish และ Claude) และ `dev/yermirr` (งานของ yermirr และ Codex) สร้างจาก main v0.12.5 แล้วเมื่อ 2026-12-11
- งานย่อยเปิด PR เข้า branch ของเจ้าของ ไม่เข้า `main` ตรง ๆ
- push ขึ้น branch ใดก็ตามที่ไม่ใช่ `main` ได้แค่ GitHub pre-release **ไม่ส่งเข้า mirror ของเซิร์ฟเวอร์จริง** (ตอนนี้ `build.yml` บน main ส่ง mirror จากทุก branch ถ้าเลขเวอร์ชันสูงกว่า)
- เมื่อทั้งสอง branch ยืนยันว่าใช้งานได้ ค่อยรวมแล้วเปิด PR เข้า `main` ด้วยเวอร์ชันจริง เซิร์ฟเวอร์อัปเดตเฉพาะตอนนั้น

## Flow ใหม่

```
claude/project-thread-*  --PR-->  dev/sacottish  --+
                                                   +--> release/<ver> (ทดสอบรวม) --PR--> main --> mirror/เซิร์ฟเวอร์
dev/yermirr-* (Codex)    --PR-->  dev/yermirr    --+
```

- เวอร์ชันบน branch รวมงานใช้หาง: `0.13.0-sacottish.N`, `0.13.0-yermirr.N` (tag pre-release ไม่ชนกัน) เวอร์ชันจริงไม่มีหาง ตั้งตอนเปิด PR เข้า main เท่านั้น
- `release/<ver>`: รวม `dev/sacottish` + `dev/yermirr` เพื่อทดสอบ pre-release รวมครั้งสุดท้าย แล้วเปิด PR เข้า main
- หลัง merge เข้า main: merge `main` กลับเข้า `dev/sacottish` และ `dev/yermirr` ให้ทั้งคู่เริ่มรอบใหม่จากจุดเดียวกัน

## Tasks

- [ ] T1: `.github/workflows/build.yml` ขั้น "Publish pack for auto-updating servers" เพิ่ม `&& github.ref == 'refs/heads/main'` (ตรงกับที่ branch NPC kingdoms ทำไว้) และเพิ่ม `release/**` ใน `on.push.branches`
- [ ] T2: `build.yml` ขั้น "Read pack version": เวอร์ชันที่มี `-` (หาง) ได้ชื่อ release `[ทดสอบ] Onitensei Empires v…` และหมายเหตุว่าไม่ได้ส่งเข้าเซิร์ฟเวอร์จริง (ทั่วไปกว่า `*-kingdoms*` ของ PLAN-20261211-03 จึงครอบคลุมกรณีนั้นด้วย)
- [ ] T3: `.claude/commands/tester.md`: ขั้น push ให้เปิด/อัปเดต PR เข้า `dev/sacottish` (ไม่ใช่ `main`) และแก้คำเตือน "push = ส่งเข้าเซิร์ฟเวอร์จริง" ให้ตรงกับความจริงใหม่ (เฉพาะ main)
- [ ] T4: `docsAgent/AGENT_RULES.md`: กฎข้อ 5 (push ไม่ใช่ main = pre-release เท่านั้น), ข้อ 6 (เวอร์ชันมีหางบน branch รวมงาน), หัวข้อทำงานหลายคน (ตาราง branch: ใครใช้ branch ไหน, flow release)
- [ ] T5: `AGENTS.md` หัวข้อ "Branches, PRs, releases" และ "CI", และ `CONTRIBUTING.md` หัวข้อ "Branch และ PR" อธิบาย flow เดียวกัน (CLAUDE.md อ้าง AGENTS.md อยู่แล้ว ไม่ต้องแก้)
- [ ] T6: `tools/agent_check.sh` ข้อ 6: ยอมรับเวอร์ชันมีหาง (ตรวจแค่ว่ามี `+version` อยู่แล้ว น่าจะไม่ต้องแก้ ตรวจยืนยันเท่านั้น)
- [ ] T7: รัน `tools/agent_check.sh` ให้ผ่าน

## ไฟล์ที่จะแตะ

- `.github/workflows/build.yml`
- `.claude/commands/tester.md`
- `docsAgent/AGENT_RULES.md`, `docsAgent/STATE.md`
- `AGENTS.md`, `CONTRIBUTING.md`

## กระทบโลก/เซิร์ฟเวอร์เดิม

- ไม่กระทบโลก ไม่ bump เวอร์ชัน
- ผลข้างเคียงที่ตั้งใจ: หลัง merge นี้ push จาก `claude/**`, `dev/**`, `release/**` จะไม่อัปเดตเซิร์ฟเวอร์อีก เซิร์ฟเวอร์อัปเดตเฉพาะเมื่อ main เปลี่ยน

## ความเสี่ยง

- R1: PLAN-20261211-03 (branch `claude/project-thread-517jou`) แก้บรรทัดเดียวกันใน `build.yml` จะชนตอน merge แก้โดยเก็บเงื่อนไข main-only และใช้รูปแบบหางทั่วไปของแผนนี้
- R2: PR ที่เปิดอยู่ก่อนหน้านี้ (ถ้ามี) ยังชี้เข้า main ต้องเปลี่ยน base เป็น branch รวมงานด้วยมือ
- R3: yermirr ใช้ Codex อ่าน `AGENTS.md` ถ้า yermirr ไม่เห็นด้วยกับ flow นี้ Codex จะยังเปิด PR เข้า main ตามเดิม

## คำถาม Q (คนต้องตอบก่อน approved)

- Q1 (scope อ่อนไหว `.github/workflows/**`): อนุมัติให้แก้ `build.yml` ตาม T1-T2 ไหม
- Q2 (scope อ่อนไหว `docsAgent/AGENT_RULES.md`, `.claude/commands/**`): อนุมัติให้เปลี่ยนกติกา workflow ตาม T3-T4 ไหม
- Q3: แผนนี้เข้า `dev/sacottish` ก่อนตาม flow ใหม่ หรือเข้า `main` ตรง ๆ ครั้งเดียว (แนะนำ: เข้า main ตรง เพราะตัวกัน mirror ต้องอยู่บน main ถึงจะมีผล และไม่ bump เวอร์ชันจึงไม่มีอะไรไปถึงผู้เล่น)
- Q4: yermirr ตกลงใช้ `dev/yermirr` และเปิด PR เข้า branch นั้นแทน main หรือยัง

## การตัดสินใจของคน (2026-12-11)

- ไม่ลบ branch เก่า ใช้แค่ `dev/sacottish` และ `dev/yermirr` เวลาพัฒนา
- "ต้องการให้ server กับ main เท่ากัน และเล่นได้ปกติ" และกดอนุมัติ "แก้ build.yml + เปิด PR" เข้า main (Q1, Q3)
- scope ที่ทำ: T1 (mirror จาก main เท่านั้น) + บันทึก branch ใน AGENTS.md/CONTRIBUTING.md ยังไม่ทำ T2-T4

## บันทึก build (จะเพิ่มตอน /build)

- 2026-12-11: build.yml mirror step gated on `refs/heads/main`; AGENTS.md + CONTRIBUTING.md document dev/sacottish, dev/yermirr. agent_check ALL PASSED. Pushed and PR into main (user approved "แก้ build.yml + เปิด PR").
