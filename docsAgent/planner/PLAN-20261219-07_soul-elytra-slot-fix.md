# PLAN-20261219-07 — แก้ Soul Elytra ในช่อง Elytra Slot (error ทุกครั้งที่บูสต์)

สถานะ: testing (kingdoms.64, CI ผ่าน, รอทดสอบในเกม)
เจ้าของ: เธรด "ตรวจสอบและเพิ่มมอดในแพ็ก" (Claude), ทำบน dev/sacottish

## ปัญหา (จาก log ผู้เล่น kingdoms.62)
- ทุกครั้งที่กดบูสต์ Soul Elytra (Deeper and Darker) ตอนใส่ไว้ในช่อง Elytra Slot เซิร์ฟเวอร์จะ error
  `NoSuchFieldError: DeeperDarkerConfig does not have member field 'int soulElytraCooldown'`
  ที่ `elytraslot ... SoulElytraBoostPayload.handle` (136 stack trace ใน 15 นาที, 220 ในรอบก่อน) และบูสต์ไม่ทำงาน
- สาเหตุ: Elytra Slot 9.0.2 (ล่าสุด, ต.ค. 2024) build กับ Deeper and Darker รุ่นเก่าที่มี `static int soulElytraCooldown`. Deeper and Darker 1.4.x (ที่เราใช้ และ Deeper and Darker Spellbooks ต้องใช้) เปลี่ยนเป็น `ModConfigSpec.IntValue` ทั้งสองมอดไม่มีรุ่นใหม่กว่านี้
- ใส่ Soul Elytra ในช่องเกราะอกยังบูสต์ได้ปกติ

## เรื่องกระตุก (Can't keep up)
- 20 ครั้ง ช่วง 2-12 วินาที. ครั้ง 11.9 s คือตอนผู้เล่น teleport ไปเมืองที่ยังไม่ได้สร้าง chunk ราว 900 บล็อก (โลกต้องสร้าง chunk ใหม่ทั้งระยะมองเห็น) ส่วน 4.6 s ตอนเตรียมพื้นเมือง night_dynasty เธรด NPC Kingdoms รับไปตรวจ
- stack trace ของ Elytra ไม่ใช่ต้นเหตุหลัก แต่ตัดทิ้งได้ด้วยแผนนี้
- log spam อื่นที่เจอ: Alex's Mobs 3,038 บรรทัด (warn ตอนโหลด), The Abyss `[RingFinisher]` 120 บรรทัด (ทุกครั้งที่ม็อบตาย) ไม่ทำให้ช้าอย่างมีนัย

## ทางเลือก
- **A (แนะนำ):** สร้างมอดแก้บั๊กเล็ก ๆ ของแพ็ก `compat/dragonfall-fixes` (NeoForge, side both) มี mixin 1 ตัว `@Redirect` จุดที่ `SoulElytraBoostPayload` อ่าน `DeeperDarkerConfig.soulElytraCooldown` ให้ไปอ่าน `DeeperDarkerConfig.<spec>.soulElytraCooldown.get()` แทน (mixin ตั้ง `required: false` ถ้าไม่มีสองมอดนี้ก็ไม่ทำอะไร). CI build jar เข้า `pack/mods/` เหมือน character-dice. ต่อไปใช้มอดนี้เป็นที่รวม fix เล็ก ๆ ได้
- **B:** ไม่แก้ เขียนในคู่มือว่าให้ใส่ Soul Elytra ที่ช่องอก
- (ตัดทิ้ง) ลด Deeper and Darker เป็น 1.3.4 → Spellbooks ต้องใช้ 1.4

## สิ่งที่จะทำ (A)
1. `compat/dragonfall-fixes/` (gradle, NeoForge 21.1.268, mixin) + workflow build เหมือน character-dice ใน `build.yml`
2. compileOnly elytraslot 9.0.2 + deeperdarker 1.4.1 (จาก Modrinth maven)
3. bump เป็น `0.14.0-kingdoms.64` (เธรด NPC Kingdoms จองให้), agent_check, push dev/sacottish, CI server + client

## ทดสอบในเกม
- ใส่ Soul Elytra ในช่อง Elytra Slot บินแล้วกดบูสต์ → พุ่งไปข้างหน้า, มี cooldown, `latest.log` ไม่มี `SoulElytraBoostPayload`

## build log
- kingdoms.64: `compat/dragonfall-fixes` 1.0.0 (mixin 2 ตัว: SoulElytraBoostPayload.lambda$handle$0 และ DeeperDarkerPlugin.tick, @Redirect GETSTATIC soulElytraCooldown → DeeperDarkerConfig.CONFIG.soulElytraCooldown.get(); mixin plugin ใช้เฉพาะเมื่อมีทั้ง elytraslot และ deeperdarker). build.yml build jar เข้า pack/mods. build ในเครื่องผ่าน ทดสอบ runtime ได้ใน CI/ในเกมเท่านั้น
- CI kingdoms.64: client smoke ผ่าน (โหลด Dragonfall Fixes 1.0.0, ไม่มี mixin error), server build ของ branch claude/project-thread-71k8qv ที่ SHA เดียวกันผ่าน; build บน dev ล้มแค่ตอน push metadata ชนกับ commit ของเธรดอื่น. mixin ทำงานตอนคลาส Elytra Slot ถูกโหลด (ตอนบูสต์) จึงต้องยืนยันในเกม
