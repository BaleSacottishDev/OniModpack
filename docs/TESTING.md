# วิธีทดสอบ Dragonfall Kingdom

Claude รันเกมเองไม่ได้ ไฟล์ทั้งหมดถูกตรวจแบบออฟไลน์ (เวอร์ชันมอด, dependency จาก `neoforge.mods.toml` ในไฟล์ jar จริง,
ชื่อไอเท็มในสูตร/เควส) แต่ต้องให้คุณเปิดเกมจริงตามขั้นตอนนี้ แล้วส่ง log กลับมาถ้ามีปัญหา

## ทดสอบอัตโนมัติบน GitHub

ทุก build จะบูตเซิร์ฟเวอร์จริงบน GitHub Actions (`scripts/smoke-test-server.sh`): รอจนสร้างโลกเสร็จ ("Done") ให้โลกทำงานต่อสักพักแล้วสั่ง stop
จากนั้นสแกน log หา crash, mixin error (มอดชนกัน), dependency ขาด, สูตร KubeJS ที่พัง และ**ไอเท็ม/มอนสเตอร์ที่เควสต์หรือสูตรอ้างถึงแต่ไม่มีอยู่จริง** (`dragonfall_selfcheck.js` สร้างจาก `tools/gen_selfcheck.py`) ถ้าเจอ build จะล้มและ **ไม่ปล่อย Release** นอกจากนี้ยังสรุปจำนวนสูตรคราฟต์ของมอดต่าง ๆ ที่โหลดไม่ขึ้นไว้ให้ดูด้วย
log ทั้งหมดโหลดได้จาก artifact `server-smoke-test-logs` ในหน้า Actions ส่วนฝั่ง client (กราฟิก, shader) ยังต้องทดสอบเองในเกม

## 0. ดาวน์โหลดไฟล์แพ็ค

ทุกครั้งที่ build ผ่าน GitHub Actions จะสร้าง **Release** ให้อัตโนมัติ (หน้า repo แล้วไปที่ **Releases** ทางขวา) แต่ละไฟล์โหลดแยกกันได้:

| ไฟล์ | ใช้กับ | ขนาดโดยประมาณ |
|---|---|---|
| `Onitensei-Empires-<ver>.mrpack` | **Prism Launcher (แนะนำ)** ไฟล์เล็ก ตัว Prism ไปดาวน์โหลดมอดเองจาก Modrinth/CurseForge | ไม่กี่ MB |
| `Onitensei-Empires-<ver>-full.mrpack` | Prism ถ้าไฟล์เล็กโหลดมอดบางตัวไม่ได้ | ~140 MB |
| `Onitensei-Empires-<ver>-curseforge.zip` | แอป CurseForge | ~180 MB |
| `Onitensei-Empires-<ver>-server.zip` | เซิร์ฟเวอร์ | ~450 MB |

## 1. ผู้เล่นคนเดียว (Prism Launcher — แนะนำ)

1. Prism → **Add Instance → Import** → เลือกไฟล์ `Onitensei-Empires-0.4.5.mrpack`
2. ตั้ง RAM **8 GB** (ค่าที่ใช้ทดสอบ):
   คลิกขวา instance แล้วเลือก **Edit** จากนั้นไปที่ **Settings** แล้วเปิดแท็บ **Java**
   ติ๊ก **Memory** แล้วตั้ง **Minimum memory allocation = 4096 MB** และ **Maximum memory allocation = 8192 MB**
   ในแท็บเดียวกัน ตั้ง Java เป็น **Java 21** (กด Auto-detect หรือ Download)
3. เปิดเกม ครั้งแรกจะช้า (2–5 นาที) เป็นเรื่องปกติ
4. *(ทางเลือก CurseForge app)*: Create Custom Profile แล้วกด Import เลือก `Onitensei-Empires-0.4.5-curseforge.zip`
   ตั้ง RAM 8 GB: กดรูปเฟือง (**Settings**) มุมล่างซ้าย แล้วไปที่ **Minecraft** จากนั้นเลื่อนหา **Java Settings**
   ลาก **Allocated Memory** ไปที่ **8192 MB** (หรือในหน้า profile กด ⋮ แล้วเลือก Profile Options แล้วปิด "Use System Memory Settings" เพื่อตั้งเฉพาะแพ็คนี้)

### เช็กลิสต์ในเกม (Creative world ใหม่ ประเภท Default)

- [ ] เข้าเมนูหลักได้ ไม่มีหน้าจอ "missing dependencies"
- [ ] เข้าโลกใหม่แล้วมีหน้าจอให้เลือกเผ่า (Neo Origins)
- [ ] `/reload` แล้วดู `logs/kubejs/server.log` ไม่มีบรรทัด `[Dragonfall] recipe ... failed`
- [ ] JEI: ค้น `Arcane Essence` → มีสูตร Mixing (heated) จาก Create
- [ ] JEI: ค้น `Blaze Powder` → มีสูตร Fire Dragon Blood + Gunpowder
- [ ] กดปุ่มเปิด FTB Quests (ปุ่มรูปหนังสือมุมซ้ายบนในหน้า inventory) → เห็น Act 1–6 (ผจญภัยและบอส) ตามด้วย Kingdom 1–7 (เควสเสริม) และภาคเสริม 2 บท (เผ่าต่าง ๆ, คลังอาวุธ เวท และผู้ช่วย) ชื่อเควสเป็นภาษาอังกฤษ
- [ ] วาง Supply Camp → วาง Town Hall ได้, GUI MineColonies เปิดได้
- [ ] สร้างเรือเหาะเล็ก ๆ ลอยได้ (Create Aeronautics) และขึ้นไปยืน/บินได้ไม่หลุด
- [ ] `/summon iceandfire:fire_dragon` → มังกรมีโมเดล/อนิเมชันปกติ
- [ ] Iron's Spells: ถือ spell book กด R เลือกคาถาได้
- [ ] กด Video Settings → มีหน้าตั้งค่า Sodium, Shader Packs → เปิด Complementary ได้ (ถ้ากระตุกปิดไว้ก่อน)
- [ ] Minimap Xaero แสดงมุมซ้ายบน ใต้ข้อความ Day/Act โดยไม่ซ้อนกัน
- [ ] HUD มุมซ้ายบน: `Day N  hh:mm  ฤดู`, `Act ...  x/y` กด F1 แล้วหายไป (ตั้งค่าที่ `kubejs/client_scripts/dragonfall_hud.js`)
- [ ] Creating Space: วาง Rocket Engineer Table ได้, `/execute in creatingspace:the_moon run tp @s ~ 200 ~` แล้วไปดวงจันทร์ได้ (ทดสอบใน Creative)
- [ ] โต๊ะเอนชานต์: คลิกขวาแล้วขึ้นหน้าจอ Apotheosis (มีแถบ Eterna/Quanta/Arcana) กดเอนชานต์แล้วมีตัวอักษรลอยเข้าหาโต๊ะ ตามด้วยแสงวาบและเสียง ลองทั้งโต๊ะธรรมดาและโต๊ะ Apothic ขั้นสูง (`kubejs/server_scripts/dragonfall_enchant_fx.js`)

### ตรวจไอเท็มและสูตรคราฟต์ (ใช้เวลาประมาณ 15 นาที ในโลก Creative)

การทดสอบอัตโนมัติเช็กแล้วว่าไอเท็มและมอนสเตอร์ทุกตัวที่เควสต์และสูตร KubeJS อ้างถึงมีอยู่จริง ส่วนที่ต้องดูด้วยตาในเกมคือ:

- [ ] **ไอเท็มสีม่วงดำ / กล่องดำ** เปิด JEI (กด E) พิมพ์ `@hazennstuff`, `@cataclysm`, `@simplyswords`, `@magistuarmory`, `@cgs`, `@createbionics`, `@touhou_little_maid` แล้วเลื่อนดูว่ามีไอคอนที่เป็นลายม่วงดำหรือชื่อแปลก ๆ เช่น `item.xxx.yyy` ไหม
- [ ] **สูตรคราฟต์** คลิกขวาไอเท็มใน JEI แล้วดูว่ามีสูตรขึ้น ลองอย่างน้อย: ดาบ Simply Swords 1 เล่ม, Steel Ingot ของ Epic Knights, ปืน Flintlock ของ Create: Gunsmithing, Robot Builder ของ Create: Bionics
- [ ] **สูตรข้ามมอดของแพ็ก** ใน JEI ดูสูตรของ `irons_spellbooks:arcane_essence` ต้องมีสูตร Mixing ของ Create (หม้อผสมแบบให้ความร้อน)
- [ ] **สมุดเควสต์** เปิดบท Act 1–6 และ "Armory, Magic and Companions" ไอคอนของทุกเควสต์ต้องเป็นรูปไอเท็มจริง ไม่ใช่เครื่องหมายคำถามหรือกล่องว่าง
- [ ] **Better Combat** ถือดาบสองมือของ Epic Knights หรือหอกของ Simply Swords แล้วฟัน ต้องเห็นท่าเหวี่ยงแบบใหม่ ไม่ใช่ท่าฟันธรรมดา
- [ ] **เมด** เสก Hakurei Gohei จาก Creative แล้วลองอัญเชิญเมด (ดูวิธีใน JEI)
- [ ] **บอส** ใช้ spawn egg เสก Ignis หรือ Night Lich ในโลก Creative แล้วดูว่าโมเดลแสดงถูกต้อง
- [ ] เจออะไรผิด ให้จดชื่อไอเท็ม (กด F3+H จะเห็นชื่อจริงแบบ `mod:item`) แล้วส่งมา


## 2. เซิร์ฟเวอร์ (dedicated)

1. แตก `Onitensei-Empires-0.4.5-server.zip` ไปไว้ในโฟลเดอร์ใหม่
2. ติดตั้ง **Java 21** (เซิร์ฟเวอร์ตั้ง RAM สูงสุด 8 GB ไว้แล้วใน `user_jvm_args.txt` ถ้ารัน client กับ server บนเครื่องเดียวกัน เครื่องควรมี RAM อย่างน้อย 16 GB)
3. เปิด `eula.txt` → อ่าน https://aka.ms/MinecraftEULA → แก้เป็น `eula=true`
4. Windows: ดับเบิลคลิก `start.bat` / Linux, macOS: `./start.sh`
5. รอจนขึ้น `Done (...)! For help, type "help"`
6. เปิด client (ข้อ 1) → Multiplayer → Add server `localhost` (เครื่องเดียวกัน) หรือ IP ของเครื่องเซิร์ฟเวอร์

### เช็กลิสต์เซิร์ฟเวอร์

- [ ] เซิร์ฟเวอร์ start ได้โดยไม่ crash (ใน `mods/` ต้อง **ไม่มี** sodium / iris / xaero / mousetweaks)
- [ ] client เข้าเซิร์ฟเวอร์ได้ ไม่มี "mod mismatch"
- [ ] บินเรือเหาะ/jetpack แล้วไม่โดน kick ฐาน flying (`allow-flight=true` ตั้งไว้แล้ว)
- [ ] เควสบันทึกความคืบหน้าหลัง relog

## 3. เกมพัง/บัค แต่ไม่รู้ว่ามอดไหน

ในแพ็คมีตัวช่วย 3 ตัว:

| มอด | ฝั่ง | ช่วยยังไง |
|---|---|---|
| **Crash Assistant** | client | พอเกม crash จะเปิดหน้าต่างแสดง log ทั้งหมดทันที วิเคราะห์สาเหตุที่รู้จักให้ (เช่น มอดชนกัน, RAM ไม่พอ, ใช้การ์ดจอ onboard) และกดอัปโหลด log เป็นลิงก์ได้ในคลิกเดียว |
| **Better ModList** | client | ปุ่ม **Mods** ในเมนูหลัก/เมนู pause ดูรายชื่อมอด เวอร์ชัน และค้นหาได้ ใช้เช็กว่ามอดไหนโหลดอยู่ |
| **Neruina** | ทั้งคู่ | กัน crash แบบ "ticking entity/block" (ม็อบหรือบล็อกตัวหนึ่งทำให้โลกพัง) แทนที่จะ crash จะหยุดตัวปัญหาแล้วแจ้งในแชทว่าเป็นตัวไหน อยู่ที่พิกัดเท่าไหร่ |

**ขั้นตอนเมื่อเจอปัญหา**
1. เกม crash: หน้าต่าง Crash Assistant จะเด้งขึ้นมาเอง อ่านช่อง analysis ก่อน ถ้ามีชื่อมอดก็เจอตัวการแล้ว
   กด **Upload all and copy link** แล้วส่งลิงก์มาได้เลย
2. ไม่ crash แต่บัค: เปิด `logs/latest.log` ค้นคำว่า `ERROR` หรือ `Exception` ชื่อ package ในบรรทัดนั้น (เช่น `com.simibubi.create`) บอกได้ว่าเป็นมอดไหน
3. ยังหาไม่เจอ ใช้วิธี **ปิดทีละครึ่ง** ใน Prism: คลิกขวา instance แล้วเลือก Edit แล้วเข้า Mods เลือกครึ่งหนึ่งแล้วกด Disable ทดสอบดู
   ถ้าปัญหาหาย แสดงว่าตัวการอยู่ในครึ่งที่ปิดไป ทำซ้ำจนเหลือตัวเดียว (ระวังอย่าปิด library ที่มอดอื่นต้องใช้ ถ้าเกมฟ้องว่า missing dependency ให้เปิดตัวนั้นกลับ)
4. เซิร์ฟเวอร์: ดู `crash-reports/` และ `logs/latest.log` ในโฟลเดอร์เซิร์ฟเวอร์ (Crash Assistant ไม่ทำงานฝั่งเซิร์ฟเวอร์)

**ส่งอะไรมาให้ช่วยดู:** ลิงก์จาก Crash Assistant หรือไฟล์ `crash-reports/` ล่าสุดกับ `logs/latest.log` (และ `logs/kubejs/server.log` ถ้าเป็นเรื่องสูตร) บอกด้วยว่าเป็น client หรือ server และกำลังทำอะไรอยู่

## ความเสี่ยงที่รู้อยู่แล้ว

- **ตัดออกแล้ว: Create Ore Excavation** ชนกับ KubeJS Create (ทั้งคู่ลงทะเบียน type wrapper ของ `ProcessingOutput` ซ้ำกัน ทำให้ KubeJS โหลดไม่ขึ้น) เจอจากการทดสอบเซิร์ฟเวอร์อัตโนมัติ

- **Sodium 0.8 + Iris บน NeoForge** กับ Create/Aeronautics: modpack อ้างอิง (Create Aeronautics Expanded/Skybound) ใช้คู่นี้ได้
  แต่ถ้าเจอปัญหาการเรนเดอร์ ให้ลบ `iris` และ shader ก่อน แล้วค่อยลอง `sodium`
- MineColonies ล็อกเวอร์ชัน release 1.1.1420 (ไม่ใช้ snapshot) — dependency ทั้ง 4 ตัวผ่านเงื่อนไขเวอร์ชันแล้ว
- Ice and Fire CE ใช้ไฟล์จาก CurseForge (2.2.2) เพราะบน Modrinth มีแค่ 2.1-beta
- เควสของ FTB Quests รุ่น 1.21 อาจย้ายชื่อ/คำอธิบายเควสไปไว้ในไฟล์ภาษา (`quests/lang/`) ตอนโหลดครั้งแรก ซึ่งเป็นเรื่องปกติ

## Character dice (v0.11.0)

- [ ] New player: Normal opens the original Origin/Class picker.
- [ ] Random: D54 Origin + D20 Class, supplied sound, settle at 3s, motion at 4s, highlight at 6s.
- [ ] Second roll requires confirmation and replaces both results; no third roll.
- [ ] Restart/reconnect preserves results and used chances.
- [ ] Accept applies both choices and closes the screen. Existing characters keep the original flow.
- [ ] Same companion JAR is installed on dedicated server and clients.

### v0.11.1 follow-up checks

- [ ] Normal picker Back returns to Normal/Random before confirming an Origin; no roll consumed.
- [ ] Original Random button uses the animated two-chance flow.
- [ ] At 6s summaries slide in from both sides over 0.8s; buttons enable after settling.
- [ ] Both View Details buttons show powers/keybinds; scroll and Back to Results preserve the pair and counter.
- [ ] Summaries slide out before reroll; third roll stays unavailable.
- [ ] New players get no free Origin Orb. Existing orbs remain in inventory.

## Outdoor spawn balance (v0.12.5)

- Compare ordinary plains and a dark forest through a full day/night cycle, with equal difficulty and similar loaded area. Existing mobs are not cleared by this update. Record visible mob types/counts rather than judging spawn weights as percentages.
- Verify Born in Chaos encounters still occur in their assigned habitats: forest (spiders/hounds/lumberjack/swarmer), marsh (flies/decaying zombies), cold (Krampus), water (fish/fisherman), forest (pumpkins), haunted dark forest/swamp/badlands (remaining undead/spirits). All modified biome selections intersect the Overworld. Mod-specific placement/time/season checks still apply.
- Confirm Bone Imp, Firelight, Seared Spirit and Thornshell Crab retain their original biome rules, and vanilla mobs/Mowzie mobs/patrols retain their settings. Summoned combat reinforcements are unchanged.
- Bones Uprising uses weights 20/10/20 and groups 1–2. Dark forest is the mandatory valid fallback. Badlands remain excluded by the original blacklist; optional modded forest IDs can extend habitat when present.
- Graveyard Revenants use groups 1–3; random horde events are disabled. Structures and encounters placed within them remain available.
- Check server/client logs for unknown biome tags, failed datapack loading or config corrections. Restart to apply COMMON configs on both sides. Human density/difficulty testing is required; smoke tests do not measure encounter balance.

Regenerate biome overrides with `python tools/gen_spawn_rules.py`; optionally audit pinned source inputs with `--verify-jar <Born-in-Chaos-1.7.6.jar>`.
