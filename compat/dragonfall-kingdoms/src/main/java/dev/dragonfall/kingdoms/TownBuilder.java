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
import java.util.Map;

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
    public static boolean tick(ServerLevel level, KingdomsData data) {
        if (level.getGameTime() % SWEEP_EVERY == 0) {
            for (KingdomsData.State st : data.kingdoms.values()) {
                if (st.sweepUntil <= level.getGameTime() || !st.placed()) continue;
                KingdomDef d = KingdomDefs.get(st.id);
                if (d == null) continue;
                int n = sweep(level, st, d);
                if (n > 0) DragonfallKingdoms.LOG.info("[Dragonfall] kingdom {} swept {} more dropped items", st.id, n);
            }
        }
        for (KingdomsData.State s : data.kingdoms.values()) {
            if (!s.placed() || (s.built && (s.cleared || KConfig.CLEAR_RADIUS.get() <= 0) && !finishing(s))) continue;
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
                DragonfallKingdoms.LOG.info("[Dragonfall] kingdoms: slow {} tick {} ms ({}, {} block changes, chunk {})", !s.flattened ? "site preparation" : "tree clearing", dt / 1_000_000, s.id, lastPrepOps, lastPrepChunk);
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

    /** A built town that still has gaps by its gates to wall, streets to pave or lamps to set (kingdoms.29). */
    private static boolean finishing(KingdomsData.State s) {
        return !s.demolish.isEmpty() || s.gatesTier >= 4 && (s.fortVersion < 4 || !s.walled) || !s.streetsDone || s.roadsBuilt < s.layout.size();
    }

    private static void step(ServerLevel level, KingdomsData data, KingdomsData.State s, KingdomDef def) {
        if (!s.demolish.isEmpty()) {
            demolishStep(level, data, s);
            return;
        }
        if (s.built) {
            // kingdoms.29/30: gates of an older version get the gaps beside them filled (also on slopes), and a
            // capital's old city gates come down
            if (s.gatesTier >= 4 && s.fortVersion < 4) {
                int retired = Tiers.retireOldForts(level, s, def);
                int turned = Tiers.reorientTowers(level, s, def);
                s.fortVersion = 4;
                if (turned > 0) {
                    s.built = false; // the turned towers go up again (appended to the layout)
                    s.blockCursor = 0;
                    retired += turned;
                }
                s.walled = false;
                s.wallCursor = 0;
                if (retired > 0) { s.streetsDone = false; s.streetCursor = 0; }
                data.setDirty();
                DragonfallKingdoms.LOG.info("[Dragonfall] kingdom {}: refilling the wall gaps{}", s.id, retired > 0 ? ", taking down " + retired + " old gate/tower pieces" : "");
                return;
            }
            if (s.gatesTier >= 4 && !s.walled) {
                wallStep(level, data, s, def);
                return;
            }
            if (TownRoads.step(level, data, s, def)) return;
            clearStep(level, data, s, KConfig.CLEAR_RADIUS.get());
            return;
        }
        // a new town (kingdoms.20): everything above its ground level is cleared and the ground levelled over the
        // whole build area, then leaves left hanging at its edge come off, then the buildings go up
        // an upgrade (kingdoms.26) prepares the wider ring the same way before its new buildings go up
        if ((s.buildIndex == 0 && s.blockCursor == 0 || s.prepInner > 0 && s.blockCursor == 0) && KConfig.FLATTEN_DEPTH.get() > 0) {
            if (!s.flattened) {
                prepStep(level, data, s, def);
                return;
            }
            if (!s.cleared) {
                edgeLeavesStep(level, data, s, def);
                return;
            }
        }
        if (s.buildIndex >= s.layout.size()) {
            s.built = true;
            s.prepInner = 0;
            data.setDirty();
            // building litter (saplings, sticks, flowers, seeds, blocks) is swept up now and every minute for 8 minutes;
            // what monsters drop is left alone
            int swept = sweep(level, s, def);
            if (swept > 0) DragonfallKingdoms.LOG.info("[Dragonfall] kingdom {} swept {} dropped items", s.id, swept);
            s.sweepUntil = level.getGameTime() + SWEEP_FOR;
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
        boolean rot = Blueprints.rotated(p.blueprint());
        int turns = Blueprints.turns(p.blueprint());
        int sx0 = bp.getSizeX(), sz0 = bp.getSizeZ();
        int sx = rot ? sz0 : sx0, sz = rot ? sx0 : sz0;
        // keep the footprint's chunks loaded and wait (without blocking) until they are generated
        // (plus the slope ring around it, or the third pass would load chunks on the main thread)
        int minCX = (p.origin().getX() - BLEND) >> 4, maxCX = (p.origin().getX() + sx - 1 + BLEND) >> 4;
        int minCZ = (p.origin().getZ() - BLEND) >> 4, maxCZ = (p.origin().getZ() + sz - 1 + BLEND) >> 4;
        ChunkPos mid = new ChunkPos((minCX + maxCX) >> 1, (minCZ + maxCZ) >> 1);
        // the smallest square of full chunks that covers the footprint
        int radius = Math.max(Math.max(maxCX - mid.x, mid.x - minCX), Math.max(maxCZ - mid.z, mid.z - minCZ));
        // one more ring than the footprint: a block change at the edge touches the next chunk, and a chunk that
        // isn't ready then loads on the main thread (1-2 s ticks in the kingdoms.26 client test)
        if (level.getGameTime() % 20 == 0 || s.blockCursor == 0) level.getChunkSource().addRegionTicket(TICKET, mid, radius + 1, mid);
        for (int x = minCX - 1; x <= maxCX + 1; x++) {
            for (int z = minCZ - 1; z <= maxCZ + 1; z++) {
                if (level.getChunkSource().getChunkNow(x, z) == null) return; // hasChunk() is true before generation ends
            }
        }
        boolean fort = p.blueprint().contains("walls/");
        if (p.origin().getY() == TownPlanner.UNSET_Y) {
            // gates and towers stand on the town's ground level, not sunk into the slope at its edge (kingdoms.30)
            int ground = fort && s.flatY != Integer.MIN_VALUE ? s.flatY : groundY(level, p.origin().getX(), p.origin().getZ(), sx, sz);
            BlockPos origin = new BlockPos(p.origin().getX(), ground - groundLayer(bp), p.origin().getZ());
            p = new KingdomsData.Planned(p.blueprint(), origin);
            s.layout.set(s.buildIndex, p);
            data.setDirty();
        }
        long tB = System.nanoTime();
        long tPre = tB - tA;
        List<BlockInfo> blocks = bp.getBlockInfoAsList();
        int fortFloor = fort ? groundLayer(bp) : Integer.MAX_VALUE;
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
            BlockPos rel = info.getPos();
            if (turns != 0) { // quarter turns clockwise: once (x, z) -> (sizeZ-1-z, x)
                int x = rel.getX(), z = rel.getZ();
                rel = switch (turns) {
                    case 1 -> new BlockPos(sz0 - 1 - z, rel.getY(), x);
                    case 2 -> new BlockPos(sx0 - 1 - x, rel.getY(), sz0 - 1 - z);
                    default -> new BlockPos(z, rel.getY(), sx0 - 1 - x);
                };
                state = state.rotate(net.minecraft.world.level.block.Rotation.values()[turns]);
            }
            BlockPos pos = p.origin().offset(rel);
            if (!s.keepOut.isEmpty() && s.keptOut(pos.getX(), pos.getZ())) continue;
            // inside a gate or tower, "keep the world" above the floor would leave the hillside in the passage
            if (fort && rel.getY() > fortFloor && state.getBlock().builtInRegistryHolder().key().location().getPath().equals("blocksubstitution"))
                state = Blocks.AIR.defaultBlockState();
            if (place(level, pos, state, info, rel.getY() == 0)) budget--;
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
                if (!s.keepOut.isEmpty() && s.keptOut(p.origin().getX() + c[0], p.origin().getZ() + c[1])) continue;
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

    // ---------------------------------------------------------------- the capital's wall (kingdoms.28)

    static final int WALL_HEIGHT = 5;
    private static final Map<Integer, int[][]> WALL_COLS = new java.util.HashMap<>();

    /** Columns of a 3-wide ring of radius r (x, z, 1 on the outer band), in order round the circle; the roads stay open. */
    private static synchronized int[][] wallColumns(int r) {
        return WALL_COLS.computeIfAbsent(r, k -> {
            java.util.List<int[]> out = new java.util.ArrayList<>();
            for (int x = -k - 2; x <= k + 2; x++) {
                for (int z = -k - 2; z <= k + 2; z++) {
                    double d = Math.hypot(x, z);
                    if (d < k - 1.5 || d >= k + 1.5 || Math.abs(x) <= 2 || Math.abs(z) <= 2) continue;
                    out.add(new int[] {x, z, d >= k + 0.5 ? 1 : 0});
                }
            }
            out.sort(java.util.Comparator.comparingDouble(c -> Math.atan2(c[1], c[0])));
            return out.toArray(new int[0][]);
        });
    }

    /** {foundation, wall, battlement} in the town's style. */
    private static BlockState[] wallBlocks(String style) {
        return switch (style) {
            case "medievaldarkoak" -> new BlockState[] {Blocks.COBBLED_DEEPSLATE.defaultBlockState(), Blocks.DEEPSLATE_BRICKS.defaultBlockState(), Blocks.DEEPSLATE_BRICKS.defaultBlockState()};
            case "nordic" -> new BlockState[] {Blocks.COBBLESTONE.defaultBlockState(), Blocks.SPRUCE_LOG.defaultBlockState(), Blocks.SPRUCE_LOG.defaultBlockState()};
            default -> new BlockState[] {Blocks.COBBLESTONE.defaultBlockState(), Blocks.STONE_BRICKS.defaultBlockState(), Blocks.STONE_BRICKS.defaultBlockState()};
        };
    }

    /**
     * Builds the wall between the gate and tower pieces a little at a time: 3 blocks thick, WALL_HEIGHT high above the
     * ground, battlements on the outer side, a foundation down to solid ground. Leaves out building footprints,
     * kept-out structures and the area round player colonies.
     */
    /**
     * Short wall pieces either side of every gate, between it and its towers (kingdoms.29): {dx, dz, 0} from the
     * centre, only bare columns get filled.
     */
    private static int[][] gateSegments(ServerLevel level, KingdomsData.State s, KingdomDef def) {
        java.util.List<int[]> out = new java.util.ArrayList<>();
        for (KingdomsData.Planned p : s.layout) {
            String bp = p.blueprint();
            if (!bp.contains("walls/gate/") && !bp.contains("palisade_gate")) continue;
            int[] size = Blueprints.size(def.style(), bp, level.registryAccess());
            if (size == null) continue;
            int gx = p.origin().getX() + size[0] / 2 - s.center.getX(), gz = p.origin().getZ() + size[2] / 2 - s.center.getZ();
            boolean ns = Blueprints.rotated(bp); // the gate line runs along x for a turned gate, along z otherwise
            // a 3-wide wall along the gate line, and the gaps either side of each tower filled the full depth
            // (kingdoms.31); the tower's door side stays open (kingdoms.32)
            for (int a = -3; a <= 3; a++)
                for (int t = 3; t <= 10; t++) {
                    if (Math.abs(a) > 1 && t != 4 && t != 10) continue;
                    for (int sg : new int[] {-1, 1})
                        out.add(ns ? new int[] {gx + sg * t, gz + a, 0} : new int[] {gx + a, gz + sg * t, 0});
                }
        }
        return out.toArray(new int[0][]);
    }

    private static void wallStep(ServerLevel level, KingdomsData data, KingdomsData.State s, KingdomDef def) {
        int r = Tiers.gateRadius(def, s.tier);
        int[][] ring = s.tier >= 5 && s.gatesTier >= 5 ? wallColumns(r) : new int[0][];
        int[][] segs = gateSegments(level, s, def);
        int[][] cols = new int[ring.length + segs.length][];
        System.arraycopy(ring, 0, cols, 0, ring.length);
        System.arraycopy(segs, 0, cols, ring.length, segs.length);
        if (s.wallCursor >= cols.length) {
            s.walled = true;
            data.setDirty();
            DragonfallKingdoms.LOG.info("[Dragonfall] kingdom {} finished its town wall ({} columns, {} beside the gates)", s.id, ring.length, segs.length);
            return;
        }
        List<net.minecraft.world.level.levelgen.structure.BoundingBox> boxes = Tiers.layoutBoxes(level, s, def);
        BlockState[] mat = wallBlocks(def.style());
        int budget = KConfig.BLOCKS_PER_TICK.get();
        long deadline = System.nanoTime() + KConfig.BUILD_MS_PER_TICK.get() * 1_000_000L;
        long lastChunk = Long.MIN_VALUE;
        int cx = s.center.getX(), cz = s.center.getZ();
        BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
        while (s.wallCursor < cols.length && budget > 0 && System.nanoTime() < deadline) {
            int[] c = cols[s.wallCursor];
            int x = cx + c[0], z = cz + c[1];
            long ck = ChunkPos.asLong(x >> 4, z >> 4);
            if (ck != lastChunk) {
                if (!readyAround(level, new ChunkPos(x >> 4, z >> 4))) break;
                lastChunk = ck;
            }
            s.wallCursor++;
            if (s.keptOut(x, z) || s.guarded(x, z)) continue;
            // inside a gate or tower footprint only bare ground is walled (the gaps beside the gate); other buildings are left out
            int inside = 0;
            for (int i = 0; i < boxes.size(); i++) {
                var b = boxes.get(i);
                if (x >= b.minX() && x <= b.maxX() && z >= b.minZ() && z <= b.maxZ()) { inside = s.layout.get(i).blueprint().contains("walls/") ? 1 : 2; break; }
            }
            if (inside == 2) continue;
            int ref = s.flatY != Integer.MIN_VALUE ? s.flatY : s.center.getY() - 1;
            // the ground under any overhang: the battlements on top of a gate or tower reach over the edge of its
            // footprint, so the top block there is part of the tower and the gap below it was never walled (kingdoms.31)
            int g = Math.min(level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) - 1, ref + 12);
            m.set(x, g, z);
            // skip air and anything built above wall height (an overhang), stop at natural ground or a low built block
            while (g > ref - 16) {
                BlockState here = level.getBlockState(m);
                if (!here.isAir() && (natural(here) || g <= ref + WALL_HEIGHT + 1)) break;
                m.setY(--g);
            }
            // something built stands here already (a tower, the gate, or this wall from an earlier pass); natural
            // ground is walled at any height, so a gate on a slope gets no gap beside it (kingdoms.30)
            if (!natural(level.getBlockState(m))) continue;
            // foundation: the ground block and whatever is hollow under it
            for (int y = g, n = 0; n < 8; y--, n++) {
                m.set(x, y, z);
                BlockState here = level.getBlockState(m);
                if (n > 0 && !here.canBeReplaced() && here.getFluidState().isEmpty()) break;
                if (level.setBlock(m, mat[0], FLAGS)) budget--;
            }
            int top = g + WALL_HEIGHT + (c[2] == 1 && ((c[0] + c[1]) & 1) == 0 ? 1 : 0);
            for (int y = g + 1; y <= top; y++) {
                m.set(x, y, z);
                if (!level.getBlockState(m).canBeReplaced()) break; // under a tower's battlements
                if (level.setBlock(m, y > g + WALL_HEIGHT ? mat[2] : mat[1], FLAGS)) budget--;
            }
        }
        data.setDirty();
    }

    /**
     * Takes down retired gate/tower pieces a little at a time (kingdoms.30): everything above the town's ground
     * level in each box goes; built blocks on the ground level itself become grass (the streets are paved again).
     */
    private static void demolishStep(ServerLevel level, KingdomsData data, KingdomsData.State s) {
        int budget = KConfig.BLOCKS_PER_TICK.get();
        long deadline = System.nanoTime() + KConfig.BUILD_MS_PER_TICK.get() * 1_000_000L;
        BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
        long lastChunk = Long.MIN_VALUE;
        while (!s.demolish.isEmpty() && budget > 0 && System.nanoTime() < deadline) {
            var b = s.demolish.get(0);
            int w = b.maxX() - b.minX() + 1, d = b.maxZ() - b.minZ() + 1;
            if (s.demolishCursor >= w * d) {
                s.demolish.remove(0);
                s.demolishCursor = 0;
                if (s.demolish.isEmpty()) DragonfallKingdoms.LOG.info("[Dragonfall] kingdom {} took down its old gates", s.id);
                continue;
            }
            int x = b.minX() + s.demolishCursor % w, z = b.minZ() + s.demolishCursor / w;
            long ck = ChunkPos.asLong(x >> 4, z >> 4);
            if (ck != lastChunk) {
                if (!readyAround(level, new ChunkPos(x >> 4, z >> 4))) break;
                lastChunk = ck;
            }
            s.demolishCursor++;
            if (s.keptOut(x, z) || s.guarded(x, z)) continue;
            for (int y = b.maxY(); y > b.minY(); y--) {
                m.set(x, y, z);
                if (!level.getBlockState(m).isAir() && level.setBlock(m, Blocks.AIR.defaultBlockState(), FLAGS)) budget--;
            }
            m.set(x, b.minY(), z);
            if (!natural(level.getBlockState(m)) && level.setBlock(m, Blocks.GRASS_BLOCK.defaultBlockState(), FLAGS)) budget--;
        }
        data.setDirty();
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
                boolean ready = readyAround(level, cp);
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
        return flatRadius(def, 3);
    }

    /** The same for a town tier (kingdoms.26): a city or capital levels a wider ring. */
    static int flatRadius(KingdomDef def, int tier) {
        return Math.max(24, Tiers.core(def, tier) - 4 + BLEND);
    }

    // ---------------------------------------------------------------- site preparation (kingdoms.20)

    private static final int SWEEP_EVERY = 1200, SWEEP_FOR = 24000, SEAL_DEPTH = 4;
    private static long lastSlowOpLog;
    private static int lastPrepOps, lastPrepChunk;

    /** A single block change that took long: which block and where, at most every 10 s (finds the mod that hooks it). */
    private static void slowOp(KingdomsData.State s, String what, BlockPos pos, BlockState was, long nanos) {
        if (nanos < 20_000_000L) return;
        long now = System.currentTimeMillis();
        if (now - lastSlowOpLog < 10_000) return;
        lastSlowOpLog = now;
        DragonfallKingdoms.LOG.info("[Dragonfall] kingdoms: slow {} of {} at {} {} {} took {} ms ({})", what,
                net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(was.getBlock()), pos.getX(), pos.getY(), pos.getZ(), nanos / 1_000_000, s.id);
    }

    /** Flat area plus the slope ring: the town's build area. */
    static int prepRadius(KingdomDef def) {
        return flatRadius(def) + FLAT_FALLOFF;
    }

    /** Keeps the chunk and its neighbours loaded; true once all nine are fully generated (no main-thread loading). */
    static boolean readyAround(ServerLevel level, ChunkPos cp) {
        return readyAround(level, cp, 1);
    }

    /**
     * True when the chunk and every chunk within ring chunks of it are fully loaded; asks for them otherwise.
     * Site preparation waits for two rings (kingdoms.33): a cut at a chunk edge relights the neighbour, and a
     * neighbour whose own neighbours were missing was finished on the main thread (1.5-2.3 s ticks in singleplayer).
     */
    static boolean readyAround(ServerLevel level, ChunkPos cp, int ring) {
        level.getChunkSource().addRegionTicket(TICKET, cp, ring + 1, cp);
        for (int dx = -ring; dx <= ring; dx++)
            for (int dz = -ring; dz <= ring; dz++)
                if (level.getChunkSource().getChunkNow(cp.x + dx, cp.z + dz) == null) return false;
        return true;
    }

    private static double farCorner(ChunkPos cp, BlockPos c) {
        double dx = Math.max(Math.abs(cp.getMinBlockX() - c.getX()), Math.abs(cp.getMaxBlockX() - c.getX()));
        double dz = Math.max(Math.abs(cp.getMinBlockZ() - c.getZ()), Math.abs(cp.getMaxBlockZ() - c.getZ()));
        return Math.hypot(dx, dz);
    }

    static int prepRadius(KingdomDef def, int tier) {
        return flatRadius(def, tier) + FLAT_FALLOFF;
    }

    /** Building litter on the ground of the build area (not what players threw, not monster drops). */
    static int sweep(ServerLevel level, KingdomsData.State s, KingdomDef def) {
        int r = prepRadius(def, s.tier) + 8;
        var box = new net.minecraft.world.phys.AABB(s.center).inflate(r, 96, r);
        int n = 0;
        for (var item : level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, box)) {
            if (item.getOwner() != null) continue;
            var it = item.getItem();
            if (it.getItem() instanceof net.minecraft.world.item.BlockItem || it.is(net.minecraft.world.item.Items.STICK) || it.is(net.minecraft.world.item.Items.APPLE)) {
                item.discard();
                n++;
            }
        }
        return n;
    }

    /** Leaves, logs, plants, snow and the like: what stands on the ground, not the ground. */
    private static boolean onGround(ServerLevel level, BlockPos pos, BlockState st) {
        if (st.isAir() || !st.getFluidState().isEmpty() || st.hasBlockEntity()) return true;
        if (st.is(net.minecraft.tags.BlockTags.LOGS) || st.is(net.minecraft.tags.BlockTags.LEAVES) || st.is(Blocks.MUSHROOM_STEM)
                || st.is(Blocks.RED_MUSHROOM_BLOCK) || st.is(Blocks.BROWN_MUSHROOM_BLOCK) || st.is(Blocks.CACTUS) || st.is(Blocks.BAMBOO)
                || st.is(Blocks.MANGROVE_ROOTS) || st.is(Blocks.BEE_NEST)) return true;
        return !st.isCollisionShapeFullBlock(level, pos);
    }

    /** The ground's top block under (x, z): below trees, plants, snow and water. */
    private static int groundAt(ServerLevel level, int x, int z) {
        int top = level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z) - 1;
        BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos(x, top, z);
        for (int y = top; y > top - 64 && y > level.getMinBuildHeight(); y--) {
            m.setY(y);
            if (!onGround(level, m, level.getBlockState(m))) return y;
        }
        return top;
    }

    /**
     * Clears and levels the whole build area, a block at a time within the tick's time budget (a single tree or
     * column can never stall a tick). Inside the flat radius the ground goes to the town's level: everything above
     * it is removed (rock, trees, plants, snow, water; blocks holding items and structures kept out are left), hollows
     * below are filled; the slope ring then leans back to the natural ground. Nothing is dropped as items.
     */
    private static void prepStep(ServerLevel level, KingdomsData data, KingdomsData.State s, KingdomDef def) {
        int rf = flatRadius(def, s.tier), rr = rf + FLAT_FALLOFF;
        if (s.flatY == Integer.MIN_VALUE) {
            Integer y = townLevel(level, s.center, rf);
            if (y == null) return; // its sample chunks are still generating
            s.flatY = y;
            data.setDirty();
            DragonfallKingdoms.LOG.info("[Dragonfall] kingdom {} preparing its ground at y {} (flat {} blocks, slope to {})", s.id, s.flatY, rf, rr);
        }
        List<ChunkPos> chunks = clearChunks(s.center, rr);
        int total = chunks.size() * 256;
        long deadline = System.nanoTime() + KConfig.BUILD_MS_PER_TICK.get() * 1_000_000L;
        BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
        int lastChunk = -1, ops = 0;
        int cutMax = KConfig.FLATTEN_DEPTH.get(), fillMax = KConfig.FILL_DEPTH.get();
        while (s.flatCursor < total) {
            if (ops > 0 && System.nanoTime() > deadline) break;
            int ci = s.flatCursor >> 8;
            ChunkPos cp = chunks.get(ci);
            if (ci != lastChunk) {
                if (s.prepInner > 0 && farCorner(cp, s.center) <= s.prepInner) { s.flatCursor = (ci + 1) << 8; s.prepCol = -1; continue; } // the old town
                if (!readyAround(level, cp, 2)) break; // wait for it and two rings of neighbours to generate
                lastChunk = ci;
            }
            int local = s.flatCursor & 255;
            int x = cp.getMinBlockX() + (local & 15), z = cp.getMinBlockZ() + (local >> 4);
            double d = Math.hypot(x - s.center.getX(), z - s.center.getZ());
            if (d > rr || d <= s.prepInner || !s.guards.isEmpty() && s.guarded(x, z)) { s.flatCursor++; s.prepCol = -1; continue; }
            int kept = s.keepOut.isEmpty() ? Integer.MIN_VALUE : s.keptTop(x, z);
            if (s.prepCol != s.flatCursor) {
                // a new column: where its ground is, where it should be, and what tops it
                int top = level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z) - 1;
                int ground = groundAt(level, x, z);
                int target = d <= rf ? s.flatY : (int) Math.round(s.flatY + (ground - s.flatY) * ((d - rf) / FLAT_FALLOFF));
                target = d <= rf ? Math.min(ground + fillMax, target) // the town itself: cut all the way down
                        : Math.max(ground - cutMax, Math.min(ground + fillMax, target));
                // over a structure kept out: only the hill and trees above it go, nothing is filled around it
                if (kept != Integer.MIN_VALUE) target = Math.max(target, kept + 1);
                m.set(x, ground, z);
                BlockState surf = level.getBlockState(m);
                s.prepCol = s.flatCursor;
                s.prepY = top;
                s.prepTarget = target;
                s.prepGround = ground;
                s.prepCover = cover(surf);
                ops++;
            }
            // 1) everything above the target level goes (top down, a block at a time)
            boolean out = false;
            while (s.prepY > s.prepTarget) {
                if (ops > 0 && System.nanoTime() > deadline) { out = true; break; }
                m.set(x, s.prepY, z);
                BlockState st = level.getBlockState(m);
                s.prepY--;
                if (st.isAir()) continue;
                if (st.hasBlockEntity()) {
                    if (d > rf) continue; // the slope keeps chests and the like
                    // a levelled small structure's campfire or chest goes too, without spilling what it holds
                    net.minecraft.world.Clearable.tryClear(level.getBlockEntity(m));
                }
                long o0 = System.nanoTime();
                level.setBlock(m, Blocks.AIR.defaultBlockState(), FLAGS);
                slowOp(s, "cut", m, st, System.nanoTime() - o0);
                ops++;
            }
            if (out) break;
            if (kept != Integer.MIN_VALUE) { s.flatCursor++; s.prepCol = -1; continue; }
            // 2) the ground: filled up to the target, topped with the column's own surface kind
            BlockState cover = s.prepCover, fill = filler(cover);
            for (int y = Math.min(s.prepGround + 1, s.prepTarget); y <= s.prepTarget; y++) {
                m.set(x, y, z);
                BlockState st = level.getBlockState(m);
                if (st.hasBlockEntity()) continue;
                BlockState want = y == s.prepTarget ? cover : fill;
                if (st != want) {
                    long o0 = System.nanoTime();
                    level.setBlock(m, want, FLAGS);
                    slowOp(s, "fill", m, st, System.nanoTime() - o0);
                    ops++;
                }
            }
            // 3) under the floor: lava, water and cave openings a cut hill top laid bare are sealed
            for (int y = s.prepTarget - SEAL_DEPTH; y < s.prepTarget && y < Math.min(s.prepGround + 1, s.prepTarget); y++) {
                m.set(x, y, z);
                BlockState st = level.getBlockState(m);
                if (st.hasBlockEntity() || (!st.isAir() && st.getFluidState().isEmpty())) continue;
                level.setBlock(m, fill, FLAGS);
                ops++;
            }
            s.flatCursor++;
            s.prepCol = -1;
        }
        lastPrepOps = ops;
        lastPrepChunk = lastChunk;
        data.setDirty();
        if (s.flatCursor >= total) {
            s.flattened = true;
            s.cleared = false;
            s.clearCursor = 0;
            DragonfallKingdoms.LOG.info("[Dragonfall] kingdom {} ground prepared ({} chunks)", s.id, chunks.size());
        }
    }

    /**
     * The town's ground level: the lower 40% of the ground heights over the flat area (a hill top is cut down rather
     * than the town built up on fill), read from loaded chunks; null while they are still generating.
     */
    private static Integer townLevel(ServerLevel level, BlockPos c, int r) {
        int n = 9, step = Math.max(6, r / 4);
        int[] hs = new int[n * n];
        int k = 0;
        boolean waiting = false;
        for (int a = 0; a < n; a++)
            for (int b = 0; b < n; b++) {
                int x = c.getX() + (a - n / 2) * step, z = c.getZ() + (b - n / 2) * step;
                if (Math.hypot(x - c.getX(), z - c.getZ()) > r) continue;
                ChunkPos cp = new ChunkPos(x >> 4, z >> 4);
                level.getChunkSource().addRegionTicket(TICKET, cp, 0, cp);
                if (level.getChunkSource().getChunkNow(cp.x, cp.z) == null) { waiting = true; continue; }
                hs[k++] = groundAt(level, x, z);
            }
        if (waiting) return null;
        if (k == 0) return c.getY();
        Arrays.sort(hs, 0, k);
        return Math.max(hs[(k * 2) / 5], level.getSeaLevel() + 1);
    }

    /**
     * Leaves just outside the build area whose tree was cut: a leaf further than 6 steps from any log is removed
     * (instead of decaying into dropped saplings and sticks later), the others get their right distance. Columns are
     * worked inner to outer, twice, within the tick's time budget.
     */
    private static void edgeLeavesStep(ServerLevel level, KingdomsData data, KingdomsData.State s, KingdomDef def) {
        int rr = prepRadius(def, s.tier), ro = rr + 7;
        List<ChunkPos> chunks = clearChunks(s.center, ro);
        int total = chunks.size() * 256 * 2;
        long deadline = System.nanoTime() + KConfig.BUILD_MS_PER_TICK.get() * 1_000_000L;
        BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
        int lastChunk = -1, ops = 0;
        while (s.clearCursor < total) {
            if (ops > 0 && System.nanoTime() > deadline) break;
            int idx = s.clearCursor % (chunks.size() * 256);
            int ci = idx >> 8;
            ChunkPos cp = chunks.get(ci);
            if (ci != lastChunk) {
                if (!readyAround(level, cp)) break;
                lastChunk = ci;
            }
            int local = idx & 255;
            int x = cp.getMinBlockX() + (local & 15), z = cp.getMinBlockZ() + (local >> 4);
            s.clearCursor++;
            double d = Math.hypot(x - s.center.getX(), z - s.center.getZ());
            if (d <= rr - 1 || d > ro || s.keptOut(x, z) || s.guarded(x, z)) continue;
            int top = level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z) - 1;
            for (int y = top; y > top - 40; y--) {
                m.set(x, y, z);
                BlockState st = level.getBlockState(m);
                ops++;
                if (!naturalLeaves(st) || !st.hasProperty(net.minecraft.world.level.block.LeavesBlock.DISTANCE)) {
                    if (!st.isAir() && !onGround(level, m, st)) break; // reached the ground
                    continue;
                }
                int best = 7;
                for (net.minecraft.core.Direction dir : net.minecraft.core.Direction.values()) {
                    BlockPos q = m.relative(dir);
                    if (level.getChunkSource().getChunkNow(q.getX() >> 4, q.getZ() >> 4) == null) { best = 1; break; } // unknown: keep it
                    BlockState n = level.getBlockState(q);
                    if (n.is(net.minecraft.tags.BlockTags.LOGS)) { best = 1; break; }
                    if (n.hasProperty(net.minecraft.world.level.block.LeavesBlock.DISTANCE)) best = Math.min(best, n.getValue(net.minecraft.world.level.block.LeavesBlock.DISTANCE) + 1);
                }
                if (best >= 7) {
                    level.setBlock(m, Blocks.AIR.defaultBlockState(), FLAGS);
                    if (level.getBlockState(m.above()).is(Blocks.SNOW)) level.setBlock(m.above(), Blocks.AIR.defaultBlockState(), FLAGS);
                } else if (best != st.getValue(net.minecraft.world.level.block.LeavesBlock.DISTANCE)) {
                    level.setBlock(m, st.setValue(net.minecraft.world.level.block.LeavesBlock.DISTANCE, best), FLAGS);
                }
            }
        }
        data.setDirty();
        if (s.clearCursor >= total) {
            s.cleared = true;
            DragonfallKingdoms.LOG.info("[Dragonfall] kingdom {} cleared its edge ({} chunks)", s.id, chunks.size());
        }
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
        // pieces anchored at their bottom layer (the nordic palisade) stand on a few layers of "solid substitution"
        // foundation: their ground is the first layer holding a real block (kingdoms.33, the palisade gate stood
        // 3 blocks above the wall)
        int real = Integer.MAX_VALUE;
        for (BlockInfo info : bp.getBlockInfoAsList()) {
            if (info.getState() == null || info.getState().isAir()) continue;
            String path = BuiltInRegistries.BLOCK.getKey(info.getState().getBlock()).getPath();
            if (path.contains("substitution")) continue;
            real = Math.min(real, info.getPos().getY());
        }
        if (real != Integer.MAX_VALUE && real > anchor + 1) return real;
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
                || path.equals("blockwaypoint") || path.contains("decorationcontroller") || path.equals("blockpostbox")
                || path.startsWith("gate_"))) {
            // colony-only blocks would need a real colony; kingdom gates (gate_iron / gate_wood) stay open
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
