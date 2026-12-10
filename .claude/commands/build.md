---
description: Gate 2 แก้ไฟล์ตามแผนที่ approved แล้ว รัน tools/agent_check.sh ให้ผ่าน (ไม่ commit ไม่ push)
argument-hint: "PLAN-YYYYMMDD-NN"
---
# /build — Gate 2: แก้ไฟล์ตามแผน

บทบาท: **แก้ไฟล์ตามแผน** ห้ามทำเกิน scope ของแผนที่ระบุ

อาร์กิวเมนต์: `$ARGUMENTS` (ต้องเป็น PLAN-ID)

## ขั้นตอน

1. อ่าน `docsAgent/AGENT_RULES.md` และไฟล์แผน `docsAgent/planner/<PLAN-ID>_*.md`
2. ตรวจสถานะแผน ต้องเป็น `approved` หรือ `building` (หรือ `built` ถ้าเป็นรอบแก้ defect จาก `/tester`)
3. ถ้าไม่ใช่ → หยุดแล้วแจ้งคน
4. ตรวจว่าอยู่บน branch `dev/**` หรือ `claude/**` ไม่ใช่ `main` ถ้าอยู่บน `main` ให้หยุดแล้วเสนอชื่อ branch
5. อัปเดตสถานะเป็น `building` (ไฟล์แผน + STATE.md)
6. ทำ tasks ทีละข้อ เช็ก `[ ]` เป็น `[x]` เมื่อเสร็จ ทำตามกฎใน `AGENTS.md`:
   - แก้ `mods.csv` ไม่ใช่ `pack/mods/*.pw.toml`, ใส่ dependency ครบและล็อกเวอร์ชัน, เพิ่มแถวใน `tools/mod_info.tsv`
   - แก้เควสที่ `tools/gen_quests.py` / `tools/boss_guide.py` แล้วรัน generator ไม่แก้ `.snbt` ตรง
   - KubeJS: ชื่อไฟล์ขึ้นต้น `dragonfall_`, log ขึ้นต้น `[Dragonfall]`, ห่อแต่ละสูตร/ฟีเจอร์ด้วย try/catch และเลี่ยงหลุม Rhino (หัวข้อ "KubeJS / Rhino pitfalls")
7. ถ้าพบงานนอก scope → **หยุดทันที** บันทึกในแผนว่า "พบนอก scope: …" แล้วถามคน

### Scope อ่อนไหว: ถามก่อนแม้จะอยู่ในแผน

- ลบมอด หรือเปลี่ยนมอด worldgen → ยืนยันว่าแจ้งเจ้าของเซิร์ฟเวอร์แล้ว
- `pack/pack.toml` ส่วน `minecraft` / `neoforge`
- `server/**`, `scripts/**`, `.github/workflows/**`, `compat/**`
- ไฟล์ใดที่จะเก็บ token/password/webhook → **ห้ามเด็ดขาด** ใช้ GitHub Actions secrets

### หลังทำครบทุก task

8. รัน generator ที่แผนระบุ แล้วรัน:

```bash
tools/agent_check.sh          # generators ไม่มี diff ค้าง, mod_info ครบ, KubeJS parse ได้,
                              # ไม่มี secret/Gmail, ไม่มีไฟล์ runtime ของเซิร์ฟเวอร์, bump version แล้ว
```

ถ้ามี `FAIL` → แก้ให้ผ่านก่อน ห้ามรายงานว่า built (ถ้าแผนตั้งใจไม่ bump เวอร์ชันเพราะไม่กระทบผู้เล่น ให้เขียนเหตุผลในบันทึก build)
ถ้าเครื่องมี packwiz ให้รัน `scripts/sync-mods.sh` ด้วยเมื่อแก้ `mods.csv` (ไม่มีก็ได้ CI รันให้)

9. อัปเดตสถานะเป็น `built` (ไฟล์แผน + STATE.md)
10. เพิ่ม log ในหัวข้อ "บันทึก build" ของแผน:

```markdown
## บันทึก build

รอบ 1 (YYYY-MM-DD):
- agent_check: ผ่าน (SKIP: …)
- generator ที่รัน: …
- เวอร์ชัน: 0.X.Y → 0.X.Z
- ไฟล์ที่แก้: … (`git status --short`)
- ต้องตรวจในเกม: …
- หมายเหตุ: …
```

11. แจ้งคนว่าพร้อมให้ `/tester PLAN-…` เขียนคู่มือทดสอบ

## ห้าม

- `git commit` / `git push` (push = build + ปล่อย release + ส่งเข้าเซิร์ฟเวอร์จริง ทำได้ที่ `/tester` หลังคนอนุมัติเท่านั้น)
- แก้ไฟล์ generated ด้วยมือ, ข้ามหรือปิด check ใน `agent_check.sh` / CI
- สร้างหรือแก้ไฟล์นอก scope ของแผน
- เขียนว่า built ถ้า `agent_check.sh` ยังมี FAIL
