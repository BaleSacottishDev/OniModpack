# Onitensei Empires

มอดแพ็ค Minecraft **1.21.1 NeoForge** (21.1.268) แนว **ผจญภัยและปราบบอส**: เส้นทางหลัก 6 องก์ พาคุณบุกดันเจี้ยน
มิติใต้ดิน Aether และ Nether ปราบบอสจาก Mowzie's Mobs, Bosses'Rise, Cataclysm, Bosses of Mass Destruction ฯลฯ
ล่ามังกรจาก **Ice and Fire: Community Edition** และปิดท้ายด้วยบอสวันสิ้นโลก
ส่วน **การสร้างอาณาจักร** (MineColonies, Create, เรือเหาะ, ไฟฟ้า, อวกาศกับ Creating Space) เป็นสายเควสเสริม ทำหรือไม่ทำก็ได้
โลกผสมแฟนตาซีกับไซไฟ มีเผ่าให้ผู้เล่นเลือก (Neo Origins) และเผ่า/ฝ่ายต่าง ๆ ในโลก (Kobolds, Mowzie's Mobs, Illager Invasion, Villager Recruits)

## ข้อตกลงการใช้งาน

- มอดแพ็คนี้สร้างไว้เล่นกับเพื่อนเท่านั้น ทีมผู้สร้างไม่รับประกันว่าจะไม่มีปัญหาระหว่างเล่น
- สร้างขึ้นเพื่อความบันเทิง ตัวมอดแพ็คแจกฟรี ไม่มีการขายหรือเก็บเงินจากใคร
- อัดคลิปหรือสตรีมการเล่นลง YouTube ได้ตามปกติ (รวมถึงคลิปที่มีรายได้) ตาม [แนวทางการใช้งานของ Mojang](https://www.minecraft.net/en-us/usage-guidelines)
- มอดแต่ละตัวเป็นลิขสิทธิ์ของผู้สร้างมอดนั้น ๆ ดูรายชื่อและผู้สร้างใน [docs/MODLIST.md](docs/MODLIST.md)

- รายชื่อมอดทั้งหมด (233 รายการ ล็อกเวอร์ชันแล้ว): [docs/MODLIST.md](docs/MODLIST.md)
- ธีม เนื้อเรื่อง และเส้นทางเควส: [docs/THEME.md](docs/THEME.md)
- บอสเก่งขึ้นตามจำนวนผู้เล่น (ตัวเลขและวิธีปรับ): [docs/BOSS_SCALING.md](docs/BOSS_SCALING.md)
- วิธีทดสอบ (ผู้เล่นคนเดียว + เซิร์ฟเวอร์): [docs/TESTING.md](docs/TESTING.md)
- แผงควบคุมเซิร์ฟเวอร์ผ่านเว็บ (เปิด/ปิด/รีสตาร์ท คอนโซล ตั้งเวลา): [docs/ADMIN-PANEL.md](docs/ADMIN-PANEL.md)
- ปุ่มคีย์ลัดเริ่มต้นของแพ็ค (แก้ปุ่มมอดชนกัน): [docs/KEYBINDS.md](docs/KEYBINDS.md)
- HUD บนจอ (วันและเวลาในเกม, ฤดู, Act ปัจจุบันของผู้เล่น): ตั้งค่าที่ด้านบนของ [pack/kubejs/client_scripts/dragonfall_hud.js](pack/kubejs/client_scripts/dragonfall_hud.js)

## โครงสร้าง repo

| path | คืออะไร |
|---|---|
| `mods.csv` | **แหล่งความจริงเดียว** ของรายชื่อมอด: source, project id, version/file id ที่ล็อกไว้, side (client/server/both) |
| `pack/` | โฟลเดอร์ [packwiz](https://packwiz.infra.link/) (pack.toml, index.toml, mods/*.pw.toml, config/, kubejs/) |
| `pack/config/ftbquests/` | เควส FTB Quests (สร้างจาก `tools/gen_quests.py`) |
| `pack/kubejs/server_scripts/` | สูตรคราฟต์ข้ามมอด (KubeJS + KubeJS Create) |
| `pack/kubejs/client_scripts/` | HUD บนจอฝั่ง client (`dragonfall_acts.js` สร้างจาก `tools/gen_quests.py`) |
| `server/` | start script, `server.properties`, `user_jvm_args.txt` สำหรับเซิร์ฟเวอร์ |
| `scripts/sync-mods.sh` | อ่าน `mods.csv` แล้วสร้าง metadata ของ packwiz ตามเวอร์ชันที่ล็อก |
| `scripts/build.sh` | สร้าง `.mrpack` (Prism/Modrinth App), `-curseforge.zip` (CurseForge app) และ `-server.zip` |
| `.github/workflows/build.yml` | GitHub Actions: sync + build อัตโนมัติ แล้วแนบไฟล์เป็น artifact |

## แยก client / server ยังไง

ทุกมอดใน `mods.csv` มีคอลัมน์ `side`:
- `client` = Sodium, Iris, shader Complementary, minimap Xaero, Jade-Sable, Mouse Tweaks, Controlling ฯลฯ → **ไม่ถูกใส่ใน server pack**
- `server` = SableCompat (ฝั่งเซิร์ฟเวอร์อย่างเดียว) → ไม่อยู่ในแพ็คฝั่ง client
- `both` = ที่เหลือทั้งหมด

**Mine Cells:** มอด Mine Cells ในแพ็กเป็น port สำหรับ NeoForge ที่ไม่มี texture, เสียง และข้อความในตัว มันอ่านจาก jar ต้นฉบับ `minecells-2.0.4.jar` ในโฟลเดอร์ `resourcepacks` (ไม่ต้องเปิดในเมนู Resource Packs). `.mrpack` (Prism/Modrinth App) โหลดไฟล์นี้ให้อัตโนมัติ แต่ **`-curseforge.zip` ไม่มีไฟล์นี้** เพราะลิขสิทธิ์ ARR ห้ามแจกต่อ ผู้ใช้ CurseForge app ให้โหลด [minecells-2.0.4.jar](https://modrinth.com/mod/minecells/version/2.0.4) แล้ววางในโฟลเดอร์ `resourcepacks` ของ instance เอง

packwiz เก็บค่านี้ไว้ใน `.pw.toml` และ packwiz-installer จะเลือกดาวน์โหลดตาม side เอง (`-s server` ตอนสร้างเซิร์ฟเวอร์)

## Build

**ง่ายสุด:** push ขึ้น GitHub แล้วเปิดแท็บ *Actions → Build modpack* (หรือกด *Run workflow*) รอจบ แล้วโหลด artifact
`client-packs` (มี `.mrpack` และ `-curseforge.zip`) และ `server-pack`

**ในเครื่องตัวเอง** (Linux/macOS/Git Bash บน Windows) ต้องมี [packwiz](https://packwiz.infra.link/installation/), Java 21, curl, zip:

```bash
scripts/sync-mods.sh     # ครั้งแรก หรือทุกครั้งที่แก้ mods.csv
scripts/build.sh all     # หรือ client / server
```

## เพิ่ม/ลบ/อัปเดตมอด

1. แก้ `mods.csv` (หา version id จากหน้า Modrinth → Versions หรือ file id จาก CurseForge → Files)
2. รัน `scripts/sync-mods.sh` (ลบมอดออก: ลบแถวใน csv และลบไฟล์ `pack/mods/<ชื่อ>.pw.toml`)
3. `python3 tools/gen_modlist.py` เพื่ออัปเดต docs/MODLIST.md
