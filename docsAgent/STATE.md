# STATE — สถานะงานของ agent

อัปเดตโดย `/planner`, `/build`, `/tester`, `/endlog` เท่านั้น (`/master` และ `/status` อ่านอย่างเดียว)
กฎ: [`AGENT_RULES.md`](AGENT_RULES.md)

## ตอนนี้

- Gate ปัจจุบัน: 3 (PLAN-20261211-01 outdoor spawn testing; prior plan rows retained)
- PLAN-20261217-02 และ -03 done: Sacottish ยืนยันผ่านในเกมบน 0.14.0-kingdoms.47 (2026-12-18). PLAN-20261214-02 (building; round A-1 kingdoms.34-35 tested, round A-2b kingdoms.37 army screen redesign pushed, CI passed, waiting for the user's in-game test with docsAgent/tester/PLAN-20261214-02_TEST-A2b.md). PR #27 (kingdoms.24-33) open into dev/sacottish, waiting for the user to merge. PLAN-20261213-04 (draft; after-phases cleanup). Handoff: docsAgent/worklog/2026-12-16.md. Older plans: see table.
- เวอร์ชันแพ็กล่าสุดบน main: 0.12.5
- เวอร์ชันที่จองไว้ (ทำพร้อมกันหลายคน): 0.10.10 #11, 0.10.11 #14, 0.10.12 #15, 0.10.14 #16 (merged), 0.10.15 PLAN-20261210-01 (#17), 0.11.2 #12 (อยู่บน mirror แล้ว), 0.11.3 #12, 0.11.4 PLAN-20261210-03, 0.11.5 PLAN-20261210-04, 0.12.0-0.12.4 PLAN-20261210-05, 0.14.0-kingdoms.38 PLAN-20261217-01 (รวม kingdoms.37), 0.14.0-kingdoms.41 PLAN-20261217-02 (รวม kingdoms.40), 0.14.0-mods.2 PLAN-20261217-03, 0.15.0-0.15.4 PLAN-20261213-05, 0.16.0 PLAN-20261218-05, 0.17.0 PLAN-20261218-02

- แบ่งงาน (Sacottish 2026-12-19): งานระบบ = Sacottish บน `dev/sacottish`, งาน UI = yermirr บน `dev/yermirr` ดู `context/WORK-SPLIT-20261219_system-ui.md` พื้นหลังสมุดเควสและแอนิเมชันส่งต่อ yermirr แล้ว (`context/quest-backgrounds/README.md`)

## ตารางแผน

| ID | ชื่อ | สถานะ | branch | ผู้ทำ | อัปเดต |
|---|---|---|---|---|---|
| PLAN-20261222-01 | ตระกูลรอง: ปราสาทขั้น 5 (townhall5) ในอาณาเขตตระกูลผู้เล่น ทหาร 6 + ผู้ว่าการ 1 เพิ่มกำลังทหารของตระกูล | cancelled | claude/project-thread-517jou | Claude | 2026-12-22 |
| PLAN-20261221-02 | กำลังพล (1 ตัว = 100 นาย) อิทธิพล และความภักดีของปราสาท (พักไว้) | closed | claude/project-thread-517jou | Claude | 2026-12-21 |
| PLAN-20261221-01 | ตระกูลรองและปราสาท townhall5 ในอาณาเขต (ผู้เล่น + NPC) | closed | claude/project-thread-517jou | Claude | 2026-12-21 |
| PLAN-20261220-03 | เพิ่ม Forbidden and Arcanus แบบผูกกับ Act + Valhelsia Furniture (Forge 5 ระดับตาม Act, ของแรงไว้ปลายเกม, กัน Catcher กับบอส) | draft (รอคำตอบ Q1 ถึง Q6) | dev/sacottish | Claude | 2026-12-20 |
| PLAN-20261219-02 | NPC ประจำเมือง 8 แบบ (เจ้าเมือง อาหาร ตีเหล็ก อัญมณี ทหารรับจ้าง พ่อมด) + รับของจาก Market ในสมุดเควส | built | claude/project-thread-517jou | Claude | 2026-12-19 |
| PLAN-20261219-06 | ระบบเวทใหม่แยกจาก Class: หน้าเวทกลางของทุกคน + หน้าของเผ่าสายเวท 7 เผ่า แทนต้น Arcana | testing (ผล v0.19.12: E4, E8 ถึง E10 ผ่าน; รอคนประกาศผ่าน) | claude/project-thread-17xeib | Claude (เธรดศึกษา AO) | 2026-12-19 |
| PLAN-20261219-05 | ตัด Blessing ให้ Class เปิดต้นไม้สกิล, ลูกเต๋าแยกเผ่ากับ Class (Class ทอย 4 ครั้ง) | testing (ผล v0.19.11: B5 ถึง B8 ผ่าน ด้วยมอดลูกเต๋า 1.3.2) | claude/project-thread-17xeib | Claude (เธรดศึกษา AO) | 2026-12-19 |
| PLAN-20261218-05 | Act 1-6 เป็นลำดับบอสเส้นเดียวแบบ Raven's + บอกทางแบบตามรอย | testing (ใน 0.17.0, PR #29) | claude/project-thread-i777hq (PR #29) | Claude | 2026-12-19 |
| PLAN-20261218-02 | สายสร้าง (อาณาจักร + เทคโนโลยี) แบบ Tech ของ Ascendra, บทไม่ล็อกกัน | testing (0.17.0, PR #29) | claude/project-thread-i777hq (PR #29) | Claude | 2026-12-19 |
| PLAN-20261213-05 | ขยายเควส 2 ภาษา + รางวัล/skill point (มอดใหม่ย้ายไปเธรดมอด) | testing (0.15.3 = 0.15.0 + dev/sacottish kingdoms.48, PR #29) | claude/project-thread-i777hq → PR เข้า dev/sacottish | Claude | 2026-12-18 |
| PLAN-20261219-01 | เอาบอสใหม่เติมเนื้อเรื่อง: ฉบับ 4: สายหลัก 7 Act 64 บอส (ใหม่ 35), แบบผสมรายมิติ, ตารางขั้น T1-T14 เป็นค่าขั้นต่ำ, ระดับความยากเซิร์ฟเวอร์ 4 ระดับ, เก็บการฆ่าก่อนเวลา, ตารางขั้น T1-T10, ล็อกมิติ; เป้า 0.18.0 บน PR #29 | testing (0.18.0 build เสร็จบน claude/project-thread-i777hq ยังไม่ push รอคนอนุมัติ) | claude/project-thread-i777hq (PR #29) | Claude (เธรดศึกษา AO) เขียนแผน, เสนอให้เธรดเควส build |
| PLAN-20261218-03 | พื้นหลังสมุดเควสรายบท (shader ของ Certain Questing Additions) | approved | ยังไม่มี (ต่อจาก PR 29) | Claude | 2026-12-18 |
| PLAN-20261217-03 | อัปเดต Relics 0.10 → 0.12 (beta) + Reliquified ISS (ประเมินผลกระทบ) | done | claude/project-thread-71k8qv | Claude | 2026-12-17 |
| PLAN-20261217-02 | เพิ่มมอดชุด ★ จาก Ambient Odyssey 14 มอด + dep 4 + Create addon 4 + CQA + Epic Knights Addon + อัปเดตย่อย 14 มอด (ไม่เอา Lootr) | done | claude/project-thread-71k8qv | Claude | 2026-12-18 |
| PLAN-20261217-01 | เพิ่มมอดกล่องเก็บของ Sophisticated Storage (+ Create Integration) | built | claude/project-thread-nff09x | Claude | 2026-12-17 |
| PLAN-20261211-06 | FPS ในเมืองอาณาจักร (ปิดป้าย claim ของ Recruits, ลดภาระ NPC) | done | claude/project-thread-517jou | Claude | 2026-12-11 |
| PLAN-20261211-05 | NPC Kingdoms add-on เฟส 2 (เศรษฐกิจและการปกครอง) | done | claude/project-thread-517jou | Claude | 2026-12-11 |
| PLAN-20261212-01 | NPC Kingdoms add-on เฟส 3 (raid การทูต สงคราม) | done | claude/project-thread-517jou | Claude | 2026-12-12 |
| PLAN-20261213-01 | เตรียมพื้นที่เมืองแบบใหม่: เลี่ยงสิ่งปลูกสร้าง เคลียร์และเกลี่ยพื้นทั้งเขตสร้าง | done | claude/project-thread-517jou | Claude | 2026-12-13 |
| PLAN-20261213-04 | งานเก็บหลังจบทุกเฟส (dev/sacottish) | building | claude/project-thread-517jou | Claude | 2026-12-13 |
| PLAN-20261214-02 | งานต่อ: เสบียงทหาร คลังเสบียง กล่องเก็บของ Epic Knights Addon | building | claude/project-thread-517jou | Claude | 2026-12-14 |
| PLAN-20261214-01 | แก้บั๊กเล็ก NPC Kingdoms ก่อน merge | done | claude/project-thread-517jou | Claude | 2026-12-14 |
| PLAN-20261213-03 | ถนนเข้าตึก ไฟในเมือง อุดช่องกำแพง | done | claude/project-thread-517jou | Claude | 2026-12-13 |
| PLAN-20261213-02 | NPC Kingdoms เฟส 4: ตระกูล = faction, หน้าจอบริหาร, การเติบโต 5 ขั้น | done | claude/project-thread-517jou | Claude | 2026-12-13 |
| PLAN-20261212-02 | บอร์ดประกาศอาณาจักร: โมเดลใหม่ + UI กระดานติดใบประกาศ | done | claude/project-thread-517jou | Claude | 2026-12-12 |
| PLAN-20261211-03 | NPC Kingdoms add-on เฟส 1 (รากฐาน) | done | claude/project-thread-517jou | Claude | 2026-12-11 |
| PLAN-20261211-04 | Branch ต่อผู้พัฒนา (dev/sacottish, dev/yermirr) + mirror จาก main เท่านั้น | done | claude/project-thread-egzflw | Claude | 2026-12-11 |
| PLAN-20261211-01 | Calmer outdoor spawns | done | dev/outdoor-spawns | Codex | 2026-12-11 |
| PLAN-20261210-04 | ลูกเต๋า Origin มีหน้าเท่าจำนวนเผ่าจริง (D56) | done | claude/project-thread-ncninr | Claude | 2026-12-10 |
| PLAN-20261210-02 | PR #12 integration, complete random pools, asset size | done | dev/animated-origin-dice | Codex | 2026-12-10 |
| PLAN-20261210-01 | อนิเมชันหลังเอนชานต์ แทน bridge PR #3 | done | claude/enchant-fx | Claude | 2026-12-10 |
| PLAN-20261210-03 | เปลี่ยนชื่อที่แสดงบน GitHub เป็น Onitensei Empires + disclaimer | done | claude/project-thread-ncninr | Claude | 2026-12-10 |
| PLAN-20261210-05 | ระบบ Blessing (พร) 10 พร + ต้นไม้สกิล + Simply Bows + เปิด Farmer/Rancher | done | claude/project-thread-aos6rl | Claude | 2026-12-10 |
| PLAN-20261210-06 | ต้นไม้สกิลของ class 22 ต้น (หลัง -05) | superseded (แทนด้วย PLAN-20261219-05) | claude/project-thread-aos6rl | Claude | 2026-12-10 |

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
