# PLAN-20261211-06 — Higher client FPS inside kingdom towns

สถานะ: done
วันที่: 2026-12-11
ผู้ขอ: Sacottish ("เรา optimize ได้มั้ย โฟกัสไปที่เรื่องนั้น")
Branch: claude/project-thread-517jou (never main unless the user orders it)
เวอร์ชันเป้าหมาย: test build `0.14.0-kingdoms.6` (pre-release only)

## เป้าหมาย

A friend's client (Xeon E5-2640, GTX 1060) gets ~50 FPS outside towns and 17-20 FPS inside a kingdom town. Spark client profile (spark.lucko.me/tynYMEZl92, 60 s in town) of the render thread:

| Part | Share of frame time |
|---|---|
| HUD (Gui.render) | 30.7% |
| of which Recruits ClaimOverlayManager | 9.2% |
| of which ImmediatelyFast per-layer batch flush (mostly the same overlay text) | 13.6% |
| Client entity ticking | 12.2% (NPC/recruits < 3%) |
| World + entity + block-entity rendering | ~13% |

Cause: Recruits' claim info panel listens to `RenderGuiLayerEvent.Post`, which fires once per HUD layer, so the panel (with a slow text-truncation loop) is drawn dozens of times per frame whenever the player stands in a claim. Phase 1 made every kingdom a large claim, so the cost appears exactly in towns. Our own territory message already tells the player where they are.

## Tasks

- [x] T1: Ship `pack/config/recruits-client.toml` with `DisableClaimGUIOverlay = true` (other keys keep Recruits defaults).
- [x] T2: Add-on client guard: cancel Recruits `ClientOverlayEvent.RenderPre` when the current claim belongs to a kingdom (`dfk_*` / `dfkl_*` factions), so the panel is skipped in kingdom land even if a player's local config re-enables it. Guarded by `ModList.isLoaded("recruits")`.
- [x] T3: Add-on NPCs: townsfolk more than 48 blocks from every player run their AI every 4th tick and stop wandering; default caps lowered (townsfolk 14→8, soldiers 14→10 per kingdom; still config/JSON).
- [x] T4: bump `pack/pack.toml` to `0.14.0-kingdoms.6`; local dedicated-server run (no errors, NPCs spawn, MSPT unchanged or lower); `tools/agent_check.sh` passes.
- [x] T5: The friend re-tests FPS in town with the pre-release and sends a new spark profile.

## ไฟล์ที่จะแตะ

- `pack/config/recruits-client.toml` — new
- `compat/dragonfall-kingdoms/**` — client guard, NPC throttle, JSON caps (sensitive: compat)
- `pack/pack.toml` — version only
- `docsAgent/**`

## กระทบโลก/เซิร์ฟเวอร์เดิม

- None. Players lose the Recruits claim panel (the add-on's enter/leave message stays). Packwiz re-applies the shipped client config on update.

## ความเสี่ยง

- R1: Expected gain is roughly the measured 20-25% of frame time (about 20 → 26-30 FPS on that machine), not the 50 FPS seen outside towns. The rest of the gap is unconfirmed until a second profile.
- R2: Players who want the Recruits panel back outside kingdom land can set the key to false locally (reset on pack update).

## คำถาม Q

- Q1: อนุมัติแผนนี้ (รวมแก้ `compat/` และเพิ่ม config ฝั่ง client ในแพ็ก)

## บันทึก build (จะเพิ่มตอน /build)

รอบ 1 (2026-12-11):
- agent_check: ALL PASSED (vs origin/dev/sacottish)
- เวอร์ชัน: 0.14.0-kingdoms.5 → 0.14.0-kingdoms.6
- ไฟล์ที่แก้: `pack/config/recruits-client.toml` (ใหม่, Recruits defaults + `DisableClaimGUIOverlay = true`), `client/RecruitsOverlayGuard.java` (ใหม่), `client/ClientSetup.java`, `KingdomNpc.java` (ปิด MOVE/LOOK goals เมื่อไม่มีผู้เล่นใน 48 บล็อก, เช็กทุก 20 tick), JSON ของ 4 อาณาจักร (townsfolk 8, soldiers 10; อิลเลเจอร์ 2/14 จาก 2/20)
- ทดสอบเซิร์ฟเวอร์ในเครื่อง (โลกใหม่): วางเมืองและคำนวณอาณาเขตครบ ไม่มี error ใหม่; ตัวกันป้ายเป็นโค้ดฝั่ง client ทดสอบบนเซิร์ฟไม่ได้ (compile ผ่าน, ห่อ try/catch)
- ต้องตรวจในเกม: ในเขตเมืองไม่มีกล่องชื่อเขตของ Recruits, เฟรมในเมืองบนเครื่องเพื่อน + spark profile ใหม่
- ผลทดสอบในเกม (ผู้ใช้ยืนยัน 2026-12-11): เครื่องเพื่อนได้ราว 50 FPS ในเมือง (เดิม 17-20) เท่ากับนอกเมือง → ผ่าน
