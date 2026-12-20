package dev.dragonfall.kingdoms;

import com.ldtteam.structurize.blueprints.v1.Blueprint;
import com.ldtteam.structurize.util.BlockInfo;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Streets of a built town (kingdoms.29): a path from every building's door to the main roads, the ring road inside
 * a capital's wall, and lamp posts (fence + lantern) along the roads and by the doors. Lanterns are plain blocks (no
 * block entity, no particles), so they cost nothing once placed. Runs a little at a time after the town is built,
 * and again for the new buildings after an upgrade.
 */
public final class TownRoads {
    private static final int LAMP_EVERY = 12;
    private static final int FLAGS = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;
    /** The path being paved: kingdom id -> cells (BlockPos.asLong with y 0), and how far paving got. */
    private static final Map<String, long[]> PATH = new HashMap<>();
    private static final Map<String, Integer> PATH_AT = new HashMap<>();
    /** Path cells paved since the server started: later paths may end on them. */
    private static final Map<String, Set<Long>> DONE = new HashMap<>();
    private static final Map<String, int[][]> STREETS = new HashMap<>();

    /** Road surface in the town's style (gravel and cobblestone, deepslate, or a dirt path). */
    static BlockState road(String style, int x, int z) {
        boolean alt = Math.floorMod(x * 73856093 ^ z * 19349663, 3) == 0;
        return switch (style) {
            case "medievaldarkoak" -> (alt ? Blocks.COBBLED_DEEPSLATE : Blocks.DEEPSLATE_TILES).defaultBlockState();
            case "nordic", "" -> Blocks.DIRT_PATH.defaultBlockState();
            default -> (alt ? Blocks.COBBLESTONE : Blocks.GRAVEL).defaultBlockState();
        };
    }

    private static BlockState fence(String style) {
        return switch (style) {
            case "medievaldarkoak" -> Blocks.DARK_OAK_FENCE.defaultBlockState();
            case "nordic" -> Blocks.SPRUCE_FENCE.defaultBlockState();
            default -> Blocks.OAK_FENCE.defaultBlockState();
        };
    }

    public static void clear() {
        PATH.clear();
        PATH_AT.clear();
        DONE.clear();
        STREETS.clear();
    }

    /** True while there was street work to do this tick. */
    static boolean step(ServerLevel level, KingdomsData data, KingdomsData.State s, KingdomDef def) {
        long deadline = System.nanoTime() + KConfig.BUILD_MS_PER_TICK.get() * 1_000_000L;
        if (!s.streetsDone) {
            streets(level, data, s, def, deadline);
            return true;
        }
        if (s.roadsBuilt >= s.layout.size()) return false;
        if (s.roadsBuilt == s.layout.size() - 1 && PATH.get(s.id) == null)
            DragonfallKingdoms.LOG.info("[Dragonfall] kingdom {} finished its streets ({} buildings)", s.id, s.layout.size());
        KingdomsData.Planned p = s.layout.get(s.roadsBuilt);
        if (s.roadsBuilt == 0 || p.blueprint().contains("walls/") || TownPlanner.plaza(p.blueprint())) {
            s.roadsBuilt++; // the town hall has its ring road, the square sits on the crossroads, gates on the roads
            data.setDirty();
            return true;
        }
        long[] path = PATH.get(s.id);
        if (path == null) {
            long t0 = System.nanoTime();
            path = findPath(level, s, def, p);
            if (path == null) {
                DragonfallKingdoms.LOG.info("[Dragonfall] kingdom {}: no path from {} to a road", s.id, p.blueprint());
                s.roadsBuilt++;
                data.setDirty();
                return true;
            }
            long ms = (System.nanoTime() - t0) / 1_000_000;
            if (ms > 20) DragonfallKingdoms.LOG.info("[Dragonfall] kingdoms: path search for {} {} took {} ms", s.id, p.blueprint(), ms);
            PATH.put(s.id, path);
            PATH_AT.put(s.id, 0);
            return true; // paving starts next tick
        }
        List<BoundingBox> boxes = Tiers.layoutBoxes(level, s, def);
        int at = PATH_AT.getOrDefault(s.id, 0);
        int ref = refY(s);
        Set<Long> done = DONE.computeIfAbsent(s.id, k -> new HashSet<>());
        while (at < path.length && System.nanoTime() < deadline) {
            int x = BlockPos.getX(path[at]), z = BlockPos.getZ(path[at]);
            if (!TownBuilder.readyAround(level, new ChunkPos(x >> 4, z >> 4))) break;
            for (int dx = -1; dx <= 1; dx++)
                for (int dz = -1; dz <= 1; dz++)
                    if (!inBox(boxes, x + dx, z + dz)) Boards.paveCell(level, s, new BlockPos(x + dx, 0, z + dz), ref + 1);
            done.add(path[at]);
            at++;
        }
        PATH_AT.put(s.id, at);
        if (at >= path.length) {
            // a lamp by the door
            int x = BlockPos.getX(path[0]), z = BlockPos.getZ(path[0]);
            int[][] near = {{2, 0}, {-2, 0}, {0, 2}, {0, -2}, {2, 2}, {-2, 2}, {2, -2}, {-2, -2}};
            for (int[] o : near) if (lamp(level, s, def, boxes, x + o[0], z + o[1])) break;
            PATH.remove(s.id);
            PATH_AT.remove(s.id);
            s.roadsBuilt++;
        }
        data.setDirty();
        return true;
    }

    private static int refY(KingdomsData.State s) {
        return s.flatY != Integer.MIN_VALUE ? s.flatY : s.center.getY() - 1;
    }

    private static boolean inBox(List<BoundingBox> boxes, int x, int z) {
        for (BoundingBox b : boxes) if (x >= b.minX() && x <= b.maxX() && z >= b.minZ() && z <= b.maxZ()) return true;
        return false;
    }

    /** Farthest the streets reach from the centre: inside the gates, or the town's build radius. */
    private static int reach(KingdomDef def, KingdomsData.State s) {
        return s.gatesTier >= 4 ? Tiers.gateRadius(def, s.tier) - 2 : Tiers.core(def, s);
    }

    private static boolean ringRoad(KingdomDef def, KingdomsData.State s) {
        return s.tier >= 5 && s.gatesTier >= 5;
    }

    // ---------------------------------------------------------------- ring road and lamps along the main roads

    /** {kind (0 road, 1 lamp), dx, dz}: the capital's ring road, then lamps along the cross roads and the ring. */
    private static int[][] streetJobs(ServerLevel level, KingdomsData.State s, KingdomDef def) {
        String key = s.id + "/" + s.tier + "/" + s.gatesTier;
        int[][] cached = STREETS.get(key);
        if (cached != null) return cached;
        List<int[]> out = new ArrayList<>();
        int r = Tiers.gateRadius(def, s.tier);
        if (ringRoad(def, s)) {
            List<int[]> ring = new ArrayList<>();
            for (int x = -r; x <= r; x++)
                for (int z = -r; z <= r; z++) {
                    double d = Math.hypot(x, z);
                    if (d >= r - 4.5 && d < r - 1.5) ring.add(new int[] {0, x, z});
                }
            ring.sort(java.util.Comparator.comparingDouble(c -> Math.atan2(c[2], c[1])));
            out.addAll(ring);
        }
        boolean hallNorth = Boards.hallBox(level, s, def) != null;
        int far = reach(def, s) - 6;
        int[][] dirs = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        for (int[] d : dirs) {
            if (hallNorth && d[1] == -1) continue; // north of the square stands the town hall with its own ring road
            int side = 1;
            for (int f = 10; f <= far; f += LAMP_EVERY, side = -side) {
                out.add(new int[] {1, d[0] * f + (d[0] == 0 ? side * 3 : 0), d[1] * f + (d[1] == 0 ? side * 3 : 0)});
            }
        }
        if (ringRoad(def, s)) {
            double rl = r - 6;
            int n = (int) Math.round(2 * Math.PI * rl / LAMP_EVERY);
            for (int i = 0; i < n; i++) {
                double a = 2 * Math.PI * i / n;
                out.add(new int[] {1, (int) Math.round(rl * Math.cos(a)), (int) Math.round(rl * Math.sin(a))});
            }
        }
        int[][] arr = out.toArray(new int[0][]);
        STREETS.put(key, arr);
        return arr;
    }

    private static void streets(ServerLevel level, KingdomsData data, KingdomsData.State s, KingdomDef def, long deadline) {
        int[][] jobs = streetJobs(level, s, def);
        List<BoundingBox> boxes = Tiers.layoutBoxes(level, s, def);
        int cx = s.center.getX(), cz = s.center.getZ(), ref = refY(s);
        long lastChunk = Long.MIN_VALUE;
        while (s.streetCursor < jobs.length && System.nanoTime() < deadline) {
            int[] j = jobs[s.streetCursor];
            int x = cx + j[1], z = cz + j[2];
            long ck = ChunkPos.asLong(x >> 4, z >> 4);
            if (ck != lastChunk) {
                if (!TownBuilder.readyAround(level, new ChunkPos(x >> 4, z >> 4))) break;
                lastChunk = ck;
            }
            s.streetCursor++;
            if (inBox(boxes, x, z)) continue;
            if (j[0] == 0) Boards.paveCell(level, s, new BlockPos(x, 0, z), ref + 1);
            else lamp(level, s, def, boxes, x, z);
        }
        if (s.streetCursor >= jobs.length) {
            s.streetsDone = true;
            DragonfallKingdoms.LOG.info("[Dragonfall] kingdom {} finished its main streets and lamps ({} jobs)", s.id, jobs.length);
        }
        data.setDirty();
    }

    /** A lamp post on bare ground (not on a road), unless the spot is lit already. */
    private static boolean lamp(ServerLevel level, KingdomsData.State s, KingdomDef def, List<BoundingBox> boxes, int x, int z) {
        if (inBox(boxes, x, z) || s.keptOut(x, z) || s.guarded(x, z)) return false;
        int g = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) - 1;
        if (Math.abs(g - refY(s)) > 4) return false;
        BlockPos ground = new BlockPos(x, g, z);
        BlockState gs = level.getBlockState(ground);
        boolean bare = gs.is(BlockTags.DIRT) && !gs.is(Blocks.DIRT_PATH) || gs.is(BlockTags.SAND) || gs.is(Blocks.SNOW_BLOCK) || gs.is(Blocks.MOSS_BLOCK);
        if (!bare) return false;
        for (int y = 1; y <= 3; y++) {
            BlockState b = level.getBlockState(ground.above(y));
            if (!b.canBeReplaced() || !b.getFluidState().isEmpty()) return false;
        }
        if (level.getBrightness(LightLayer.BLOCK, ground.above()) >= 11) return false;
        BlockState f = fence(def.style());
        level.setBlock(ground.above(1), f, FLAGS);
        level.setBlock(ground.above(2), f, FLAGS);
        level.setBlock(ground.above(3), Blocks.LANTERN.defaultBlockState(), Block.UPDATE_ALL);
        return true;
    }

    // ---------------------------------------------------------------- paths to buildings

    /** Shortest path (4-way) from the building's door to a road, around other buildings; null when there is none. */
    private static long[] findPath(ServerLevel level, KingdomsData.State s, KingdomDef def, KingdomsData.Planned p) {
        int[] size = Blueprints.size(def.style(), p.blueprint(), level.registryAccess());
        if (size == null || p.origin().getY() == TownPlanner.UNSET_Y) return null;
        int cx = s.center.getX(), cz = s.center.getZ(), R = reach(def, s), w = 2 * R + 1;
        byte[] cell = new byte[w * w]; // 0 free, 1 blocked, 2 road
        List<BoundingBox> boxes = Tiers.layoutBoxes(level, s, def);
        int[] hall = Boards.hallBox(level, s, def);
        int r = Tiers.gateRadius(def, s.tier);
        boolean ring = ringRoad(def, s);
        Set<Long> done = DONE.getOrDefault(s.id, Set.of());
        long r2 = (long) R * R;
        for (int i = 0; i < w; i++) {
            for (int k = 0; k < w; k++) {
                int dx = i - R, dz = k - R, x = cx + dx, z = cz + dz;
                int idx = i * w + k;
                if ((long) dx * dx + (long) dz * dz > r2) { cell[idx] = 1; continue; }
                double d = Math.sqrt(dx * dx + dz * dz);
                boolean axis = (Math.abs(dx) <= 1 || Math.abs(dz) <= 1) && d >= 4 && !(hall != null && dz < 0 && Math.abs(dx) <= 1);
                boolean hallRing = hall != null && x >= hall[0] - 4 && x <= hall[2] + 4 && z >= hall[1] - 4 && z <= hall[3] + 4;
                boolean ringRd = ring && d >= r - 4.5 && d < r - 1.5;
                if (axis || hallRing || ringRd || done.contains(BlockPos.asLong(x, 0, z))) cell[idx] = 2;
            }
        }
        // buildings, kept-out structures and guarded colonies block the way (marked box by box, not cell by cell)
        List<BoundingBox> blocks = new ArrayList<>(boxes);
        blocks.addAll(s.keepOut);
        for (int[] g : s.guards) blocks.add(new BoundingBox(g[0] - g[2], -64, g[1] - g[2], g[0] + g[2], 320, g[1] + g[2]));
        for (BoundingBox b : blocks) {
            int i0 = Math.max(0, b.minX() - cx + R), i1 = Math.min(w - 1, b.maxX() - cx + R);
            int k0 = Math.max(0, b.minZ() - cz + R), k1 = Math.min(w - 1, b.maxZ() - cz + R);
            for (int i = i0; i <= i1; i++)
                for (int k = k0; k <= k1; k++) cell[i * w + k] = 1;
        }
        // start: beside the door, or failing that the side of the footprint that faces the centre
        int minX = p.origin().getX(), minZ = p.origin().getZ(), maxX = minX + size[0] - 1, maxZ = minZ + size[2] - 1;
        List<int[]> starts = new ArrayList<>();
        int[] door = door(level, def, p);
        if (door != null) {
            for (int[] o : new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
                int x = door[0] + o[0], z = door[1] + o[1];
                if (x >= minX && x <= maxX && z >= minZ && z <= maxZ) continue;
                starts.add(new int[] {x, z});
            }
        }
        if (starts.isEmpty()) {
            int mx = (minX + maxX) / 2, mz = (minZ + maxZ) / 2, ox = cx - mx, oz = cz - mz;
            if (Math.abs(ox) >= Math.abs(oz)) {
                int x = ox > 0 ? maxX + 1 : minX - 1;
                for (int z = minZ; z <= maxZ; z++) starts.add(new int[] {x, z});
            } else {
                int z = oz > 0 ? maxZ + 1 : minZ - 1;
                for (int x = minX; x <= maxX; x++) starts.add(new int[] {x, z});
            }
        }
        int[] prev = new int[w * w];
        java.util.Arrays.fill(prev, -2);
        ArrayDeque<Integer> q = new ArrayDeque<>();
        for (int[] st : starts) {
            int i = st[0] - cx + R, k = st[1] - cz + R;
            if (i < 0 || k < 0 || i >= w || k >= w) continue;
            int idx = i * w + k;
            if (cell[idx] == 1 || prev[idx] != -2) continue;
            if (cell[idx] == 2) return new long[] {BlockPos.asLong(st[0], 0, st[1])}; // the door opens onto a road
            prev[idx] = -1;
            q.add(idx);
        }
        int found = -1;
        while (!q.isEmpty() && found < 0) {
            int idx = q.poll(), i = idx / w, k = idx % w;
            int[][] nb = {{i + 1, k}, {i - 1, k}, {i, k + 1}, {i, k - 1}};
            for (int[] n : nb) {
                if (n[0] < 0 || n[1] < 0 || n[0] >= w || n[1] >= w) continue;
                int ni = n[0] * w + n[1];
                if (prev[ni] != -2 || cell[ni] == 1) continue;
                prev[ni] = idx;
                if (cell[ni] == 2) { found = ni; break; }
                q.add(ni);
            }
        }
        if (found < 0) return null;
        List<Long> back = new ArrayList<>();
        for (int idx = prev[found]; idx >= 0; idx = prev[idx]) back.add(BlockPos.asLong(idx / w - R + cx, 0, idx % w - R + cz));
        long[] out = new long[back.size()];
        for (int i = 0; i < out.length; i++) out[i] = back.get(out.length - 1 - i); // door first
        return out.length == 0 ? null : out;
    }

    /** {x, z} of the building's lowest door (lower half), or null. */
    private static int[] door(ServerLevel level, KingdomDef def, KingdomsData.Planned p) {
        if (Blueprints.turns(p.blueprint()) != 0) return null;
        Blueprint bp = Blueprints.load(def.style(), p.blueprint(), level.registryAccess());
        if (bp == null) return null;
        int[] best = null;
        int bestY = Integer.MAX_VALUE;
        for (BlockInfo info : bp.getBlockInfoAsList()) {
            BlockState st = info.getState();
            if (st == null || !(st.getBlock() instanceof DoorBlock) || st.getValue(DoorBlock.HALF) != DoubleBlockHalf.LOWER) continue;
            if (info.getPos().getY() < bestY) {
                bestY = info.getPos().getY();
                best = new int[] {p.origin().getX() + info.getPos().getX(), p.origin().getZ() + info.getPos().getZ()};
            }
        }
        return best;
    }

    private TownRoads() {}
}
