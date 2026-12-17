# PLAN-20261210-03 — เปลี่ยนชื่อที่แสดงบน GitHub เป็น Onitensei Empires + ข้อความปฏิเสธความรับผิดชอบ

สถานะ: done (ผู้ใช้ยืนยันทดสอบผ่าน อยู่บน main, 2026-12-17)
วันที่: 2026-12-10
ผู้ขอ: Sacottish
เวอร์ชันเป้าหมาย: 0.11.4 (PR #12 ออกเป็น 0.11.3) เช็กอีกครั้งก่อน push (main อยู่ 0.10.15 แต่ server mirror และ release ล่าสุดอยู่ 0.11.2 จาก PR #12 ที่ยังไม่ merge; patch เพราะเปลี่ยนแค่ชื่อที่แสดง) push หลัง PR #12 merge เท่านั้น

## เป้าหมาย

หน้า repo บน GitHub แสดงชื่อแพ็กเป็น **Onitensei Empires** แทน "อาณาจักรมังกรเหล็ก — Dragonfall Kingdom" และมีข้อความแจ้งว่า

> มอดแพ็คนี้สร้างไว้เล่นกับเพื่อนเท่านั้น ทีมผู้สร้างไม่รับประกันว่าจะไม่มีปัญหาระหว่างเล่น
> สร้างขึ้นเพื่อความบันเทิง ตัวมอดแพ็คแจกฟรี ไม่มีการขายหรือเก็บเงินจากใคร
> อัดคลิปหรือสตรีมการเล่นลง YouTube ได้ตามปกติ (รวมถึงคลิปที่มีรายได้) ตามแนวทางการใช้งานของ Mojang
> มอดแต่ละตัวเป็นลิขสิทธิ์ของผู้สร้างมอดนั้น ๆ ดูรายชื่อใน docs/MODLIST.md

(ถ้อยคำสุดท้ายแก้ได้ตอนอนุมัติ)

ไม่เปลี่ยน: ชื่อไฟล์, id `dragonfall:*` ใน KubeJS, ชื่อสคริปต์ `dragonfall_*.js`, ระบบอัปเดตเซิร์ฟเวอร์ (`server/`, `scripts/publish-pack.sh`), เควส

## Tasks

- [x] T1: `README.md` เปลี่ยนหัวเรื่องบรรทัด 1 เป็น `# Onitensei Empires` และเพิ่มหัวข้อ "ข้อตกลงการใช้งาน" (ข้อความด้านบน) ใต้ย่อหน้าแนะนำ
- [ ] T2: ตั้ง GitHub About (repo description) ผ่าน `gh api -X PATCH repos/BaleSacottishDev/OniModpack -f description=…` เป็น
      `Onitensei Empires — มอดแพ็ค Minecraft 1.21.1 NeoForge แนวผจญภัยปราบบอส สร้างไว้เล่นกับเพื่อน แจกฟรี ไม่แสวงหากำไร`
      (ตอนนี้ช่อง description ว่างอยู่ ทำตอน `/tester … push` หลังคนตกลง เพราะเห็นได้ทันทีบนหน้า repo สาธารณะ)
- [x] T3: `pack/pack.toml` `name = "Onitensei Empires"` + bump `version` เป็นเลขถัดจาก PR #12 (น่าจะ 0.11.4) (Q1 ตอบแล้ว: เปลี่ยน) ต้อง rebase บน main หลัง PR #12 merge
- [x] T3b: ชื่อไฟล์ release จะกลายเป็น `Onitensei-Empires-<ver>*.mrpack/.zip` จึงแก้ที่อ้างชื่อไฟล์เดิม: `.github/workflows/build.yml` บรรทัด 94 (ข้อความ release notes), `docs/TESTING.md` บรรทัด 18-31 และ 69, `docs/ADMIN-PANEL.md` บรรทัด 16, `CONTRIBUTING.md` บรรทัด 272
- [x] T4: รัน `tools/agent_check.sh` ให้ผ่าน

## ไฟล์ที่จะแตะ

- `README.md` — หัวเรื่อง + หัวข้อข้อตกลงการใช้งาน
- GitHub repo setting: description (ไม่ใช่ไฟล์)
- `pack/pack.toml` — `name`, `version`
- `.github/workflows/build.yml`, `docs/TESTING.md`, `docs/ADMIN-PANEL.md`, `CONTRIBUTING.md` — ชื่อไฟล์ release (T3b)

## กระทบโลก/เซิร์ฟเวอร์เดิม

- README / description: ไม่กระทบเลย
- ถ้าเปลี่ยน `pack.toml` `name`: โลกและ auto-updater ไม่พัง (updater เทียบแค่ `version`) แต่
  - ชื่อไฟล์ release เปลี่ยนจาก `Dragonfall-Kingdom-0.10.x.mrpack` เป็น `Onitensei-Empires-0.10.x.mrpack` (`scripts/build.sh` ใช้ `name`)
  - ชื่อ instance ใน Prism ของคนที่ import ใหม่จะเปลี่ยน (ของเดิมไม่เปลี่ยนเอง)
  - เป็น release ใหม่ที่ push แล้วขึ้นเซิร์ฟเวอร์จริง

## ความเสี่ยง

- R0: ถ้า push ก่อน PR #12 merge เซิร์ฟเวอร์จะได้แพ็กที่ไม่มีของจาก PR #12 (เมนูวิดีโอ/เลือกตัวละคร) จึงรอ merge ก่อน

- R1: ข้อความ "ไม่แสวงหากำไร" อาจถูกตีความว่าห้ามทำคลิปมีรายได้ จึงเขียนให้ชัดว่าหมายถึงตัวแพ็กไม่เก็บเงิน และคลิปทำได้ตาม Mojang Usage Guidelines
- R2: ชื่อเดิม "Dragonfall Kingdom" ยังอยู่ในเอกสารอื่น (`docs/THEME.md`, `CONTRIBUTING.md`, `AGENTS.md`, `server/README-SERVER.md`, คอมเมนต์สคริปต์, ข้อความ commit ของ mirror) ซึ่งแผนนี้ไม่แตะ

## คำถาม Q (คนต้องตอบก่อน approved)

- Q1: เปลี่ยนชื่อใน `pack/pack.toml` ด้วยไหม? **ตอบแล้ว: เปลี่ยน** (เลขเปลี่ยนจาก 0.10.16 เป็นเลขถัดจาก PR #12 (น่าจะ 0.11.4) เพราะ mirror อยู่ 0.11.2 แล้ว updater ไม่ปล่อยเลขต่ำกว่า)
- Q4 (scope อ่อนไหว): แก้ `.github/workflows/build.yml` เฉพาะข้อความชื่อไฟล์ใน release notes (ไม่แตะขั้นตอน build/publish) โอเคไหม
- Q2: ถ้อยคำข้อตกลงการใช้งานด้านบนโอเคไหม
- Q3: คำอธิบาย GitHub About ตาม T2 โอเคไหม

## บันทึก build (จะเพิ่มตอน /build)

รอบ 1 (2026-12-10):
- อนุมัติโดย Sacottish 2026-12-10 (ถ้อยคำ disclaimer, About, แก้ข้อความใน build.yml, รอ push หลัง PR #12 merge)
- agent_check: ผ่าน (SKIP: packwiz ไม่มีในเครื่อง)
- generator ที่รัน: ไม่มี (agent_check รันเช็กแล้วไม่มี diff)
- เวอร์ชัน: 0.10.15 → 0.11.4 (ชั่วคราว ต้องเช็กเลขของ PR #12 ตอน rebase ก่อน push)
- ไฟล์ที่แก้: README.md, pack/pack.toml, .github/workflows/build.yml (ชื่อ release + ชื่อไฟล์ใน notes), docs/TESTING.md, docs/ADMIN-PANEL.md, CONTRIBUTING.md
- T2 (GitHub About) ยังไม่ทำ จะทำตอน push
- ต้องตรวจ: release ใหม่มีไฟล์ชื่อ Onitensei-Empires-*, Prism import แล้วชื่อ instance เป็น Onitensei Empires, เซิร์ฟเวอร์อัปเดตปกติ
- หมายเหตุ: เปลี่ยน ID จาก PLAN-20261210-02 เป็น -03 เพราะ PR #12 ใช้ -02 แล้ว; merge branch ของ PR #12 เข้ามา (version 0.11.3 → 0.11.4)
- 2026-12-10: PR #12 squash-merge เข้า main (f4a901f), ปิด PR #11, merge main เข้ามาแล้ว push v0.11.4
