# คู่มือสำหรับคนที่มาทำงานต่อ (Dragonfall Kingdom / OniModpack)

ไฟล์นี้เขียนไว้ให้เพื่อนที่มารับงานต่อ อ่านจบแล้วควรรู้ว่า repo จัดยังไง ถ้าจะเพิ่ม แก้ หรือลบอะไรต้องทำยังไง
ปล่อยเวอร์ชันใหม่ยังไง และไฟล์ไปถึงเซิร์ฟเวอร์กับผู้เล่นได้ยังไง

> สำหรับ AI agent (Codex ฯลฯ) ดู [AGENTS.md](AGENTS.md)
>
> ภาพรวมของแพ็ค (ธีม รายชื่อมอด วิธีทดสอบ) อยู่ใน [README.md](README.md) และโฟลเดอร์ `docs/`
> ไฟล์นี้เน้น "วิธีทำงาน" อย่างเดียว

---

## 0. สรุปสั้นที่สุด

1. รายชื่อมอดทั้งหมดอยู่ใน **`mods.csv`** ไฟล์เดียว แก้ที่นี่ที่เดียว ที่เหลือ script สร้างให้
2. สิ่งที่อยู่ในแพ็คจริง (config, KubeJS, เควส) อยู่ใต้ **`pack/`** (เป็นโฟลเดอร์ [packwiz](https://packwiz.infra.link/))
3. ทุกครั้งที่แก้อะไรที่กระทบตัวแพ็ค ให้ **เพิ่มเลขเวอร์ชันใน `pack/pack.toml`**
4. push ขึ้น GitHub แล้ว **GitHub Actions จะ build, บูตเซิร์ฟเวอร์ทดสอบ, ปล่อย Release และส่งแพ็คไปให้เซิร์ฟเวอร์อัปเดตเอง**
5. ห้าม commit token / password / อีเมลส่วนตัว (ดูข้อ 9)
6. ถ้าใช้ AI agent (Claude Code หรือ Codex) ช่วยทำงาน ให้ทำตาม gate: `/master` → `/planner` → `/build` → `/tester` → `/endlog`
   สถานะงานอยู่ใน `docsAgent/STATE.md` กฎอยู่ใน [`docsAgent/AGENT_RULES.md`](docsAgent/AGENT_RULES.md)
   (agent จะไม่แก้ไฟล์จนกว่าเราอนุมัติแผน และจะไม่ push จนกว่าเราสั่ง) ตรวจแบบออฟไลน์ก่อน push ได้ด้วย `tools/agent_check.sh`

---

## 1. เตรียมเครื่อง

ทำได้บน Linux, macOS หรือ Windows (ใช้ **Git Bash** หรือ WSL เพราะ script เป็น bash)

| โปรแกรม | ใช้ทำอะไร |
|---|---|
| Git | แน่นอน |
| [packwiz](https://packwiz.infra.link/installation/) | สร้าง metadata ของมอด (`go install github.com/packwiz/packwiz@latest`) |
| Java 21 (Temurin) | build แพ็ค และรันเซิร์ฟเวอร์ทดสอบ |
| Python 3 | script สร้างเควส, รายชื่อมอด, self-check |
| curl, zip | ใช้ใน `scripts/build.sh` |
| [Prism Launcher](https://prismlauncher.org/) | เปิดเกมทดสอบฝั่ง client |

ถ้าไม่อยาก build ในเครื่อง **ไม่ต้องลงอะไรเลยก็ได้** แค่แก้ไฟล์แล้ว push ให้ GitHub Actions build ให้ (repo เป็น public ใช้ Actions ฟรี)

ตั้งค่า git ครั้งแรก (สำคัญ ดูข้อ 9 ประกอบ):

```bash
git config user.name  "ชื่อ GitHub ของคุณ"
git config user.email "<id>+<username>@users.noreply.github.com"   # อีเมล noreply ของ GitHub ไม่ใช่ Gmail
```

---

## 2. โครงสร้าง repo

| path | คืออะไร | แก้ด้วยมือได้ไหม |
|---|---|---|
| `mods.csv` | **แหล่งความจริงเดียว** ของรายชื่อมอด (source, project id, version/file id, side, group) | ✅ แก้ที่นี่ |
| `tools/mod_info.tsv` | ชื่อ ผู้สร้าง และคำอธิบายภาษาไทยของแต่ละมอด (ใช้สร้าง `docs/MODLIST.md`) | ✅ |
| `pack/pack.toml` | ชื่อแพ็ค, **เลขเวอร์ชัน**, เวอร์ชัน Minecraft/NeoForge | ✅ แก้แค่ `version` / `neoforge` |
| `pack/index.toml`, `pack/mods/*.pw.toml` | metadata ของ packwiz | ❌ script สร้าง (`sync-mods.sh` / `packwiz refresh`) |
| `pack/config/` | config ของมอดที่แพ็ค **ตั้งค่าทับ** (ไม่ต้องใส่ config ของทุกมอด ใส่เฉพาะไฟล์ที่เราแก้) | ✅ |
| `pack/defaultconfigs/` | config แบบ "ค่าเริ่มต้นของโลกใหม่" (NeoForge คัดลอกไปไว้ใน `serverconfig` ของแต่ละโลก) | ✅ |
| `pack/config/ftbquests/quests/` | เควส FTB Quests | ⚠️ สร้างจาก `tools/gen_quests.py` แก้ที่ script แทน |
| `pack/config/defaultoptions/keybindings.txt` | ปุ่มคีย์ลัดเริ่มต้น (แก้ปุ่มมอดชนกัน) ดู `docs/KEYBINDS.md` | ✅ |
| `pack/kubejs/server_scripts/` | KubeJS ฝั่งเซิร์ฟเวอร์: สูตรคราฟต์ข้ามมอด, เหรียญ, บอสเก่งขึ้นตามผู้เล่น, แก้บั๊กต่าง ๆ | ✅ (ยกเว้น `dragonfall_selfcheck.js` ที่ script สร้าง) |
| `pack/kubejs/client_scripts/` | KubeJS ฝั่ง client: HUD บนจอ (`dragonfall_hud.js`) | ✅ (ยกเว้น `dragonfall_acts.js` ที่ `gen_quests.py` สร้าง) |
| `pack/kubejs/data/` | ไฟล์ datapack ที่ทับข้อมูลของมอด (อาหารร้อน/เย็นของ Survive, tag, สูตร) | ✅ (อาหารสร้างจาก `tools/gen_food_temperature.py`) |
| `compat/handson-apothic/` | มอดเล็ก ๆ ที่เราเขียนเอง (Java) ให้ Apotheosis ใช้กับ Hands-On ได้ CI build แล้ววาง jar ลง `pack/mods/` ให้เอง | ✅ แก้ source แล้ว push |
| `server/` | `start.bat`, `start.sh`, `server.properties`, `user_jvm_args.txt` ที่ใส่ไปใน server zip | ✅ |
| `scripts/` | `sync-mods.sh`, `build.sh`, `smoke-test-server.sh`, `publish-pack.sh` | ✅ ระวัง |
| `tools/` | Python script สร้างไฟล์ต่าง ๆ (เควส, self-check, รายชื่อมอด, ฯลฯ) | ✅ |
| `ci/client-test.txt` | ตัวสั่งรันการทดสอบ client (ดูข้อ 6) | ✅ |
| `ci/keybinds-scan.tsv` | ผลสแกนปุ่มเริ่มต้นของทุกมอด | ❌ CI สร้าง |
| `docs/` | MODLIST (สร้างอัตโนมัติ), THEME, TESTING, KEYBINDS, BOSS_SCALING | ✅ (ยกเว้น MODLIST) |
| `.github/workflows/` | GitHub Actions | ✅ ระวัง |

**กฎทั่วไป:** ถ้าไฟล์ไหนบอกว่า "สร้างจาก script" ให้แก้ที่ script แล้วรันใหม่ อย่าแก้ไฟล์ผลลัพธ์ตรง ๆ เพราะครั้งหน้าจะโดนเขียนทับ

---

## 3. เพิ่ม / อัปเดต / ลบมอด

### เพิ่มมอดใหม่

1. หา id ของมอด
   - **Modrinth:** หน้ามอด → *Versions* → เลือกเวอร์ชันที่เป็น **NeoForge 1.21.1** → ใช้ project id และ version id (สตริง 8 ตัว เช่น `LNytGWDc`, `UjX6dr61`) ดูได้จาก URL หรือปุ่ม *Copy ID*
   - **CurseForge:** หน้ามอด → ด้านขวามี *Project ID* (ตัวเลข) → *Files* → เลือกไฟล์ → file id คือเลขท้าย URL
   - เลือก Modrinth ก่อนถ้ามีทั้งสองที่ (Prism ดาวน์โหลดจาก Modrinth ได้ตรง ๆ, ของ CurseForge บางตัวต้องฝังไฟล์ใน `-full.mrpack`)
2. เพิ่มบรรทัดใน `mods.csv`:
   ```
   source,slug,project_id,version_id,side,group,version
   modrinth,ชื่อ-slug,PROJECTID,VERSIONID,both,gameplay,1.2.3
   ```
   - `side`: `both` (ส่วนใหญ่), `client` (shader, minimap, UI, เสียง/อนิเมชัน ที่เซิร์ฟเวอร์ไม่ต้องมี), `server`
   - `group`: ใช้จัดหมวดใน MODLIST ดูค่าที่มีใน `tools/gen_modlist.py` (`core`, `bosses`, `combat`, `gameplay`, `library`, ...)
   - `version`: ไว้ให้คนอ่าน ไม่ได้ใช้ดาวน์โหลด แต่ใส่ให้ตรง
3. **ใส่ dependency ทุกตัวลง `mods.csv` ด้วย** (เช่น GeckoLib, Architectury, ไลบรารีของผู้สร้าง) เพราะ `sync-mods.sh` จะ **ลบ** `.pw.toml` ที่ไม่อยู่ใน csv ทิ้ง และต้องล็อกเวอร์ชัน dependency ให้เข้ากับมอดหลัก
4. เพิ่มบรรทัดใน `tools/mod_info.tsv` (slug, ชื่อ, ผู้สร้าง, คำอธิบายภาษาไทย) ไม่งั้น `gen_modlist.py` จะ error
5. รัน (หรือปล่อยให้ CI รัน):
   ```bash
   scripts/sync-mods.sh
   python3 tools/gen_modlist.py
   ```
6. เพิ่มเวอร์ชันใน `pack/pack.toml` แล้ว commit (ดูข้อ 5)

### อัปเดตมอด

แก้ `version_id` (และคอลัมน์ `version`) ใน `mods.csv` แล้วทำข้อ 5-6 เหมือนข้างบน
`sync-mods.sh` เห็นว่าเวอร์ชันไม่ตรงก็จะลบ metadata เก่าแล้วเพิ่มใหม่ให้เอง

> ⚠️ อย่าอัปเดตมอดหลายตัวพร้อมกันถ้าไม่จำเป็น ถ้า crash จะหาไม่เจอว่าตัวไหน
> มอดบางตัวต้องล็อกคู่กัน เช่น HazentouveLib ต้องตรงกับ Hazen 'n Stuff (ดู commit `v0.5.3`) อ่าน changelog ของมอดก่อนอัปเดต

### ลบมอด

ลบบรรทัดออกจาก `mods.csv` (และจาก `tools/mod_info.tsv`) แล้วรัน `scripts/sync-mods.sh` มันจะลบ `.pw.toml` ให้เอง
จากนั้น **ค้นใน repo** ว่ามีที่ไหนอ้างถึงมอดนั้นอยู่ไหม:

```bash
grep -rn "modid:" pack/kubejs pack/config tools/gen_quests.py tools/boss_guide.py
```

ถ้าเควสหรือสูตรยังอ้างถึงไอเท็มของมอดที่ลบไป การทดสอบเซิร์ฟเวอร์ใน CI จะล้ม (self-check เจอไอเท็มที่ไม่มีอยู่จริง) ซึ่งดีแล้ว แก้ให้ผ่านก่อน

---

## 4. แก้ config, KubeJS, เควส

### Config ของมอด

- เอาไฟล์ config ที่มอดสร้างจากเกมจริง (โฟลเดอร์ `config/` ของ instance ใน Prism) มาแก้ แล้ววางไว้ที่ path เดียวกันใต้ `pack/config/`
- ถ้าเป็น config ที่อยู่ใน `serverconfig` ของโลก ให้วางที่ `pack/defaultconfigs/` แทน (ใช้กับโลกที่สร้างใหม่เท่านั้น โลกเดิมบนเซิร์ฟเวอร์ต้องแก้ใน `world/serverconfig/` เอง)
- ใส่เฉพาะไฟล์ที่ **ต่างจากค่าเริ่มต้น** อย่าก๊อปทั้งโฟลเดอร์ config มา
- หลังเพิ่ม/ลบไฟล์ใน `pack/` ต้องรัน `cd pack && packwiz refresh` (ถ้าไม่รัน CI ก็รันให้และ commit กลับมาเป็น `chore: sync packwiz metadata ...`)

### KubeJS

- สูตรคราฟต์ข้ามมอด: `pack/kubejs/server_scripts/dragonfall_recipes.js` (แต่ละสูตรห่อด้วย try/catch ถ้าพังจะขึ้น `[Dragonfall] recipe "..." failed` ใน `logs/kubejs/server.log` แต่สูตรอื่นยังโหลด)
- ตั้งชื่อไฟล์ใหม่ขึ้นต้นด้วย `dragonfall_` และเขียน log ขึ้นต้นด้วย `[Dragonfall]` เพื่อให้ CI จับได้
- ทดสอบในเกมได้เร็ว ๆ ด้วย `/reload` (server scripts) หรือ `/kubejs reload client_scripts`
- ใช้ไอเท็ม/มอนสเตอร์ตัวใหม่ในสูตรแล้ว ให้รัน `python3 tools/gen_selfcheck.py` (`sync-mods.sh` กับ `build.sh` รันให้อยู่แล้ว)
- HUD ตั้งค่าได้ที่บล็อกด้านบนของ `pack/kubejs/client_scripts/dragonfall_hud.js`
- บอสเก่งขึ้นตามจำนวนผู้เล่น: `dragonfall_boss_scaling.js` อธิบายตัวเลขไว้ใน `docs/BOSS_SCALING.md`

### เควส (FTB Quests)

เควสทั้งหมด **สร้างจาก `tools/gen_quests.py`** (ข้อมูลบอสอยู่ใน `tools/boss_guide.py`)

```bash
python3 tools/gen_quests.py      # เขียนทับ pack/config/ftbquests/quests/ และ dragonfall_acts.js
python3 tools/gen_selfcheck.py   # ให้ self-check รู้จักไอเท็มในเควสใหม่
```

แก้ในเกมด้วย FTB Quests editor ได้ แต่ **ครั้งต่อไปที่มีคนรัน `gen_quests.py` สิ่งที่แก้ในเกมจะหาย**
ถ้าแก้ในเกม ให้ย้ายการแก้นั้นกลับไปใส่ใน `gen_quests.py` ด้วย

### ปุ่มคีย์ลัด

แก้ `pack/config/defaultoptions/keybindings.txt` แล้วอัปเดตตารางใน `docs/KEYBINDS.md`
ดูว่ามอดไหนใช้ปุ่มอะไรอยู่ได้จาก `ci/keybinds-scan.tsv`

---

## 5. เวอร์ชันและการปล่อย Release

### เลขเวอร์ชัน

อยู่ที่บรรทัด `version = "..."` ใน `pack/pack.toml` ที่เดียว ใช้แบบ `0.MINOR.PATCH`:

- **PATCH** (`0.10.8` → `0.10.9`): แก้บั๊ก เพิ่ม/อัปเดตมอดไม่กี่ตัว ปรับ config/สูตร/เควส
- **MINOR** (`0.10.x` → `0.11.0`): เปลี่ยนใหญ่ เช่น เปลี่ยนแนวเควส เพิ่มมอดชุดใหญ่ อัปเดต NeoForge

**ทุกการเปลี่ยนแปลงที่ผู้เล่นหรือเซิร์ฟเวอร์ต้องได้ ต้องเพิ่มเวอร์ชัน** เพราะ:
- Release บน GitHub ใช้ tag `v<version>` ถ้าไม่เพิ่ม จะเขียนทับไฟล์ใน Release เดิม
- ระบบส่งแพ็คให้เซิร์ฟเวอร์ (ข้อ 7) **ไม่ยอมส่งเวอร์ชันที่เก่ากว่าหรือเท่ากับที่ส่งไปแล้ว** ถ้าเลขเท่าเดิมแต่ไฟล์เปลี่ยน มันจะส่งทับให้ แต่ถ้าเลขต่ำกว่า จะไม่ส่ง

ข้อความ commit ใช้รูปแบบ `vX.Y.Z: ทำอะไร` (ดูตัวอย่างใน `git log`) แก้ต่อในเวอร์ชันเดิมก็เขียนเป็นข้อความปกติได้

### Branch และ PR

repo นี้ทำงานแบบนี้:

- งานแต่ละชิ้นทำใน branch ของตัวเอง (ของ Claude ชื่อ `claude/...`, ของคนให้ใช้ `dev/<เรื่อง>` เพราะ CI รันเฉพาะ `main`, `claude/**`, `dev/**`)
- แต่ละคนมี branch รวมงานของตัวเอง: **`dev/sacottish`** (Sacottish + Claude) และ **`dev/yermirr`** (yermirr + Codex) เปิด PR เข้า branch ของตัวเอง ไม่เข้า `main` ตรง ๆ
- **แค่ push ขึ้น branch ก็ build และปล่อย Release (แบบ pre-release) แล้ว** แต่ **เฉพาะ `main` เท่านั้นที่ส่งเข้าเซิร์ฟเวอร์จริง** เซิร์ฟเวอร์จึงเท่ากับ `main` เสมอ
- เมื่อทั้งสอง branch ยืนยันว่าเล่นได้แล้ว ค่อย merge เข้า `main`

**สถานะตอนเขียนคู่มือนี้ (9 ธ.ค. 2026):**

- `main` เป็น **v0.10.9** แล้ว (PR #10 รวม #4, #7, #6, #5, #2 เข้ามาครบ)
- ยังค้าง: #8 (เซิร์ฟเวอร์อัปเดตเอง กำลังทดสอบบนเซิร์ฟเวอร์จริง), #3 (draft: คลิกขวาโต๊ะเอนชานต์ยังเปิดหน้าจอ Apotheosis ไม่ใช่แบบ Hands-On), #1 (กันการ commit secret)

วิธีทำงานต่อจากนี้:

1. แตก branch ใหม่จาก `main` ทุกครั้ง: `git fetch origin && git checkout -b dev/ชื่องาน origin/main`
2. ทำงาน เพิ่มเวอร์ชัน push แล้วเปิด PR เข้า `main`
3. ถ้ามีคนทำงานพร้อมกัน อย่าแก้ `pack/pack.toml` ชนกัน (ตกลงกันว่าใครได้เลขไหน)
4. ตอนกด merge บน GitHub ให้เช็กว่าอีเมลของ merge commit เป็น noreply ไม่ใช่ Gmail (ดูข้อ 9)

---

## 6. CI (GitHub Actions)

repo เป็น public ใช้ Actions ได้ฟรี ไม่จำกัดนาที ดูผลได้ที่แท็บ **Actions** ของ repo

### Build modpack (`.github/workflows/build.yml`)

รันเมื่อ push ที่แก้ `mods.csv`, `pack/**`, `server/**`, `scripts/**` หรือ workflow (หรือกด *Run workflow* เอง) ทำตามลำดับ:

1. `scripts/sync-mods.sh` สร้าง metadata จาก `mods.csv` ถ้ามีอะไรเปลี่ยนจะ commit กลับมาเองเป็น `chore: sync packwiz metadata from mods.csv [skip ci]` (**จำไว้ว่าต้อง `git pull` ก่อน push รอบต่อไป**)
2. `scripts/build.sh all` สร้าง `.mrpack`, `-full.mrpack`, `-curseforge.zip`, `-server.zip`
3. **ทดสอบเซิร์ฟเวอร์** (`scripts/smoke-test-server.sh`): บูตเซิร์ฟเวอร์จริง รอจนขึ้น Done ให้โลกเดินสักพัก แล้วสแกน log หา crash, mixin error, dependency ขาด, สูตร KubeJS พัง และไอเท็ม/มอนสเตอร์ที่เควสหรือสูตรอ้างถึงแต่ไม่มีจริง ถ้าเจอ **build ล้มและไม่ปล่อยอะไรออกไป**
4. ส่งแพ็คไป repo mirror ให้เซิร์ฟเวอร์อัปเดตเอง (ข้อ 7)
5. สร้าง/อัปเดต GitHub Release `v<version>` (pre-release) แนบไฟล์ทั้งหมด

ถ้าล้ม: เปิด run นั้นดูขั้นที่แดง แล้วโหลด artifact `server-smoke-test-logs` มาดู `latest.log` / crash report

### Client smoke test (`.github/workflows/client-test.yml`)

บูตตัวเกมฝั่ง client จริงแบบไม่มีจอ (HeadlessMC) พร้อมมอด client ทุกตัว เข้าโลก แล้วเช็กว่าไม่ crash และ script ของแพ็ค (HUD, patrol ของ Recruits, เผ่าแวมไพร์ → Vampirism) ทำงาน

- **ไม่ได้รันทุก push** ต้องสั่งรันเอง 2 วิธี:
  - เพิ่มบรรทัดท้ายไฟล์ `ci/client-test.txt` (เช่น `v0.11.0 เพิ่มมอด X`) แล้ว push หรือ
  - กด *Run workflow* ในแท็บ Actions
- **บรรทัดแรก** ของ `ci/client-test.txt` คือรายชื่อมอดที่จะ **ตัดออก** ตอนทดสอบ (ชื่อไฟล์ `.pw.toml` ไม่ต้องมีนามสกุล คั่นด้วยเว้นวรรค) ใช้หาว่ามอดตัวไหนทำเกม crash ปกติ **เว้นบรรทัดแรกให้ว่าง** (= ทดสอบทั้งแพ็ค) แล้วเพิ่มบันทึกต่อท้ายไฟล์
- ใช้เวลานาน (ถึง ~75 นาที) log อยู่ใน artifact `client-test-logs`
- ควรรันทุกครั้งที่เพิ่ม/อัปเดตมอดฝั่ง client หรือแก้ `client_scripts/`

### อื่น ๆ

- **Build Hands-On Apothic compat** (`compat-build.yml`): แก้ `compat/handson-apothic/` แล้ว CI build jar ใส่ `pack/mods/` ให้เอง
- **Scan default key bindings** (`keybind-scan.yml`): รันเมื่อแก้ `tools/keybind_scan.py` หรือสั่งเอง ผลไปอยู่ที่ `ci/keybinds-scan.tsv`

---

## 7. เซิร์ฟเวอร์อัปเดตตัวเองยังไง

```
push ─► Build modpack ─► ทดสอบเซิร์ฟเวอร์ผ่าน ─► scripts/publish-pack.sh
                                                    │ (ใช้ secret PACK_MIRROR_TOKEN)
                                                    ▼
                         repo BaleSacottishDev/TheEmpiresServerMod (public) เก็บ pack/ ล่าสุด
                                                    ▲
                     start.bat / start.sh ของเซิร์ฟเวอร์ อ่าน pack.toml จากที่นี่ทุกครั้งที่เปิด
```

- `scripts/publish-pack.sh` ก๊อปโฟลเดอร์ `pack/` ไปไว้ที่ repo **TheEmpiresServerMod** (ห้ามแก้ repo นั้นด้วยมือ CI เขียนทับทุกครั้ง)
- ส่งเฉพาะตอนที่ **ทดสอบเซิร์ฟเวอร์ผ่าน** และเวอร์ชัน **ไม่ต่ำกว่า** ที่ส่งไปแล้ว (build จาก branch เก่าจะไม่ทับของใหม่)
- ต้องมี secret ชื่อ `PACK_MIRROR_TOKEN` (หรือชื่อเก่า `ONITENSEI`) ใน *Settings → Secrets and variables → Actions* ของ repo นี้
  เป็น fine-grained token ที่มีสิทธิ์ **Contents: Read and write** เฉพาะ repo TheEmpiresServerMod ถ้าไม่มี secret ขั้นนี้จะถูกข้ามเงียบ ๆ
  ถ้า token หมดอายุ CI จะขึ้น error ว่า token อ่าน/push ไม่ได้ ให้สร้าง token ใหม่แล้วอัปเดต secret
- เปลี่ยน repo ปลายทางได้ด้วย Actions variable `PACK_MIRROR_REPO` / `PACK_MIRROR_BRANCH`

ฝั่งเซิร์ฟเวอร์ (`server/start.bat`, `server/start.sh`, อธิบายใน `server/README-SERVER.md`):

1. อ่าน URL จาก `pack-url.txt` (`build.sh` ใส่ให้ใน server zip)
2. โหลด `pack.toml` มาเทียบกับที่ติดตั้งอยู่ ถ้าไม่เปลี่ยนก็เปิดเซิร์ฟเวอร์เลย
3. ถ้ามีเวอร์ชันใหม่: **สำรองโลก** ไว้ใน `backups/` (เก็บ 3 ชุดล่าสุด) → ติดตั้ง NeoForge ใหม่ถ้าแพ็คเปลี่ยนเวอร์ชัน → packwiz-installer โหลดเฉพาะไฟล์ที่เปลี่ยนและลบมอดที่ออกจากแพ็ค
4. เปิดเซิร์ฟเวอร์

เจ้าของเซิร์ฟเวอร์แค่พิมพ์ `stop` แล้วเปิด `start.bat` ใหม่ ไม่ต้องโหลด zip ใหม่
ปิดการอัปเดตได้โดยลบ `pack-url.txt` หรือตั้ง `NO_UPDATE=1`
`world`, `server.properties`, ops, whitelist ไม่ถูกแตะ (แต่ config ใน `world/serverconfig/` ของโลกเดิมก็ไม่ถูกอัปเดตด้วย)

> ถ้าการเปลี่ยนแปลงทำให้โลกเดิมเสีย (เช่น ลบมอดที่มีบล็อกวางอยู่ในโลก) ให้แจ้งเจ้าของเซิร์ฟเวอร์ก่อน push เพราะเซิร์ฟเวอร์จะอัปเดตเองทันทีที่เปิดใหม่

---

## 8. ผู้เล่นติดตั้งแพ็คยังไง

ไฟล์ทั้งหมดอยู่ในหน้า **Releases** ของ repo (ด้านขวาของหน้า repo)

**แนะนำ: Prism Launcher + ไฟล์ `.mrpack`**

1. ลง [Prism Launcher](https://prismlauncher.org/) (ฟรี) และเพิ่มบัญชี Microsoft
2. *Add Instance → Import* → เลือก `Onitensei-Empires-<ver>.mrpack` (Prism โหลดมอดเอง)
   ถ้าบางมอดโหลดไม่ได้ ใช้ `-full.mrpack` แทน (ฝังไฟล์ของ CurseForge มาด้วย)
3. *Edit → Settings → Java*: ตั้ง Java 21, Memory min 4096 MB / max 8192 MB
4. เปิดเกม ครั้งแรกช้า 2-5 นาทีเป็นเรื่องปกติ

ทางเลือก: แอป CurseForge ใช้ `-curseforge.zip` (Create Custom Profile → Import)

> ❌ **TLauncher ใช้ไม่ได้:** import ไฟล์ CurseForge zip ไม่ถูกต้อง (มอดไม่ครบ/เวอร์ชันผิด) อย่าแนะนำให้ผู้เล่นใช้
> และ TLauncher ไม่ใช่ launcher ที่ปลอดภัย ใช้ Prism ดีที่สุด

อัปเดตแพ็คฝั่งผู้เล่น: import `.mrpack` เวอร์ชันใหม่เป็น instance ใหม่ หรือใน Prism คลิกขวา instance → *Edit → Version / Modpack → Update* เลือกไฟล์ใหม่
เวอร์ชันของผู้เล่นต้องตรงกับเซิร์ฟเวอร์ ไม่งั้นจะเข้าไม่ได้ (mod mismatch)

วิธีทดสอบในเกมแบบละเอียดอยู่ใน [docs/TESTING.md](docs/TESTING.md)

---

## 9. กฎความปลอดภัย (สำคัญ)

1. **ห้าม commit token, password, API key ใด ๆ เด็ดขาด** repo นี้เป็น public ทุกคนเห็นได้ และอยู่ใน history ตลอดไปแม้จะลบทีหลัง
   - token ใส่ใน GitHub Actions secrets เท่านั้น (*Settings → Secrets and variables → Actions*)
   - รหัส rcon หรือรหัสอื่น ๆ ของเซิร์ฟเวอร์ ตั้งบนเครื่องเซิร์ฟเวอร์เอง ห้ามใส่ใน `server/server.properties` ของ repo
   - ไม่ commit ไฟล์ที่เซิร์ฟเวอร์สร้างตอนรัน: `ops.json`, `whitelist.json`, `usercache.json`, `world/`, `logs/`
   - ถ้าเผลอ commit secret ไปแล้ว: **ยกเลิก (revoke) token นั้นทันที** แล้วสร้างใหม่ การลบไฟล์ออกจาก repo ไม่พอ
2. **ห้ามมีอีเมลส่วนตัว (Gmail ฯลฯ) ใน commit** ตั้ง `git config user.email` เป็นอีเมล noreply ของ GitHub
   (*GitHub → Settings → Emails* → ติ๊ก *Keep my email addresses private* แล้วก๊อปอีเมล `...@users.noreply.github.com` มาใช้
   และติ๊ก *Block command line pushes that expose my email* ด้วย)
   เช็กก่อน push: `git log --format='%an <%ae>' origin/main..HEAD`
3. เมื่อ PR #1 merge แล้ว ให้เปิดตัวกัน secret ในเครื่องครั้งเดียวต่อ clone:
   ```bash
   git config core.hooksPath tools/hooks
   ```
   มันจะบล็อก commit ที่มีหน้าตาเหมือน token/password
4. ไม่ใส่ไฟล์ jar ของมอดคนอื่นลง repo (ยกเว้นมอดที่เราเขียนเองใน `compat/`) ให้ packwiz ดาวน์โหลดจาก Modrinth/CurseForge เพื่อเคารพลิขสิทธิ์ผู้สร้าง

---

## 10. เช็กลิสต์ก่อน push

- [ ] `git pull` แล้ว (CI อาจ commit metadata กลับมาที่ branch)
- [ ] แก้ `mods.csv` แล้ว → ใส่ dependency ครบ, ใส่ `tools/mod_info.tsv`, รัน `python3 tools/gen_modlist.py`
- [ ] แก้เควส → แก้ที่ `tools/gen_quests.py` แล้วรันใหม่
- [ ] เพิ่มเวอร์ชันใน `pack/pack.toml`
- [ ] แตะมอดฝั่ง client หรือ `client_scripts/` → เพิ่มบรรทัดใน `ci/client-test.txt` เพื่อรันการทดสอบ client
- [ ] ไม่มี token/password/อีเมลส่วนตัวใน diff (`git diff --cached`)
- [ ] หลัง push ดูแท็บ Actions ว่า **Build modpack** เขียว ถ้าแดงแก้ก่อน (เซิร์ฟเวอร์จะไม่ได้เวอร์ชันนี้จนกว่าจะผ่าน)
- [ ] ถ้าเปลี่ยนอะไรที่กระทบโลกเดิม แจ้งเจ้าของเซิร์ฟเวอร์

## 11. ปัญหาที่เจอบ่อย

| อาการ | สาเหตุ / วิธีแก้ |
|---|---|
| push ไม่ขึ้น บอก rejected | CI commit metadata กลับมาที่ branch ให้ `git pull --rebase` แล้ว push ใหม่ |
| มอดที่เพิ่งเพิ่มหายไปหลัง sync | ลืมใส่ใน `mods.csv` (หรือเป็น dependency ที่ไม่ได้ล็อก) `sync-mods.sh` ลบทุกอย่างที่ไม่อยู่ใน csv |
| `gen_modlist.py` error `mod_info.tsv is missing` | เพิ่มบรรทัดของมอดใหม่ใน `tools/mod_info.tsv` |
| smoke test ขึ้น `[Dragonfall] missing ...` | เควสหรือสูตรอ้างถึง id ที่ไม่มีจริง (พิมพ์ผิด หรือมอดเปลี่ยนชื่อไอเท็ม) กด F3+H ในเกมดู id จริง |
| เซิร์ฟเวอร์ไม่อัปเดต | build ล้ม / ลืมเพิ่มเวอร์ชัน / secret `PACK_MIRROR_TOKEN` หมดอายุ / ไม่มี `pack-url.txt` ในโฟลเดอร์เซิร์ฟเวอร์ |
| client crash แต่เซิร์ฟเวอร์ผ่าน | ใช้บรรทัดแรกของ `ci/client-test.txt` ตัดมอดออกทีละกลุ่มเพื่อหาตัวต้นเหตุ |
| ผู้เล่นเข้าเซิร์ฟเวอร์ไม่ได้ (mod mismatch) | เวอร์ชันแพ็คของผู้เล่นไม่ตรงกับเซิร์ฟเวอร์ ให้ import `.mrpack` เวอร์ชันเดียวกับเซิร์ฟเวอร์ |
