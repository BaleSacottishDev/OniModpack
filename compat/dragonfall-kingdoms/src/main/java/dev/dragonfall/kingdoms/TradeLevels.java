package dev.dragonfall.kingdoms;

import java.util.UUID;

/**
 * Trade levels with each town NPC (kingdoms, v0.19.8): every trade gives the player XP with that NPC (one bar per
 * player, town and role, like a villager's). Five levels with vanilla's names and thresholds; each unlocks more goods
 * (shop lines with "level") and a small discount. Stored in the town's State.shop as "xp/<uuid>/<role>".
 */
public final class TradeLevels {
    /** XP needed for levels 1-5, the same as a villager's (the trading screen draws its bar from these). */
    static final int[] THRESHOLDS = {0, 10, 70, 150, 250};
    private static final double[] DISCOUNT = {0, 0.02, 0.04, 0.07, 0.10};

    static int xp(KingdomsData.State s, UUID player, TownRole role) {
        return s.shop.getInt(key(player, role));
    }

    static int level(int xp) {
        int lv = 1;
        for (int i = 1; i < THRESHOLDS.length; i++) if (xp >= THRESHOLDS[i]) lv = i + 1;
        return lv;
    }

    /** Adds XP; returns the new level when it went up, else 0. */
    static int add(KingdomsData.State s, UUID player, TownRole role, int gain) {
        int before = xp(s, player, role);
        int after = before + gain;
        s.shop.putInt(key(player, role), after);
        int lb = level(before), la = level(after);
        return la > lb ? la : 0;
    }

    /** XP one trade gives: 1, plus 1 per 32 spurs of its price, at most 20. */
    static int gain(int price) {
        return Math.max(1, Math.min(20, 1 + price / 32));
    }

    static int buyPrice(int price, int level) {
        return Math.max(1, (int) Math.ceil(price * (1 - DISCOUNT[Math.min(level, 5) - 1])));
    }

    static int sellPrice(int price, int level) {
        return Math.max(1, (int) Math.floor(price * (1 + DISCOUNT[Math.min(level, 5) - 1])));
    }

    private static String key(UUID player, TownRole role) {
        return "xp/" + player + "/" + role.key;
    }

    private TradeLevels() {}
}
