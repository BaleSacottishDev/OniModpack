package dev.dragonfall.kingdoms;

import dev.dragonfall.kingdoms.compat.Compat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;

/**
 * Finds a kingdom's land by terrain: grows chunk by chunk from the town centre (nearest first) over ground the
 * player could walk to, stopping at seas, rivers and cliffs, until the land has the target number of chunks.
 * Works from the world generator's noise, so it can run before the chunks exist, a few milliseconds per tick.
 * The result is deterministic: a larger target later gives a superset, which is how a kingdom can grow.
 */
public final class LandPlanner {
    private static final int MS_PER_TICK = 5;
    private static final Map<String, Search> active = new HashMap<>();

    private record Node(double dist, long chunk, int height) {}

    private static final class Search {
        final KingdomsData.State s;
        final KingdomDef def;
        final PriorityQueue<Node> queue = new PriorityQueue<>((a, b) -> Double.compare(a.dist, b.dist));
        final Set<Long> seen = new HashSet<>();
        final Set<Long> land = new HashSet<>();
        final Set<Long> taken;
        final Set<Long> forced = new HashSet<>();
        final int target;
        final double maxDist;
        long started = System.nanoTime();

        Search(KingdomsData.State s, KingdomDef def, Set<Long> taken) {
            this.s = s;
            this.def = def;
            this.taken = taken;
            int cfg = KConfig.LAND_CHUNKS.get();
            int land = Tiers.territory(def, s);
            double r = land / 16.0;
            this.target = cfg > 0 ? cfg * land * land / Math.max(1, def.territoryRadius() * def.territoryRadius()) : (int) Math.round(Math.PI * r * r);
            this.maxDist = land * 2.0;
        }
    }

    public static boolean busy() {
        return !active.isEmpty();
    }

    public static void cancel(String id) {
        active.remove(id);
    }

    public static void clear() {
        active.clear();
    }

    /** Starts (or restarts) the land search of a placed kingdom. */
    public static void start(ServerLevel level, KingdomsData data, KingdomsData.State s, KingdomDef def) {
        Set<Long> taken = new HashSet<>();
        for (KingdomsData.State o : data.kingdoms.values()) if (o != s) taken.addAll(o.land);
        // a growing town's land stops short of player colonies (kingdoms.26); land it already had stays
        for (int[] g : s.guards) {
            int cr = (g[2] >> 4) + 1;
            for (int x = (g[0] >> 4) - cr; x <= (g[0] >> 4) + cr; x++)
                for (int z = (g[1] >> 4) - cr; z <= (g[1] >> 4) + cr; z++) {
                    long l = ChunkPos.asLong(x, z);
                    if (s.land.contains(l)) continue;
                    double dx = Math.max(Math.abs((x << 4) + 8 - g[0]) - 8, 0), dz = Math.max(Math.abs((z << 4) + 8 - g[1]) - 8, 0);
                    if (dx * dx + dz * dz <= (double) g[2] * g[2]) taken.add(l);
                }
        }
        Search sr = new Search(s, def, taken);
        // the town itself always belongs to the kingdom, whatever the terrain under it
        sr.forced.add(new ChunkPos(s.center).toLong());
        for (KingdomsData.Planned p : s.layout) {
            int x0 = p.origin().getX(), z0 = p.origin().getZ();
            for (int dx = 0; dx <= 48; dx += 16) for (int dz = 0; dz <= 48; dz += 16) sr.forced.add(new ChunkPos(new BlockPos(x0 + dx, 0, z0 + dz)).toLong());
        }
        ChunkPos c = new ChunkPos(s.center);
        int h = surface(level, c)[0];
        sr.queue.add(new Node(0, c.toLong(), h));
        sr.seen.add(c.toLong());
        active.put(s.id, sr);
    }

    /** Advances the searches; returns true while one is running. */
    public static boolean tick(ServerLevel level, KingdomsData data) {
        if (active.isEmpty()) return false;
        long deadline = System.nanoTime() + MS_PER_TICK * 1_000_000L;
        var it = active.values().iterator();
        while (it.hasNext()) {
            Search sr = it.next();
            if (step(level, sr, deadline)) {
                finish(level, data, sr);
                it.remove();
            }
            if (System.nanoTime() > deadline) break;
        }
        return !active.isEmpty();
    }

    private static boolean step(ServerLevel level, Search sr, long deadline) {
        ChunkPos center = new ChunkPos(sr.s.center);
        int cliff = KConfig.LAND_CLIFF.get();
        while (!sr.queue.isEmpty() && sr.land.size() < sr.target) {
            if (System.nanoTime() > deadline) return false;
            Node n = sr.queue.poll();
            sr.land.add(n.chunk);
            ChunkPos p = new ChunkPos(n.chunk);
            int[][] dirs = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
            for (int[] d : dirs) {
                ChunkPos q = new ChunkPos(p.x + d[0], p.z + d[1]);
                long ql = q.toLong();
                if (!sr.seen.add(ql) || sr.taken.contains(ql)) continue;
                double dist = Math.hypot((q.x - center.x) * 16.0, (q.z - center.z) * 16.0);
                if (dist > sr.maxDist) continue;
                int[] sf = surface(level, q);
                boolean forced = sr.forced.contains(ql);
                if (!forced) {
                    if (sf[1] == 1) continue;                          // sea, river or lake
                    if (Math.abs(sf[0] - n.height) > cliff) {          // cliff: may be reached later from a gentler side
                        sr.seen.remove(ql);
                        continue;
                    }
                }
                sr.queue.add(new Node(dist, ql, sf[0]));
            }
        }
        sr.land.addAll(sr.forced);
        return true;
    }

    /** {surface height at the chunk centre, 1 if the chunk is mostly water}. */
    private static int[] surface(ServerLevel level, ChunkPos c) {
        ChunkGenerator gen = level.getChunkSource().getGenerator();
        RandomState rs = level.getChunkSource().randomState();
        int[][] pts = {{8, 8}, {3, 3}, {13, 13}};
        int wet = 0, h = 0;
        for (int i = 0; i < pts.length; i++) {
            int x = c.getMinBlockX() + pts[i][0], z = c.getMinBlockZ() + pts[i][1];
            int top = gen.getBaseHeight(x, z, Heightmap.Types.WORLD_SURFACE_WG, level, rs);
            int floor = gen.getBaseHeight(x, z, Heightmap.Types.OCEAN_FLOOR_WG, level, rs);
            if (top - floor > 1) wet++;
            if (i == 0) h = floor;
        }
        if (wet < 2) {
            Holder<Biome> b = gen.getBiomeSource().getNoiseBiome(QuartPos.fromBlock(c.getMiddleBlockX()), QuartPos.fromBlock(h),
                    QuartPos.fromBlock(c.getMiddleBlockZ()), rs.sampler());
            if (b.is(BiomeTags.IS_OCEAN) || b.is(BiomeTags.IS_RIVER)) wet = 2;
        }
        return new int[] {h, wet >= 2 ? 1 : 0};
    }

    private static void finish(ServerLevel level, KingdomsData data, Search sr) {
        long t0 = System.nanoTime();
        KingdomsData.State s = sr.s;
        s.land.clear();
        s.land.addAll(sr.land);
        int holes = fillHoles(s.land);
        s.core.clear();
        ChunkPos c = new ChunkPos(s.center);
        for (long l : s.land) {
            ChunkPos p = new ChunkPos(l);
            if (sr.forced.contains(l) || Math.hypot((p.x - c.x) * 16.0, (p.z - c.z) * 16.0) <= Tiers.core(sr.def, s)) s.core.add(l);
        }
        rebuildBorder(s, sr.def);
        data.setDirty();
        DragonfallKingdoms.LOG.info("[Dragonfall] kingdom {} land: {} chunks ({} core, {} enclosed filled, target {}) in {} ms", s.id, s.land.size(), s.core.size(), holes, sr.target,
                (System.nanoTime() - sr.started) / 1_000_000);
        long t1 = System.nanoTime();
        Compat.claimLand(level, sr.def, s, sr.def.factionName());
        long t2 = System.nanoTime();
        // the user's singleplayer logs showed one 1.25 s tick at the end of a land search (kingdoms.30): say which part
        if (t2 - t0 > 100_000_000L)
            DragonfallKingdoms.LOG.info("[Dragonfall] kingdom {} land finish slow: {} ms (land {} ms, Recruits claims {} ms)", s.id, (t2 - t0) / 1_000_000, (t1 - t0) / 1_000_000, (t2 - t1) / 1_000_000);
    }

    /** Adds every chunk that is fully enclosed by land (lakes, cliff pockets), so the land has no holes. */
    private static int fillHoles(Set<Long> land) {
        int minX = Integer.MAX_VALUE, maxX = Integer.MIN_VALUE, minZ = Integer.MAX_VALUE, maxZ = Integer.MIN_VALUE;
        for (long l : land) {
            ChunkPos p = new ChunkPos(l);
            minX = Math.min(minX, p.x); maxX = Math.max(maxX, p.x); minZ = Math.min(minZ, p.z); maxZ = Math.max(maxZ, p.z);
        }
        minX--; minZ--; maxX++; maxZ++;
        Set<Long> outside = new HashSet<>();
        java.util.ArrayDeque<long[]> q = new java.util.ArrayDeque<>();
        q.add(new long[] {minX, minZ});
        outside.add(ChunkPos.asLong(minX, minZ));
        while (!q.isEmpty()) {
            long[] c = q.poll();
            int[][] dirs = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
            for (int[] d : dirs) {
                int x = (int) c[0] + d[0], z = (int) c[1] + d[1];
                if (x < minX || x > maxX || z < minZ || z > maxZ) continue;
                long l = ChunkPos.asLong(x, z);
                if (land.contains(l) || !outside.add(l)) continue;
                q.add(new long[] {x, z});
            }
        }
        int n = 0;
        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                long l = ChunkPos.asLong(x, z);
                if (!land.contains(l) && !outside.contains(l)) { land.add(l); n++; }
            }
        }
        return n;
    }

    /** Chunks within the buffer radius of the land that are not land themselves. */
    public static void rebuildBorder(KingdomsData.State s, KingdomDef def) {
        s.border.clear();
        int b = Math.max(1, (def.bufferRadius() + 15) >> 4);
        for (long l : s.land) {
            ChunkPos p = new ChunkPos(l);
            for (int dx = -b; dx <= b; dx++) {
                for (int dz = -b; dz <= b; dz++) {
                    if (dx * dx + dz * dz > b * b) continue;
                    long q = ChunkPos.asLong(p.x + dx, p.z + dz);
                    if (!s.land.contains(q)) s.border.add(q);
                }
            }
        }
    }

    /** Blocks from pos to the nearest chunk outside this kingdom's land (rough, chunk steps). */
    public static int blocksToLeave(KingdomsData.State s, BlockPos pos) {
        ChunkPos c = new ChunkPos(pos);
        for (int r = 1; r <= 40; r++) {
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != r) continue;
                    if (!s.land.contains(ChunkPos.asLong(c.x + dx, c.z + dz))) return r * 16;
                }
            }
        }
        return 40 * 16;
    }

    private LandPlanner() {}
}
