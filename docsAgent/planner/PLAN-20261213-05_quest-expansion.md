# PLAN-20261213-05 — ขยายเควส รางวัล skill point และอาวุธ/เวทจาก Ambient Odyssey

สถานะ: testing (0.15.3 = 0.15.0 รวม dev/sacottish kingdoms.48, PR #29; approved โดย Sacottish 2026-12-18 01:14 น.; รางวัล/BP เลื่อนเป็น 0.15.4 ยังไม่ build)
วันที่: 2026-12-13
ผู้ขอ: Sacottish
branch: แผนอยู่ใน `dev/sacottish` (คนขอ 2026-12-18) งาน build ทำบน branch `claude/**` ที่แตกจาก `dev/sacottish` แล้วเปิด PR เข้า `dev/sacottish` (เดิมร่างไว้บน `claude/project-thread-17xeib` จาก main 0.12.5)
เวอร์ชันเป้าหมาย: แบ่ง 2 PR ในแผนนี้ 0.15.0 (เควส + ภาษา), 0.15.1 (รางวัล/BP) ส่วนมอดใหม่ (เดิม 0.15.2) ย้ายไปเธรดตรวจ/เพิ่มมอด (ดู "แยกแผน 2026-12-17") ปัจจุบัน main 0.12.5, dev/sacottish 0.14.0-kingdoms.* เลข 0.12.6, 0.13.x ข้ามตามที่คนขอ (Q6) และ 0.14.0-kingdoms.* ใช้อยู่ใน dev/sacottish ต้องเช็กซ้ำก่อน build แต่ละ PR
อ้างอิง: [`docsAgent/context/STUDY-20261213_ambient-odyssey.md`](../context/STUDY-20261213_ambient-odyssey.md)

## แยกแผน 2026-12-17 (คนยืนยันแล้ว Q11)

คนแยกงานเป็น 2 เธรด: (1) เควส (2) ตรวจ/เพิ่มมอด แผนนี้จึงเสนอให้เหลือเฉพาะส่วนที่ 1 และ 2 ส่วนที่ 3 (มอดใหม่, Q9, Q10) ย้ายไปเป็นแผนของเธรดมอด เควสของมอดใหม่ (Armory / Magic / Food / Gateways) จะทำเป็นแผนต่อยอดหลังมอดเข้าแพ็กแล้ว
- บท Magic and Spells และ Food and Farming ในแผนนี้ใช้เฉพาะมอดที่มีอยู่แล้ว
- ส่วนที่ 3 ด้านล่างเก็บไว้อ้างอิงเท่านั้น ไม่ build ในแผนนี้
- นับเควสปัจจุบันใหม่ (dev/sacottish 0.14.0-kingdoms.23): 19 บท ~250 เควส (รวม realms/market/bounty ของ kingdom)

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

## ส่วนที่ 3: อาวุธ เวท และมอดน่าสนใจ (ย้ายไปเธรดมอด อ้างอิงเท่านั้น)

ตรวจกับ Modrinth API วันที่ 2026-12-13 ทุกตัวมีเวอร์ชัน NeoForge 1.21.1 dependency ที่ยังไม่มีในแพ็กมีเครื่องหมาย **(ใหม่)** ไม่มีตัวไหนเพิ่ม worldgen ยกเว้นที่เขียนไว้ ต้องเช็ก dependency ซ้ำตอน build (บาง mod ระบุ dep ไม่ครบใน API)

### 3A Addon ของ Iron's Spells 'n Spellbooks (เรามี ISS 3.16.4 + Cataclysm Spellbooks, Wind's, Somake, Paladin, Familiars, Farmer's Spell, Discerning the Eldritch, Hazen 'n Stuff, Dark Doppelganger)

| แนะนำ | มอด | เวอร์ชัน | เพิ่มอะไร | dep ใหม่ |
|---|---|---|---|---|
| ★ | `irons-jewelry` Iron's Gems 'n Jewelry | 1.21.1-2.0.2 | เครื่องประดับเวท ใส่ช่อง curios (มีใน AO) | - |
| ★ | `apprentices-codex` Apprentice's Codex | 1.0.1.1 | ของเวทสายฝึกหัด ทางเข้าเวทช่วงต้นเกม | - |
| ★ | `deeper-and-darker-spellbooks` | 1.3.3-1.21.1 | spellbook/เวทจาก Deeper and Darker (เรามีมอดนี้) | - |
| ★ | `vampirism-irons-spells-compatibility` | 1.21.1-0.0.10 | ใช้เลือดแวมไพร์ลด cooldown เวทสาย Blood (เรามี Vampirism) | - |
| ★ | `reliquified-irons-spells-n-spellbooks` | 0.2.8 (beta) | relic เวท (มีใน AO) | - |
| | `aeromancy-additions` | 1.2.8 | เวทสายลมเพิ่ม (ซ้อนกับ Wind's Spellbooks บางส่วน) | - |
| | `asterism-arcanum-…` | 1.21.1-0.1.0 | สำนัก Astral ใหม่ | expandability **(ใหม่)** |
| | `irons-spells-n-spellbooksmonsters-spellbooks` | 0.0.15 | เวท 100+ จากมอนสเตอร์ ยังเวอร์ชัน 0.0.x | - |
| | `create-wizardry` | 1.21.1-0.5.1-pre1 (beta) | เชื่อม Create กับเวท | - |
| | `shoulder-surfing-iron-spells-integration` | 0.0.7 | client: เล็งเวทถูกตอนมองไหล่ (เรามี Shoulder Surfing) | - |

### 3B Addon ของ Cataclysm (เรามี Cataclysm 3.33 + Cataclysm Spellbooks, Simply Cataclysm, Better Combat compat)

| แนะนำ | มอด | เวอร์ชัน | เพิ่มอะไร | dep ใหม่ |
|---|---|---|---|---|
| ★ | `mowzies-cataclysm` Mowzie's Cataclysm | 1.2.2 | ของ/ระบบเชื่อม Mowzie's กับ Cataclysm (มีทั้งคู่) | - |
| ★ | `cinematic-cataclysm` | 1.0.1 | cutscene เปิดตัวบอส (มีใน AO) | fdlib **(ใหม่)** |
| ★ | `l_enders-cataclysm-delight` | 1.21.1-1.0.10d | อาหาร 50+ จากวัตถุดิบ Cataclysm (ใช้ในบท Food) | - |
| ★ | `gtbcs-cataclysmic-boss-ui` | 1.0.3 | หน้าข้อมูลบอสก่อนสู้: lore ท่าโจมตี คำแนะนำ | - |
| | `reliquified-l-ender-s-cataclysm` | 0.1.1 | relic จาก Cataclysm (อัปเดตล่าสุด 2025-08 ต้องเช็กกับ Cataclysm 3.33) | - |
| | `eternal-hunts` | 0.3.2 | รางวัลล่าบอส Cataclysm/Mowzie's/Born in Chaos | - |
| | `cataclysm-weaponery` | 3.0.0 | อาวุธ Ignitium เพิ่ม (อัปเดตล่าสุด 2025-03) | - |

### 3C อาวุธจาก AO

| แนะนำ | มอด | เวอร์ชัน | เพิ่มอะไร | dep ใหม่ |
|---|---|---|---|---|
| ★ | `celestisynth-reborn` Celestisynth | 1.21.1-1.3.9 | อาวุธตำนาน 7 ชิ้นพร้อมท่าพิเศษ | player-animation-library **(ใหม่)** |
| ★ | `simplymore` Simply More | 1.3.0_alpha5 (alpha) | อาวุธเพิ่มจากทีม Simply Swords | - |
| | `enigmaticlegacy-plus` Enigmatic Legacy+ | 1.21.1-1.1.2 | ของวิเศษ/แหวนคำสาป endgame | - |
| | `tarotcards-remastered` | 2.3.5 | ไพ่ทาโรต์ให้บัฟถาวร (AO ใช้เป็นรางวัลเควส) | - |
| | `artifacts` | 13.2.5 | accessory ในหีบดันเจี้ยน | - |

### 3D มอดน่าสนใจอื่นจาก AO (Q8)

| แนะนำ | มอด | เวอร์ชัน | ทำไม | หมายเหตุ |
|---|---|---|---|---|
| ★ | `legendary-tooltips` Legendary Tooltips | 1.5.5 | กรอบ tooltip ตามความหายาก (ภาพที่คนส่งมาภาพแรก) | client, iceberg + prism-lib **(ใหม่)** |
| ★ | `just-enough-effect-descriptions-jeed` JEED | 1.21-2.3.6 | อธิบายเอฟเฟกต์ใน JEI (ภาพเอฟเฟกต์ที่คนส่งมา: Beneficial / สี / มอดที่มา) | ต้องเช็ก dep (moonlight?) |
| ★ | `enhanced-boss-bars-mod` | 1.1.3 | หลอดเลือดบอสสวยขึ้น | client, cloth-config มีแล้ว |
| ★ | `gateways-to-eternity` | 1.21.1-5.1.0 | ประตูคลื่นมอนสเตอร์ของ Apotheosis ใช้ทำเควส/ฟาร์มของ | placebo, apothic-attributes มีแล้ว |
| ★ | `lootr` Lootr | 1.21.1-1.11.38.127 | หีบดันเจี้ยนแยกของต่อผู้เล่น เหมาะเล่นหลายคน | แทนหีบ loot ที่ยังไม่เปิดในโลกเดิม ถือเป็นการเปลี่ยนโลก ต้องขออนุมัติแยก |
| | `party-hud` | 2.0.6 | HUD เลือดเพื่อนในทีม | - |
| | `bountiful` | 8.0.0-beta.2 | กระดานภารกิจสุ่ม (เรามี bounty_board ใน FTB Quests แล้ว) | beta |
| | `mob-lassos` | v21.1.1 | เชือกจับสัตว์ย้ายที่ | puzzles-lib มีแล้ว |
| | `forbidden-arcanus`, `ars-nouveau` | 2.6.1, 5.14.0 | ระบบเวทใหญ่ทั้งระบบ | ใหญ่ มี worldgen ไม่แนะนำรอบนี้ |

เส้น "Repair tier" ใน tooltip ภาพแรกมาจากมอด AO Campaign (ARR, ผูกกับแพ็กเขา) เอามาไม่ได้ ส่วนชื่อมอดสีฟ้าใต้ tooltip JEI ที่เรามีอยู่แล้วแสดงให้

ชุดที่แนะนำ (★) รวม 16 มอด + dep ใหม่ 4 ตัว (player-animation-library, fdlib, iceberg, prism-lib) แพ็กจะเป็น ~253 มอด
- เควสของมอดใหม่: Armory (อาวุธ), Magic and Spells (เวท), Food (Cataclysm Delight), Gear and Loot (Gateways)
- ตรวจปุ่มชนกับ `pack/config/defaultoptions/keybindings.txt` และอัปเดต `docs/KEYBINDS.md` ถ้าแก้

## Tasks

- [x] T1 (ยกเว้น reward table choice/random ย้ายไปทำพร้อม T3 ใน 0.15.1): `tools/gen_quests.py` แยกข้อความเป็น lang `en_us` + `th_th` (Q1), เพิ่ม task `biome`/`structure`/`stat`/`observation`, `subtitle`, reward table (choice/random) และตัวช่วยบท checklist
- [x] T2: เขียนบทใหม่ตาม 1.2 และ subtitle/คำอธิบายเควสเดิมตาม 1.3
- [ ] T3: ตารางรางวัลและ BP ตามส่วนที่ 2
- [ ] ~~T4~~ (ย้ายไปเธรดมอด): เพิ่มมอดที่คนเลือกในส่วนที่ 3 ใน `mods.csv` + `tools/mod_info.tsv` พร้อม dep ใหม่
- [ ] ~~T5~~ (แผนต่อยอด): เควสของมอดใหม่ใน Armory / Magic and Spells
- [ ] T6: key binding ถ้าชน: `pack/config/defaultoptions/keybindings.txt`, `docs/KEYBINDS.md`
- [x] T7 (0.15.0): รัน `scripts/sync-mods.sh`, `python3 tools/gen_quests.py`, `python3 tools/gen_selfcheck.py`, `python3 tools/gen_modlist.py`, `(cd pack && packwiz refresh)`
- [x] T8 (0.15.0 แล้ว, 0.15.1 รอ): bump `version` ใน `pack/pack.toml` ต่อ PR: 0.15.0 / 0.15.1
- [ ] T9: เพิ่มบรรทัดใน `ci/client-test.txt` (มอด client ใหม่) ตอน `/tester push`
- [x] T10 (0.15.0): รัน `tools/agent_check.sh` ให้ผ่าน

## ไฟล์ที่จะแตะ

- `tools/gen_quests.py` — generator (ส่วนหลักของงาน)
- `pack/config/ftbquests/quests/chapters/*.snbt`, `pack/config/ftbquests/quests/reward_tables/*.snbt` (ใหม่), `pack/config/ftbquests/quests/lang/*.snbt` (ถ้า Q1 เลือกแยกภาษา) — generated โดย `gen_quests.py`
- `pack/kubejs/client_scripts/dragonfall_acts.js` — generated โดย `gen_quests.py`
- `pack/kubejs/server_scripts/dragonfall_selfcheck.js` — generated โดย `gen_selfcheck.py`
- `mods.csv`, `tools/mod_info.tsv` — มอดใหม่ตาม Q9 (ชุด ★ = 16 + dep 4)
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
- R6: เพิ่ม ~20 มอด RAM และเวลาโหลดเพิ่ม ควรเช็ก server smoke test และ client test
- R8: ข้อความไทยต้องเขียนเองทั้งหมด (~500 เควส x 2 ภาษา) ใช้เวลามาก แบ่งทำใน PR แรก
- R9: Lootr แตะโลกเดิม (Q10)
- R7: ตรวจในเกมไม่ได้จาก agent: ต้องให้คนเช็กหน้าจอเควส รางวัล choice และอาวุธ/เวทใหม่ในเกม

## ปรับตามผลเปรียบเทียบ 3 แพ็ก (2026-12-18)

คนขอเปลี่ยนโจทย์ให้ศึกษาระบบเควสของ Ascendra และ Ambient Odyssey แล้วเทียบกับแพ็กเราก่อน ผลอยู่ที่ [`docsAgent/context/STUDY-20261218_quest-systems-compare.md`](../context/STUDY-20261218_quest-systems-compare.md) สิ่งที่เพิ่ม/เปลี่ยนในแผน (ข้อเสนอเพิ่มเติม เขียนหลังคนอนุมัติแผนแล้ว ยังไม่อยู่ใน scope ที่อนุมัติ รอคนตอบ Q12-Q14):

- เพิ่มใน 1.1: generator จัด chapter group ตามช่วงเกม (เส้นหลัก / ต้นเกม / บอส / เวท / อาณาจักร / สำรวจ / อาหาร / ตลาด), รองรับ `progression_mode` รายบท (เส้นหลัก linear, สารบัญ/checklist flexible), รางวัลชนิด `loot`
- เพิ่มใน 1.2: บทสารบัญของแบบ Ascendra (อาวุธ, เกราะ, curios/relic, spellbook/scroll) ไม่มีรางวัล สร้างจากรายการไอเท็ม ~200-300 ข้อ
- ปรับเควสบอสเดิมและใหม่เป็นรูปแบบ kill + structure พร้อมคำอธิบาย "อยู่ที่ไหน ปลุกยังไง" (ใช้ข้อมูลจาก `tools/boss_guide.py`) และรางวัลกล่อง loot
- เป้าจำนวนเควสใหม่: ~900-1,100 ข้อ ใน ~30 บท (เดิมร่างไว้ 450-550)
- มอดเพิ่มในส่วนที่ 3D: `certain-questing-additions` 1.2.1.1 (client, อนิเมชันหน้าจอเควส)

คำถามเพิ่ม:
- Q12: เอาบทสารบัญของ/tier list แบบ Ascendra ไหม
- Q13: เป้า ~900-1,100 เควส โอเคไหม หรือคงไว้ ~500
- Q14: เอา Certain Questing Additions ไหม (มอด อาจย้ายไปเธรดมอด)

## คำตอบจากคน (2026-12-13)

- Q1: ข้อความเควสมี 2 ภาษาเท่านั้น ไทย และ อังกฤษ → generator เขียน `quests/lang/en_us.snbt` + `quests/lang/th_th.snbt`, ไฟล์บทไม่มีข้อความ, `fallback_locale: "en_us"` (คนเล่นภาษาอื่นเห็นอังกฤษ)
- Q2: BP ~100-120 แต้ม โอเค เอาทั้งหมด
- Q3: แทนด้วย Q7/Q8 (ให้หามอดมาแนะนำ)
- Q4: เอาบท Food and Farming
- Q5: แบ่ง 3 PR ได้
- Q6: ใช้เลขอื่น → 0.15.0 / 0.15.1 / 0.15.2
- Q7: หา addon ของ Iron's Spells และ Cataclysm → ส่วนที่ 3A/3B
- Q8: มอดน่าสนใจจาก AO → ส่วนที่ 3C/3D
- Q11 (2026-12-17): แยกแผน ส่วนที่ 3 ย้ายไปเธรดมอด เริ่มเควส + 2 ภาษาก่อน (Q9/Q10 ไม่ต้องตอบในแผนนี้)

## คำถาม Q (ที่เหลือ ต้องตอบก่อน approved)

- Q9: (ย้ายไปเธรดมอด) เลือกมอดในส่วนที่ 3 เอาชุด ★ ทั้งหมด หรือเพิ่ม/ตัดตัวไหน
- Q10: (ย้ายไปเธรดมอด) Lootr เปลี่ยนหีบ loot ในโลกเดิม (เฉพาะที่ยังไม่เปิด) อนุมัติแยกไหม

## บันทึก build

รอบ 1 (2026-12-18, PR แรก 0.15.0 บน `claude/project-thread-i777hq`):
- agent_check: ผ่าน (SKIP: packwiz ไม่มีในเครื่อง, CI รัน `packwiz refresh` ให้)
- generator ที่รัน: `tools/gen_quests.py`, `tools/gen_selfcheck.py`, `tools/gen_modlist.py`
- เวอร์ชัน: 0.14.0-kingdoms.38 → 0.15.0
- เควส: 19 บท 235 ข้อ → 31 บท 671 ข้อ, ภาษาไทยครบ 671/671, subtitle ครบทุกข้อ (ไทย + อังกฤษ)
- ข้อความย้ายไป `pack/config/ftbquests/quests/lang/en_us.snbt` + `th_th.snbt` (ไฟล์บทไม่มีข้อความแล้ว), `data.snbt` มี `fallback_locale: "en_us"`
- บทใหม่ 12 บท: Start Here (12), Gear and Loot (Apotheosis 20), Magic and Spells (35), Food and Farming (36), Biome Explorer x2 (40 + 37), Ruins x3 (37 + 35 + 29), Bestiary x3 (37 + 30 + 33) บท checklist มีเควสเปิด + เป้าหมายสะสม 25/50/75/100% (`min_required_dependencies`) กลุ่มบทใหม่ `explore`
- generator ใหม่: task `biome` / `structure` / `stat`, `sub=` (subtitle), `th=` (ข้อความไทยในเควส), `min_deps`, `hide_lines`
- ไฟล์ที่แก้/เพิ่ม: `tools/gen_quests.py`, `tools/gen_selfcheck.py` (เช็ก structure/biome จาก registry ตอนเปิดเซิร์ฟเวอร์), ใหม่ `tools/quest_text_th.py`, `tools/quest_text_en.py`, `tools/boss_guide_th.py`, `tools/quest_chapters_new.py` (ไฟล์ช่วยของ generator แยกเพื่อไม่ให้ gen_quests.py ยาวเกิน ไม่อยู่ในรายการไฟล์เดิมของแผน), generated: `pack/config/ftbquests/quests/**`, `pack/kubejs/server_scripts/dragonfall_selfcheck.js`, `pack/pack.toml` (version)
- id ของ biome/structure/entity/item ในบทใหม่ตรวจกับ jar ของมอดเวอร์ชันที่ล็อกไว้แล้ว และ selfcheck จะตรวจซ้ำใน server smoke test
- ต้องตรวจในเกม: หน้าจอเควสตอนตั้งภาษาไทย/อังกฤษ, เควส biome/structure นับจริง, milestone 25-100% ปลดตามจำนวน, บท Start Here อยู่บนสุด, โลกเดิมความคืบหน้าเควสเดิมไม่หาย
- หมายเหตุ: รางวัลบทใหม่ตอนนี้เป็น XP/levels เท่านั้น BP และรางวัลเลือก 1 อย่างทำใน 0.15.1 (ส่วนที่ 2) ผู้เล่นเดิมที่เคยไป biome/structure มาแล้วต้องไปซ้ำ (FTB นับตอนอยู่ในนั้น)
