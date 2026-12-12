package dev.dragonfall.kingdoms;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Villager Recruits drops a Corpse-mod body (with the soldier's gear) when a recruit dies. Kingdom soldiers,
 * raiders and caravan guards leave nothing: a corpse that appears where one just died is stopped (their item drops
 * are cancelled in ServerEvents.onDrops).
 */
public final class Corpses {
    private record Death(Vec3 pos, long time) {}

    private static final Deque<Death> recent = new ArrayDeque<>();

    static void died(ServerLevel level, Entity dead) {
        long now = level.getGameTime();
        while (!recent.isEmpty() && now - recent.peekFirst().time() > 40) recent.pollFirst();
        recent.addLast(new Death(dead.position(), now));
    }

    static boolean isDropOfKingdomSoldier(ServerLevel level, Entity e) {
        if (recent.isEmpty()) return false;
        String id = String.valueOf(BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()));
        if (!id.equals("corpse:corpse")) return false;
        long now = level.getGameTime();
        for (Death d : recent) {
            if (now - d.time() <= 40 && d.pos().distanceToSqr(e.position()) < 4 * 4) return true;
        }
        return false;
    }

    private Corpses() {}
}
