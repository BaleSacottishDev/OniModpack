package dev.dragonfall.kingdoms;

import net.neoforged.neoforge.common.ModConfigSpec;

/** Server config: config/dragonfall_kingdoms-server.toml (per world in serverconfig/). */
public final class KConfig {
    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.BooleanValue AUTO_PLACE_NEW_WORLDS;
    public static final ModConfigSpec.BooleanValue AUTO_PLACE_EXISTING_WORLDS;
    public static final ModConfigSpec.IntValue NEW_WORLD_MAX_AGE_TICKS;
    public static final ModConfigSpec.IntValue MIN_KINGDOM_SPACING;
    public static final ModConfigSpec.IntValue BLOCKS_PER_TICK;
    public static final ModConfigSpec.IntValue BUILD_MS_PER_TICK;
    public static final ModConfigSpec.IntValue LAND_CHUNKS;
    public static final ModConfigSpec.IntValue LAND_CLIFF;
    public static final ModConfigSpec.IntValue BUILD_TRIGGER_DISTANCE;
    public static final ModConfigSpec.DoubleValue NPC_SCALE;
    public static final ModConfigSpec.IntValue NPC_RESPAWN_SECONDS;
    public static final ModConfigSpec.IntValue REP_ENEMY;
    public static final ModConfigSpec.IntValue REP_CITIZEN;
    public static final ModConfigSpec.IntValue REP_NOBLE;
    public static final ModConfigSpec.IntValue REP_KILL_NPC;
    public static final ModConfigSpec.IntValue REP_KILL_SOLDIER;
    public static final ModConfigSpec.IntValue REP_TRADE;
    public static final ModConfigSpec.IntValue REP_ATTACK;
    public static final ModConfigSpec.IntValue REP_BUFFER_COLONY;
    public static final ModConfigSpec.BooleanValue DRAGON_FRIENDLY_FIRE_GUARD;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        b.push("placement");
        AUTO_PLACE_NEW_WORLDS = b.comment("Place the kingdoms automatically when a new world starts").define("autoPlaceNewWorlds", true);
        AUTO_PLACE_EXISTING_WORLDS = b.comment("Also place them automatically in a world that was already played (normally use /kingdoms place instead)").define("autoPlaceExistingWorlds", false);
        NEW_WORLD_MAX_AGE_TICKS = b.comment("A world younger than this (game time) counts as new").defineInRange("newWorldMaxAgeTicks", 24000, 0, Integer.MAX_VALUE);
        MIN_KINGDOM_SPACING = b.comment("Minimum distance in blocks between two kingdom centres").defineInRange("minKingdomSpacing", 1500, 200, 100000);
        BLOCKS_PER_TICK = b.comment("How many blueprint blocks are placed per server tick while a town is being built").defineInRange("blocksPerTick", 250, 16, 20000);
        BUILD_MS_PER_TICK = b.comment("Most milliseconds per tick the town builder may use").defineInRange("buildMsPerTick", 8, 1, 50);
        LAND_CHUNKS = b.comment("Chunks of land each kingdom governs (0 = the area of a circle with the kingdom's territory radius)").defineInRange("landChunks", 0, 0, 100000);
        LAND_CLIFF = b.comment("Land stops where the ground between two neighbouring chunks rises or falls more than this many blocks (a cliff)").defineInRange("landCliffHeight", 12, 2, 400);
        BUILD_TRIGGER_DISTANCE = b.comment("Unfinished towns build only while a player is within this many blocks (0 = build whenever the chunks are loaded by the builder itself)").defineInRange("buildTriggerDistance", 0, 0, 10000);
        b.pop();
        b.push("npcs");
        NPC_SCALE = b.comment("Multiplier on every kingdom's live NPC and soldier caps (1.0 = the kingdom file values)").defineInRange("npcScale", 1.0, 0.0, 4.0);
        NPC_RESPAWN_SECONDS = b.comment("Seconds between top-ups of missing NPCs while a player is near").defineInRange("respawnSeconds", 120, 10, 36000);
        b.pop();
        b.push("reputation");
        REP_ENEMY = b.comment("At or below this a player is an enemy").defineInRange("enemyAtOrBelow", -100, -100000, 0);
        REP_CITIZEN = b.comment("Reputation needed to swear in as a citizen").defineInRange("citizenFrom", 50, 0, 100000);
        REP_NOBLE = b.comment("Reputation needed for nobility (phase 1: admin grants only)").defineInRange("nobleFrom", 500, 0, 100000);
        REP_KILL_NPC = b.defineInRange("killTownsfolk", -40, -100000, 0);
        REP_KILL_SOLDIER = b.defineInRange("killSoldier", -25, -100000, 0);
        REP_ATTACK = b.defineInRange("attackTownsfolk", -5, -100000, 0);
        REP_TRADE = b.defineInRange("trade", 1, 0, 1000);
        REP_BUFFER_COLONY = b.comment("Founding a MineColonies colony in a kingdom's buffer zone").defineInRange("colonyInBuffer", -30, -100000, 0);
        b.pop();
        b.push("dragons");
        DRAGON_FRIENDLY_FIRE_GUARD = b.comment("Tamed Ice and Fire dragons do no direct damage to their owner's team, recruits and pets").define("friendlyFireGuard", true);
        b.pop();
        SPEC = b.build();
    }

    private KConfig() {}
}
