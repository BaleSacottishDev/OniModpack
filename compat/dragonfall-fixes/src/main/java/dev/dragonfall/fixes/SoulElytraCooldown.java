package dev.dragonfall.fixes;

import com.kyanite.deeperdarker.DeeperDarkerConfig;

/** Reads the Soul Elytra cooldown the way Deeper and Darker 1.4+ stores it (ModConfigSpec.IntValue). */
public final class SoulElytraCooldown {
    private SoulElytraCooldown() {}

    public static int get() {
        return DeeperDarkerConfig.CONFIG.soulElytraCooldown.get();
    }
}
