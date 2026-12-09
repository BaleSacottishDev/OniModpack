# อาณาจักรมังกรเหล็ก — Dragonfall Kingdom

มอดแพ็ค Minecraft **1.21.1 NeoForge** (21.1.268): พัฒนาอาณาจักรของคุณผ่าน **8 ยุค** ด้วย **MineColonies**
สร้างโรงงาน รถไฟ และเรือเหาะด้วย **Create + Create Aeronautics**, ใช้เวทจาก **Iron's Spells 'n Spellbooks**,
ล่ามังกรจาก **Ice and Fire: Community Edition** เพื่อหลอม Dragonsteel และปิดท้ายด้วยการไป **อวกาศ** กับ **Creating Space**
โลกผสมแฟนตาซีกับไซไฟ มีเผ่าให้ผู้เล่นเลือก (Neo Origins) และเผ่า/ฝ่ายต่าง ๆ ในโลก (Kobolds, Mowzie's Mobs, Illager Invasion, Villager Recruits)

- รายชื่อมอดทั้งหมด (149 รายการ ล็อกเวอร์ชันแล้ว): [docs/MODLIST.md](docs/MODLIST.md)
- ธีม เนื้อเรื่อง และเส้นทางเควส: [docs/THEME.md](docs/THEME.md)
- วิธีทดสอบ (ผู้เล่นคนเดียว + เซิร์ฟเวอร์): [docs/TESTING.md](docs/TESTING.md)

## โครงสร้าง repo

| path | คืออะไร |
|---|---|
| `mods.csv` | **แหล่งความจริงเดียว** ของรายชื่อมอด: source, project id, version/file id ที่ล็อกไว้, side (client/server/both) |
| `pack/` | โฟลเดอร์ [packwiz](https://packwiz.infra.link/) (pack.toml, index.toml, mods/*.pw.toml, config/, kubejs/) |
| `pack/config/ftbquests/` | เควส FTB Quests (สร้างจาก `tools/gen_quests.py`) |
| `pack/kubejs/server_scripts/` | สูตรคราฟต์ข้ามมอด (KubeJS + KubeJS Create) |
| `server/` | start script, `server.properties`, `user_jvm_args.txt` สำหรับเซิร์ฟเวอร์ |
| `scripts/sync-mods.sh` | อ่าน `mods.csv` แล้วสร้าง metadata ของ packwiz ตามเวอร์ชันที่ล็อก |
| `scripts/build.sh` | สร้าง `.mrpack` (Prism/Modrinth App), `-curseforge.zip` (CurseForge app) และ `-server.zip` |
| `.github/workflows/build.yml` | GitHub Actions: sync + build อัตโนมัติ แล้วแนบไฟล์เป็น artifact |

## แยก client / server ยังไง

ทุกมอดใน `mods.csv` มีคอลัมน์ `side`:
- `client` = Sodium, Iris, shader Complementary, minimap Xaero, Jade-Sable, Mouse Tweaks, Controlling ฯลฯ → **ไม่ถูกใส่ใน server pack**
- `server` = SableCompat (ฝั่งเซิร์ฟเวอร์อย่างเดียว) → ไม่อยู่ในแพ็คฝั่ง client
- `both` = ที่เหลือทั้งหมด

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

## Keeping secrets out of the repo

Tokens (such as the pack mirror token) live only in GitHub Actions secrets, never in files.
Turn on the local guard once per clone so a commit that adds a password or token is blocked:

```
git config core.hooksPath tools/hooks
```
