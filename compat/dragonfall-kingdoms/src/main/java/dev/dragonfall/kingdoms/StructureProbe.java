package dev.dragonfall.kingdoms;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Works out which structures (any kind, vanilla or modded) the world generator will put near a spot, with their
 * piece boxes, without generating a single chunk: the same placement maths and start generation that
 * ChunkGenerator.createStructures runs, so the answer matches the world. Results per start chunk are cached, so
 * nudging a site a few blocks and asking again is cheap (kingdoms.20).
 */
public final class StructureProbe {
    /** A structure piece box that reaches the town's ground, and the structure's id. */
    public record Hit(String id, BoundingBox box) {}

    /** Structure pieces can sit up to 8 chunks from their start (references only reach that far). */
    private static final int REACH = 8 * 16;
    /** Pieces whose top is this far below the town's ground are underground (mineshafts, ancient cities): ignored. */
    private static final int BELOW = 6;

    /** Structures narrower than this on both axes are not avoided (blocks). */
    static final int SMALL_SPAN = 24;
    private static final Map<Long, List<Hit>> CACHE = new java.util.concurrent.ConcurrentHashMap<>();

    /**
     * Thrown when the time budget ran out before every nearby structure was worked out. What was worked out stays
     * cached, so calling again next tick picks up where it stopped (a first check on a new world loads hundreds of
     * structure templates and took over a minute in one tick on a slow machine).
     */
    public static final class Pending extends RuntimeException {
        Pending() {
            super("structure probe continues next tick", null, false, false);
        }
    }

    // per thread: the site search may run on a background worker while the server thread probes too
    private static final ThreadLocal<long[]> BUDGET = ThreadLocal.withInitial(() -> new long[] {Long.MAX_VALUE, 0});

    /** Limits the next calls on this thread to a time budget (nanoTime deadline); Long.MAX_VALUE = no limit. */
    public static void budget(long deadlineNanos) {
        long[] b = BUDGET.get();
        b[0] = deadlineNanos;
        b[1] = 0;
    }

    static void clearCache() {
        CACHE.clear();
    }

    /** Structure pieces within r blocks (horizontally) of (x, z) whose top reaches groundY - 6 or higher. */
    public static List<Hit> hits(ServerLevel level, int x, int z, int r, int groundY) {
        List<Hit> out = new ArrayList<>();
        ChunkGeneratorStructureState state = level.getChunkSource().getGeneratorState();
        long seed = state.getLevelSeed();
        int cx = x >> 4, cz = z >> 4, rc = ((r + REACH) >> 4) + 1;
        List<Holder<StructureSet>> sets = state.possibleStructureSets();
        for (int si = 0; si < sets.size(); si++) {
            StructureSet set = sets.get(si).value();
            StructurePlacement placement = set.placement();
            try {
                if (placement instanceof RandomSpreadStructurePlacement spread && spread.spacing() > 0) {
                    int sp = spread.spacing();
                    for (int rx = Math.floorDiv(cx - rc, sp); rx <= Math.floorDiv(cx + rc, sp); rx++)
                        for (int rz = Math.floorDiv(cz - rc, sp); rz <= Math.floorDiv(cz + rc, sp); rz++) {
                            ChunkPos p = spread.getPotentialStructureChunk(seed, rx * sp, rz * sp);
                            if (Math.abs(p.x - cx) > rc || Math.abs(p.z - cz) > rc) continue;
                            if (!placement.isStructureChunk(state, p.x, p.z)) continue;
                            collect(level, si, set, p, seed, x, z, r, groundY, out);
                        }
                } else {
                    for (int px = cx - rc; px <= cx + rc; px++)
                        for (int pz = cz - rc; pz <= cz + rc; pz++)
                            if (placement.isStructureChunk(state, px, pz)) collect(level, si, set, new ChunkPos(px, pz), seed, x, z, r, groundY, out);
                }
            } catch (Pending p) {
                throw p;
            } catch (Exception ex) {
                // an odd placement or structure type of some mod: that set is skipped, the town keeps its other checks
                DragonfallKingdoms.LOG.debug("[Dragonfall] kingdoms: structure probe skipped a set: {}", ex.toString());
            }
        }
        return out;
    }

    private static void collect(ServerLevel level, int si, StructureSet set, ChunkPos p, long seed, int x, int z, int r, int groundY, List<Hit> out) {
        long key = p.toLong() * 31 + si;
        List<Hit> all = CACHE.get(key);
        if (all == null) {
            // out of time: stop here, but always work out at least one structure per call so the check moves on
            long[] budget = BUDGET.get();
            if (budget[1] != 0 && System.nanoTime() > budget[0]) throw new Pending();
            budget[1] = 1;
            all = new ArrayList<>();
            StructureStart start = start(level, set, p, seed);
            if (start != null) {
                String id = start.getStructure() == null ? "?" : level.registryAccess().registryOrThrow(Registries.STRUCTURE).getKey(start.getStructure()) + "";
                // a small structure (a camp, a grave, a well) is levelled with the town; only big ones are avoided.
                // Small = its pieces together cover less ground than SMALL_SPAN x SMALL_SPAN (a camp's tents may be
                // spread wide, but each is tiny)
                long area = 0;
                for (StructurePiece piece : start.getPieces()) {
                    BoundingBox b = piece.getBoundingBox();
                    area += (long) b.getXSpan() * b.getZSpan();
                }
                if (area >= (long) SMALL_SPAN * SMALL_SPAN)
                    for (StructurePiece piece : start.getPieces()) all.add(new Hit(id, piece.getBoundingBox()));
            }
            if (CACHE.size() > 20000) CACHE.clear();
            CACHE.put(key, all);
        }
        long r2 = (long) r * r;
        for (Hit h : all) {
            BoundingBox b = h.box();
            if (b.maxY() < groundY - BELOW) continue;
            long dx = Math.max(Math.max(b.minX() - x, x - b.maxX()), 0), dz = Math.max(Math.max(b.minZ() - z, z - b.maxZ()), 0);
            if (dx * dx + dz * dz <= r2) out.add(h);
        }
    }

    /** The start the generator makes in chunk p for this set (same choice as ChunkGenerator.createStructures), or null. */
    private static StructureStart start(ServerLevel level, StructureSet set, ChunkPos p, long seed) {
        List<StructureSet.StructureSelectionEntry> list = new ArrayList<>(set.structures());
        if (list.isEmpty()) return null;
        if (list.size() == 1) return generate(level, list.get(0), p, seed);
        WorldgenRandom rnd = new WorldgenRandom(new LegacyRandomSource(0L));
        rnd.setLargeFeatureSeed(seed, p.x, p.z);
        int total = 0;
        for (var e : list) total += e.weight();
        while (!list.isEmpty()) {
            int j = rnd.nextInt(total), k = 0;
            for (var e : list) {
                j -= e.weight();
                if (j < 0) break;
                k++;
            }
            var chosen = list.get(k);
            StructureStart s = generate(level, chosen, p, seed);
            if (s != null) return s;
            list.remove(k);
            total -= chosen.weight();
        }
        return null;
    }

    private static StructureStart generate(ServerLevel level, StructureSet.StructureSelectionEntry entry, ChunkPos p, long seed) {
        Structure structure = entry.structure().value();
        ChunkGenerator gen = level.getChunkSource().getGenerator();
        var biomes = structure.biomes();
        java.util.function.Predicate<Holder<Biome>> ok = biomes::contains;
        long t0 = System.nanoTime();
        StructureStart s = structure.generate(level.registryAccess(), gen, gen.getBiomeSource(), level.getChunkSource().randomState(),
                level.getStructureManager(), seed, p, 0, level, ok);
        // on the add-on's own thread: rest as long as the work took, so the check uses at most half a core and
        // world generation for the players keeps up (kingdoms.26)
        if (Thread.currentThread().getName().startsWith("Dragonfall-Kingdoms-Planner")) {
            long ms = Math.min(500, (System.nanoTime() - t0) / 1_000_000);
            if (ms > 0) {
                try {
                    Thread.sleep(ms);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }
        return s.isValid() ? s : null;
    }

    private StructureProbe() {}
}
