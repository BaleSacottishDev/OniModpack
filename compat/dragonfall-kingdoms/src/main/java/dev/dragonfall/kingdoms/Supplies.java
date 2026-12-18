package dev.dragonfall.kingdoms;

import dev.dragonfall.kingdoms.compat.Compat;
import net.minecraft.server.level.ServerLevel;

import java.util.UUID;

/**
 * Soldiers in a town's land eat from its food store (kingdoms.34). A town feeds its own soldiers (their food is part
 * of its daily upkeep already) and the Recruits soldiers hired by players of the family that rules it, which costs
 * FOOD_PER_MEAL units per full meal. A town whose store is empty feeds no one; outside a town's land soldiers eat
 * from their own inventory as Recruits does.
 */
public final class Supplies {
    private Supplies() {}

    public static void tick(ServerLevel level, KingdomsData data) {
        if (!KConfig.SOLDIER_FEEDING.get() || !Compat.RECRUITS) return;
        int below = KConfig.FEED_BELOW_HUNGER.get(), meal = KConfig.FOOD_PER_MEAL.get();
        int[] count = new int[2];
        Compat.forEachSoldier(level, (soldier, owner, hunger, ownTown) -> {
            count[0]++;
            if (hunger >= below) return false;
            Kingdoms.Hit hit = Kingdoms.at(level.getServer(), level, soldier.blockPosition());
            if (hit == null || hit.zone() == Kingdoms.Zone.BUFFER) return false;
            KingdomsData.State s = hit.state();
            if (s.food <= 0) return false;
            long cost;
            if (ownTown != null) {
                if (!ownTown.equals(s.id)) return false;
                cost = 0; // the town's own soldiers: paid in its daily upkeep
            } else {
                if (owner == null || s.ruler == null) return false;
                UUID fam = Family.id(data, owner);
                if (!s.ruler.equals(fam) && !s.ruler.equals(owner)) return false;
                cost = Math.max(1, (long) Math.ceil((100 - hunger) / 100.0 * meal));
                if (s.food < cost) return false;
            }
            s.food -= cost;
            s.soldierFoodToday += cost;
            s.soldiersFedToday++;
            data.setDirty();
            count[1]++;
            return true;
        });
        if (count[1] > 0) DragonfallKingdoms.LOG.info("[Dragonfall] kingdoms: fed {} of {} soldiers", count[1], count[0]);
    }
}
