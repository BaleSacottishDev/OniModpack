# STATE — สถานะงานของ agent

อัปเดตโดย `/planner`, `/build`, `/tester`, `/endlog` เท่านั้น (`/master` และ `/status` อ่านอย่างเดียว)
กฎ: [`AGENT_RULES.md`](AGENT_RULES.md)

## ตอนนี้

- Gate ปัจจุบัน: 3 (CI กำลังรัน, PR #17)
- Active plan: PLAN-20261210-01 (testing), PLAN-20261210-02 (built, รอ PR #12 merge ก่อน push)
- เวอร์ชันแพ็กล่าสุดบน main: 0.10.9
- เวอร์ชันที่จองไว้ (ทำพร้อมกันหลายคน): 0.10.10 #11, 0.10.11 #14, 0.10.12 #15, 0.10.14 #16 (merged), 0.10.15 PLAN-20261210-01 (#17), 0.11.2 #12 (อยู่บน mirror แล้ว), 0.11.3 #12 (คาดว่า), 0.11.4 PLAN-20261210-02 (เช็กก่อน push)

## ตารางแผน

| ID | ชื่อ | สถานะ | branch | ผู้ทำ | อัปเดต |
|---|---|---|---|---|---|
| PLAN-20261210-01 | อนิเมชันหลังเอนชานต์ แทน bridge PR #3 | testing | claude/enchant-fx | Claude | 2026-12-10 |
| PLAN-20261210-02 | เปลี่ยนชื่อที่แสดงบน GitHub เป็น Onitensei Empires + disclaimer | built | claude/project-thread-ncninr | Claude | 2026-12-10 |

## งานค้าง / ต้องติดตาม

- #14 (v0.10.11) และ #15 (v0.10.12) merge แล้ว
- PR #8: แก้ client test ที่ดาวน์โหลด packwiz-installer แล้วโดน GitHub API 403
- PR #3 ปิดแล้ว (แทนด้วย PLAN-20261210-01)
- PR #11 (draft, v0.10.10 ย้ายมินิแมพลงใต้ HUD), PR #12 (draft, v0.11.0 ทอยลูกเต๋าสุ่ม Origin/Class)
- PR #1 (secret pre-commit hook) รอ merge

## Activity Log

| วันที่ | สรุป |
|---|---|
| 2026-12-10 | ตั้ง workflow แบบ gate (`.claude/commands/`, `docsAgent/`, `tools/agent_check.sh`) |
