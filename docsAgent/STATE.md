# STATE — สถานะงานของ agent

อัปเดตโดย `/planner`, `/build`, `/tester`, `/endlog` เท่านั้น (`/master` และ `/status` อ่านอย่างเดียว)
กฎ: [`AGENT_RULES.md`](AGENT_RULES.md)

## ตอนนี้

- Gate ปัจจุบัน: 1 (รออนุมัติแผน)
- Active plan: PLAN-20261210-01 (draft)
- เวอร์ชันแพ็กล่าสุดบน main: 0.10.9
- เวอร์ชันที่จองไว้ (ทำพร้อมกันหลายคน): 0.10.10 #11, 0.10.11 #14, 0.10.12 #15, 0.10.13 PLAN-20261210-01, 0.11.0 #12

## ตารางแผน

| ID | ชื่อ | สถานะ | branch | ผู้ทำ | อัปเดต |
|---|---|---|---|---|---|
| PLAN-20261210-01 | อนิเมชันหลังเอนชานต์ แทน bridge PR #3 | draft | (รอ Q5) | Claude | 2026-12-10 |

## งานค้าง / ต้องติดตาม

- PR #8: แก้ client test ที่ดาวน์โหลด packwiz-installer แล้วโดน GitHub API 403
- PR #3 (draft, Hands-On Apothic) ใช้ในเกมไม่ได้ จะถูกแทนด้วย PLAN-20261210-01
- PR #11 (draft, v0.10.10 ย้ายมินิแมพลงใต้ HUD), PR #12 (draft, v0.11.0 ทอยลูกเต๋าสุ่ม Origin/Class)
- PR #1 (secret pre-commit hook) รอ merge

## Activity Log

| วันที่ | สรุป |
|---|---|
| 2026-12-10 | ตั้ง workflow แบบ gate (`.claude/commands/`, `docsAgent/`, `tools/agent_check.sh`) |
