# วิธีทดสอบ Dragonfall Kingdom

Claude รันเกมเองไม่ได้ ไฟล์ทั้งหมดถูกตรวจแบบออฟไลน์ (เวอร์ชันมอด, dependency จาก `neoforge.mods.toml` ในไฟล์ jar จริง,
ชื่อไอเท็มในสูตร/เควส) แต่ต้องให้คุณเปิดเกมจริงตามขั้นตอนนี้ แล้วส่ง log กลับมาถ้ามีปัญหา

## 0. สร้างไฟล์แพ็ค

GitHub → แท็บ **Actions** → **Build modpack** → **Run workflow** (เลือก branch) → รอ ~5–10 นาที
→ ดาวน์โหลด artifact `client-packs` และ `server-pack` (แตก zip ของ artifact ออกมาก่อน)

> ถ้า step *Sync pinned mods* ล้ม: ดู log ว่าตัวไหน ส่วนมากเป็นมอด CurseForge ที่ปิดการแจกจ่ายผ่านโปรแกรมภายนอก ส่งข้อความ error มาได้เลย

## 1. ผู้เล่นคนเดียว (Prism Launcher — แนะนำ)

1. Prism → **Add Instance → Import** → เลือกไฟล์ `Dragonfall-Kingdom-0.3.0.mrpack`
2. Edit instance → Settings → Java: **Java 21**, Memory: **min 4096 / max 8192 MB** (อย่างน้อย 6 GB)
3. เปิดเกม ครั้งแรกจะช้า (2–5 นาที) เป็นเรื่องปกติ
4. *(ทางเลือก CurseForge app)*: Create Custom Profile → Import → เลือก `Dragonfall-Kingdom-0.3.0-curseforge.zip`

### เช็กลิสต์ในเกม (Creative world ใหม่ ประเภท Default)

- [ ] เข้าเมนูหลักได้ ไม่มีหน้าจอ "missing dependencies"
- [ ] เข้าโลกใหม่แล้วมีหน้าจอให้เลือกเผ่า (Neo Origins)
- [ ] `/reload` แล้วดู `logs/kubejs/server.log` ไม่มีบรรทัด `[Dragonfall] recipe ... failed`
- [ ] JEI: ค้น `Arcane Essence` → มีสูตร Mixing (heated) จาก Create
- [ ] JEI: ค้น `Blaze Powder` → มีสูตร Fire Dragon Blood + Gunpowder
- [ ] กดปุ่มเปิด FTB Quests (ปุ่มรูปหนังสือมุมซ้ายบนในหน้า inventory) → เห็น 8 ยุค + ภาคเสริมเผ่าต่าง ๆ ชื่อภาษาไทยแสดงถูกต้อง
- [ ] วาง Supply Camp → วาง Town Hall ได้, GUI MineColonies เปิดได้
- [ ] สร้างเรือเหาะเล็ก ๆ ลอยได้ (Create Aeronautics) และขึ้นไปยืน/บินได้ไม่หลุด
- [ ] `/summon iceandfire:fire_dragon` → มังกรมีโมเดล/อนิเมชันปกติ
- [ ] Iron's Spells: ถือ spell book กด R เลือกคาถาได้
- [ ] กด Video Settings → มีหน้าตั้งค่า Sodium, Shader Packs → เปิด Complementary ได้ (ถ้ากระตุกปิดไว้ก่อน)
- [ ] Minimap Xaero แสดงมุมขวาบน
- [ ] Creating Space: วาง Rocket Engineer Table ได้, `/execute in creatingspace:the_moon run tp @s ~ 200 ~` แล้วไปดวงจันทร์ได้ (ทดสอบใน Creative)

## 2. เซิร์ฟเวอร์ (dedicated)

1. แตก `Dragonfall-Kingdom-0.3.0-server.zip` ไปไว้ในโฟลเดอร์ใหม่
2. ติดตั้ง **Java 21**
3. เปิด `eula.txt` → อ่าน https://aka.ms/MinecraftEULA → แก้เป็น `eula=true`
4. Windows: ดับเบิลคลิก `start.bat` / Linux, macOS: `./start.sh`
5. รอจนขึ้น `Done (...)! For help, type "help"`
6. เปิด client (ข้อ 1) → Multiplayer → Add server `localhost` (เครื่องเดียวกัน) หรือ IP ของเครื่องเซิร์ฟเวอร์

### เช็กลิสต์เซิร์ฟเวอร์

- [ ] เซิร์ฟเวอร์ start ได้โดยไม่ crash (ใน `mods/` ต้อง **ไม่มี** sodium / iris / xaero / mousetweaks)
- [ ] client เข้าเซิร์ฟเวอร์ได้ ไม่มี "mod mismatch"
- [ ] บินเรือเหาะ/jetpack แล้วไม่โดน kick ฐาน flying (`allow-flight=true` ตั้งไว้แล้ว)
- [ ] เควสบันทึกความคืบหน้าหลัง relog

## 3. ถ้ามีปัญหา ส่งอะไรมา

- เกม crash: ไฟล์ล่าสุดใน `crash-reports/` และ `logs/latest.log`
- เข้าเกมได้แต่บางอย่างพัง: `logs/latest.log` และ `logs/kubejs/server.log`
- บอกด้วยว่าเป็น client หรือ server และทำอะไรอยู่ตอนเกิดปัญหา

## ความเสี่ยงที่รู้อยู่แล้ว

- **Sodium 0.8 + Iris บน NeoForge** กับ Create/Aeronautics: modpack อ้างอิง (Create Aeronautics Expanded/Skybound) ใช้คู่นี้ได้
  แต่ถ้าเจอปัญหาการเรนเดอร์ ให้ลบ `iris` และ shader ก่อน แล้วค่อยลอง `sodium`
- MineColonies ล็อกเวอร์ชัน release 1.1.1420 (ไม่ใช้ snapshot) — dependency ทั้ง 4 ตัวผ่านเงื่อนไขเวอร์ชันแล้ว
- Ice and Fire CE ใช้ไฟล์จาก CurseForge (2.2.2) เพราะบน Modrinth มีแค่ 2.1-beta
- เควสของ FTB Quests รุ่น 1.21 อาจย้ายชื่อ/คำอธิบายเควสไปไว้ในไฟล์ภาษา (`quests/lang/`) ตอนโหลดครั้งแรก ซึ่งเป็นเรื่องปกติ
