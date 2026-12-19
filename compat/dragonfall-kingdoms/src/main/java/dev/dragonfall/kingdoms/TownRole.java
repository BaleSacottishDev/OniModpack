package dev.dragonfall.kingdoms;

import net.minecraft.network.chat.Component;

/**
 * What a town NPC does (PLAN-20261219-02). The number is saved on the entity: 0 and 1 are the old townsfolk and
 * merchant, so merchants from older worlds carry on as the food merchant.
 */
public enum TownRole {
    TOWNSFOLK(0, "townsfolk", false),
    FOOD(1, "food", true),
    LORD(2, "lord", false),
    FARMER(3, "farmer", true),
    RANCHER(4, "rancher", true),
    SMITH(5, "smith", true),
    JEWELER(6, "jeweler", true),
    CAPTAIN(7, "captain", false),
    WIZARD(8, "wizard", true);

    public final int id;
    public final String key;
    /** Opens the trading screen on right-click (the others open their own board-style screen). */
    public final boolean trades;

    TownRole(int id, String key, boolean trades) {
        this.id = id;
        this.key = key;
        this.trades = trades;
    }

    public static TownRole of(int id) {
        for (TownRole r : values()) if (r.id == id) return r;
        return TOWNSFOLK;
    }

    public static TownRole byKey(String key) {
        if (key == null || key.isEmpty()) return null;
        for (TownRole r : values()) if (r.key.equals(key)) return r;
        return null;
    }

    public Component title(KingdomDef def) {
        return Component.translatable("entity.dragonfall_kingdoms.role." + key, def.name());
    }
}
