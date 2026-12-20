package dev.dragonfall.kingdoms.compat;

import de.teamlapen.vampirism.api.VampirismAPI;
import net.minecraft.world.entity.player.Player;

/** Only loaded when Vampirism is installed. */
final class VampirismCompat {
    /** "vampirism:vampire", "vampirism:hunter" or null. */
    static String faction(Player p) {
        return VampirismAPI.getFactionPlayerHandler(p)
                .map(h -> h.getCurrentFaction() == null ? null : h.getCurrentFaction().getID().toString())
                .orElse(null);
    }

    private VampirismCompat() {}
}
