package dev.dragonfall.kingdoms;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Picks a site for a kingdom on its distance ring and lays out its buildings.
 * Everything here reads the world generator's noise only, so no chunk is generated.
 */
public final class TownPlanner {
    /** y marker of a building whose ground height is decided when the builder reaches it. */
    public static final int UNSET_Y = -30000;
    private static final int ATTEMPTS = 160;
    private static final int GAP = 3;
    /** Half width of the road cross kept free of buildings (roads run 2-4 blocks beside the axis, boards on it). */
    public static final int ROAD_HALF = 5;
    /** Space kept round the town hall for its ring road (road 3 wide, 2 blocks out from the walls). */
    public static final int HALL_RING = 5;

    /** Finds a site in one go (admin command). */
    public static SiteSearch findSite(ServerLevel level, KingdomDef def, Collection<BlockPos> others) {
        SiteSearch search = new SiteSearch(level, def, others);
        while (!search.step(ATTEMPTS)) {
            // runs to completion
        }
        return search;
    }

    /** The ground a town levels and builds on: its flat area plus the slope ring (TownBuilder's flatRadius + falloff). */
    public static int buildRadius(KingdomDef def) {
        return TownBuilder.prepRadius(def);
    }

    /**
     * A site search that can be spread over several ticks (a few noise samples per tick). First the ground: dry,
     * gentle, no high peak; then (kingdoms.20) structures: a candidate whose build area a structure reaches into is
     * moved away from it (up to 5 nudges), else the next candidate is tried; with none clear, the best one is used
     * and the structures' boxes are kept out of the building work.
     */
    public static final class SiteSearch {
        private final ServerLevel level;
        private final KingdomDef def;
        private final List<BlockPos> others;
        private final ChunkGenerator gen;
        private final RandomState rs;
        private final RandomSource rnd;
        private final BlockPos spawn;
        private final int spacing;
        private int tries;
        private boolean done;
        private BlockPos fallback;
        private double bestRough;
        private final List<Cand> cands = new ArrayList<>();
        private int probed = -1;
        private BlockPos result;
        private List<net.minecraft.world.level.levelgen.structure.BoundingBox> keepOut = new ArrayList<>();
        private String note = "";

        private record Cand(double score, BlockPos pos, double rough, boolean extra) {}

        public SiteSearch(ServerLevel level, KingdomDef def, Collection<BlockPos> others) {
            this.level = level;
            this.def = def;
            this.others = new ArrayList<>(others);
            this.gen = level.getChunkSource().getGenerator();
            this.rs = level.getChunkSource().randomState();
            this.rnd = RandomSource.create(level.getSeed() ^ def.id().hashCode() * 0x9E3779B97F4A7C15L);
            this.spawn = level.getSharedSpawnPos();
            this.spacing = KConfig.MIN_KINGDOM_SPACING.get();
        }

        private int probeTicks;
        private long probeStart;

        public KingdomDef def() { return def; }

        private java.util.concurrent.CompletableFuture<Void> job;
        private volatile boolean async;

        /**
         * Called every tick on the server thread: the search itself (terrain noise for ~160 spots and the structures
         * near the best ones, a minute of work on a slow machine) runs on a background worker, so the game keeps its
         * tick rate. Returns true when the search is finished.
         */
        public boolean step(int n) {
            if (job == null) {
                async = true;
                job = java.util.concurrent.CompletableFuture.runAsync(() -> {
                    while (true) {
                        long t0 = System.nanoTime();
                        if (stepNow(Integer.MAX_VALUE)) break;
                        Workers.rest(t0);
                    }
                }, Workers.PLANNER);
            }
            if (!job.isDone()) return false;
            try {
                job.join();
            } catch (Exception ex) {
                DragonfallKingdoms.LOG.error("[Dragonfall] kingdoms: site search for {} failed: {}", def.id(), ex.toString());
                done = true;
            }
            return true;
        }

        /** Tries up to n ground candidates, or one structure check. Returns true when the search is finished. */
        private boolean stepNow(int n) {
            if (probed >= 0) return probeStep();
            // ground checks sample the terrain noise (~50-100 ms each on a slow machine): stop after 20 ms, at least one per tick
            long until = System.nanoTime() + 20_000_000L;
            for (int k = 0; k < n && !done && (k == 0 || System.nanoTime() < until); k++) {
                // still only broken ground after the normal tries: keep looking, in a ring widened by a quarter each side
                boolean extra = tries >= ATTEMPTS;
                if (tries++ >= (bestRough > 3.0 || cands.isEmpty() ? ATTEMPTS * 3 : ATTEMPTS)) { done = true; break; }
                double angle = rnd.nextDouble() * Math.PI * 2;
                int[] ring = ring(extra);
                int dist = ring[0] + (ring[1] > ring[0] ? rnd.nextInt(ring[1] - ring[0] + 1) : 0);
                int x = spawn.getX() + (int) Math.round(Math.cos(angle) * dist);
                int z = spawn.getZ() + (int) Math.round(Math.sin(angle) * dist);
                if (tooClose(x, z)) continue;
                if (fallback == null) fallback = new BlockPos(x, 0, z);
                Site s = evaluate(level, gen, rs, def, x, z);
                if (s == null) continue;
                if (cands.isEmpty() || s.score > cands.get(0).score()) bestRough = s.rough;
                cands.add(new Cand(s.score, new BlockPos(x, s.y, z), s.rough, extra));
                cands.sort((a, b) -> Double.compare(b.score(), a.score()));
                if (cands.size() > 12) cands.remove(cands.size() - 1);
                if (s.biomeMatch && s.heightDiff <= def.maxHeightDiff() / 2 && s.rough <= 1.5 && s.structures == 0 && s.score > 0 && cands.size() >= 4) done = true; // good enough
            }
            if (!done) return false;
            if (cands.isEmpty()) return true;
            probed = 0;
            return false;
        }

        private int[] ring(boolean extra) {
            int lo = def.minDistance(), hi = Math.max(def.minDistance(), def.maxDistance());
            if (extra) { int pad = Math.max(200, (hi - lo + 1) / 4); lo = Math.max(0, lo - pad); hi = hi + pad; }
            return new int[] {lo, hi};
        }

        private boolean tooClose(int x, int z) {
            for (BlockPos o : others) if (Math.hypot(o.getX() - x, o.getZ() - z) < spacing) return true;
            return false;
        }

        /** One candidate per call, within a 30 ms budget: an unfinished check simply runs again next tick (the work done is cached). */
        private boolean probeStep() {
            if (async) return probeStepNow(); // on the background worker: no tick to keep short
            StructureProbe.budget(System.nanoTime() + 30_000_000L);
            try {
                return probeStepNow();
            } catch (StructureProbe.Pending p) {
                return false;
            } finally {
                StructureProbe.budget(Long.MAX_VALUE);
            }
        }

        private boolean probeStepNow() {
            int r = buildRadius(def);
            if (probed >= cands.size()) {
                // nothing clear: the best site, with the structures' boxes kept out of the work
                Cand c = cands.get(0);
                result = c.pos();
                for (StructureProbe.Hit h : StructureProbe.hits(level, c.pos().getX(), c.pos().getZ(), r, c.pos().getY())) keepOut.add(h.box());
                note = "no clear site, keeping out of " + keepOut.size() + " structure pieces";
                return true;
            }
            Cand c = cands.get(probed);
            StringBuilder why = new StringBuilder();
            long t0 = System.nanoTime();
            if (probeTicks++ == 0) probeStart = t0;
            BlockPos at = nudge(c.pos().getX(), c.pos().getZ(), c.pos().getY(), c.rough(), c.extra(), true, why);
            probed++;
            DragonfallKingdoms.LOG.info("[Dragonfall] kingdoms: structure check for {} candidate {}: {} ({}, {} ticks, {} ms)", def.id(), probed,
                    at == null ? "not clear" : "clear", why.length() == 0 ? "nothing in the way" : why, probeTicks, (System.nanoTime() - probeStart) / 1_000_000);
            probeTicks = 0;
            if (at == null) return false;
            result = at;
            note = why.toString();
            return true;
        }

        /**
         * The site at (x, z), moved away from any structure piece reaching into its build area (up to 5 times);
         * null when it can't be cleared or the moved site is no longer a good one.
         */
        public BlockPos nudge(int x, int z, int y, double rough, boolean extra, boolean checkRing, StringBuilder why) {
            int r = buildRadius(def);
            for (int round = 0; round <= 5; round++) {
                List<StructureProbe.Hit> hits = StructureProbe.hits(level, x, z, r, y);
                if (hits.isEmpty()) {
                    if (round > 0) {
                        // the nudged site must still be a good one
                        Site s = evaluate(level, gen, rs, def, x, z);
                        int d = (int) Math.round(Math.hypot(x - spawn.getX(), z - spawn.getZ()));
                        int[] ring = ring(extra);
                        if (s == null || s.rough > Math.max(3.0, rough + 1.0) || s.peak > KConfig.MAX_PEAK.get() || s.dip > KConfig.FILL_DEPTH.get()
                                || checkRing && (d < ring[0] || d > ring[1] || tooClose(x, z))) {
                            why.append(why.length() == 0 ? "" : ", ").append("moved site not usable");
                            return null;
                        }
                        y = s.y;
                    }
                    return new BlockPos(x, y, z);
                }
                if (round == 5) break;
                // move away from the piece that reaches deepest into the town
                double need = 0, ux = 0, uz = 0;
                String what = "";
                for (StructureProbe.Hit h : hits) {
                    var b = h.box();
                    double nx = Math.max(b.minX(), Math.min(x, b.maxX())), nz = Math.max(b.minZ(), Math.min(z, b.maxZ()));
                    double dx = x - nx, dz = z - nz, d = Math.hypot(dx, dz);
                    if (d < 0.5) { dx = x - (b.minX() + b.maxX()) / 2.0; dz = z - (b.minZ() + b.maxZ()) / 2.0; d = Math.hypot(dx, dz); }
                    if (d < 0.5) { dx = Math.cos(rnd.nextDouble() * Math.PI * 2); dz = Math.sin(rnd.nextDouble() * Math.PI * 2); d = 1; }
                    double inside = b.minX() <= x && x <= b.maxX() && b.minZ() <= z && z <= b.maxZ() ? r + Math.max(b.getXSpan(), b.getZSpan()) / 2.0 : r - Math.hypot(x - nx, z - nz);
                    if (inside + 4 > need) { need = inside + 4; ux = dx / d; uz = dz / d; what = h.id(); }
                }
                x += (int) Math.round(ux * need);
                z += (int) Math.round(uz * need);
                why.append(why.length() == 0 ? "" : ", ").append("moved ").append(Math.round(need)).append(" blocks away from ").append(what);
            }
            why.append(why.length() == 0 ? "" : ", ").append("still structures after 5 moves");
            return null;
        }

        public BlockPos result() {
            if (result == null && fallback != null) {
                DragonfallKingdoms.LOG.warn("[Dragonfall] kingdoms: no good site for {}, using a rough one", def.id());
                int y = gen.getBaseHeight(fallback.getX(), fallback.getZ(), Heightmap.Types.WORLD_SURFACE_WG, level, rs);
                result = new BlockPos(fallback.getX(), y, fallback.getZ());
                for (StructureProbe.Hit h : StructureProbe.hits(level, result.getX(), result.getZ(), buildRadius(def), y)) keepOut.add(h.box());
            }
            else if (result != null) DragonfallKingdoms.LOG.info("[Dragonfall] kingdoms: site for {} after {} tries, roughness {}{}", def.id(), tries,
                    String.format("%.1f", bestRough), note.isEmpty() ? "" : " (" + note + ")");
            return result;
        }

        /** Structure piece boxes the town must leave alone (only when no clear site was found). */
        public List<net.minecraft.world.level.levelgen.structure.BoundingBox> keepOut() {
            return keepOut;
        }
    }

    /**
     * Admin test (/kingdoms sitecheck): random spots on a kingdom's ring; how many have usable ground, how many of
     * those have no structure reaching into the build area, and which structures were met. Builds nothing.
     */
    public static String siteCheck(ServerLevel level, KingdomDef def, int samples) {
        ChunkGenerator gen = level.getChunkSource().getGenerator();
        RandomState rs = level.getChunkSource().randomState();
        RandomSource rnd = RandomSource.create(System.nanoTime());
        BlockPos spawn = level.getSharedSpawnPos();
        int r = buildRadius(def), ground = 0, clear = 0;
        java.util.Map<String, Integer> met = new java.util.HashMap<>();
        for (int i = 0; i < samples; i++) {
            double a = rnd.nextDouble() * Math.PI * 2;
            int lo = def.minDistance(), hi = Math.max(lo, def.maxDistance());
            int d = lo + (hi > lo ? rnd.nextInt(hi - lo + 1) : 0);
            int x = spawn.getX() + (int) Math.round(Math.cos(a) * d), z = spawn.getZ() + (int) Math.round(Math.sin(a) * d);
            Site s = evaluate(level, gen, rs, def, x, z);
            if (s == null) continue;
            ground++;
            java.util.Set<String> here = new java.util.TreeSet<>();
            for (StructureProbe.Hit h : StructureProbe.hits(level, x, z, r, s.y)) here.add(h.id());
            if (here.isEmpty()) clear++;
            for (String id : here) met.merge(id, 1, Integer::sum);
        }
        StringBuilder sb = new StringBuilder(def.id() + ": " + samples + " spots, " + ground + " with usable ground, " + clear + " of those clear ("
                + (ground == 0 ? 0 : clear * 100 / ground) + "%)");
        met.entrySet().stream().sorted((x, y) -> y.getValue() - x.getValue()).limit(6)
                .forEach(e -> sb.append("\n  ").append(e.getKey()).append(" x").append(e.getValue()));
        return sb.toString();
    }

    /** Admin test: the nudge from (x, z) for a kingdom, ignoring its distance ring. */
    public static String nudgeTest(ServerLevel level, KingdomDef def, int x, int z) {
        SiteSearch ss = new SiteSearch(level, def, java.util.List.of());
        int y = level.getChunkSource().getGenerator().getBaseHeight(x, z, Heightmap.Types.WORLD_SURFACE_WG, level, level.getChunkSource().randomState());
        StringBuilder why = new StringBuilder();
        BlockPos at = ss.nudge(x, z, y, 10, false, false, why);
        return def.id() + " from " + x + " " + z + ": " + (at == null ? "not clear" : "-> " + at.getX() + " " + at.getZ()) + " (" + (why.length() == 0 ? "nothing in the way" : why) + ")";
    }

    private record Site(double score, int y, int heightDiff, boolean biomeMatch, int structures, double rough, int peak, int dip) {}

    /**
     * Average height step between neighbouring points of a 9x9 grid over the town (spacing about r/4):
     * the five-point check misses hills and ravines between its samples, this catches broken, cliffy ground.
     */
    private static double roughness(ServerLevel level, ChunkGenerator gen, RandomState rs, int x, int z, int r, int[] peakOut) {
        int n = 9, step = Math.max(6, r / 4);
        int[][] h = new int[n][n];
        for (int i = 0; i < n; i++)
            for (int j = 0; j < n; j++)
                h[i][j] = gen.getBaseHeight(x + (i - n / 2) * step, z + (j - n / 2) * step, Heightmap.Types.WORLD_SURFACE_WG, level, rs);
        long sum = 0;
        int pairs = 0;
        for (int i = 0; i < n; i++)
            for (int j = 0; j < n; j++) {
                if (i + 1 < n) { sum += Math.abs(h[i][j] - h[i + 1][j]); pairs++; }
                if (j + 1 < n) { sum += Math.abs(h[i][j] - h[i][j + 1]); pairs++; }
            }
        // kingdoms.20: how far the highest point stands above the town's ground (the lower 40% of the heights) and how
        // far the lowest lies below it, over the grid plus a ring near the edge of the flat area
        int ringR = peakOut[1], ringN = ringR > 0 ? 16 : 0;
        int[] all = new int[n * n + ringN];
        for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) all[i * n + j] = h[i][j];
        for (int i = 0; i < ringN; i++) {
            double a = Math.PI * 2 * i / ringN;
            all[n * n + i] = gen.getBaseHeight(x + (int) Math.round(Math.cos(a) * ringR), z + (int) Math.round(Math.sin(a) * ringR), Heightmap.Types.OCEAN_FLOOR_WG, level, rs);
        }
        java.util.Arrays.sort(all);
        int base = all[(all.length * 2) / 5];
        peakOut[0] = all[all.length - 1] - base;
        peakOut[1] = base - all[0];
        return (double) sum / pairs;
    }

    private static volatile List<Holder<net.minecraft.world.level.levelgen.structure.StructureSet>> surfaceSets;
    private static volatile List<Holder<net.minecraft.world.level.levelgen.structure.StructureSet>> villageSets;

    /** Structure sets that hold a village (vanilla tag or a "village" id): a town never goes on top of one. */
    private static List<Holder<net.minecraft.world.level.levelgen.structure.StructureSet>> villageSets(ServerLevel level) {
        if (villageSets == null) {
            List<Holder<net.minecraft.world.level.levelgen.structure.StructureSet>> villageSets = new ArrayList<>();
            level.registryAccess().registryOrThrow(Registries.STRUCTURE_SET).holders().forEach(h -> {
                boolean village = h.value().structures().stream().anyMatch(e -> e.structure().is(net.minecraft.tags.StructureTags.VILLAGE)
                        || e.structure().unwrapKey().map(k -> k.location().getPath().contains("village")).orElse(false));
                if (village) villageSets.add(h);
            });
            TownPlanner.villageSets = villageSets;
        }
        return villageSets;
    }

    /** A village could start within radius of (x, z). */
    static boolean villageNear(ServerLevel level, int x, int z, int radius) {
        var state = level.getChunkSource().getGeneratorState();
        int cx = x >> 4, cz = z >> 4, r = (radius >> 4) + 1;
        for (var h : villageSets(level)) {
            try {
                if (state.hasStructureChunkInRange(h, cx, cz, r)) return true;
            } catch (Exception ignored) {
                // odd placement types from other mods
            }
        }
        return false;
    }

    /** Structure sets with at least one above-ground structure (villages, outposts, mod ruins), cached per server. */
    private static List<Holder<net.minecraft.world.level.levelgen.structure.StructureSet>> surfaceSets(ServerLevel level) {
        if (surfaceSets == null) {
            List<Holder<net.minecraft.world.level.levelgen.structure.StructureSet>> surfaceSets = new ArrayList<>();
            level.registryAccess().registryOrThrow(Registries.STRUCTURE_SET).holders().forEach(h -> {
                boolean surface = h.value().structures().stream().anyMatch(e -> {
                    var step = e.structure().value().step();
                    return step == net.minecraft.world.level.levelgen.GenerationStep.Decoration.SURFACE_STRUCTURES;
                });
                if (surface) surfaceSets.add(h);
            });
            TownPlanner.surfaceSets = surfaceSets; // published whole: the site search runs on a background thread
        }
        return surfaceSets;
    }

    static void clearCache() {
        surfaceSets = null;
        villageSets = null;
    }

    /** How many surface structure sets may start within radius of (x, z): the town would build over them. */
    static int structuresNear(ServerLevel level, int x, int z, int radius) {
        var state = level.getChunkSource().getGeneratorState();
        int cx = x >> 4, cz = z >> 4, r = (radius >> 4) + 1, n = 0;
        for (var h : surfaceSets(level)) {
            try {
                if (state.hasStructureChunkInRange(h, cx, cz, r)) n++;
            } catch (Exception ignored) {
                // odd placement types from other mods
            }
        }
        return n;
    }

    private static Site evaluate(ServerLevel level, ChunkGenerator gen, RandomState rs, KingdomDef def, int x, int z) {
        int r = Math.max(24, def.coreRadius() / 2);
        int min = Integer.MAX_VALUE, max = Integer.MIN_VALUE, centerY = 0;
        // centre + four corners: enough to reject slopes and water at a fifth of the cost of a full grid
        int[][] samples = {{0, 0}, {-1, -1}, {1, -1}, {-1, 1}, {1, 1}};
        for (int[] sm : samples) {
            {
                int dx = sm[0], dz = sm[1];
                int sx = x + dx * r, sz = z + dz * r;
                int surface = gen.getBaseHeight(sx, sz, Heightmap.Types.WORLD_SURFACE_WG, level, rs);
                int floor = gen.getBaseHeight(sx, sz, Heightmap.Types.OCEAN_FLOOR_WG, level, rs);
                if (surface - floor > 1) return null; // water
                min = Math.min(min, surface);
                max = Math.max(max, surface);
                if (dx == 0 && dz == 0) centerY = surface;
            }
        }
        if (centerY <= gen.getSeaLevel()) return null;
        Holder<Biome> biome = gen.getBiomeSource().getNoiseBiome(QuartPos.fromBlock(x), QuartPos.fromBlock(centerY), QuartPos.fromBlock(z), rs.sampler());
        if (biome.is(BiomeTags.IS_OCEAN) || biome.is(BiomeTags.IS_RIVER) || biome.is(BiomeTags.IS_BEACH)) return null;
        int diff = max - min;
        boolean match = matches(biome, def.biomes());
        if (wet(level, gen, rs, def, x, z)) return null; // never a town standing in the sea or a lake (hard rule)
        // the rest only lowers the score, so a world with few perfect spots still gets a dry town
        boolean village = villageNear(level, x, z, def.coreRadius() + 32);
        int structures = structuresNear(level, x, z, def.coreRadius() + 24);
        int[] peak = {0, (def.coreRadius() + 1) * 17 / 20};
        double rough = roughness(level, gen, rs, x, z, r, peak);
        // a mountain top would be cut down a long way: avoided unless nothing else is found (kingdoms.20)
        double score = (match ? 100 : 0) - diff * 4.0 - rough * 40.0 - structures * 150.0 - (village ? 400 : 0) - (diff > def.maxHeightDiff() * 2 ? 200 : 0)
                - (rough > 3.0 ? 300 : 0) - (peak[0] > KConfig.MAX_PEAK.get() ? 1000 + peak[0] * 10.0 : 0)
                - (peak[1] > KConfig.FILL_DEPTH.get() ? 1000 + peak[1] * 10.0 : 0); // or a deep valley that can't be filled flat
        return new Site(score, centerY, diff, match, structures, rough, peak[0], peak[1]);
    }

    /**
     * Two rings (half and nine tenths of the core radius, 12 points each) and the buffer between town and land:
     * more than 2 of the 24 town points in water, or half the outer points, and the site is a sea or a lake shore.
     * Only run for sites that passed the cheap checks.
     */
    private static boolean wet(ServerLevel level, ChunkGenerator gen, RandomState rs, KingdomDef def, int x, int z) {
        int wetTown = 0, wetOut = 0;
        int[] radii = {def.coreRadius() / 2, def.coreRadius() * 9 / 10, def.coreRadius() + 40};
        for (int ri = 0; ri < radii.length; ri++) {
            for (int i = 0; i < 12; i++) {
                double a = Math.PI * 2 * i / 12 + ri * 0.26;
                int sx = x + (int) Math.round(Math.cos(a) * radii[ri]), sz = z + (int) Math.round(Math.sin(a) * radii[ri]);
                int surface = gen.getBaseHeight(sx, sz, Heightmap.Types.WORLD_SURFACE_WG, level, rs);
                int floor = gen.getBaseHeight(sx, sz, Heightmap.Types.OCEAN_FLOOR_WG, level, rs);
                if (surface - floor > 1) {
                    if (ri < 2) wetTown++;
                    else wetOut++;
                }
            }
            if (wetTown > 2) return true;
        }
        return wetOut >= 6;
    }

    static boolean matches(Holder<Biome> biome, List<String> wanted) {
        for (String w : wanted) {
            try {
                if (w.startsWith("#")) {
                    if (biome.is(TagKey.create(Registries.BIOME, ResourceLocation.parse(w.substring(1))))) return true;
                } else if (biome.is(ResourceKey.create(Registries.BIOME, ResourceLocation.parse(w)))) {
                    return true;
                }
            } catch (Exception ignored) {
                // a bad id in a datapack must not stop placement
            }
        }
        return wanted.isEmpty();
    }

    /** Town hall in the middle, the other buildings packed around it inside the core radius. */
    public static List<KingdomsData.Planned> layout(ServerLevel level, KingdomDef def, BlockPos center, List<net.minecraft.world.level.levelgen.structure.BoundingBox> keepOut) {
        List<KingdomsData.Planned> out = new ArrayList<>();
        List<int[]> used = new ArrayList<>(); // minX, minZ, maxX, maxZ (inclusive)
        int limit = def.coreRadius() - 4;
        List<int[]> candidates = new ArrayList<>();
        for (int dx = -limit; dx <= limit; dx += 4) {
            for (int dz = -limit; dz <= limit; dz += 4) {
                if (dx * dx + dz * dz <= limit * limit) candidates.add(new int[] {dx, dz});
            }
        }
        candidates.sort((a, b) -> Integer.compare(a[0] * a[0] + a[1] * a[1], b[0] * b[0] + b[1] * b[1]));
        var registries = level.registryAccess();
        boolean first = true;
        // the square sits on the crossroads at the centre, the town hall just north of it with a road all round it
        // (kingdoms.18, the layout the pack's author drew); the rest fill in around them, nearest first
        List<String> paths = new ArrayList<>(def.buildings());
        int plazaAt = -1;
        for (int i = 1; i < paths.size(); i++) if (plaza(paths.get(i))) { plazaAt = i; break; }
        int[] hallSize = paths.isEmpty() ? null : Blueprints.size(def.style(), paths.get(0), registries);
        int[] plazaSize = plazaAt < 0 ? null : Blueprints.size(def.style(), paths.get(plazaAt), registries);
        if (hallSize != null && plazaSize != null) {
            int pMinX = center.getX() - plazaSize[0] / 2, pMinZ = center.getZ() - plazaSize[2] / 2;
            int hMinX = center.getX() - hallSize[0] / 2, hMaxZ = pMinZ - 1 - HALL_RING, hMinZ = hMaxZ - hallSize[2] + 1;
            out.add(new KingdomsData.Planned(paths.get(0), new BlockPos(hMinX, UNSET_Y, hMinZ)));
            out.add(new KingdomsData.Planned(paths.get(plazaAt), new BlockPos(pMinX, UNSET_Y, pMinZ)));
            used.add(new int[] {hMinX - HALL_RING, hMinZ - HALL_RING, hMinX + hallSize[0] - 1 + HALL_RING, hMaxZ + HALL_RING});
            used.add(new int[] {pMinX, pMinZ, pMinX + plazaSize[0] - 1, pMinZ + plazaSize[2] - 1});
            paths.remove(plazaAt);
            paths.remove(0);
            first = false;
        }
        for (String path : paths) {
            int[] size = Blueprints.size(def.style(), path, registries);
            if (size == null) continue;
            boolean placed = false;
            for (int[] c : candidates) {
                int minX = center.getX() + c[0] - size[0] / 2;
                int minZ = center.getZ() + c[1] - size[2] / 2;
                int maxX = minX + size[0] - 1, maxZ = minZ + size[2] - 1;
                if (!inside(center, minX, minZ, maxX, maxZ, limit)) continue;
                // the four roads (gate boards to the centre) run in a cross 11 blocks wide: only the town hall may sit on it
                if (!first && !plaza(path) && (minX <= center.getX() + ROAD_HALF && maxX >= center.getX() - ROAD_HALF
                        || minZ <= center.getZ() + ROAD_HALF && maxZ >= center.getZ() - ROAD_HALF)) continue;
                boolean clash = false;
                for (int[] u : used) {
                    if (minX - GAP <= u[2] && maxX + GAP >= u[0] && minZ - GAP <= u[3] && maxZ + GAP >= u[1]) { clash = true; break; }
                }
                for (var b : keepOut) {
                    if (minX - GAP <= b.maxX() && maxX + GAP >= b.minX() && minZ - GAP <= b.maxZ() && maxZ + GAP >= b.minZ()) { clash = true; break; }
                }
                if (clash) continue;
                used.add(new int[] {minX, minZ, maxX, maxZ});
                out.add(new KingdomsData.Planned(path, new BlockPos(minX, UNSET_Y, minZ)));
                placed = true;
                break;
            }
            if (!placed) DragonfallKingdoms.LOG.warn("[Dragonfall] kingdoms: no room for {} in {}", path, def.id());
            first = false;
        }
        return out;
    }

    /**
     * More buildings for a town that moves up a tier (kingdoms.26): placed nearest first around the buildings it
     * already has, in the ring between inner and the new limit, clear of the road cross, kept-out structures and guarded colonies. A
     * blueprint level the style lacks falls back to the next lower one.
     */
    public static List<KingdomsData.Planned> layoutMore(ServerLevel level, KingdomDef def, BlockPos center, List<net.minecraft.world.level.levelgen.structure.BoundingBox> keepOut,
                                                       List<KingdomsData.Planned> existing, List<String> paths, int inner, int limit) {
        var registries = level.registryAccess();
        List<int[]> used = new ArrayList<>();
        for (int i = 0; i < existing.size(); i++) {
            KingdomsData.Planned p = existing.get(i);
            int[] sz = Blueprints.size(def.style(), p.blueprint(), registries);
            if (sz == null) continue;
            int ring = i == 0 ? HALL_RING : 0;
            int x = p.origin().getX(), z = p.origin().getZ();
            used.add(new int[] {x - ring, z - ring, x + sz[0] - 1 + ring, z + sz[2] - 1 + ring});
        }
        List<int[]> candidates = new ArrayList<>();
        for (int dx = -limit; dx <= limit; dx += 4)
            for (int dz = -limit; dz <= limit; dz += 4)
                if (dx * dx + dz * dz <= limit * limit && dx * dx + dz * dz >= inner * inner) candidates.add(new int[] {dx, dz});
        candidates.sort((a, b) -> Integer.compare(a[0] * a[0] + a[1] * a[1], b[0] * b[0] + b[1] * b[1]));
        List<KingdomsData.Planned> out = new ArrayList<>();
        for (String want : paths) {
            String path = want;
            int[] size = Blueprints.size(def.style(), path, registries);
            while (size == null) {
                String lower = lowerLevel(path);
                if (lower == null) break;
                path = lower;
                size = Blueprints.size(def.style(), path, registries);
            }
            if (size == null) continue;
            boolean placed = false;
            for (int[] c : candidates) {
                int minX = center.getX() + c[0] - size[0] / 2;
                int minZ = center.getZ() + c[1] - size[2] / 2;
                int maxX = minX + size[0] - 1, maxZ = minZ + size[2] - 1;
                if (!inside(center, minX, minZ, maxX, maxZ, limit)) continue;
                if (minX <= center.getX() + ROAD_HALF && maxX >= center.getX() - ROAD_HALF
                        || minZ <= center.getZ() + ROAD_HALF && maxZ >= center.getZ() - ROAD_HALF) continue;
                boolean clash = false;
                for (int[] u : used) {
                    if (minX - GAP <= u[2] && maxX + GAP >= u[0] && minZ - GAP <= u[3] && maxZ + GAP >= u[1]) { clash = true; break; }
                }
                if (!clash) for (var b : keepOut) {
                    if (minX - GAP <= b.maxX() && maxX + GAP >= b.minX() && minZ - GAP <= b.maxZ() && maxZ + GAP >= b.minZ()) { clash = true; break; }
                }
                if (clash) continue;
                used.add(new int[] {minX, minZ, maxX, maxZ});
                out.add(new KingdomsData.Planned(path, new BlockPos(minX, UNSET_Y, minZ)));
                placed = true;
                break;
            }
            if (!placed) DragonfallKingdoms.LOG.warn("[Dragonfall] kingdoms: no room for {} in {} (upgrade)", path, def.id());
        }
        return out;
    }

    /** "x/baker3" -> "x/baker2"; null at level 1 or without a number. */
    private static String lowerLevel(String path) {
        int end = path.length(), i = end;
        while (i > 0 && Character.isDigit(path.charAt(i - 1))) i--;
        if (i == end) return null;
        int lvl = Integer.parseInt(path.substring(i));
        return lvl <= 1 ? null : path.substring(0, i) + (lvl - 1);
    }

    /** The central square (citysquare / towncenter): sits beside the town hall, on the road cross, where the roads meet it. */
    static boolean plaza(String path) {
        return path.endsWith("decorations/misc/citysquare") || path.endsWith("decorations/misc/towncenter");
    }

    private static boolean inside(BlockPos c, int minX, int minZ, int maxX, int maxZ, int r) {
        long r2 = (long) r * r;
        for (int x : new int[] {minX, maxX}) {
            for (int z : new int[] {minZ, maxZ}) {
                long dx = x - c.getX(), dz = z - c.getZ();
                if (dx * dx + dz * dz > r2) return false;
            }
        }
        return true;
    }

    private TownPlanner() {}
}
