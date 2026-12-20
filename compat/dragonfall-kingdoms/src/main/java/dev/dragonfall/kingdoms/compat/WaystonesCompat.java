package dev.dragonfall.kingdoms.compat;

import dev.dragonfall.kingdoms.DragonfallKingdoms;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.neoforged.fml.ModList;

import java.util.Optional;

/**
 * Town waystones (kingdoms.65) through the Waystones API, by reflection so the add-on builds and runs without
 * Waystones. A waystone works like any other: a player touches it once, then can travel to it.
 */
public final class WaystonesCompat {
    private static final String API = "net.blay09.mods.waystones.api.WaystonesAPI";
    private static boolean failed;

    public static boolean available() {
        return !failed && ModList.get().isLoaded("waystones");
    }

    /** True when a waystone stands at pos. */
    public static boolean present(ServerLevel level, BlockPos pos) {
        if (!available()) return false;
        try {
            Object o = Class.forName(API).getMethod("getWaystoneAt", ServerLevel.class, BlockPos.class).invoke(null, level, pos);
            return o instanceof Optional<?> opt && opt.isPresent();
        } catch (Throwable e) {
            fail(e);
            return false;
        }
    }

    /** Places a waystone (two blocks tall) at pos with the given style (a WaystoneStyles field) and name. */
    public static boolean place(ServerLevel level, BlockPos pos, String style, Component name) {
        if (!available()) return false;
        try {
            Class<?> styles = Class.forName("net.blay09.mods.waystones.api.WaystoneStyles");
            Object st;
            try {
                st = styles.getField(style).get(null);
            } catch (NoSuchFieldException e) {
                st = styles.getField("DEFAULT").get(null);
            }
            Class<?> styleClass = Class.forName("net.blay09.mods.waystones.api.WaystoneStyle");
            Object o = Class.forName(API).getMethod("placeWaystone", Level.class, BlockPos.class, styleClass).invoke(null, level, pos, st);
            if (!(o instanceof Optional<?> opt) || opt.isEmpty()) return false;
            Object w = opt.get();
            Class<?> mutable = Class.forName("net.blay09.mods.waystones.api.MutableWaystone");
            if (mutable.isInstance(w)) mutable.getMethod("setName", Component.class).invoke(w, name);
            MinecraftServer server = level.getServer();
            Class<?> mgrClass = Class.forName("net.blay09.mods.waystones.core.WaystoneManagerImpl");
            Object mgr = mgrClass.getMethod("get", MinecraftServer.class).invoke(null, server);
            mgrClass.getMethod("updateWaystone", Class.forName("net.blay09.mods.waystones.api.Waystone")).invoke(mgr, w);
            return true;
        } catch (Throwable e) {
            fail(e);
            return false;
        }
    }

    private static void fail(Throwable e) {
        failed = true;
        Throwable c = e.getCause() != null ? e.getCause() : e;
        DragonfallKingdoms.LOG.warn("[Dragonfall] kingdoms: town waystones off, Waystones API call failed: {}", c.toString());
    }

    private WaystonesCompat() {}
}
