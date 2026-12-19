# PLAN-20261219-07 — แก้ Soul Elytra ในช่อง Elytra Slot (error ทุกครั้งที่บูสต์)

สถานะ: draft (รออนุมัติจาก Sacottish)
เจ้าของ: เธรด "ตรวจสอบและเพิ่มมอดในแพ็ก" (Claude), ทำบน dev/sacottish

## ปัญหา (จาก log ผู้เล่น kingdoms.62)
- ทุกครั้งที่กดบูสต์ Soul Elytra (Deeper and Darker) ตอนใส่ไว้ในช่อง Elytra Slot เซิร์ฟเวอร์จะ error
  `NoSuchFieldError: DeeperDarkerConfig does not have member field 'int soulElytraCooldown'`
  ที่ `elytraslot ... SoulElytraBoostPayload.handle` (136 stack trace ใน 15 นาที, 220 ในรอบก่อน) และบูสต์ไม่ทำงาน
- สาเหตุ: Elytra Slot 9.0.2 (ล่าสุด, ต.ค. 2024) build กับ Deeper and Darker รุ่นเก่าที่มี `static int soulElytraCooldown`. Deeper and Darker 1.4.x (ที่เราใช้ และ Deeper and Darker Spellbooks ต้องใช้) เปลี่ยนเป็น `ModConfigSpec.IntValue` ทั้งสองมอดไม่มีรุ่นใหม่กว่านี้
- ใส่ Soul Elytra ในช่องเกราะอกยังบูสต์ได้ปกติ

## เรื่องกระตุก (Can't keep up)
- 20 ครั้ง ช่วง 2-12 วินาที. ครั้งใหญ่สุด (11.9 s, 4.6 s) เกิดตอน Dragonfall Kingdoms สร้างเมือง (เตรียมพื้น 211-234 chunk, spawn lord) เป็นงานของเธรด NPC Kingdoms
- stack trace ของ Elytra ไม่ใช่ต้นเหตุหลัก แต่ตัดทิ้งได้ด้วยแผนนี้
- log spam อื่นที่เจอ: Alex's Mobs 3,038 บรรทัด (warn ตอนโหลด), The Abyss `[RingFinisher]` 120 บรรทัด (ทุกครั้งที่ม็อบตาย) ไม่ทำให้ช้าอย่างมีนัย

## ทางเลือก
- **A (แนะนำ):** สร้างมอดแก้บั๊กเล็ก ๆ ของแพ็ก `compat/dragonfall-fixes` (NeoForge, side both) มี mixin 1 ตัว `@Redirect` จุดที่ `SoulElytraBoostPayload` อ่าน `DeeperDarkerConfig.soulElytraCooldown` ให้ไปอ่าน `DeeperDarkerConfig.<spec>.soulElytraCooldown.get()` แทน (mixin ตั้ง `required: false` ถ้าไม่มีสองมอดนี้ก็ไม่ทำอะไร). CI build jar เข้า `pack/mods/` เหมือน character-dice. ต่อไปใช้มอดนี้เป็นที่รวม fix เล็ก ๆ ได้
- **B:** ไม่แก้ เขียนในคู่มือว่าให้ใส่ Soul Elytra ที่ช่องอก
- (ตัดทิ้ง) ลด Deeper and Darker เป็น 1.3.4 → Spellbooks ต้องใช้ 1.4

## สิ่งที่จะทำ (A)
1. `compat/dragonfall-fixes/` (gradle, NeoForge 21.1.268, mixin) + workflow build เหมือน character-dice ใน `build.yml`
2. compileOnly elytraslot 9.0.2 + deeperdarker 1.4.1 (จาก Modrinth maven)
3. bump เวอร์ชันถัดไป (ขอเลขจากเธรด NPC Kingdoms ก่อน), agent_check, push dev/sacottish, CI server + client

## ทดสอบในเกม
- ใส่ Soul Elytra ในช่อง Elytra Slot บินแล้วกดบูสต์ → พุ่งไปข้างหน้า, มี cooldown, `latest.log` ไม่มี `SoulElytraBoostPayload`
