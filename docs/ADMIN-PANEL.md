# Admin panel (แผงควบคุมเซิร์ฟเวอร์ผ่านเว็บ)

เราใช้ **[MCSManager](https://github.com/MCSManager/MCSManager)** เป็นแผงควบคุมผ่านเว็บเบราว์เซอร์
ฟรี โอเพนซอร์ส ยังอัปเดตอยู่ (v10.21 ต.ค. 2026) มีหน้าเว็บภาษาไทย และใช้ได้ทั้ง Windows และ Linux

ทำอะไรได้บ้าง
- เปิด / ปิด / รีสตาร์ทเซิร์ฟเวอร์ด้วยปุ่มเดียว
- คอนโซล: พิมพ์คำสั่งทุกอย่างได้เหมือนเป็น OP (ไม่ต้องใส่ `/`)
- ตั้งเวลาอัตโนมัติ เช่น รีสตาร์ททุกตี 5 หรือประกาศเตือนก่อนรีสตาร์ท
- จัดการไฟล์ (แก้ `server.properties`, `eula.txt`, ดาวน์โหลดโฟลเดอร์ world)
- ดู CPU / RAM / ผู้เล่นออนไลน์

## ติดตั้ง (Windows)

1. ติดตั้ง Java 21 (เช่น [Temurin 21](https://adoptium.net/temurin/releases/?version=21))
2. แตกไฟล์ `Dragonfall-Kingdom-<เวอร์ชัน>-server.zip` ไว้ในโฟลเดอร์ เช่น `D:\mc\dragonfall`
3. ดาวน์โหลด MCSManager: https://download.mcsmanager.com/mcsmanager_windows_release.zip
   แตกไฟล์แล้วดับเบิลคลิก `start.bat` (หน้าต่างดำต้องเปิดค้างไว้)
4. เปิดเบราว์เซอร์ไปที่ http://localhost:23333 สร้างบัญชีแอดมิน ตั้งรหัสผ่านให้ยาก
   ถ้าหน้าเว็บเป็นภาษาอังกฤษ เปลี่ยนเป็นภาษาไทยได้ที่เมนูตั้งค่า (Settings → Language)
5. สร้างอินสแตนซ์ใหม่ เลือก **Minecraft Java** แบบ **ใช้ไฟล์ที่มีอยู่ในเครื่อง** (หรืออัปโหลด server.zip ก็ได้) แล้วกรอก
   - โฟลเดอร์ทำงาน: `D:\mc\dragonfall`
   - คำสั่งเปิด: `panel-start.bat`
   - คำสั่งปิด: `stop`
   - การเข้ารหัสตัวอักษร (encoding): `UTF-8`
6. เปิดไฟล์ `eula.txt` ในตัวจัดการไฟล์ของแผง อ่าน https://aka.ms/MinecraftEULA แล้วแก้เป็น `eula=true`
7. กด **เริ่ม** รอจนคอนโซลขึ้น `Done (...)!` ก็เข้าเล่นได้

## ติดตั้ง (Linux)

```bash
sudo su -c "wget -qO- https://script.mcsmanager.com/setup.sh | bash"
```
แล้วทำตามข้อ 4-7 ด้านบน โดยใช้คำสั่งเปิด `bash panel-start.sh`

> ทำไมต้อง `panel-start` แทน `start.bat`: `start.bat` มี `pause` ค้างรอปุ่มกดตอนปิด ทำให้แผงสั่งปิด/รีสตาร์ทไม่ได้
> `panel-start` รัน NeoForge ตรง ๆ ด้วย java และ CI ทดสอบตัวนี้ทุกครั้งที่ build (บูตเซิร์ฟ แล้วสั่ง `stop` ทางคอนโซล)

## ตั้งเวลาอัตโนมัติที่แนะนำ (เมนู "งานตามกำหนดเวลา" ของอินสแตนซ์)

| เวลา | คำสั่ง |
|---|---|
| 04:55 ทุกวัน | `say เซิร์ฟเวอร์จะรีสตาร์ทใน 5 นาที` |
| 05:00 ทุกวัน | รีสตาร์ท (เลือกการกระทำแบบ restart) |

สำรองโลก: มอด Simple Backups ในแพ็คสำรองโฟลเดอร์ world ให้อัตโนมัติอยู่แล้ว (ไฟล์อยู่ในโฟลเดอร์ `simplebackups`)
สั่งสำรองทันทีได้ด้วยคำสั่ง `backup start`

## คำสั่งที่ใช้บ่อยในคอนโซล

| อยากทำ | คำสั่ง |
|---|---|
| ให้ฝนหยุด / ฝนตก / พายุ | `weather clear` / `weather rain` / `weather thunder` |
| เปลี่ยนเวลาเป็นกลางวัน / กลางคืน | `time set day` / `time set night` |
| ให้ผู้เล่นเป็นแอดมิน / ถอด | `op ชื่อ` / `deop ชื่อ` |
| เตะ / แบน / ปลดแบน | `kick ชื่อ เหตุผล` / `ban ชื่อ เหตุผล` / `pardon ชื่อ` |
| เปิดระบบ whitelist / เพิ่มคน | `whitelist on` / `whitelist add ชื่อ` |
| เปลี่ยนโหมดเล่น | `gamemode creative ชื่อ` / `gamemode survival ชื่อ` |
| วาร์ปผู้เล่นไปหาอีกคน | `tp ชื่อ1 ชื่อ2` |
| ตายแล้วไม่ดรอปของ | `gamerule keepInventory true` |
| ปิดมอนสเตอร์พังบ้าน (creeper ฯลฯ) | `gamerule mobGriefing false` |
| เปลี่ยนความยาก | `difficulty easy` / `normal` / `hard` |
| ดูว่าเซิร์ฟแลคไหม (TPS ควรได้ 20) | `spark tps` |
| หาว่าอะไรทำให้แลค | `spark profiler start` แล้วรอ 2-3 นาที `spark profiler stop` (ได้ลิงก์รายงาน) |
| ประกาศถึงทุกคน | `say ข้อความ` |

## ความปลอดภัย

- อย่าเปิดพอร์ต 23333 / 24444 ออกอินเทอร์เน็ต ถ้าอยากคุมจากมือถือนอกบ้าน ใช้ [Tailscale](https://tailscale.com/) (ฟรี) แล้วเข้า `http://<ไอพี tailscale ของเครื่อง>:23333`
- เปิดออกอินเทอร์เน็ตแค่พอร์ตเกม 25565/TCP เท่านั้น
