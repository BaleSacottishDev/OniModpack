package dev.dragonfall.kingdoms;

import com.ldtteam.structurize.blueprints.v1.Blueprint;
import com.ldtteam.structurize.util.BlockInfo;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

/**
 * Pastes a kingdom's buildings a few hundred blocks per tick. Progress (building index + block cursor)
 * is saved, so a restart continues where it stopped. Chunks are loaded with a short-lived ticket and
 * the builder waits until they are ready instead of generating them on the main thread.
 */
public final class TownBuilder {
    private static final TicketType<ChunkPos> TICKET = TicketType.create("dragonfall_kingdoms", Comparator.comparingLong(ChunkPos::toLong), 100);
    private static final int FLAGS = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;
    private static final int MAX_FILL_DOWN = 8;
    private static long busyNanos, maxNanos, busyTicks;

    /** Works on one unfinished kingdom per call. Returns true while something is left to build. */
    private static final java.util.Map<String, Long> SWEEP_AGAIN = new java.util.HashMap<>();

    public static boolean tick(ServerLevel level, KingdomsData data) {
        if (!SWEEP_AGAIN.isEmpty()) {
            var it = SWEEP_AGAIN.entrySet().iterator();
            while (it.hasNext()) {
                var e = it.next();
                if (level.getGameTime() < e.getValue()) continue;
                it.remove();
                KingdomsData.State st = data.kingdoms.get(e.getKey());
                KingdomDef d = KingdomDefs.get(e.getKey());
                if (st == null || d == null || !st.placed()) continue;
                int r = flatRadius(d) + FLAT_FALLOFF;
                int n = 0;
                for (var item : level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(st.center).inflate(r, 64, r))) { item.discard(); n++; }
                if (n > 0) DragonfallKingdoms.LOG.info("[Dragonfall] kingdom {} swept {} more dropped items", st.id, n);
            }
        }
        for (KingdomsData.State s : data.kingdoms.values()) {
            if (!s.placed() || (s.built && (s.cleared || KConfig.CLEAR_RADIUS.get() <= 0))) continue;
            KingdomDef def = KingdomDefs.get(s.id);
            if (def == null) continue;
            int trigger = KConfig.BUILD_TRIGGER_DISTANCE.get();
            if (trigger > 0 && !playerNear(level, s.center, trigger)) continue;
            long t0 = System.nanoTime();
            step(level, data, s, def);
            long dt = System.nanoTime() - t0;
            busyNanos += dt;
            maxNanos = Math.max(maxNanos, dt);
            if (dt > 50_000_000L && (!s.cleared || !s.flattened))
                DragonfallKingdoms.LOG.info("[Dragonfall] kingdoms: slow {} tick {} ms ({})", s.cleared ? "levelling" : "tree clearing", dt / 1_000_000, s.id);
            busyTicks++;
            return true;
        }
        return false;
    }

    private static boolean playerNear(ServerLevel level, BlockPos c, int dist) {
        double d2 = (double) dist * dist;
        for (var p : level.players()) {
            double dx = p.getX() - c.getX(), dz = p.getZ() - c.getZ();
            if (dx * dx + dz * dz <= d2) return true;
        }
        return false;
    }

    private static void step(ServerLevel level, KingdomsData data, KingdomsData.State s, KingdomDef def) {
        if (s.built) {
            clearStep(level, data, s, KConfig.CLEAR_RADIUS.get());
            return;
        }
        // a new town: first take the trees off its whole ground, then level it, then build
        if (!s.flattened && s.buildIndex == 0 && s.blockCursor == 0 && KConfig.FLATTEN_DEPTH.get() > 0) {
            if (!s.cleared) {
                clearStep(level, data, s, Math.max(KConfig.CLEAR_RADIUS.get(), flatRadius(def) + FLAT_FALLOFF));
                return;
            }
            flattenStep(level, data, s, def);
            return;
        }
        if (s.buildIndex >= s.layout.size()) {
            s.built = true;
            data.setDirty();
            // drops left by building and levelling (saplings, sticks, flowers, seeds) are swept up once
            int r = flatRadius(def) + FLAT_FALLOFF;
            var box = new net.minecraft.world.phys.AABB(s.center).inflate(r, 64, r);
            int swept = 0;
            for (var item : level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, box)) { item.discard(); swept++; }
            if (swept > 0) DragonfallKingdoms.LOG.info("[Dragonfall] kingdom {} swept {} dropped items", s.id, swept);
            SWEEP_AGAIN.put(s.id, level.getGameTime() + 1200); // plants and leaves that lost their support pop off a little later
            DragonfallKingdoms.LOG.info("[Dragonfall] kingdom {} finished building ({} buildings, {} ticks, avg {} ms, max {} ms per tick)", s.id, s.layout.size(),
                    busyTicks, busyTicks == 0 ? 0 : busyNanos / busyTicks / 1_000_000, maxNanos / 1_000_000);
            busyNanos = 0;
            maxNanos = 0;
            busyTicks = 0;
            return;
        }
        KingdomsData.Planned p = s.layout.get(s.buildIndex);
        long tA = System.nanoTime();
        Blueprint bp = Blueprints.load(def.style(), p.blueprint(), level.registryAccess());
        long tLoad = System.nanoTime() - tA;
        if (bp == null) {
            nextBuilding(data, s);
            return;
        }
        int sx = bp.getSizeX(), sz = bp.getSizeZ();
        // keep the footprint's chunks loaded and wait (without blocking) until they are generated
        // (plus the slope ring around it, or the third pass would load chunks on the main thread)
        int minCX = (p.origin().getX() - BLEND) >> 4, maxCX = (p.origin().getX() + sx - 1 + BLEND) >> 4;
        int minCZ = (p.origin().getZ() - BLEND) >> 4, maxCZ = (p.origin().getZ() + sz - 1 + BLEND) >> 4;
        ChunkPos mid = new ChunkPos((minCX + maxCX) >> 1, (minCZ + maxCZ) >> 1);
        // the smallest square of full chunks that covers the footprint
        int radius = Math.max(Math.max(maxCX - mid.x, mid.x - minCX), Math.max(maxCZ - mid.z, mid.z - minCZ));
        if (level.getGameTime() % 20 == 0 || s.blockCursor == 0) level.getChunkSource().addRegionTicket(TICKET, mid, radius, mid);
        for (int x = minCX; x <= maxCX; x++) {
            for (int z = minCZ; z <= maxCZ; z++) {
                if (level.getChunkSource().getChunkNow(x, z) == null) return; // hasChunk() is true before generation ends
            }
        }
        if (p.origin().getY() == TownPlanner.UNSET_Y) {
            int ground = groundY(level, p.origin().getX(), p.origin().getZ(), sx, sz);
            BlockPos origin = new BlockPos(p.origin().getX(), ground - groundLayer(bp), p.origin().getZ());
            p = new KingdomsData.Planned(p.blueprint(), origin);
            s.layout.set(s.buildIndex, p);
            data.setDirty();
        }
        long tB = System.nanoTime();
        long tPre = tB - tA;
        List<BlockInfo> blocks = bp.getBlockInfoAsList();
        long tList = System.nanoTime() - tB;
        int n = blocks.size();
        int budget = KConfig.BLOCKS_PER_TICK.get();
        int work = budget * 4; // also bounds the cheap "already right" checks
        long deadline = System.nanoTime() + KConfig.BUILD_MS_PER_TICK.get() * 1_000_000L; // also a time cap, block updates can be slow in a big pack
        while (budget > 0 && work-- > 0 && s.blockCursor < n * 2) {
            if (System.nanoTime() > deadline) break;
            int pass = s.blockCursor / n;
            BlockInfo info = blocks.get(s.blockCursor % n);
            s.blockCursor++;
            BlockState state = info.getState();
            if (state == null) continue;
            boolean late = needsSupport(state);
            if ((pass == 0) == late) continue;
            BlockPos pos = p.origin().offset(info.getPos());
            if (place(level, pos, state, info, info.getPos().getY() == 0)) budget--;
        }
        long tLoop = System.nanoTime() - tB;
        // third pass: slope the ground around the footprint so buildings don't stand on cliffs or pillars
        if (s.blockCursor >= n * 2) {
            int ground = p.origin().getY() + groundLayer(bp);
            int[][] ring = ring(sx, sz);
            int cols = 0;
            while (budget > 0 && s.blockCursor < n * 2 + ring.length && cols++ < 64) {
                if (System.nanoTime() > deadline) break;
                int[] c = ring[s.blockCursor - n * 2];
                s.blockCursor++;
                budget -= blend(level, p.origin().getX() + c[0], p.origin().getZ() + c[1], ground, c[2]);
            }
        }
        long total = System.nanoTime() - tA;
        if (total > 50_000_000L) {
            DragonfallKingdoms.LOG.info("[Dragonfall] kingdoms: slow build tick {} ms ({} {}: load {} pre {} list {} loop {} ms, cursor {})", total / 1_000_000, s.id, p.blueprint(), tLoad / 1_000_000, tPre / 1_000_000, tList / 1_000_000, tLoop / 1_000_000, s.blockCursor);
        }
        data.setDirty();
        if (s.blockCursor >= n * 2 + ring(sx, sz).length) nextBuilding(data, s);
    }

    private static final int BLEND = 5;
    private static final int MAX_BLEND_DEPTH = 12;

    /** Columns around a footprint (relative x, z, distance 1..BLEND), nearest ring first. */
    private static int[][] ring(int sx, int sz) {
        java.util.List<int[]> out = new java.util.ArrayList<>();
        for (int d = 1; d <= BLEND; d++) {
            for (int x = -d; x < sx + d; x++) {
                for (int z = -d; z < sz + d; z++) {
                    int dx = x < 0 ? -x : Math.max(0, x - sx + 1), dz = z < 0 ? -z : Math.max(0, z - sz + 1);
                    if (Math.max(dx, dz) == d) out.add(new int[]{x, z, d});
                }
            }
        }
        return out.toArray(new int[0][]);
    }

    /** Natural ground that may be dug away or covered; anything else (other buildings, ores in walls) stops the column. */
    private static boolean natural(BlockState st) {
        return st.isAir() || st.canBeReplaced() || st.is(net.minecraft.tags.BlockTags.DIRT) || st.is(net.minecraft.tags.BlockTags.BASE_STONE_OVERWORLD)
                || st.is(net.minecraft.tags.BlockTags.SAND) || st.is(net.minecraft.tags.BlockTags.LEAVES) || st.is(Blocks.GRAVEL)
                || st.is(Blocks.SNOW_BLOCK) || st.is(Blocks.CLAY) || st.is(Blocks.TERRACOTTA);
    }

    /** Moves one column's surface to within d blocks of the building's ground level. Returns blocks changed. */
    private static int blend(ServerLevel level, int x, int z, int ground, int d) {
        int top = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) - 1;
        int changed = 0;
        BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos(x, top, z);
        if (top > ground + d) {
            int limit = Math.max(ground + d, top - MAX_BLEND_DEPTH);
            for (int y = top; y > limit; y--) {
                m.setY(y);
                BlockState st = level.getBlockState(m);
                if (!natural(st)) return changed;
                if (!st.isAir()) { level.setBlock(m, Blocks.AIR.defaultBlockState(), FLAGS); changed++; }
            }
            m.setY(limit);
            if (level.getBlockState(m).is(Blocks.DIRT) || level.getBlockState(m).is(Blocks.STONE)) { level.setBlock(m, Blocks.GRASS_BLOCK.defaultBlockState(), FLAGS); changed++; }
        } else if (top < ground - d) {
            int limit = Math.min(ground - d, top + MAX_BLEND_DEPTH);
            if (level.getBlockState(m).is(Blocks.GRASS_BLOCK)) { level.setBlock(m, Blocks.DIRT.defaultBlockState(), FLAGS); changed++; }
            for (int y = top + 1; y <= limit; y++) {
                m.setY(y);
                BlockState st = level.getBlockState(m);
                if (!st.canBeReplaced()) return changed;
                level.setBlock(m, y == limit ? Blocks.GRASS_BLOCK.defaultBlockState() : Blocks.DIRT.defaultBlockState(), FLAGS);
                changed++;
            }
        }
        return Math.max(1, changed);
    }

    // ---------------------------------------------------------------- tree clearing (after the town is built)

    /** Chunks within the clear radius, nearest first. */
    private static List<ChunkPos> clearChunks(BlockPos c, int r) {
        List<ChunkPos> out = new java.util.ArrayList<>();
        int cx = c.getX() >> 4, cz = c.getZ() >> 4, cr = (r >> 4) + 1;
        for (int x = cx - cr; x <= cx + cr; x++)
            for (int z = cz - cr; z <= cz + cr; z++) {
                double dx = Math.max(Math.abs((x << 4) + 8 - c.getX()) - 8, 0), dz = Math.max(Math.abs((z << 4) + 8 - c.getZ()) - 8, 0);
                if (dx * dx + dz * dz <= (double) r * r) out.add(new ChunkPos(x, z));
            }
        out.sort(Comparator.comparingDouble(p -> Math.hypot((p.x << 4) + 8 - c.getX(), (p.z << 4) + 8 - c.getZ())));
        return out;
    }

    /** Clears columns until the tick's time budget is used (waits while a chunk loads). */
    private static void clearStep(ServerLevel level, KingdomsData data, KingdomsData.State s, int r) {
        List<ChunkPos> chunks = clearChunks(s.center, r);
        int total = chunks.size() * 256;
        if (s.clearCursor >= total) {
            s.cleared = true;
            data.setDirty();
            DragonfallKingdoms.LOG.info("[Dragonfall] kingdom {} cleared trees within {} blocks ({} chunks)", s.id, r, chunks.size());
            return;
        }
        long r2 = (long) r * r;
        long deadline = System.nanoTime() + KConfig.BUILD_MS_PER_TICK.get() * 1_000_000L;
        BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
        int lastChunk = -1;
        boolean firstCol = true; // always finish one column a tick, however slow block changes are in this pack
        long tStart = System.nanoTime(), tChunk = 0;
        int cols = 0;
        while (s.clearCursor < total && System.nanoTime() < deadline) {
            int ci = s.clearCursor >> 8;
            ChunkPos cp = chunks.get(ci);
            if (ci != lastChunk) {
                long t0 = System.nanoTime();
                level.getChunkSource().addRegionTicket(TICKET, cp, 1, cp);
                boolean ready = level.getChunkSource().getChunkNow(cp.x, cp.z) != null;
                tChunk += System.nanoTime() - t0;
                if (!ready) break;
                lastChunk = ci;
            }
            cols++;
            int local = s.clearCursor & 255;
            int x = cp.getMinBlockX() + (local & 15), z = cp.getMinBlockZ() + (local >> 4);
            s.clearCursor++;
            long dx = x - s.center.getX(), dz = z - s.center.getZ();
            if (dx * dx + dz * dz > r2) continue;
            if (clearColumn(level, m, x, z, !s.built, firstCol ? Long.MAX_VALUE : deadline) < 0) { s.clearCursor--; break; }
            firstCol = false;
        }
        long tAll = System.nanoTime() - tStart;
        if (tAll > 50_000_000L)
            DragonfallKingdoms.LOG.info("[Dragonfall] kingdoms: slow clearing detail {} ms: chunk tickets {} ms, {} columns", tAll / 1_000_000, tChunk / 1_000_000, cols);
        data.setDirty();
    }

    private static boolean naturalLeaves(BlockState st) {
        if (!st.is(net.minecraft.tags.BlockTags.LEAVES)) return false;
        return !st.hasProperty(net.minecraft.world.level.block.LeavesBlock.PERSISTENT) || !st.getValue(net.minecraft.world.level.block.LeavesBlock.PERSISTENT);
    }

    private static boolean treePart(BlockState st) {
        return st.is(net.minecraft.tags.BlockTags.LOGS) || naturalLeaves(st) || st.is(Blocks.VINE) || st.is(Blocks.BEE_NEST)
                || st.is(Blocks.COCOA) || st.is(Blocks.SNOW) || st.is(Blocks.MANGROVE_ROOTS) || st.is(Blocks.MUSHROOM_STEM)
                || st.is(Blocks.RED_MUSHROOM_BLOCK) || st.is(Blocks.BROWN_MUSHROOM_BLOCK);
    }

    /**
     * Removes a tree from one column: when the column's top is natural (non-persistent) leaves or a mushroom cap, or,
     * before the town is built (nothing of ours stands yet), a log. Roofs and log walls of a built town are never
     * touched. Leaves that hung on a removed trunk are taken too (up to 6 blocks out, like leaf decay), so no crown is
     * left floating and nothing decays into dropped saplings and sticks later.
     * Returns blocks removed, or -1 when the tick's time ran out (the column is simply done again next tick).
     */
    private static int clearColumn(ServerLevel level, BlockPos.MutableBlockPos m, int x, int z, boolean preBuild, long deadline) {
        int top = level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z) - 1;
        m.set(x, top, z);
        BlockState first = level.getBlockState(m);
        int snowY = first.is(Blocks.SNOW) ? top : Integer.MIN_VALUE;
        if (snowY == Integer.MIN_VALUE && level.getBlockState(m.above()).is(Blocks.SNOW)) snowY = top + 1; // thin snow is not in the heightmap
        if (first.is(Blocks.SNOW) || first.isAir()) { m.setY(--top); first = level.getBlockState(m); }
        boolean treeTop = naturalLeaves(first) || first.is(Blocks.RED_MUSHROOM_BLOCK) || first.is(Blocks.BROWN_MUSHROOM_BLOCK)
                || (preBuild && first.is(net.minecraft.tags.BlockTags.LOGS));
        int removed = 0;
        List<BlockPos> logs = new java.util.ArrayList<>();
        for (int y = top; y > top - 40; y--) {
            if (System.nanoTime() > deadline) return -1;
            m.setY(y);
            BlockState st = level.getBlockState(m);
            if (st.isAir()) continue;
            if (!treeTop) {
                // not a tree top (a roof...): only natural leaves come out of this column
                if (naturalLeaves(st) || st.is(Blocks.VINE)) {
                    level.setBlock(m, Blocks.AIR.defaultBlockState(), FLAGS);
                    removed++;
                    if (level.getBlockState(m.above()).is(Blocks.SNOW)) level.setBlock(m.above(), Blocks.AIR.defaultBlockState(), FLAGS);
                } else if (st.is(Blocks.GRASS_BLOCK) || st.is(net.minecraft.tags.BlockTags.BASE_STONE_OVERWORLD) || st.is(Blocks.DIRT)) break;
                continue;
            }
            if (!treePart(st)) {
                if (st.is(Blocks.DIRT) && level.getBlockState(m.above()).isAir()) level.setBlock(m, Blocks.GRASS_BLOCK.defaultBlockState(), FLAGS);
                break;
            }
            if (st.is(net.minecraft.tags.BlockTags.LOGS)) logs.add(m.immutable());
            level.setBlock(m, Blocks.AIR.defaultBlockState(), FLAGS);
            removed++;
        }
        if (!logs.isEmpty()) removed += dropHangingLeaves(level, logs, deadline);
        if (removed > 0 && snowY != Integer.MIN_VALUE) {
            m.set(x, snowY, z);
            if (level.getBlockState(m).is(Blocks.SNOW) && !level.getBlockState(m.below()).isFaceSturdy(level, m.below(), net.minecraft.core.Direction.UP))
                level.setBlock(m, Blocks.AIR.defaultBlockState(), FLAGS);
        }
        return removed;
    }

    /** Natural leaves within 6 steps of the removed logs (through other leaves), and the snow on them. */
    private static int dropHangingLeaves(ServerLevel level, List<BlockPos> logs, long deadline) {
        java.util.ArrayDeque<BlockPos> queue = new java.util.ArrayDeque<>();
        java.util.Map<BlockPos, Integer> dist = new java.util.HashMap<>();
        for (BlockPos l : logs) { queue.add(l); dist.put(l, 0); }
        int removed = 0;
        while (!queue.isEmpty() && dist.size() < 4000 && System.nanoTime() < deadline + 2_000_000L) {
            BlockPos p = queue.poll();
            int d = dist.get(p);
            if (d >= 6) continue;
            for (net.minecraft.core.Direction dir : net.minecraft.core.Direction.values()) {
                BlockPos q = p.relative(dir);
                if (dist.containsKey(q) || level.getChunkSource().getChunkNow(q.getX() >> 4, q.getZ() >> 4) == null) continue;
                BlockState st = level.getBlockState(q);
                if (!naturalLeaves(st)) continue;
                dist.put(q, d + 1);
                level.setBlock(q, Blocks.AIR.defaultBlockState(), FLAGS);
                removed++;
                if (level.getBlockState(q.above()).is(Blocks.SNOW)) level.setBlock(q.above(), Blocks.AIR.defaultBlockState(), FLAGS);
                queue.add(q);
            }
        }
        return removed;
    }

    // ---------------------------------------------------------------- levelling (before the town is built)

    private static final int FLAT_FALLOFF = 20;

    /** Flat out to just past the outermost building and its slope ring; then a slope back to the natural ground. */
    private static int flatRadius(KingdomDef def) {
        return Math.max(24, def.coreRadius() - 4 + BLEND);
    }

    /**
     * The town's ground level: median of the surface over the flat area, read from the chunks the tree clearing
     * just loaded (the world generator would cost ~200 ms for the same samples).
     */
    private static int flatLevel(ServerLevel level, BlockPos c, int r) {
        int n = 9, step = Math.max(6, r / 5);
        int[] hs = new int[n * n];
        int k = 0;
        for (int a = 0; a < n; a++)
            for (int b = 0; b < n; b++) {
                int x = c.getX() + (a - n / 2) * step, z = c.getZ() + (b - n / 2) * step;
                if (level.getChunkSource().getChunkNow(x >> 4, z >> 4) == null) continue;
                hs[k++] = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) - 1;
            }
        if (k == 0) return c.getY();
        Arrays.sort(hs, 0, k);
        return Math.max(hs[k / 2], level.getSeaLevel() + 1);
    }

    private static void flattenStep(ServerLevel level, KingdomsData data, KingdomsData.State s, KingdomDef def) {
        int rf = flatRadius(def), rr = rf + FLAT_FALLOFF;
        List<ChunkPos> chunks = clearChunks(s.center, rr);
        if (s.flatY == Integer.MIN_VALUE) {
            s.flatY = flatLevel(level, s.center, rf);
            DragonfallKingdoms.LOG.info("[Dragonfall] kingdom {} levelling its ground to y {} (radius {})", s.id, s.flatY, rf);
        }
        int total = chunks.size() * 256, depth = KConfig.FLATTEN_DEPTH.get();
        long deadline = System.nanoTime() + KConfig.BUILD_MS_PER_TICK.get() * 1_000_000L;
        BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
        int lastChunk = -1;
        boolean firstCol = true;
        while (s.flatCursor < total && System.nanoTime() < deadline) {
            int ci = s.flatCursor >> 8;
            ChunkPos cp = chunks.get(ci);
            if (ci != lastChunk) {
                level.getChunkSource().addRegionTicket(TICKET, cp, 1, cp);
                if (level.getChunkSource().getChunkNow(cp.x, cp.z) == null) break; // wait for it to generate
                lastChunk = ci;
            }
            int local = s.flatCursor & 255;
            int x = cp.getMinBlockX() + (local & 15), z = cp.getMinBlockZ() + (local >> 4);
            s.flatCursor++;
            double d = Math.hypot(x - s.center.getX(), z - s.center.getZ());
            if (d > rr) continue;
            int natural = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) - 1;
            int target = d <= rf ? s.flatY : (int) Math.round(s.flatY + (natural - s.flatY) * ((d - rf) / FLAT_FALLOFF));
            target = Math.max(natural - depth, Math.min(natural + depth, target));
            if (!flatColumn(level, m, x, z, natural, target, firstCol ? Long.MAX_VALUE : deadline)) { s.flatCursor--; break; }
            firstCol = false;
        }
        data.setDirty();
        if (s.flatCursor >= total) {
            s.flattened = true;
            DragonfallKingdoms.LOG.info("[Dragonfall] kingdom {} ground levelled ({} chunks)", s.id, chunks.size());
        }
    }

    /** Ground that levelling may cut away. */
    private static boolean cuttable(BlockState st) {
        if (st.hasBlockEntity()) return false; // chests, spawners... of a ruin: leave them
        // modded grass, dirt and stone (biome mods) are usually only in the mineable tags
        if (st.is(net.minecraft.tags.BlockTags.MINEABLE_WITH_SHOVEL) || st.is(net.minecraft.tags.BlockTags.MINEABLE_WITH_HOE)) return true;
        if (st.is(net.minecraft.tags.BlockTags.MINEABLE_WITH_PICKAXE) && (st.is(net.neoforged.neoforge.common.Tags.Blocks.STONES)
                || st.is(net.neoforged.neoforge.common.Tags.Blocks.SANDSTONE_BLOCKS) || st.getBlock().getDescriptionId().contains("stone"))) return true;
        return st.isAir() || (st.canBeReplaced() && st.getFluidState().isEmpty()) || st.is(net.minecraft.tags.BlockTags.DIRT)
                || st.is(net.minecraft.tags.BlockTags.BASE_STONE_OVERWORLD) || st.is(net.minecraft.tags.BlockTags.SAND)
                || st.is(net.minecraft.tags.BlockTags.TERRACOTTA) || st.is(net.minecraft.tags.BlockTags.LOGS) || st.is(net.minecraft.tags.BlockTags.LEAVES)
                || st.is(net.neoforged.neoforge.common.Tags.Blocks.ORES) || st.is(Blocks.GRAVEL) || st.is(Blocks.SNOW_BLOCK) || st.is(Blocks.SNOW)
                || st.is(Blocks.POWDER_SNOW) || st.is(Blocks.CLAY) || st.is(Blocks.SANDSTONE) || st.is(Blocks.RED_SANDSTONE)
                || st.is(Blocks.CALCITE) || st.is(Blocks.DRIPSTONE_BLOCK) || st.is(Blocks.POINTED_DRIPSTONE) || st.is(Blocks.PACKED_ICE)
                || st.is(Blocks.MUD) || st.is(Blocks.MOSS_BLOCK) || st.is(Blocks.MOSS_CARPET);
    }

    /** The block a levelled column is topped with: the column's own surface kind, so badlands stay orange and deserts sandy. */
    private static BlockState cover(BlockState surf) {
        if (surf.is(net.minecraft.tags.BlockTags.SAND) || surf.is(net.minecraft.tags.BlockTags.TERRACOTTA) || surf.is(Blocks.SNOW_BLOCK)
                || surf.is(Blocks.PODZOL) || surf.is(Blocks.MYCELIUM) || surf.is(Blocks.COARSE_DIRT) || surf.is(Blocks.MUD)) return surf.getBlock().defaultBlockState();
        return Blocks.GRASS_BLOCK.defaultBlockState();
    }

    private static BlockState filler(BlockState cover) {
        if (cover.is(net.minecraft.tags.BlockTags.SAND) || cover.is(net.minecraft.tags.BlockTags.TERRACOTTA)) return cover;
        return Blocks.DIRT.defaultBlockState();
    }

    /** false when the tick's time ran out (the column is done again next tick; cutting and filling are repeatable). */
    private static boolean flatColumn(ServerLevel level, BlockPos.MutableBlockPos m, int x, int z, int top, int target, long deadline) {
        if (top == target) return true;
        m.set(x, top, z);
        BlockState surf = level.getBlockState(m);
        if (!surf.getFluidState().isEmpty() || !cuttable(surf) || surf.isAir()) return true; // water, a structure, or nothing to stand on
        BlockState cover = cover(surf), fill = filler(cover);
        if (top > target) {
            for (int y = top + 2; y > target; y--) { // +2: plants and snow on top
                if (System.nanoTime() > deadline) return false;
                m.setY(y);
                BlockState st = level.getBlockState(m);
                if (st.isAir()) continue;
                if (!cuttable(st)) return true; // something built: leave the rest of this column
                level.setBlock(m, Blocks.AIR.defaultBlockState(), FLAGS);
            }
            m.setY(target);
            if (cuttable(level.getBlockState(m)) && !level.getBlockState(m).isAir()) level.setBlock(m, cover, FLAGS);
        } else {
            m.setY(top);
            level.setBlock(m, fill, FLAGS);
            for (int y = top + 1; y <= target; y++) {
                if (System.nanoTime() > deadline) return false;
                m.setY(y);
                BlockState st = level.getBlockState(m);
                if (!st.isAir() && !(st.canBeReplaced() && st.getFluidState().isEmpty())) return true;
                level.setBlock(m, y == target ? cover : fill, FLAGS);
            }
            m.setY(target + 1);
            BlockState above = level.getBlockState(m);
            if (above.canBeReplaced() && above.getFluidState().isEmpty() && !above.isAir()) level.setBlock(m, Blocks.AIR.defaultBlockState(), FLAGS);
        }
        return true;
    }

    private static void nextBuilding(KingdomsData data, KingdomsData.State s) {
        s.buildIndex++;
        s.blockCursor = 0;
        data.setDirty();
    }

    private static final java.util.Set<String> TERRAIN = java.util.Set.of("grass_block", "dirt", "podzol", "coarse_dirt", "dirt_path",
            "mycelium", "rooted_dirt", "moss_block", "sand", "red_sand", "gravel", "snow_block", "mud");

    /**
     * The blueprint layer that sits at ground level (its top surface = the world's ground block).
     * Uses the blueprint's "groundlevel" tag like Structurize does; without it, the layer (up to the hut's) that
     * holds the most grass/dirt-like blocks; without those, the layer just under the hut block.
     */
    static int groundLayer(Blueprint bp) {
        int anchor = bp.getPrimaryBlockOffset().getY();
        try {
            BlockPos tag = com.ldtteam.structurize.blueprints.v1.BlueprintTagUtils.getFirstPosForTag(bp, "groundlevel");
            if (tag != null) return Math.max(0, Math.min(bp.getSizeY() - 1, anchor + tag.getY()));
        } catch (Throwable ignored) {
            // older/newer Structurize: fall through to the heuristic
        }
        int[] terrain = new int[anchor + 2];
        for (BlockInfo info : bp.getBlockInfoAsList()) {
            int y = info.getPos().getY();
            if (y > anchor + 1 || info.getState() == null) continue;
            if (TERRAIN.contains(BuiltInRegistries.BLOCK.getKey(info.getState().getBlock()).getPath())) terrain[y]++;
        }
        int best = -1;
        for (int y = 0; y < terrain.length; y++) {
            if (terrain[y] >= 10 && (best < 0 || terrain[y] >= terrain[best])) best = y;
        }
        return best >= 0 ? best : Math.max(0, anchor - 1);
    }

    /** Median surface height under the footprint (top solid block, leaves ignored). */
    private static int groundY(ServerLevel level, int x0, int z0, int sx, int sz) {
        int[] hs = new int[9];
        int i = 0;
        for (int a = 0; a < 3; a++) {
            for (int b = 0; b < 3; b++) {
                int x = x0 + (sx - 1) * a / 2, z = z0 + (sz - 1) * b / 2;
                hs[i++] = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) - 1;
            }
        }
        Arrays.sort(hs);
        return hs[4];
    }

    /** Torches, doors, plants, carpets and the like go in the second pass, after their support exists. */
    private static boolean needsSupport(BlockState state) {
        if (state.isAir()) return false;
        if (!state.getFluidState().isEmpty()) return true;
        if (state.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF)) return true;
        return !state.canOcclude() && state.getCollisionShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO).isEmpty();
    }

    private static boolean place(ServerLevel level, BlockPos pos, BlockState state, BlockInfo info, boolean bottom) {
        ResourceLocation id = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        String ns = id.getNamespace(), path = id.getPath();
        if (ns.equals("structurize")) {
            switch (path) {
                case "blocksubstitution":
                    return false; // keep whatever the world has
                case "blocksolidsubstitution":
                    state = Blocks.DIRT.defaultBlockState();
                    if (!level.getBlockState(pos).canBeReplaced()) return false;
                    break;
                case "blockfluidsubstitution":
                    state = Blocks.WATER.defaultBlockState();
                    break;
                case "blocktagsubstitution":
                    state = Blocks.AIR.defaultBlockState();
                    break;
                default:
                    break;
            }
        } else if (ns.equals("minecolonies") && (path.startsWith("blockhut") || path.equals("blockconstructiontape")
                || path.equals("blockwaypoint") || path.contains("decorationcontroller") || path.equals("blockpostbox"))) {
            // colony-only blocks would need a real colony
            state = Blocks.AIR.defaultBlockState();
        }
        if (level.getBlockState(pos) == state) return false;
        if (!level.setBlock(pos, state, FLAGS)) return false;
        if (bottom && !state.isAir()) fillBelow(level, pos.below());
        if (info.hasTileEntityData() && state.hasBlockEntity()) {
            BlockEntity be = level.getBlockEntity(pos);
            if (be != null) {
                try {
                    CompoundTag t = info.getTileEntityData().copy();
                    t.remove("Items"); // no free loot in kingdom chests
                    t.putInt("x", pos.getX());
                    t.putInt("y", pos.getY());
                    t.putInt("z", pos.getZ());
                    be.loadWithComponents(t, level.registryAccess());
                    be.setChanged();
                } catch (Exception e) {
                    DragonfallKingdoms.LOG.debug("[Dragonfall] kingdoms: block entity at {} skipped: {}", pos, e.toString());
                }
            }
        }
        return true;
    }

    /** Stops buildings from floating over a dip: fills air/water under the bottom layer. */
    private static void fillBelow(ServerLevel level, BlockPos pos) {
        for (int i = 0; i < MAX_FILL_DOWN; i++) {
            BlockState below = level.getBlockState(pos);
            if (!below.canBeReplaced()) return;
            level.setBlock(pos, i < 2 ? Blocks.DIRT.defaultBlockState() : Blocks.STONE.defaultBlockState(), FLAGS);
            pos = pos.below();
        }
    }

    private TownBuilder() {}
}
