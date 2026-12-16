# PLAN-20261216-01 — ธีม UI ของแพ็กเอง "เหล็กมังกร" (Iron Dragon)

สถานะ: draft
วันที่: 2026-12-16
ผู้ขอ: Sacottish
เวอร์ชันเป้าหมาย: prerelease ถัดไปในสาย kingdoms (ปัจจุบัน 0.14.0-kingdoms.23 บน `dev/sacottish`) แยกเป็นเฟส เฟสละ 1 เวอร์ชัน (ดู Q4)

## เป้าหมาย

ให้ทั้งแพ็กมีหน้าตาเป็นของเราเอง: เมนูหลัก หน้าโหลด หน้าต่างหีบ/กระเป๋า/โต๊ะคราฟต์ ปุ่ม และหน้าจอที่แพ็กทำเอง (บอร์ดอาณาจักร ลูกเต๋า Fate กองทัพ)
แรงบันดาลใจคือ "ความรู้สึก" ของแพ็กแนวอาณาจักร (เช่น Ascendra และภาพ Kingdom Template ที่ผู้ใช้ส่งมา): แผงสีเข้ม กรอบมุมประดับ ธงผ้าห้อยข้างแผง

### กติกาเรื่องความเป็นต้นฉบับ (ข้อบังคับของแผนนี้)

- ห้ามใช้ texture, โลโก้, ฟอนต์, ภาพพื้นหลัง, layout ไฟล์ FancyMenu หรือ config ใด ๆ จาก Ascendra, จากแพ็ก "Kingdom Template" หรือ resource pack ของคนอื่น
- ทุกภาพวาดใหม่ทั้งหมด (สคริปต์ Python วาด pixel art ใน `tools/` หรือผู้ใช้วาดเอง) และเก็บต้นฉบับ/สคริปต์ไว้ใน repo
- ใช้แค่ "แนวคิดทั่วไป" (แผงเข้ม + มุมประดับ + ธง) ซึ่งไม่มีใครเป็นเจ้าของ แล้วใส่เอกลักษณ์ของเรา:
  - ธีม **เหล็กมังกร** ตามชื่อแพ็ก อาณาจักรมังกรเหล็ก: เหล็กดำตอกหมุด รอยตีเหล็ก มุมกรงเล็บมังกรทองแดง
  - ตราแพ็กของเราเอง: หัวมังกรเหล็กมีเขา (ไม่ใช้สิงโต/มงกุฎแบบภาพอ้างอิง)
  - พาเลต: เหล็กเข้ม `#2E3036`, สีแดงเลือดนก `#7A181C`, ทองหม่น `#C8A046`, ทองแดง `#B06834`, ครีม `#F5EBD3` (หัวข้อ ใช้ตรงกับบอร์ดอาณาจักร)
  - หน้าจออาณาจักร/เควสใช้ไม้เข้ม + กระดาษ (สไตล์ BoardScreen เดิม) ให้รู้สึกเป็น "เอกสารของอาณาจักร" ต่างจากหน้าต่างเก็บของที่เป็นเหล็ก

### ภาพร่างทิศทาง (ยังไม่ใช่ texture จริง)

`docsAgent/context/ui-theme/variants_sheet.png` (สคริปต์ `draw_variants.py`):
- A Iron Forge: เหล็กดำตอกหมุด มุมกรงเล็บทองแดง ธงแดงตรามังกร
- B Kingdom Ledger: กรอบไม้เข้ม พื้นกระดาษ มุมเหล็ก หมุดแดง (ตรงกับบอร์ดอาณาจักร)
- C Dragon Scale: หินชนวน ขอบเกล็ดมังกร มุมเขาทอง อัญมณีแดง

ข้อเสนอ: A สำหรับหีบ/กระเป๋า/เครื่องจักร, B สำหรับหน้าจออาณาจักร/เควส/ลูกเต๋า, ใช้ตรามังกรและพาเลตเดียวกันทุกที่ (รอผู้ใช้เลือกใน Q1)

## วิธีทำ (เทคนิค)

- **Texture vanilla** (หีบ กระเป๋า โต๊ะคราฟต์ เตา hopper ฯลฯ + sprite ปุ่ม/ช่อง/แถบเลื่อนใน `textures/gui/sprites/`): วางใน `pack/kubejs/assets/minecraft/textures/gui/...` KubeJS โหลด `kubejs/assets` เป็น resource pack ที่เปิดอยู่เสมอ จึงไม่ต้องเพิ่มมอดหรือบังคับ options.txt ผู้เล่นเปิด resource pack ของตัวเองทับได้ตามปกติ
- **เมนูหลัก**: เพิ่ม FancyMenu 3.11.2 (client) + Konkrete 1.9.9 + Melody 1.0.10 (dependency) layout เก็บใน `pack/config/fancymenu/` พื้นหลังเป็นภาพปราสาท/ภูเขามังกรที่เราทำเอง โลโก้ "Dragonfall Kingdom / อาณาจักรมังกรเหล็ก" วาดเอง ปุ่ม sprite ธีมเหล็ก มุมจอแสดงเวอร์ชันแพ็ก
- **หน้าโหลด**: Drippy Loading Screen 3.2.1 (client, ต้องมี FancyMenu) พื้นหลังโทนเดียวกัน แถบโหลดสีทองแดง ข้อความเคล็ดลับภาษาไทยสุ่ม (ไม่มีชื่อมอด/ภาพของคนอื่น)
- **หน้าจอของแพ็กเอง** (`compat/dragonfall-kingdoms` BoardScreen + army UI, `compat/character-dice` FateScreen): ย้ายสีที่ hardcode ไปไว้คลาส `UiTheme` กลาง และใช้ texture กรอบ nine-slice/มุมกรงเล็บร่วมกัน
- **ไม่แตะ**: หน้าจอของมอดอื่นที่วาด texture เอง (Create, Iron's Spells, MineColonies, FTB Quests ฯลฯ) ในรอบนี้ ยกเว้นตกลงเพิ่มทีหลัง; FTB Quests ปรับได้แค่สีธีมผ่าน config (เฟส 4 ถ้าต้องการ)

## Tasks

เฟส 1: ชุด texture หลัก
- [ ] T1: `tools/gen_ui_theme.py` วาด texture ทั้งชุดจากโค้ด (กรอบ มุม ช่อง ปุ่ม แถบเลื่อน ตรามังกร) ขนาด vanilla 256x256 ต่อไฟล์ เขียนออกไปที่ `pack/kubejs/assets/minecraft/textures/gui/...`
- [ ] T2: container: generic_54, inventory, crafting_table, furnace/blast/smoker, hopper, dispenser, shulker_box, anvil, brewing_stand, enchanting_table (เช็กว่า Apotheosis ใช้ texture ของตัวเองไหม)
- [ ] T3: sprites: `widget/button*`, `container/slot*`, `hud` ไม่แตะ (HUD เดิมของแพ็กอยู่แล้ว)
- [ ] T4: ภาพตัวอย่างก่อน-หลังใน `docsAgent/context/ui-theme/` ให้ผู้ใช้ดูก่อน build ต่อ

เฟส 2: เมนูหลัก + หน้าโหลด
- [ ] T5: เพิ่ม FancyMenu, Konkrete, Melody, Drippy Loading Screen ลง `mods.csv` (side client) + `tools/mod_info.tsv` + `scripts/sync-mods.sh`
- [ ] T6: ภาพพื้นหลังเมนู + โลโก้ (วาดเอง หรือภาพหน้าจอจากโลกของเราตาม Q3) + layout FancyMenu + ข้อความไทย/อังกฤษ
- [ ] T7: หน้าโหลด Drippy + เคล็ดลับไทย

เฟส 3: หน้าจอของแพ็ก
- [ ] T8: `UiTheme` กลางใน compat + BoardScreen / army UI / FateScreen ใช้กรอบและพาเลตใหม่

ทุกเฟส
- [ ] T9: รัน generator (`gen_ui_theme.py`, `gen_modlist.py`, `sync-mods.sh`) ให้ไม่มี diff
- [ ] T10: bump `version` ใน `pack/pack.toml`
- [ ] T11: เพิ่มบรรทัดใน `ci/client-test.txt` (ทุกเฟสเป็นฝั่ง client) และให้ client test ถ่ายภาพเมนูหลัก/หีบไว้ดู
- [ ] T12: `tools/agent_check.sh` ผ่าน

## ไฟล์ที่จะแตะ

- `tools/gen_ui_theme.py` (ใหม่) และ output `pack/kubejs/assets/minecraft/textures/gui/**` (generated, ห้ามแก้มือ)
- `mods.csv`, `tools/mod_info.tsv`, `pack/mods/*.pw.toml` (generated), `docs/MODLIST.md` (generated)
- `pack/config/fancymenu/**`, `pack/config/drippyloadingscreen/**` (ใหม่)
- `compat/dragonfall-kingdoms/src/main/java/dev/dragonfall/kingdoms/client/*` + `assets/dragonfall_kingdoms/textures/gui/*`
- `compat/character-dice/src/main/java/dev/dragonfall/dice/FateScreen.java` + texture
- `pack/pack.toml` (version), `ci/client-test.txt`, `AGENTS.md` (ตาราง layout: เพิ่มบรรทัด generator ใหม่)

## กระทบโลก/เซิร์ฟเวอร์เดิม

- ไม่กระทบโลก: ทั้งหมดเป็น client (texture, หน้าจอ) มอดใหม่ side=client จึงไม่ลงบนเซิร์ฟเวอร์
- compat jar ของ kingdoms/dice ต้องตรงกันทั้ง client และ server เหมือนทุกครั้ง

## ความเสี่ยง

- R1: ลำดับ resource ของ `kubejs/assets` อาจอยู่ใต้ resource pack ของมอดบางตัวที่ทับ texture vanilla เอง ต้องเช็กในเกม ถ้าโดนทับ ใช้ resource pack แยกใน `pack/resourcepacks/` + Default Options เปิดให้ตอนติดตั้งครั้งแรก
- R2: มอดที่ใช้ texture vanilla แต่ layout ต่าง (เช่น Sophisticated Backpacks, Create) อาจดูไม่เข้ากันบางจุด เก็บรายการไว้ทำรอบหลัง
- R3: FancyMenu/Drippy เพิ่มเวลาเปิดเกมเล็กน้อย และอาจชนกับมอดที่แก้เมนูหลักอยู่แล้ว ต้องเช็กว่ามีตัวไหนในแพ็ก
- R4: คุณภาพ pixel art จากสคริปต์มีจำกัด ภาพใหญ่ (พื้นหลังเมนู โลโก้) อาจดูดีกว่าถ้าใช้ภาพหน้าจอจากโลกจริงหรือให้ผู้ใช้วาด
- R5: ใบอนุญาต FancyMenu/Drippy (DSMSL) อนุญาตให้ใส่ใน modpack ได้ แต่ห้ามแจก jar เอง: packwiz ดาวน์โหลดจาก Modrinth อยู่แล้วจึงไม่มีปัญหา (`-full.mrpack` ต้องเช็กว่าใส่ jar หรือไม่)

## คำถาม Q (คนต้องตอบก่อน approved)

- Q1: เลือกสไตล์จากภาพร่าง A / B / C หรือผสม (แนะนำ A กับหีบ + B กับหน้าจออาณาจักร)
- Q2: ตรามังกรเหล็กบนธง ให้ผมวาดเอง หรือคุณมีโลโก้/ตราที่อยากใช้อยู่แล้ว
- Q3: พื้นหลังเมนูหลัก: (ก) ภาพหน้าจอปราสาท/เมืองในโลกเราพร้อม shader (ข) pixel art วาดจากสคริปต์ (ค) ภาพที่คุณวาดเอง
- Q4: ทำเป็น 3 เฟส 3 เวอร์ชันตามด้านบน และต่อจากสาย `dev/sacottish` (kingdoms) ใช่ไหม
- Q5 (scope อ่อนไหว: เพิ่มมอด): โอเคไหมที่จะเพิ่ม FancyMenu + Konkrete + Melody + Drippy Loading Screen (client เท่านั้น)

## บันทึก build (จะเพิ่มตอน /build)
