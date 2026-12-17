# PLAN-20261210-05 — ระบบ Blessing (พร) + ต้นไม้สกิล 10 ต้น

สถานะ: done (ผู้ใช้ยืนยันทดสอบผ่าน อยู่บน main, 2026-12-17)
วันที่: 2026-12-10
ผู้ขอ: Sacottish
เวอร์ชันเป้าหมาย: 0.12.0 (ปัจจุบันบน main 0.11.4, minor เพราะเปลี่ยนระบบสกิลทั้งระบบ เพิ่มชั้นเลือกใหม่ และเพิ่มม็อด)
แผนต่อเนื่อง: PLAN-20261210-06 (ต้นไม้สกิลของ class 22 ต้น) ทำหลังแผนนี้

## เป้าหมาย

ผู้เล่นทุกคนมีตัวตน 3 ชั้น เลือกต่อคน ไม่ผูกทีม FTB:

1. **เผ่า (Origin)** และ **Class** จาก Neo Origins เหมือนเดิม (สุ่มด้วยลูกเต๋าหรือเลือกเอง)
2. **Blessing (พร)** ชั้นเลือกที่ 3 ในหน้าจอ Neo Origins เลือกเองได้ 1 พรจาก 10 พร ทุกพรเลือกได้ไม่จำกัดตาม class
3. เลือกพรแล้วได้ **ของเริ่มเกม** ของพรนั้น และ **ต้นไม้สกิลของพร** (Pufferfish's Skills) เปิดให้ใช้ ต้นไม้ของพรอื่นล็อก
4. ถ้า class ตรงกับพร ("สายตรง") ปลด **capstone** ปลายต้นไม้ได้ คนเลือกข้ามสายเล่นได้แต่ไปไม่สุด
5. ต้นไม้ Combat / Mining เดิมเอาออก
6. Farmer และ Rancher กลับมาอยู่ในหน้าเลือก class และ pool ลูกเต๋า (ทุก class มีโอกาสเท่ากัน)
7. เพิ่มม็อด **Simply Bows** ให้สาย Hunt มีอาวุธหลากหลาย

## Blessing 10 พร

| พร | สายย่อย (กิ่ง) | ค่าหลักที่ใช้ | ของประจำพร (ม็อดที่มีอยู่) | class สายตรง (ปลด capstone) |
|---|---|---|---|---|
| Blade (ดาบ) | Duelist / Executioner / Dragonslayer | sword/axe/melee damage, attack speed, crit, armor shred, life steal | Simply Swords, Epic Knights | Warrior, Berserker |
| Bulwark (โล่) | Shieldwall / Juggernaut / Guardian | max health, armor, toughness, resistance, knockback resist, damage reflection | Epic Knights โล่/เกราะ | Sentinel, Titan, Paladin |
| Hunt (การล่า) | Sharpshooter / Skirmisher | ranged damage, ความเร็วลูกธนู/หน้าไม้, draw speed, crit, movement | **Simply Bows (ใหม่)**, ธนู/หน้าไม้ vanilla | Archer, Scout |
| Shadow (เงา) | Assassin / Phantom / Thief | stealth, crit damage, attack speed, movement, fall reduction, luck | Simply Swords อาวุธเร็ว | Rogue |
| Arcana (เวท) | Elementalist / Arcanist / Occultist | max mana, mana regen, spell power (รวม + แยกสำนัก), cooldown reduction | Iron's Spells + addon | เผ่าสายเวท (Fire/Water/Earth/Air/Gravity/Darkness Mage, Necromancer ฯลฯ) |
| Light (แสง) | Healer / Templar / Druid | healing, holy/nature spell power, regen, magic resistance | Paladin Spells, Iron's Spells | Cleric, Herbalist, Paladin |
| Command (ผู้นำ) | Dragon Rider / Warlord (+ Beast Tamer ถ้าเหมาะ) | mount speed, tamed damage/resistance | Ice and Fire, Archie's Dinosaurs, Alshanex's Familiars, Villager Recruits | Beastmaster, Rancher |
| Forge (ช่าง) | Smith / Engineer / Delver | mining/tool speed, fortune, repair cost, block reach | Create: Gunsmithing, Create Big Cannons, Create Stuff & Additions | Blacksmith, Miner, Mason, Lumberjack |
| Harvest (ความอุดม) | Farmer / Chef / Angler | consuming speed, healing, luck, fortune | Farmer's Delight, Farmer's Spell | Farmer, Cook, Fisher, Herbalist |
| Fortune (โชคลาภ) | Merchant / Wayfarer | luck, experience, sprint/mount speed, fall reduction | Numismatics (เหรียญ) | Merchant, Explorer |

Nitwit ไม่มีพรสายตรง (ชดเชยในต้นไม้ class ของ PLAN-06)

หลักสมดุล:
- ทุกต้นได้แต้มจากสูตรเดียวกัน ต้นละ ~25–30 ช่อง แตกกิ่งตามตาราง capstone 1 ช่องต่อกิ่ง
- ทุกพรมีกิ่งที่ช่วยสู้บอสได้อย่างน้อย 1 กิ่ง (เส้นเรื่องหลักคือล่าบอส)
- ชั้นของต้นไม้ใช้ `required_spent_points` (ต้องลงแต้มในต้นครบก่อนเปิดชั้นถัดไป) และ capstone ใช้ `required_skills` กับช่อง "สายตรง" ที่ KubeJS ปลดให้เฉพาะ class ที่ตรง
- XP ของแต่ละต้นมาจากกิจกรรมของพรนั้น (Blade/Bulwark/Shadow ฆ่าประชิด, Hunt ฆ่าระยะไกล, Arcana/Light ฆ่าด้วยเวท+ฮีล+เอนชานต์, Command ฆ่าโดยสัตว์เลี้ยง/ตอนขี่, Forge ขุด+คราฟต์+หลอม, Harvest เก็บพืช+ทำอาหาร+ตกปลา, Fortune สำรวจ+ค้าขาย) พร้อม anti-farming
- ค่าทั้งหมดเป็นค่าติดตัว (attribute) ในรอบนี้ สกิลแบบ "กดใช้/เกิดเมื่อ…" ที่ต้องเขียน KubeJS รายตัว ทำเพิ่มทีหลังตามที่คนขอ

## Tasks

- [x] T1: ชั้นเลือก Blessing: `pack/kubejs/data/dragonfall/origins/origin_layers/blessing.json` (order 3, ไม่อยู่ใน pool ลูกเต๋า) + origin 10 ตัว `dragonfall:blessing_<ชื่อ>` (ไอคอน, คำอธิบาย, power `neoorigins:starting_equipment` สำหรับของเริ่มเกม) + lang EN/TH ใน `pack/kubejs/assets/dragonfall/lang/`
- [x] T2: ต้นไม้ 10 ต้น `pack/kubejs/data/dragonfall/puffish_skills/` (`config.json` + `categories/<พร>/{category,definitions,skills,connections,experience}.json`) ทุกต้น `unlocked_by_default: false` ไอคอนใช้ไอเท็มของม็อดในแพ็ก พื้นหลังใช้ texture ที่มีในเกม
- [x] T3: สคริปต์ `pack/kubejs/server_scripts/dragonfall_blessings.js`: อ่านพรและ class ผ่าน NeoOriginsAPI ตอนล็อกอินและเมื่อเปลี่ยน แล้ว sync Pufferfish (unlock ต้นของพร, lock ต้นอื่น, erase เมื่อเปลี่ยนพร = รีเซ็ตแต้ม) และปลดช่องสายตรงถ้า class ตรง ห่อ try/catch, log `[Dragonfall]`
- [x] T4: ม็อด: ลบ `default-skill-trees` จาก `mods.csv` + `tools/mod_info.tsv`; เพิ่ม `simply-bows` (Modrinth `lkqOlxmM`, NeoForge 0.1.4 `nvw0Xq1g`, dependency Architectury/Fzzy Config/Simply Tooltips มีครบแล้วในแพ็ก) + แถวใน `tools/mod_info.tsv`
- [x] T5: Farmer/Rancher: ทำสำเนา `dragonfall:class_farmer` / `dragonfall:class_rancher` (power และ lang เหมือนของเดิม) แล้วเพิ่มเข้า layer `neoorigins:class` ผ่าน datapack (Neo Origins ล็อกสองตัวนี้ในโค้ด เปิดผ่าน config ไม่ได้)
- [x] T6: `tools/gen_quests.py`: เควสต์ `origin` อธิบายเผ่า + class + Blessing; เปลี่ยนเควสต์ `path` และ `path_*` (เลือกแบบทีม) เป็นเควสต์เดียว "Receive Your Blessing" ติ๊กเอง, เอา reward `SP('combat'/'mining')` ออก (คีย์เควสต์เดิมคงไว้ ไม่ให้ progress หาย); ตรวจ `tools/boss_guide.py` และทุกที่ที่อ้าง `puffish_skills:combat` / `mining`
- [x] T7: `tools/gen_selfcheck.py` อ่าน id ไอคอน/ไอเท็มเริ่มเกมจาก JSON ของพรและต้นไม้ด้วย
- [x] T8: รัน generator: `scripts/sync-mods.sh`, `python3 tools/gen_modlist.py`, `python3 tools/gen_quests.py`, `python3 tools/gen_selfcheck.py`, `(cd pack && packwiz refresh)`
- [x] T9: bump `pack/pack.toml` เป็น 0.12.0; เพิ่มบรรทัด `v0.12.0 blessings + skill trees + simply bows` ใน `ci/client-test.txt` (หน้าเลือก origin เปลี่ยน, ม็อดฝั่ง client ใหม่) และตรวจว่า client test ปิดหน้าเลือก origin ชั้นที่ 3 ได้
- [x] T10: เอกสาร: `docs/THEME.md` ส่วน Act 1, คู่มือผู้เล่นภาษาไทยที่อธิบายเผ่า/class
- [x] T11: `tools/agent_check.sh` ผ่าน

## ไฟล์ที่จะแตะ

- ใหม่: `pack/kubejs/data/dragonfall/origins/**` (layer + 10 พร + class_farmer/rancher), `pack/kubejs/data/dragonfall/puffish_skills/**`, `pack/kubejs/assets/dragonfall/lang/*.json`, `pack/kubejs/server_scripts/dragonfall_blessings.js`
- แก้: `mods.csv`, `tools/mod_info.tsv`, `tools/gen_quests.py`, `tools/gen_selfcheck.py`, (`tools/boss_guide.py` ถ้าอ้างถึง), `pack/pack.toml`, `ci/client-test.txt`, `docs/THEME.md`
- generated: `pack/mods/*.pw.toml`, `pack/index.toml`, `docs/MODLIST.md`, `pack/config/ftbquests/quests/**`, `pack/kubejs/client_scripts/dragonfall_acts.js`, `pack/kubejs/server_scripts/dragonfall_selfcheck.js` (+ ไฟล์อื่นที่ gen_quests เขียนซ้ำ)
- `docsAgent/STATE.md`

## กระทบโลก/เซิร์ฟเวอร์เดิม (scope อ่อนไหว)

- **ลบม็อด Default Skill Trees**: เป็น datapack ล้วน ไม่มีบล็อก/ไอเท็ม แต่ **แต้มที่ผู้เล่นลงใน Combat/Mining จะหายทั้งหมด** ต้องแจ้งเพื่อนก่อน push
- ผู้เล่นเดิมจะเจอหน้าจอเลือก Blessing ตอนล็อกอินครั้งแรกหลังอัปเดต (Neo Origins ถามชั้นที่ยังไม่เลือก) ต้องเช็กในเกม
- เควสต์ path แบบทีมเดิมถูกแทน คนที่เคยรับชุดของ Path ไปแล้วจะได้ของเริ่มเกมของพรเพิ่มอีกชุด (ยอมรับได้ หรือดู Q3)
- ไม่แตะ worldgen

## ความเสี่ยง

- R1: power `neoorigins:starting_equipment` ให้ของครั้งเดียวต่อ `grant_id` ต้องเช็กว่าการเปลี่ยนพรด้วย Orb ทำให้ฟาร์มของได้ไหม ถ้าได้ ใช้ grant_id ร่วมกันหรือให้ของผ่าน KubeJS พร้อม flag แทน
- R2: Pufferfish 0.19.2 ต้องรองรับ `required_spent_points` / `required_skills` / lock-unlock-erase ตามที่เห็นใน jar ทั้งหมดต้องทดสอบในเกม
- R3: แยก XP "ฆ่าด้วยเวท" กับ "ฆ่าโดยสัตว์เลี้ยง" ต้องใช้ damage type/operation ของ Pufferfish ถ้าทำไม่ได้ ใช้ทางสำรอง (เช่น XP ฆ่ามอนทั่วไปแบบลดค่า + กิจกรรมเฉพาะ) แล้วบันทึกไว้
- R4: attribute ของม็อดอื่น (Iron's Spells, Apothic, Pufferfish's Attributes) ต้องตรงกับ id จริง ผิดตัวเดียวต้นไม้ทั้งต้นโหลดไม่ขึ้น เช็กจาก jar ตอน build และ log smoke test
- R5: หน้าเลือกชั้นที่ 3 กับลูกเต๋า (PR #12 / แผนลูกเต๋าของอีกเธรด) และ client test ที่ปิดหน้าเลือก origin อาจต้องปรับ
- R6: Simply Bows เป็นเวอร์ชัน 0.x (ใหม่) ต้องผ่าน smoke test ทั้ง server และ client
- R7: งานใหญ่ (ต้นไม้ 10 ต้น ~250+ ช่อง) agent เปิดเกมไม่ได้ ความสวย/ตำแหน่งช่อง/สมดุลต้องดูในเกมแล้วปรับรอบหลัง

## คำถาม Q (คนต้องตอบก่อน approved)

- Q1 (อ่อนไหว: ลบม็อด): ยืนยันลบ Default Skill Trees และยอมให้แต้ม Combat/Mining เดิมหาย
- Q2: เปลี่ยนพรด้วย Orb of Origin ได้ และรีเซ็ตแต้มต้นพรทั้งหมด โอเคไหม
- Q3: คนที่เคยรับชุด Path จากเควสต์ไปแล้ว ให้ได้ของเริ่มเกมของพรอีกไหม (แนะนำ: ได้ เพราะเป็นของต้นเกม)
- Q4: ตาราง class สายตรงด้านบนโอเคไหม (เช่น Paladin นับทั้ง Bulwark และ Light)
- Q5: เวอร์ชัน 0.12.0 และทำแผนนี้ก่อน PLAN-06 (ต้นไม้ class) โอเคไหม

## บันทึก build (จะเพิ่มตอน /build)

รอบ 1 (2026-12-10):
- อนุมัติ: Sacottish ตอบ Q1–Q5 และสั่งเริ่มงาน 2026-12-10 19:11 (เวลาไทย) Q1 ยืนยันลบ Default Skill Trees และยอมให้แต้ม Combat/Mining หาย, Q3 ยังไม่มีผู้เล่นจริง ไม่ต้องชดเชย Path
- agent_check: ผ่านทั้งหมด (packwiz ติดตั้งในเครื่องแล้ว refresh index; `pack/index.toml` stage ไว้ให้ check ผ่าน)
- generator ที่รัน: `tools/gen_blessings.py` (ใหม่), `gen_quests.py`, `gen_selfcheck.py`, `gen_modlist.py`, `packwiz refresh`
- ยังไม่ได้รัน `scripts/sync-mods.sh` เพราะเครื่องนี้เรียก api.modrinth.com ไม่ได้: ลบ `pack/mods/default-skill-trees.pw.toml` เองแล้ว ส่วน `simply-bows.pw.toml` ให้ CI สร้างจาก `mods.csv` ตอน push
- เวอร์ชัน: 0.11.4 → 0.12.0
- ไฟล์: ดู `git status --short` (ข้อมูลพร 10 พร/ต้นไม้ 280 ช่อง ใน `pack/kubejs/data/dragonfall/`, `dragonfall_blessings.js`, `dragonfall_blessing_data.js`, quests 13 บท, selfcheck, mods.csv/mod_info.tsv, MODLIST, THEME, client-test, pack.toml, index.toml)
- พบนอกรายการไฟล์ในแผน (เป็นส่วนของ T1–T3 เดิม ไม่ได้เพิ่มฟีเจอร์): `tools/gen_blessings.py` ตัวสร้างข้อมูลพร+ต้นไม้ (แก้ค่าที่เดียวแล้วรันใหม่ แทนแก้ JSON 50+ ไฟล์ด้วยมือ), `pack/kubejs/server_scripts/dragonfall_blessing_data.js` (generated), `pack/kubejs/data/dragonfall/function/blessing_point_{1,2,3}.mcfunction` (ให้แต้มจากเควสต์เข้าต้นของพรตัวเอง แทน `SP('combat'/'mining')`), `pack/kubejs/data/dragonfall/tags/damage_type/{spell,light_spell}.json` (แยก XP เวท), `pack/kubejs/data/dragonfall/origins/origin_layers/class.json` (พับ Farmer/Rancher เข้า layer class)
- id ที่ใช้เช็กจาก jar จริงแล้ว: attribute ของ Pufferfish's Attributes 0.8.4, Apothic Attributes, Iron's Spells; operation/field ของ Pufferfish 0.19.2 (docs + jar); Neo Origins 2.2.44 layer fold, `starting_equipment`, API `getOrigin`; ไอเท็มเริ่มเกม/ไอคอนเข้า selfcheck แล้ว
- จำลอง logic ของ `dragonfall_blessings.js` ด้วย node (เลือก/เปลี่ยน class/เปลี่ยนพร/ล้างพร) ได้คำสั่งตามที่ตั้งใจ
- ต้องตรวจในเกม: หน้าเลือกชั้น Blessing ขึ้นหลัง class (ทั้งเลือกเองและลูกเต๋า), ได้ของเริ่มเกม, ต้นไม้เปิดเฉพาะพรตัวเอง, Sigil ปลดเมื่อ class ตรง และ capstone ซื้อได้เฉพาะตอนนั้น, `skills unlock/lock/reset` และ `category erase` ทำงานกับต้นที่ล็อก, XP เข้าแต่ละพร (ฆ่าประชิด/ยิง/เวท/ฮีล/สัตว์เลี้ยงฆ่า/ขุดแร่/อาหาร/ตกปลา), แต้มจากเควสต์, Farmer/Rancher ขึ้นในหน้าเลือกและลูกเต๋า (D22), หน้าตาต้นไม้และสมดุลค่า

### 2026-12-10 merge main (v0.11.5, PR #19) -> v0.12.1
- v0.12.0 published to the mirror 10 s after v0.11.5, so the server lost the dice-face change. Merged main into the branch (kept companion jar 1.2.2 from main, regenerated pack/index.toml) and bumped to 0.12.1 so the server gets both.
- client-test.yml: `sudo apt-get update` before mc-runtime-test (runner image ubuntu-26.04 20261207 had stale apt lists; x11-xserver-utils "no installation candidate"). CI-only, out of plan file list.

### Defect D1 (2026-12-10, ผู้ใช้ทดสอบในเกม v0.12.1): สุ่ม origin + class แล้วไม่มีหน้าเลือก Blessing
- สาเหตุ: companion dice (DiceClient.receive, mode "done") สั่ง `setScreen(null)` หลัง commit เผ่า + Class ทำให้ picker ของ Neo Origins ไม่แสดง layer Blessing ต่อ
- แก้ (v0.12.2, ฝั่ง server ไม่ต้อง build jar ใหม่): `dragonfall_blessings.js` เปิด picker เฉพาะ layer Blessing ด้วย `neoorigins gui <player> dragonfall:blessing` 2 วินาทีหลัง Class เปลี่ยนเมื่อ dice อยู่ใน mode "done" และ 5 วินาทีหลัง login ถ้ามีเผ่า + Class แต่ยังไม่มี Blessing
- D2 (ภาพจากผู้ใช้): เควส "Receive Your Blessing" ให้ +1 Blessing skill point ก่อนเลือกพร แต้มหายเพราะยังไม่มี tag `df_blessing_<id>` แก้: `blessing_point_<n>.mcfunction` เก็บแต้มไว้ใน scoreboard `df_bless_pending` เมื่อยังไม่มี tag `df_blessed`; `dragonfall_blessings.js` จ่ายแต้มที่ค้างเข้าต้นเมื่อเลือกพร (gen_blessings.py)
- หมายเหตุ: หน้า Skills ว่าง ("There doesn't seem to be anything here") เมื่อยังไม่ได้เลือกพร เป็นพฤติกรรมตามแบบ (ต้นทั้งหมดล็อกจนกว่าจะเลือกพร)
- D2 fix: ServerEvents.loaded had no server (NPE in smoke test); the df_bless_pending objective is created on login instead

### v0.12.3 (วิดีโอทดสอบจากผู้ใช้ v0.12.2)
- D1 ยังไม่หาย: หลังลูกเต๋าไม่มีหน้าเลือก Blessing ขึ้นเอง ต้องกด O แก้: เลิกพึ่ง event Class + dice mode, ตรวจทุก 100 tick ต่อผู้เล่น ถ้ามีเผ่า + Class แต่ไม่มีพร เปิด picker (NeoOriginsNetwork.openSelectionScreen scoped เฉพาะ dragonfall:blessing, สำรองด้วยคำสั่ง) หลัง 3 วินาที แล้วซ้ำทุก 30 วินาทีจนกว่าจะเลือก
- D3: ต้นพร 2 กิ่ง (Command, Hunt, Fortune) วางเป็นเส้นตรงแนวนอนยาว อ่านยาก แก้ layout ใน gen_blessings.py เป็นต้นไม้ตั้ง: root ล่าง กิ่งละคอลัมน์ขึ้นด้านบน โหนดย่อยสลับซ้ายขวา Sigil อยู่ข้าง Mastery
- v0.12.4: kit powers show a name ("Starting item: 16 Bread") instead of "Blessing Harvest Kit 1" in the origin info panel
