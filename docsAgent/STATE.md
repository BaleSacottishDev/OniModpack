# STATE — สถานะงานของ agent

อัปเดตโดย `/planner`, `/build`, `/tester`, `/endlog` เท่านั้น (`/master` และ `/status` อ่านอย่างเดียว)
กฎ: [`AGENT_RULES.md`](AGENT_RULES.md)

## ตอนนี้

- Gate ปัจจุบัน: 3 (PLAN-20261211-01 outdoor spawn testing; prior plan rows retained)
- Active plan: PLAN-20261217-01 (draft; AO mods, 0.14.0-mods.1). PLAN-20261212-01 (built 0.14.0-kingdoms.8, approved 2026-12-12; NPC Kingdoms phase 3, raids, diplomacy, war). PLAN-20261211-05 done (0.14.0-kingdoms.7 passed in-game 2026-12-12; NPC Kingdoms phase 2, economy and governance). PLAN-20261211-03 done (phase 1 passed in-game rounds 4-5 on 0.14.0-kingdoms.5; PR #23 merged into dev/sacottish; phase 2 PR #24 merged). PLAN-20261211-01 (testing; outdoor spawn balance). Prior plan rows retained.
- เวอร์ชันแพ็กล่าสุดบน main: 0.12.5
- เวอร์ชันที่จองไว้ (ทำพร้อมกันหลายคน): 0.10.10 #11, 0.10.11 #14, 0.10.12 #15, 0.10.14 #16 (merged), 0.10.15 PLAN-20261210-01 (#17), 0.11.2 #12 (อยู่บน mirror แล้ว), 0.11.3 #12, 0.11.4 PLAN-20261210-03, 0.11.5 PLAN-20261210-04, 0.12.0-0.12.4 PLAN-20261210-05

## ตารางแผน

| ID | ชื่อ | สถานะ | branch | ผู้ทำ | อัปเดต |
|---|---|---|---|---|---|
| PLAN-20261217-02 | อัปเดต Relics 0.10 → 0.12 (beta) + Reliquified ISS (ประเมินผลกระทบ) | draft | claude/project-thread-71k8qv | Claude | 2026-12-17 |
| PLAN-20261217-01 | เพิ่มมอดชุด ★ จาก Ambient Odyssey 14 มอด + dep 4 + Create addon 4 + CQA + อัปเดตย่อย 14 มอด (ไม่เอา Lootr) | draft | claude/project-thread-71k8qv | Claude | 2026-12-17 |
| PLAN-20261213-05 | ขยายเควส 2 ภาษา + รางวัล/skill point + อาวุธ/เวทจาก Ambient Odyssey | draft | dev/sacottish (build บน claude/**) | Claude | 2026-12-18 |
| PLAN-20261211-06 | FPS ในเมืองอาณาจักร (ปิดป้าย claim ของ Recruits, ลดภาระ NPC) | done | claude/project-thread-517jou | Claude | 2026-12-11 |
| PLAN-20261211-05 | NPC Kingdoms add-on เฟส 2 (เศรษฐกิจและการปกครอง) | done | claude/project-thread-517jou | Claude | 2026-12-11 |
| PLAN-20261212-01 | NPC Kingdoms add-on เฟส 3 (raid การทูต สงคราม) | built | claude/project-thread-517jou | Claude | 2026-12-12 |
| PLAN-20261213-01 | เตรียมพื้นที่เมืองแบบใหม่: เลี่ยงสิ่งปลูกสร้าง เคลียร์และเกลี่ยพื้นทั้งเขตสร้าง | done | claude/project-thread-517jou | Claude | 2026-12-13 |
| PLAN-20261212-02 | บอร์ดประกาศอาณาจักร: โมเดลใหม่ + UI กระดานติดใบประกาศ | built | claude/project-thread-517jou | Claude | 2026-12-12 |
| PLAN-20261211-03 | NPC Kingdoms add-on เฟส 1 (รากฐาน) | done | claude/project-thread-517jou | Claude | 2026-12-11 |
| PLAN-20261211-04 | Branch ต่อผู้พัฒนา (dev/sacottish, dev/yermirr) + mirror จาก main เท่านั้น | testing | claude/project-thread-egzflw | Claude | 2026-12-11 |
| PLAN-20261211-01 | Calmer outdoor spawns | testing | dev/outdoor-spawns | Codex | 2026-12-11 |
| PLAN-20261210-04 | ลูกเต๋า Origin มีหน้าเท่าจำนวนเผ่าจริง (D56) | testing | claude/project-thread-ncninr | Claude | 2026-12-10 |
| PLAN-20261210-02 | PR #12 integration, complete random pools, asset size | testing | dev/animated-origin-dice | Codex | 2026-12-10 |
| PLAN-20261210-01 | อนิเมชันหลังเอนชานต์ แทน bridge PR #3 | testing | claude/enchant-fx | Claude | 2026-12-10 |
| PLAN-20261210-03 | เปลี่ยนชื่อที่แสดงบน GitHub เป็น Onitensei Empires + disclaimer | testing | claude/project-thread-ncninr | Claude | 2026-12-10 |
| PLAN-20261210-05 | ระบบ Blessing (พร) 10 พร + ต้นไม้สกิล + Simply Bows + เปิด Farmer/Rancher | testing | claude/project-thread-aos6rl | Claude | 2026-12-10 |
| PLAN-20261210-06 | ต้นไม้สกิลของ class 22 ต้น (หลัง -05) | draft | claude/project-thread-aos6rl | Claude | 2026-12-10 |

## งานค้าง / ต้องติดตาม

- #14 (v0.10.11) และ #15 (v0.10.12) merge แล้ว
- PR #8: แก้ client test ที่ดาวน์โหลด packwiz-installer แล้วโดน GitHub API 403
- PR #3 ปิดแล้ว (แทนด้วย PLAN-20261210-01)
- PR #11 (draft, v0.10.10 ย้ายมินิแมพลงใต้ HUD), PR #12 (draft, v0.11.0 ทอยลูกเต๋าสุ่ม Origin/Class)
- PR #1 (secret pre-commit hook) รอ merge

## Activity Log

| วันที่ | สรุป |
|---|---|
| 2026-12-11 | PLAN-20261211-06 done: kingdoms.6 ปิดป้าย claim ของ Recruits + ลดภาระ NPC, FPS ในเมืองบนเครื่องเพื่อน 17-20 → ~50 |
| 2026-12-11 | NPC Kingdoms เฟส 1 จบ (PLAN-20261211-03 done, 0.14.0-kingdoms.5, PR #23 → dev/sacottish); เริ่มวางแผนเฟส 2 (PLAN-20261211-05) |
| 2026-12-11 | สร้าง branch รวมงาน `dev/sacottish` และ `dev/yermirr` จาก main v0.12.5; PLAN-20261211-04 (draft) |
| 2026-12-10 | ตั้ง workflow แบบ gate (`.claude/commands/`, `docsAgent/`, `tools/agent_check.sh`) |

PR #12 reserves v0.11.3. User approved PLAN-20261210-02 including Java companion and CI filename scope; tester push/CI/ready authorization is recorded in the plan.

Version reservation: 0.12.5 for PLAN-20261211-01 (testing; verify concurrent reservations before build).

2026-12-11: PLAN-20261211-01, v0.12.5, draft PR #21. Offline checks + build/server/client CI passed; local game updated with backups. Human day/night balance test pending; plan remains testing.

Version reservation: 0.14.0 for PLAN-20261211-03 and its later phases (test pre-releases `0.14.0-kingdoms.N` from claude/project-thread-517jou, never published to the server mirror).
