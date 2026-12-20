package dev.dragonfall.kingdoms;

import dev.dragonfall.kingdoms.compat.WaystonesCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.Map;

/**
 * One waystone per town (kingdoms.65), on the street near the town hall board, named after the kingdom. It is put back
 * where it stood if someone breaks it. Without the Waystones mod nothing happens.
 */
final class TownWaystone {
    private static final String KEY = "waystone";

    static void ensure(ServerLevel level, KingdomsData.State s, KingdomDef def) {
        if (!s.placed() || !s.built || !WaystonesCompat.available()) return;
        if (s.shop.contains(KEY)) {
            BlockPos at = BlockPos.of(s.shop.getLong(KEY));
            if (!NpcManager.loaded(level, at) || WaystonesCompat.present(level, at)) return;
            if (free(level, at) && WaystonesCompat.place(level, at, style(def), def.name())) {
                DragonfallKingdoms.LOG.info("[Dragonfall] kingdoms: {} waystone put back at {}", def.id(), at.toShortString());
                return;
            }
            s.shop.remove(KEY); // its spot is taken: find a new one
        }
        BlockPos near = s.center;
        for (Map.Entry<BlockPos, Boolean> e : s.boards.entrySet()) if (e.getValue()) near = e.getKey();
        if (!NpcManager.loaded(level, near)) return;
        RandomSource rnd = level.getRandom();
        int ground = NpcManager.standY(s) != Integer.MIN_VALUE ? NpcManager.standY(s) : near.getY();
        for (int i = 0; i < 40; i++) {
            int reach = i < 20 ? 5 : 9;
            BlockPos base = near.offset(rnd.nextInt(reach * 2 + 1) - reach, 0, rnd.nextInt(reach * 2 + 1) - reach);
            if (base.distManhattan(new BlockPos(near.getX(), base.getY(), near.getZ())) < 3) continue; // not on the board
            if (!NpcManager.loaded(level, base)) continue;
            BlockPos top = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, base);
            if (Math.abs(top.getY() - ground) > 2 || !free(level, top) || nearBoard(s, top)) continue;
            if (WaystonesCompat.place(level, top, style(def), def.name())) {
                s.shop.putLong(KEY, top.asLong());
                DragonfallKingdoms.LOG.info("[Dragonfall] kingdoms: {} waystone placed at {}", def.id(), top.toShortString());
            }
            return;
        }
    }

    /** Two free blocks on solid ground, no water. */
    private static boolean free(ServerLevel level, BlockPos p) {
        return level.getBlockState(p).canBeReplaced() && level.getBlockState(p.above()).canBeReplaced()
                && level.getFluidState(p).isEmpty() && level.getFluidState(p.above()).isEmpty()
                && level.getBlockState(p.below()).isFaceSturdy(level, p.below(), Direction.UP);
    }

    private static boolean nearBoard(KingdomsData.State s, BlockPos p) {
        for (BlockPos b : s.boards.keySet()) if (b.distManhattan(p) < 3) return true;
        return false;
    }

    private static String style(KingdomDef def) {
        return switch (def.id()) {
            case "dwarven_federation" -> "DEEPSLATE";
            case "night_dynasty" -> "BLACKSTONE";
            case "illager_horde" -> "MOSSY";
            default -> "DEFAULT";
        };
    }

    private TownWaystone() {}
}
