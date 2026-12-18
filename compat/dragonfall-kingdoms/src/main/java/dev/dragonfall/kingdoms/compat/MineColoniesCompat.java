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

    record ColonyInfo(int id, ResourceKey<Level> dim, BlockPos center, UUID owner, String name, int hall, int citizens, double happiness, int buildings) {}

    static java.util.List<ColonyInfo> infos(Level level) {
        java.util.List<ColonyInfo> out = new java.util.ArrayList<>();
        for (IColony c : IColonyManager.getInstance().getColonies(level)) {
            UUID owner = null;
            int hall = 0, buildings = 0, citizens = 0;
            double happy = 0;
            try {
                owner = c.getPermissions().getOwner();
            } catch (Throwable ignored) {
                // no owner
            }
            try {
                var bm = c.getServerBuildingManager();
                if (bm.hasTownHall()) hall = bm.getTownHall().getBuildingLevel();
                buildings = bm.getBuildings().size();
            } catch (Throwable ignored) {
                // building manager not ready
            }
            try {
                citizens = c.getCitizenManager().getCurrentCitizenCount();
                happy = c.getOverallHappiness();
            } catch (Throwable ignored) {
                // citizens not ready
            }
            out.add(new ColonyInfo(c.getID(), c.getDimension(), c.getCenter(), owner, c.getName(), hall, citizens, happy, buildings));
        }
        return out;
    }

    private MineColoniesCompat() {}
}
