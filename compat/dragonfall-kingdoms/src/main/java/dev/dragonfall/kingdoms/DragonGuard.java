package dev.dragonfall.kingdoms;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;

/** Dragons do not wreck kingdom towns (kingdoms.12). Asked from an Ice and Fire mixin, so it must never throw. */
public final class DragonGuard {
    private static boolean warned;

    public static boolean protectedAt(Entity dragon) {
        try {
            if (dragon == null || !(dragon.level() instanceof ServerLevel level) || level != level.getServer().overworld()) return false;
            if (!KConfig.DRAGON_GUARD.get()) return false;
            Kingdoms.Hit hit = Kingdoms.at(level.getServer(), level, dragon.blockPosition());
            return hit != null && hit.zone() != Kingdoms.Zone.BUFFER;
        } catch (Throwable t) {
            if (!warned) {
                warned = true;
                DragonfallKingdoms.LOG.warn("[Dragonfall] kingdoms: dragon guard failed: {}", t.toString());
            }
            return false;
        }
    }

    private DragonGuard() {}
}
