# PLAN-20261214-02 — งานต่อหลังแก้บั๊ก: เสบียงทหาร, คลังเสบียง, กล่องเก็บของ, เกราะ

สถานะ: draft (ทำหลัง PLAN-20261214-01 merge เข้า dev/sacottish)
วันที่: 2026-12-14
ผู้ขอ: Sacottish (ไอเดีย I1-I4 ที่เก็บไว้ใน PLAN-20261213-04 วันที่ 2026-12-13)
เวอร์ชันเป้าหมาย: 0.14.0-kingdoms.34 ขึ้นไป (แบ่งเป็นรอบตามหัวข้อ)

## เป้าหมาย

ทำต่อจากที่คุยไว้: ทหาร Recruits ได้อาหารเองจากเมือง, ผู้เล่นส่งอาหารเข้าคลังเมืองด้วย Create ได้, เพิ่มมอดกล่องเก็บของ, เพิ่มเกราะ/อาวุธจาก Epic Knights: Addon

## Tasks

รอบ A: เสบียงทหาร + คลังเสบียง (addon)
- [ ] A1: ทหาร Recruits ในดินแดนเมืองที่ตระกูลปกครอง ได้อาหารจากคลังอาหารของเมือง (State.food) ทุก N นาที (hunger กลับเต็ม, ตั้งค่าได้ใน config); นอกดินแดนกินจากช่องตัวเองตามปกติ; เมืองที่อาหารหมดไม่ป้อน
  - ข้อมูล Recruits 1.21.1: hunger 0-100 ลดเรื่อยๆ, กินเมื่อ <50 (<70 ถ้าเจ็บ), ฟื้นเลือดเมื่อ >=70, morale ขึ้นเมื่ออิ่มและเลือด >85%, morale ต่ำติด weakness/slowness
- [ ] A2: บล็อก "คลังเสบียง" (supply depot): วางในดินแดนเมืองที่ตระกูลปกครอง, รับอาหารทุกชนิด แปลงค่า nutrition เป็นอาหารเมือง, มี item handler ให้ Create funnel / chute / รถไฟ (ผ่านสถานี) ใส่ของเข้าอัตโนมัติ, สูตรคราฟต์
- [ ] A3: หน้าจอบริหาร: แสดงอาหารเข้า/ออกต่อวัน และจำนวนทหารที่เมืองเลี้ยง
- [ ] A4: เช็กว่า Create ส่งของเข้าโกดังอาณานิคม MineColonies ได้โดยตรงไหม (ถ้าได้ เขียนวิธีในคู่มือ ไม่ต้องทำบล็อกเพิ่ม)
- [ ] A5: ทดสอบเซิร์ฟในเครื่อง, bump, CI, test script

รอบ B: มอดเพิ่ม (mods.csv)
- [ ] B1: Epic Knights: Addon (Modrinth `epic-knights-addon`, 2.5 version `ZLkRGFj6`, NeoForge 1.21.1, ต้องการ Epic Knights ที่มีอยู่แล้ว 10.17) + แถว `tools/mod_info.tsv`
- [ ] B2: จัดกลุ่มเกราะเบา/กลาง/หนักในคู่มือผู้เล่น (Epic Knights เดิม: เบา = gambeson, chainmail, rusted chainmail, เสื้อ brigandine + หมวก norman/shishak/kettlehat/barbute; หนัก = knight, gothic, kastenbrust, jousting, maximilian, ceremonial, XIV century) และแกะค่าป้องกันของ Addon ก่อนจัด
- [ ] B3: มอดกล่องเก็บของ: ใช้แผน Sophisticated Storage + Create Integration ที่อีก thread เขียนไว้ (พักไว้) หรือมอดที่ผู้ใช้เลือกจาก Ascendra (รอผู้ใช้ส่งชื่อ/รูป)
- [ ] B4: generators (`gen_modlist.py`, `gen_selfcheck.py`), bump, `ci/client-test.txt` (มอดฝั่ง client), agent_check, CI

ไม่ทำ: เผ่าเอลฟ์ (ผู้ใช้ตัดออก 2026-12-13)

## ไฟล์ที่จะแตะ

- รอบ A: `compat/dragonfall-kingdoms/**` (บล็อก, recipe, lang, config, หน้าจอ), `docs/KINGDOMS.md`
- รอบ B: `mods.csv`, `tools/mod_info.tsv`, `docs/MODLIST.md` (generated), `pack/kubejs/...` ถ้ามีสูตรต้องปรับ
- `pack/pack.toml`, `ci/client-test.txt`, `docsAgent/`

## กระทบโลก/เซิร์ฟเวอร์เดิม

- รอบ A: บล็อกใหม่ของ addon ถ้าภายหลังเอาออก บล็อกที่วางไว้จะหาย
- รอบ B: เพิ่มมอด (ไม่ลบ) ผู้เล่นทุกคนต้องอัปเดตแพ็ก; มอดกล่องเก็บของ ถ้าเอาออกภายหลังของข้างในหาย

## ความเสี่ยง

- R1: Recruits อาจเปลี่ยน API ของ hunger ในเวอร์ชันถัดไป (ใช้ reflection/ชื่อเมธอดจาก jar ที่ล็อกไว้)
- R2: Epic Knights: Addon ยังไม่ได้ทดสอบร่วมกับ Better Combat compat ที่มีอยู่

## คำถาม Q

- Q1: รอบ A ทหารที่ได้อาหาร: เฉพาะทหารที่ผู้เล่นจ้าง หรือรวมทหาร NPC ของเมืองด้วย
- Q2: คลังเสบียงแปลงอาหารเป็นค่าอาหารเมืองอัตราเท่าไร (แนะนำ 1 nutrition = 1 หน่วย)
- Q3: มอดกล่องเก็บของ: ใช้ Sophisticated Storage ตามแผนเดิม หรือรอชื่อมอดจาก Ascendra
- Q4: ทำรอบ A หรือรอบ B ก่อน

## บันทึก build (จะเพิ่มตอน /build)
