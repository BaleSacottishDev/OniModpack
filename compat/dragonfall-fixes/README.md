# Dragonfall Fixes

Pack-made NeoForge 1.21.1 mod with small compatibility fixes (mixins). CI builds it into `pack/mods/dragonfall_fixes-<version>.jar`.

| Fix | Mods | Problem |
|---|---|---|
| Soul Elytra boost in the Elytra Slot | Elytra Slot 9.0.2 + Deeper and Darker 1.4 | `NoSuchFieldError: soulElytraCooldown` on every boost (PLAN-20261219-07) |
