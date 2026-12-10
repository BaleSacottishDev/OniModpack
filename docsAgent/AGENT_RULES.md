# AGENT_RULES — กฎกลางของ workflow แบบ gate

ใช้กับทุกคนที่ทำงานใน repo นี้: Claude Code (`/master`, `/planner`, …), Codex และคน
รายละเอียดของโปรเจกต์อยู่ที่ [`AGENTS.md`](../AGENTS.md) (อังกฤษ) และ [`CONTRIBUTING.md`](../CONTRIBUTING.md) (ไทย) ไฟล์นี้เป็นกฎของ "ขั้นตอนการทำงาน"

## Gate

| Gate | คำสั่ง | ทำอะไร | แก้ไฟล์ได้ |
|---|---|---|---|
| 0 | `/master` | อ่านสถานะ, สรุป, แนะนำ gate ถัดไป | ไม่ได้ (ยกเว้น `--refresh` → `docsAgent/context/APP_MAP.md`) |
| 1 | `/planner` | เขียนแผน `PLAN-YYYYMMDD-NN` รอคนอนุมัติ | เฉพาะ `docsAgent/` |
| 2 | `/build PLAN-…` | แก้ไฟล์ตามแผน, รัน `tools/agent_check.sh` | ไฟล์ในแผน + `docsAgent/` |
| 3 | `/tester PLAN-…` | คู่มือทดสอบ, push ขึ้น CI เมื่ออนุมัติ, รับผล | `docsAgent/` (+ `ci/client-test.txt` ตอน push) |
| 4 | `/endlog` | worklog + อัปเดต STATE | เฉพาะ `docsAgent/` |
| - | `/status` | รายงานสถานะ | ไม่ได้ |

คำสั่งเต็มของแต่ละ gate อยู่ที่ `.claude/commands/<ชื่อ>.md` (Codex: อ่านไฟล์นั้นแล้วทำตาม เมื่อคนสั่ง "gate master", "/planner …" ฯลฯ)

## สถานะแผน

`draft` → `approved` → `building` → `built` → `testing` → `done`
ทางแยก: `testing` → `built` (มี defect, กลับไป `/build`), `blocked (→ BL-xx)`, `cancelled`

- มีแค่คนเท่านั้นที่เปลี่ยน `draft` → `approved` และให้ผล "ผ่าน" ใน `/tester … result`
- สถานะต้องตรงกันทั้งในไฟล์แผนและตารางใน `STATE.md` ทุกครั้งที่เปลี่ยน

## กฎหลัก

1. ไม่มีแผนที่ `approved` = ไม่แก้ไฟล์นอก `docsAgent/` (งานเล็กมาก เช่นแก้คำผิดในเอกสาร คนสั่งข้าม gate ได้ แต่ต้องสั่งชัดเจน)
2. ทำเฉพาะ scope ของแผน เจออะไรนอกแผนให้หยุดแล้วถาม
3. ห้ามแก้ไฟล์ generated ด้วยมือ (ตารางใน `AGENTS.md`) แก้ generator แล้วรันใหม่
4. ก่อนบอกว่า built ต้องให้ `tools/agent_check.sh` ผ่าน
5. **push = release**: push branch ที่แตะ `mods.csv`, `pack/**`, `server/**`, `scripts/**`, workflows จะ build, ปล่อย pre-release และส่งเข้าเซิร์ฟเวอร์จริง (ถ้า smoke test ผ่าน) ดังนั้น push ได้เฉพาะ `/tester … push` หลังคนอนุมัติ
6. งานที่ผู้เล่นได้รับต้อง bump `version` ใน `pack/pack.toml` (`0.MINOR.PATCH`) ถ้าทำงานพร้อมกันหลายคน ตกลงเลขเวอร์ชันกันใน `STATE.md` ก่อน
7. agent ห้าม merge, approve, push เข้า `main`, force-push branch คนอื่น
8. ห้ามมี token/password/webhook/rcon password ใน repo (repo เป็น public) และห้ามอีเมลส่วนตัวใน commit ใช้ noreply เท่านั้น
9. ห้าม commit ไฟล์ runtime ของเซิร์ฟเวอร์ (`ops.json`, `whitelist.json`, `usercache.json`, `world/`, `logs/`) และ jar ของมอดคนอื่น
10. Agent เปิดเกมไม่ได้ ต้องบอกเสมอว่าอะไรยังต้องตรวจในเกม

## Scope อ่อนไหว (ต้องขออนุมัติแยกข้อในแผน และถามซ้ำตอน build)

| Scope | เพราะ |
|---|---|
| ลบมอด, เปลี่ยนมอด worldgen, อัปเดตมอดข้าม major | โลกเดิมอาจพัง บล็อก/ไอเท็มหาย ต้องแจ้งเจ้าของเซิร์ฟเวอร์ |
| `pack/pack.toml` ส่วน `minecraft` / `neoforge` | เปลี่ยน loader ทุกคนต้องติดตั้งใหม่ |
| `server/start.sh`, `server/start.bat`, `pack-url.txt`, `server/server.properties` | ระบบอัปเดตเซิร์ฟเวอร์เอง พังแล้วเซิร์ฟเวอร์ไม่ขึ้น |
| `scripts/publish-pack.sh`, `scripts/build.sh`, `scripts/smoke-test-server.sh`, `.github/workflows/**` | ระบบ build/ปล่อย release/ตัวกันพัง |
| secret / token (`PACK_MIRROR_TOKEN`, rcon) | ต้องอยู่ใน GitHub Actions secrets เท่านั้น |
| `compat/**` | Java mod ของแพ็กเอง ต้อง build ผ่าน CI |
| `docsAgent/AGENT_RULES.md`, `.claude/commands/**`, `tools/agent_check.sh` | เปลี่ยนกติกาของ workflow นี้เอง |

## ทำงานหลายคน / หลาย agent

- ทุกคนใช้ `docsAgent/` ชุดเดียวกันใน repo, `git pull --rebase` ก่อนเริ่ม (`/master` เช็กให้)
- หนึ่งแผนต่อหนึ่ง branch (`dev/<เรื่อง>` สำหรับคน/Codex, `claude/<เรื่อง>` สำหรับ Claude) ใส่ชื่อ branch ในตาราง STATE
- ID แผนไม่ซ้ำ: ก่อนสร้าง ให้ดูตารางใน STATE.md ของ `origin/main` และ branch ที่เปิดอยู่
- ถ้า STATE.md ชนกันตอน merge ให้เก็บทุกแถวของทั้งสองฝั่ง
