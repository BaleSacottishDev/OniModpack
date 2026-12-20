# ศึกษา Ambient Odyssey: UI และระบบเควส

- วันที่: 2026-12-13
- แหล่งที่ศึกษา: [Ambient Odyssey บน CurseForge](https://www.curseforge.com/minecraft/modpacks/ambient-odyssey) ไฟล์ `Ambient-Odyssey-1.8.3.zip` (file id 10269794) โดย alsynth
- สถานะ: เอกสารศึกษาเท่านั้น ยังไม่มีการแก้ไฟล์ของแพ็ก ถ้าจะนำอะไรมาใช้ต้องผ่าน `/planner` แล้วให้คนอนุมัติก่อน
- วิธี: ดาวน์โหลด zip ของแพ็กและ jar ของมอดที่แพ็กทำเอง (ผ่าน cursemaven) มาเปิดอ่าน config, SNBT, สคริปต์ KubeJS, lang และรายชื่อคลาส ไม่ได้รันเกม และไม่ได้ decompile โค้ด

## 1. ภาพรวมแพ็ก

| หัวข้อ | Ambient Odyssey 1.8.3 | ของเรา (Onitensei Empires 0.12.5) |
|---|---|---|
| MC / loader | 1.21.1, NeoForge 21.1.268 | 1.21.1, NeoForge 21.1.268 (ตรงกัน) |
| จำนวนมอด | 535 | ~233 |
| RAM แนะนำ | 10 GB | 8 GB |
| แกนความก้าวหน้า | 8 tier (Apotheosis world tier 5 ขั้น + Beyond I-III) | 6 Act + 8 Era (kingdom) |
| เควส | FTB Quests 26 บท, ข้อความใน `lang/en_us.snbt` (~400 KB) | FTB Quests 18 บท สร้างโดย `tools/gen_quests.py` |
| หน้าจอเควส | มอด **AO Questbook** (หน้าจอแบบหนังสือเปิด) | หน้าจอ FTB Quests ปกติ |
| HUD | Dungeon Difficulty meter (จาก AO Campaign), Party HUD | `dragonfall_hud.js` (KubeJS) |
| เมนูหลัก / โหลด | FancyMenu + Drippy Loading Screen พร้อมภาพวาดของแพ็ก | ค่าเริ่มต้น |
| สกิล | Pufferfish's Skills 5 ต้น (Wayfarer, Arcanist, Artisan, Survivalist, Vanguard) | Pufferfish's Skills (Blessing, PLAN-20261210-05) |

แพ็กนี้มีมอดที่ผู้ทำแพ็กเขียนเอง 11 ตัว ตัวสำคัญต่อเรื่อง UI/เควสคือ:

| มอด | หน้าที่ | สัญญาอนุญาต |
|---|---|---|
| `ao_questbook` 0.0.45 (CF 1818776) | หน้าจอเควสแบบหนังสือ client-only ครอบ FTB Quests | โค้ด MIT, ฟอนต์ OFL 1.1 แต่หน้า CurseForge เขียนว่า All Rights Reserved และคำอธิบายใน jar บอกว่า "Private build only" |
| `ao_campaign` 0.4.3 (CF 1748553) | ล็อก tier ตามลำดับ, รางวัลบอส, cooldown บอส, HUD meter, key quest, repair kit, mixin แก้ประสิทธิภาพ ~60 ตัว | ไม่ระบุ (ถือเป็น ARR) |
| `ao_apotheotic_port` | เพิ่ม rarity Ancient/Artifact/Heirloom/Esoteric ให้ Apotheosis | ไม่ระบุ |

## 2. UI

### 2.1 AO Questbook (หัวใจของ UI)

- แทนที่หน้าจอ FTB Quests ด้วยหนังสือเปิดสองหน้า พื้นหลังโปร่ง ข้อมูลเควสไม่เปลี่ยน (อ่านจาก FTB Quests ตรง ๆ) ต้องใช้ FTB Quests ≥ 2101.1.36 ซึ่งของเรา 2101.1.39 ใช้ได้
- เปิดด้วยปุ่ม Y หรือปุ่มรูปหนังสือในหน้า inventory (ปุ่มมีเครื่องหมาย ! เมื่อมีรางวัลรอรับ: `book_button_with_bang.png`) มีปุ่มลัดอีกตัวเปิดหน้าแก้ไขของ FTB เดิม
- องค์ประกอบ (จาก asset ใน jar):
  - ปก (`cover.png`), สันหนังสือ เย็บเชือก เงา, ริบบิ้นคั่นหน้า, กองกระดาษซ้ายขวา
  - มุมกระดาษพับสำหรับพลิกหน้า (`curl_next/prev`, มีสถานะ locked) พร้อมอนิเมชันพลิกหน้าและเสียง (`PageTurn`, `LeafRenderer`)
  - บทเป็นแท็บไอคอนข้างหนังสือ (`BookLayout$Tabs`)
  - เควสหนึ่งข้อ = หนึ่งหน้า มีตัวอักษรตัวแรกแบบหนังสือเก่า (drop cap, `DropCapLayout`) และฟอนต์ bitmap Berkshire Swash 3 ขนาด
  - หน้าแผนที่บท (`MapView`, `ClusterLayout`) จัดกลุ่มเควสเป็นแผ่นป้าย
  - ป้ายสถานะ: ติ๊ก, กุญแจ, หัวกะโหลก (บอส), ดาว, repeat, optional
  - รางวัลที่กดรับได้แสดงเป็นตราครั่ง (`seal_big`, `seal_small_ready`) กดตราเพื่อรับ
  - งาน checkmark กดที่แถวเพื่อทำเสร็จได้เลย
  - หน้าตั้งค่าในหนังสือ (`SettingsPage`), ทัวร์แนะนำครั้งแรก (`Tour`), ไอคอนแจ้งเตือนที่มุมจอ (`CornerIcon`, `Notices`)
- บทที่ยาว (เช่น checklist) แบ่งเป็นหน้าย่อยที่มีชื่อ ด้วยไฟล์ข้าง `config/ao_questbook/<chapterId>.json` แต่ละหน้าคือสี่เหลี่ยมบนกริดของ FTB:

```json
{ "chapter": "38B08E0B3E9E7343",
  "pages": [ {"id": "haven_1_2", "title": "Haven 1/2", "rect": {"x":0,"y":0,"w":7,"h":5.5}},
             {"id": "haven_2_2", "title": "Haven 2/2", "rect": {"x":0,"y":7.5,"w":4,"h":5.5}} ] }
```

- ตั้งค่า FTB Quests ฝั่ง client ให้เงียบ: `completion_style: "none"`, `reward_style: "none"`, `pinned_visibility: "hidden"` (ให้ตัวหนังสือเป็นคนแจ้งแทน toast)

### 2.2 เมนูหลัก หน้าโหลด หน้าตั้งค่า (FancyMenu + Drippy)

- `config/fancymenu/customization/ao_title_screen.txt`: ภาพพื้นหลังวาดเอง 4 ความละเอียด (720p-4K), ภาพเคลื่อนไหว APNG ซ้อนชั้น (กังหันลม, แสงไฟ, หิ่งห้อย, ใบไม้ไหว), โลโก้, ปุ่มรูปภาพ 3 สถานะ, ปุ่มลิงก์ (Discord/ประวัติเวอร์ชัน)
- ข้อความ "New version available" ดึงจากไฟล์ข้อความบน GitHub ผ่าน placeholder `webtext` ของ FancyMenu: เทียบเวอร์ชันแพ็กโดยไม่ต้องมีมอดเพิ่ม
- Drippy Loading Screen ใช้ภาพเดียวกัน หลอดโหลดวาดเอง (`loadbar_*`, มีประกายไฟ), ซ่อน log
- หน้า Video Settings ก็ปรับแต่งด้วย

### 2.3 HUD และ tooltip

- **Dungeon Difficulty meter** (ใน AO Campaign): แถบเล็กมุมขวาบนบอก tier ของโซนที่ยืนอยู่ + "HP x1.5 DMG x1.3" ตั้งตำแหน่ง/ขนาด/ความโปร่งได้ในหน้า config และขึ้น title ใหญ่ครั้งแรกที่เข้าดันเจี้ยน
- **Tier tooltip** (`kubejs/client_scripts/ao_tier_tooltip.js`, 60 บรรทัด): เพิ่มบรรทัด "Tier 5/9: Mythic" ให้ของ Apotheosis และ "Gem tier 7/10" ให้อัญมณี อ่านจาก data component เท่านั้น ใช้ `ItemEvents.dynamicTooltips`
- หน้าต่าง Boss Rewards (ปุ่มลัด) บอกบอสไหนพร้อมให้รางวัล/ติด cooldown/ยังไม่ได้อัญมณี first-kill มีตัวกรอง
- อื่น ๆ: Traveler's Titles (ชื่อ biome), Party HUD, Enhanced Boss Bars, Legendary Tooltips, Item Borders, Equipment Compare, เสียงบรรยากาศตาม biome (`kubejs/assets/ao_ambience`)

## 3. ระบบเควส

### 3.1 โครงสร้าง

26 บท แบ่งเป็น 4 ประเภท (ไม่ใช้ chapter group):

1. **แนะนำ**: `Start Here` (18 หน้า checkmark อธิบายระบบ แต่ละหน้ามีรูปประกอบ 200×112) และ `Keys and windows` (สอนปุ่ม)
2. **เส้นหลัก 8 บท ตาม tier**: Haven, Frontier, Ascent, Summit, Pinnacle, Beyond I-III (20-56 เควสต่อบท) งานหลักคือ advancement, ไปมิติ, เจอโครงสร้าง, ฆ่าบอส
3. **บทข้าง**: Gear and loot, Magic, Create, Nether/End, Oceans, Villages, Side dimensions, PasterDream, Astral Reach, The Abyss
4. **บท checklist ขนาดใหญ่**: Biome explorer (128 biome), Ruins + Dungeons (242 โครงสร้าง), Bestiary (141 ตัว), Food and farming (286 อาหาร), Hunts (นับการฆ่า 3 ระดับ)

`data.snbt`: `progression_mode: "linear"`, autoclaim ปิด, `default_quest_shape: "circle"`, ซ่อนไอคอนกุญแจ

### 3.2 เทคนิคที่น่าสนใจ

- **ข้อความแยกเป็นไฟล์ lang** (`quests/lang/en_us.snbt`, คีย์ `quest.<id>.title` / `quest_subtitle` / `quest_desc`): ไฟล์บทเหลือแต่โครงสร้าง ทำให้แปลภาษาได้โดยไม่แตะเควส
- **รูปในคำอธิบาย**: `{image:ao_quests:textures/gui/quests/tier_mountain.png width:200 height:112 align:center}`
- **ทุกเควสมี subtitle สั้น** (เช่น "Tiers explained") และคำอธิบายไม่เกิน 2-3 ประโยค
- **รางวัลแบบเลือก (choice reward table)**: เช่น `ao_skill_choice_1` ให้ผู้เล่นเลือกว่าจะได้ skill point ต้นไหน ผ่านรางวัล command `/puffish_skills points add {p} ao_skills:<tree> 1`
- **Key quests**: AO Campaign ตรวจจับว่าผู้เล่นกดปุ่มหรือเปิดหน้าต่าง (questbook, world map, backpack, skills, spell wheel, ping...) แล้วให้ advancement `ao_campaign:keys/*` ซึ่งเป็นงานของบท Keys and windows
- **Milestone ต่อผู้เล่น**: `ao_campaign:milestones/tier_2..10` และ first-kill gem ของบอส 19 ตัว ใช้ advancement เป็นสะพานระหว่างมอด Java กับเควส
- **เควสซ่อน** (`invisible` + `optional`) ใช้ตรวจ advancement `apotheosis:progression/frontier` ไว้เบื้องหลัง
- **แบ่งรางวัลทีม**: ช่วยตี 5% ของเลือดบอสภายใน 5 นาทีและอยู่ในระยะ 64 บล็อก ได้รางวัลด้วย ทุกคนสุ่มของของตัวเอง (`QuestKillShare`, `GroupRewards`)
- **รอบรางวัลบอส**: บอสจ่ายรางวัล campaign ให้แต่ละคน 1 ครั้งต่อ 20 นาที
- **ล็อก tier ตามลำดับ**: Apotheosis world tier เปิดได้ทีละขั้น (`TierOrder`) สลับด้วย Ctrl+T
- **Torn Journal** (`server_scripts/ao_torn_journal.js`): เศษหน้า 4 ชิ้น → สมุด คลิกขวาแล้วได้แผนที่ explorer ชี้โครงสร้างสุ่มที่ยังไม่เคยได้ ค้นด้วย Async Locator จึงไม่ค้างเกม
- **Solo Quests**: ปิด team sync ให้แต่ละคนทำเควสของตัวเอง (`ftb_solo_quests-server.toml`)

## 4. เทียบกับแพ็กเรา และข้อเสนอ

เรียงตามความคุ้ม (ผลต่อผู้เล่น / งาน / ความเสี่ยง) ทุกข้อต้องเขียน PLAN ก่อน

| # | ข้อเสนอ | งาน | ความเสี่ยง | หมายเหตุ |
|---|---|---|---|---|
| A | **แยกข้อความเควสเป็นไฟล์ lang** (`th_th.snbt` + `en_us.snbt`) จาก `gen_quests.py` | กลาง | ต่ำ | เพื่อนอ่านไทยได้ คนอื่นอ่านอังกฤษได้ แก้ข้อความไม่ต้องแตะโครงสร้าง ต้องทดสอบว่า FTB Quests 2101.1.39 เลือก locale ถูก |
| B | **Tooltip บอก tier ของ Apotheosis** แบบ `ao_tier_tooltip.js` (เขียนใหม่เอง ใช้ rarity 5 ขั้นของ Apotheosis เดิม) | เล็ก | ต่ำ | client script ต้องรัน client test |
| C | **บท "เริ่มต้น" แบบหน้าสั้น + รูปประกอบ + subtitle** และบท "ปุ่มและหน้าต่าง" (ใช้งาน checkmark แทน key quest เพราะเราไม่มีมอด Java ตรวจปุ่ม) | กลาง | ต่ำ | ต้องวาดรูป 200×112 เอง |
| D | **รางวัลแบบเลือก** ให้ skill point ต้นที่ผู้เล่นเลือก (ใช้กับ Blessing tree ของ PLAN-20261210-05) | เล็ก | ต่ำ | Pufferfish's Skills มีอยู่แล้ว |
| E | **FancyMenu + Drippy**: เมนูหลักและหน้าโหลดธีม Onitensei Empires + ข้อความ "มีเวอร์ชันใหม่" อ่านจาก `pack.toml` บน mirror | กลาง | กลาง | มอด client 2 ตัว (+ Konkrete ที่ FancyMenu ต้องใช้) ต้องมีภาพวาดของเราเอง ห้ามใช้ภาพของ AO |
| F | **บท checklist** (biome/โครงสร้าง/สัตว์) สร้างอัตโนมัติจาก registry ใน `gen_quests.py` แบ่งหน้า | กลาง-ใหญ่ | กลาง | ต้องดูเรื่อง FPS ของหน้าจอเควสที่มีเควสหลายร้อยข้อ |
| G | **AO Questbook ทั้งตัว** | เล็ก (เพิ่มแถวใน `mods.csv`) | ต้องถามสิทธิ์ก่อน | โค้ด MIT แต่หน้า CF เป็น ARR และเขียนว่า "Private build only" ควรถามผู้ทำ (alsynth) ก่อนใส่ในแพ็ก หรือเช็กว่า CF อนุญาต third-party download ถ้าไม่ได้ ทางเลือกคือหาธีมทรัพยากร (resource pack) สำหรับ FTB Quests หรือทำ UI เอง |
| H | **HUD tier ของโซน** แบบ Dungeon Difficulty meter | ใหญ่ | กลาง | ต้องมี Dungeon Difficulty หรือเขียนใน `dragonfall_hud.js` เอง ไม่แนะนำตอนนี้ |

ไม่แนะนำให้ลอก: AO Campaign (ARR, ผูกกับมอด 535 ตัวและ mixin จำนวนมาก), ภาพ/โลโก้/เสียงของ AO, ข้อความเควสของ AO (ARR)

### ลำดับที่แนะนำ

1. PLAN แรก: A + B + D (ไม่มีมอดใหม่, ไม่กระทบโลกเดิม, patch version)
2. PLAN ที่สอง: C + E (ต้องมีงานภาพ)
3. G หลังได้คำตอบเรื่องสิทธิ์

## 5. ไฟล์อ้างอิงใน AO 1.8.3 (สำหรับคนที่จะเปิดดูเอง)

- `overrides/config/ftbquests/quests/` บท, lang, reward tables
- `overrides/config/ao_questbook/*.json` การแบ่งหน้าบท
- `overrides/config/fancymenu/customization/*.txt` เลย์เอาต์เมนู
- `overrides/config/drippyloadingscreen/options.txt`
- `overrides/kubejs/client_scripts/ao_tier_tooltip.js`, `server_scripts/ao_torn_journal.js`
- `overrides/config/ao_campaign-client.toml` ค่าของ HUD meter
