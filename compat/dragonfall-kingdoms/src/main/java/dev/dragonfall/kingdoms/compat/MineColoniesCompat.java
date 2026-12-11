package dev.dragonfall.kingdoms.compat;

import com.minecolonies.api.IMinecoloniesAPI;
import com.minecolonies.api.colony.IColony;
import com.minecolonies.api.colony.IColonyManager;
import com.minecolonies.api.eventbus.events.colony.ColonyCreatedModEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

import java.util.UUID;
import java.util.function.Consumer;

final class MineColoniesCompat {
    record NewColony(int id, ResourceKey<Level> dim, BlockPos center, UUID owner) {}

    static void onColonyCreated(Consumer<NewColony> handler) {
        IMinecoloniesAPI.getInstance().getEventBus().subscribe(ColonyCreatedModEvent.class, e -> {
            IColony c = e.getColony();
            UUID owner = null;
            try {
                owner = c.getPermissions().getOwner();
            } catch (Throwable ignored) {
                // no owner yet
            }
            handler.accept(new NewColony(c.getID(), c.getDimension(), c.getCenter(), owner));
        });
    }

    static void delete(int id, ResourceKey<Level> dim) {
        IColonyManager.getInstance().deleteColonyByDimension(id, false, dim);
    }

    static java.util.List<NewColony> colonies(Level level) {
        java.util.List<NewColony> out = new java.util.ArrayList<>();
        for (IColony c : IColonyManager.getInstance().getColonies(level)) {
            UUID owner = null;
            try {
                owner = c.getPermissions().getOwner();
            } catch (Throwable ignored) {
                // no owner
            }
            out.add(new NewColony(c.getID(), c.getDimension(), c.getCenter(), owner));
        }
        return out;
    }

    private MineColoniesCompat() {}
}
