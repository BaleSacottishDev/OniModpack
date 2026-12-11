# Dragonfall Kingdoms

NeoForge 1.21.1 add-on for the Onitensei Empires pack (pack-only, phase 1 of PLAN-20261211-03).
Install the same JAR on clients and the server. Requires MineColonies + Structurize (+ BlockUI);
Villager Recruits, Neo Origins, Vampirism, Illager Invasion and Ice and Fire are used when present.

What it does:

- Four NPC kingdoms (`data/dragonfall_kingdoms/dragonfall_kingdoms/*.json`; a datapack can override them):
  Kingdom of Aldria (humans), Ironpeak Dwarven Federation, the Night Dynasty (vampires), Mistwood Illager Horde.
- Each kingdom gets a site on its own distance ring from world spawn, in a random direction from the seed,
  at least `minKingdomSpacing` blocks from the others. New worlds are placed automatically; an existing
  world only through `/kingdoms place`.
- Towns are pasted from the blueprints inside the MineColonies jar (each kingdom uses one style), a few
  hundred blocks per tick, resumable across restarts. Hut blocks are left out, so these are not colonies.
- Land: core (no building or breaking, explosions blocked), governed territory, border (buffer).
  A MineColonies town hall cannot be placed in a kingdom's land; on its border it costs reputation.
- Live NPCs are capped (about 30 per town); the kingdom's population and army are numbers that grow per
  in-game day. Townsfolk use MineColonies citizen models and textures. Soldiers are Villager Recruits
  (Illager Invasion and vanilla illagers for the horde) and attack players who are enemies.
- Reputation and status per kingdom: enemy / stranger / citizen / noble / ruler. Starting values depend
  on the Neo Origins race and the Vampirism faction. Merchants trade for Numismatics coins; prices follow status.
- Tamed Ice and Fire dragons do no direct damage to their owner, the owner's team or the owner's pets/recruits.

Commands: `/kingdoms list | info <id> | join <id> | leave <id>`;
admins: `/kingdoms place [id] [pos] | reset <id> | tp <id> | rep <player> <id> <value> | status <player> <id> <status>`.
Config: `serverconfig/dragonfall_kingdoms-server.toml`. Admin guide: `docs/KINGDOMS.md` in the pack repo.

Build: `gradle build` (Java 21). CI builds it in `.github/workflows/build.yml` and copies the jar to `pack/mods/`.
