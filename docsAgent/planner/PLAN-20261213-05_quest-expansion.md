# PLAN-20261213-05 — ขยายเควส รางวัล skill point และอาวุธ/เวทจาก Ambient Odyssey

สถานะ: draft
วันที่: 2026-12-13
ผู้ขอ: Sacottish
branch: `claude/project-thread-17xeib` (แตกจาก `main` v0.12.5)
เวอร์ชันเป้าหมาย: 0.13.0 (ปัจจุบัน 0.12.5 บน main, minor เพราะเพิ่มมอดใหม่และบทเควสใหม่หลายบท) ต้องเช็กเลขที่จองไว้ใน branch อื่นก่อน build (Q6)
อ้างอิง: [`docsAgent/context/STUDY-20261213_ambient-odyssey.md`](../context/STUDY-20261213_ambient-odyssey.md)

## เป้าหมาย

คำขอของคน (2026-12-13):
1. เพิ่มบทเควสและรายละเอียดของเควส
2. เพิ่มรางวัลและ skill point
3. นำอาวุธและเวทมนต์บางส่วนจาก Ambient Odyssey (AO) มาใช้

ผลที่คาดหวังในเกม:
- เควสเพิ่มจาก ~221 ข้อ (18 บท) เป็นราว 450-550 ข้อ (24-25 บท) ทุกข้อมี subtitle และคำอธิบายบอก "ทำอะไร ที่ไหน ทำไม"
- ทุกบทหลักมีรางวัล Blessing skill point ชัดเจน และมีรางวัลแบบ "เลือก 1 อย่าง" (choice reward table) แบบ AO
- มีอาวุธใหม่ (Simply More, Celestisynth) และเวทใหม่ (Iron's Gems 'n Jewelry, Reliquified Iron's Spells) พร้อมเควสสอนใช้

ไม่ทำในแผนนี้: AO Questbook (รอถามสิทธิ์ผู้ทำ), FancyMenu, Ars Nouveau / Forbidden and Arcanus (ใหญ่เกิน ดู Q3), ข้อความ/ภาพของ AO (ARR ห้ามลอก เขียนเองทั้งหมด)

## ส่วนที่ 1: บทเควสใหม่และรายละเอียด (`tools/gen_quests.py`)

### 1.1 เครื่องมือใน generator

- เพิ่มชนิดงาน (task) ที่ FTB Quests 2101.1.39 มีแต่ generator ยังไม่รองรับ: `biome`, `structure`, `kill` แบบนับหลายตัวอยู่แล้ว, `stat`, `observation` (ตัวช่วย `B()`, `S()`, `ST()`)
- เพิ่ม `subtitle` ให้ `Q()` และใส่ `quest_subtitle` ใน SNBT
- เพิ่มรางวัล `choice` / `random` ที่อ้าง reward table และให้ generator เขียน `quests/reward_tables/*.snbt`
- เพิ่มตัวช่วยสร้างบท checklist จากรายการ (biome/โครงสร้าง/มอนสเตอร์) จัดเป็นกริดอัตโนมัติ แบ่งเป็นกลุ่มละ ≤ 40 ข้อเพื่อไม่ให้หน้าจอเควสหน่วง
- id ของเควสยังมาจาก key เหมือนเดิม: เควสเดิมทุกข้อ key ไม่เปลี่ยน ความคืบหน้าของผู้เล่นไม่หาย

### 1.2 บทใหม่ (6-7 บท)

| บท | เนื้อหา | ประมาณ |
|---|---|---|
| Start Here: คู่มือแพ็ก | หน้าสั้น checkmark อธิบายระบบ: เผ่า/Class/Blessing, skill tree, Apotheosis (affix, gem, world tier), เหรียญและตลาด, บอสกับปาร์ตี้, Waystone, ตาย/ศพ, kingdom, ปุ่มสำคัญ (`docs/KEYBINDS.md`) | 15-20 |
| Gear and Loot (Apotheosis) | หาของ affix ทุก rarity, ใส่ gem, salvage, reforge, Gateways, world tier Frontier→Pinnacle (`apotheosis:progression/*`) | 30-40 |
| Magic and Spells | สำนักเวท Iron's Spells ทีละสำนัก, scroll/spellbook ระดับต่าง ๆ, addon ที่มีแล้ว (Cataclysm/Wind's/Somake/Paladin/Familiars) + มอดใหม่ส่วนที่ 3 | 35-45 |
| Bestiary / Hunts | ฆ่ามอนสเตอร์ตามมอดที่มี (Born in Chaos, Graveyard, Mowzie's, Cataclysm, Aquamirae, Mutant, Naturalist ฯลฯ) 3 ระดับ (5/25/100 ตัว) | 60-90 |
| Biome Explorer | ไปถึง biome ของ BOP, Aether, Deep Aether, Undergarden, Deeper Darker, Nether, End | 60-80 |
| Ruins and Dungeons | เจอโครงสร้างของ YUNG's, When Dungeons Arise, Towns and Towers, Dungeons and Taverns, Medieval Buildings, Cataclysm, Ice and Fire | 50-70 |
| (ถ้าตอบ Q4 ว่าเอา) Food and Farming | อาหาร Farmer's Delight + addon, Kaleidoscope | 40-60 |

id ของ structure/biome/entity ทุกตัวต้องผ่าน `tools/gen_selfcheck.py` (CI จะฟ้องถ้าไม่มีอยู่จริง)

### 1.3 รายละเอียดเควสเดิม

- เขียน subtitle ให้ทุกเควสเดิม 221 ข้อ และปรับคำอธิบายที่สั้นเกินไป (ไม่เปลี่ยน key, task หรือ dependency)
- ภาษาตาม Q1

## ส่วนที่ 2: รางวัลและ skill point

- ตารางรางวัลกลางใน generator ตามขนาดเควส: เล็ก (XP), กลาง (XP + เหรียญ), ใหญ่/บอส (levels + BP + ของ), จบบท (BP 2-3 + choice)
- Blessing skill point (`BP()` เดิม ใช้ `function dragonfall:blessing_point_<n>`): ใส่ในจุดจบบทหลัก บอส และ milestone ของบท checklist (ทุก 25%) ร่างตัวเลข: ตอนนี้มี 45 เควสที่ให้ BP รวม 57 แต้ม ร่างให้เพิ่มเป็นราว 100-120 แต้มรวมทั้งแพ็ก (Q2 ยืนยันว่าไม่ทำให้ต้นสกิลเต็มเร็วไป ต้นละกี่แต้มดูจาก `tools/gen_blessings.py`)
- Reward table แบบเลือก 1 (choice) เช่น "เลือก: ทองคำ 8 / gem สุ่ม / scroll สุ่ม / BP 1" และแบบสุ่ม (random) สำหรับ Hunts
- ใช้เหรียญ Numismatics ที่มีอยู่ (`COIN()`) ให้สอดคล้องกับ `market`/`bounty_board`

## ส่วนที่ 3: อาวุธและเวทจาก AO (เลือกจากรายการมอดของ AO ที่เราไม่มี)

ร่างที่แนะนำ (ทุกตัวอยู่บน Modrinth, NeoForge 1.21.1, ทั้ง client และ server):

| มอด | ประเภท | เวอร์ชัน | dependency ที่ต้องมี | สถานะ dep |
|---|---|---|---|---|
| `simplymore` Simply More | อาวุธ (ทีมเดียวกับ Simply Swords/Bows ที่มีอยู่) | 1.3.0_alpha5 | - | - |
| `celestisynth-reborn` Celestisynth | อาวุธตำนาน 7 ชิ้นพร้อมท่าพิเศษ | 1.21.1-1.3.9 | geckolib, player-animation-library | geckolib มีแล้ว, **PAL ต้องเพิ่ม** |
| `irons-jewelry` Iron's Gems 'n Jewelry | เครื่องประดับเวท (curios) | 1.21.1-2.0.2 | curios, irons-lib | มีแล้วทั้งคู่ |
| `reliquified-irons-spells-n-spellbooks` | relic เวท Iron's | 0.2.8 | relics-mod | มีแล้ว |

ตัวเลือกเพิ่ม (รอ Q3): TarotCards: Remastered (fzzy-config มีแล้ว), Artifacts, T.O Magic 'n Extras และ Ender's Spells and Stuff (CurseForge เท่านั้น), Ars Nouveau และ Forbidden and Arcanus (ใหญ่ มี worldgen/ของในโลก)

- เพิ่มแถวใน `mods.csv` (pin version id) และ `tools/mod_info.tsv` (ชื่อ/ผู้ทำ/คำอธิบายไทย)
- เควสของมอดใหม่ไปอยู่ในบท Armory (เดิม) และ Magic and Spells (ใหม่)
- ตรวจ key binding ชนกับ `pack/config/defaultoptions/keybindings.txt` (Celestisynth มีปุ่มท่าพิเศษ) และอัปเดต `docs/KEYBINDS.md` ถ้าต้องแก้

## Tasks

- [ ] T1: `tools/gen_quests.py` เพิ่ม task `biome`/`structure`/`stat`/`observation`, `subtitle`, reward table (choice/random) และตัวช่วยบท checklist
- [ ] T2: เขียนบทใหม่ตาม 1.2 และ subtitle/คำอธิบายเควสเดิมตาม 1.3
- [ ] T3: ตารางรางวัลและ BP ตามส่วนที่ 2
- [ ] T4: เพิ่มมอดส่วนที่ 3 ใน `mods.csv` + `tools/mod_info.tsv` (+ player-animation-library)
- [ ] T5: เควสของมอดใหม่ใน Armory / Magic and Spells
- [ ] T6: key binding ถ้าชน: `pack/config/defaultoptions/keybindings.txt`, `docs/KEYBINDS.md`
- [ ] T7: รัน `scripts/sync-mods.sh`, `python3 tools/gen_quests.py`, `python3 tools/gen_selfcheck.py`, `python3 tools/gen_modlist.py`, `(cd pack && packwiz refresh)`
- [ ] T8: bump `version` ใน `pack/pack.toml` เป็น 0.13.0 (หรือเลขตาม Q6)
- [ ] T9: เพิ่มบรรทัดใน `ci/client-test.txt` (มอด client ใหม่) ตอน `/tester push`
- [ ] T10: รัน `tools/agent_check.sh` ให้ผ่าน

## ไฟล์ที่จะแตะ

- `tools/gen_quests.py` — generator (ส่วนหลักของงาน)
- `pack/config/ftbquests/quests/chapters/*.snbt`, `pack/config/ftbquests/quests/reward_tables/*.snbt` (ใหม่), `pack/config/ftbquests/quests/lang/*.snbt` (ถ้า Q1 เลือกแยกภาษา) — generated โดย `gen_quests.py`
- `pack/kubejs/client_scripts/dragonfall_acts.js` — generated โดย `gen_quests.py`
- `pack/kubejs/server_scripts/dragonfall_selfcheck.js` — generated โดย `gen_selfcheck.py`
- `mods.csv`, `tools/mod_info.tsv` — มอดใหม่ 4-5 แถว
- `pack/mods/*.pw.toml`, `pack/index.toml` — generated โดย `sync-mods.sh` / `packwiz refresh`
- `docs/MODLIST.md` — generated โดย `gen_modlist.py`
- `pack/config/defaultoptions/keybindings.txt`, `docs/KEYBINDS.md` — เฉพาะถ้าปุ่มชน
- `pack/pack.toml` — `version` เท่านั้น
- `ci/client-test.txt` — ตอน push

## กระทบโลก/เซิร์ฟเวอร์เดิม

- ไม่ลบมอด ไม่เปลี่ยนมอด worldgen (มอดที่แนะนำใน 3 ไม่มี worldgen) โลกเดิมใช้ต่อได้
- เควสเดิม key ไม่เปลี่ยน ความคืบหน้าไม่หาย บทใหม่ผู้เล่นเดิมเห็นทันที เควส biome/structure ที่เคยไปมาแล้วต้องไปซ้ำ (FTB Quests นับตอนอยู่ในนั้น)
- ผู้เล่นทุกคนต้องอัปเดต client ให้ตรงเวอร์ชัน (มีมอด both ใหม่)
- งานนี้อยู่บน `claude/**` เท่านั้น push = pre-release แต่ไม่เข้าเซิร์ฟเวอร์ (mirror publish เฉพาะ `main`)

## ความเสี่ยง

- R1: Celestisynth ใช้ player-animation-library (ไม่ใช่ playerAnimator ของ KosmX ที่มีอยู่) อาจชนกับ Better Combat/Not Enough Animations ต้องผ่าน client test ถ้าพังให้ตัด Celestisynth ออก
- R2: Simply More เป็น alpha
- R3: บท checklist หลายร้อยข้อทำให้หน้าจอเควสหน่วงและไฟล์ใหญ่ แบ่งบท ≤ 40 ข้อต่อกลุ่ม และไม่ทำบทอาหารถ้าไม่ต้องการ
- R4: id ของ structure/biome จากมอดอาจผิด `gen_selfcheck.py` และ server smoke test จะจับได้ ต้องไล่แก้
- R5: BP มากไปทำให้ต้น Blessing เต็มเร็ว (Q2)
- R6: เพิ่มมอด 4-5 ตัว ใช้ RAM เพิ่มเล็กน้อย
- R7: ตรวจในเกมไม่ได้จาก agent: ต้องให้คนเช็กหน้าจอเควส รางวัล choice และอาวุธ/เวทใหม่ในเกม

## คำถาม Q (คนต้องตอบก่อน approved)

- Q1: ภาษาข้อความเควส: (ก) อังกฤษเหมือนเดิม (ข) ไทยทั้งหมด (ค) แยกไฟล์ lang `en_us` + `th_th` ตามภาษาเกมของแต่ละคน (แนะนำ แต่เพิ่มงานเกือบเท่าตัว)
- Q2: จำนวน Blessing skill point รวม ~100-120 แต้ม (จากเดิม 57) โอเคไหม หรือให้กำหนดเอง
- Q3: มอดอาวุธ/เวท: เอา 4 ตัวที่แนะนำ (Simply More, Celestisynth, Iron's Gems 'n Jewelry, Reliquified Iron's Spells) ไหม และอยากได้ตัวเลือกเพิ่มตัวไหน (TarotCards, Artifacts, Ars Nouveau, Forbidden and Arcanus, T.O Magic, Ender's Spells)
- Q4: บท Food and Farming เอาด้วยไหม
- Q5: แบ่งเป็น 3 PR (เควส / รางวัล / มอด) เพื่อทดสอบทีละส่วน หรือรวม PR เดียว (แนะนำแบ่ง: มอดใหม่เสี่ยงสุด แยกไว้ถอยง่าย)
- Q6: เลขเวอร์ชัน 0.13.0 ชนกับงานใน `dev/sacottish` หรือ branch อื่นไหม (แผน NPC kingdoms ฯลฯ อยู่คนละ branch)

## บันทึก build (จะเพิ่มตอน /build)
