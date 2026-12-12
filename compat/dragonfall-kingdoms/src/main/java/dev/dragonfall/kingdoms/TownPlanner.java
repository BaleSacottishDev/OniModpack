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
    public static BlockPos findSite(ServerLevel level, KingdomDef def, Collection<BlockPos> others) {
        SiteSearch search = new SiteSearch(level, def, others);
        while (!search.step(ATTEMPTS)) {
            // runs to completion
        }
        return search.result();
    }

    /** A site search that can be spread over several ticks (a few noise samples per tick). */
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
        private BlockPos best;
        private double bestScore = Double.NEGATIVE_INFINITY;
        private BlockPos fallback;
        private double bestRough;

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

        public KingdomDef def() { return def; }

        /** Tries up to n candidates. Returns true when the search is finished. */
        public boolean step(int n) {
            for (int k = 0; k < n && !done; k++) {
                // still only broken ground after the normal tries: keep looking, in a ring widened by a quarter each side
                boolean extra = tries >= ATTEMPTS;
                if (tries++ >= (bestRough > 3.0 || best == null ? ATTEMPTS * 3 : ATTEMPTS)) { done = true; break; }
                double angle = rnd.nextDouble() * Math.PI * 2;
                int lo = def.minDistance(), hi = Math.max(def.minDistance(), def.maxDistance());
                if (extra) { int pad = Math.max(200, (hi - lo + 1) / 4); lo = Math.max(0, lo - pad); hi = hi + pad; }
                int dist = lo + (hi > lo ? rnd.nextInt(hi - lo + 1) : 0);
                int x = spawn.getX() + (int) Math.round(Math.cos(angle) * dist);
                int z = spawn.getZ() + (int) Math.round(Math.sin(angle) * dist);
                boolean tooClose = false;
                for (BlockPos o : others) {
                    if (Math.hypot(o.getX() - x, o.getZ() - z) < spacing) { tooClose = true; break; }
                }
                if (tooClose) continue;
                if (fallback == null) fallback = new BlockPos(x, 0, z);
                Site s = evaluate(level, gen, rs, def, x, z);
                if (s == null) continue;
                if (s.score > bestScore) {
                    bestScore = s.score;
                    best = new BlockPos(x, s.y, z);
                    bestRough = s.rough;
                }
                if (s.biomeMatch && s.heightDiff <= def.maxHeightDiff() / 2 && s.rough <= 1.5 && s.structures == 0 && s.score > 0) done = true; // good enough
            }
            return done;
        }

        public BlockPos result() {
            if (best == null && fallback != null) {
                DragonfallKingdoms.LOG.warn("[Dragonfall] kingdoms: no good site for {}, using a rough one", def.id());
                int y = gen.getBaseHeight(fallback.getX(), fallback.getZ(), Heightmap.Types.WORLD_SURFACE_WG, level, rs);
                best = new BlockPos(fallback.getX(), y, fallback.getZ());
            }
            else if (best != null) DragonfallKingdoms.LOG.info("[Dragonfall] kingdoms: site for {} after {} tries, roughness {}", def.id(), tries, String.format("%.1f", bestRough));
            return best;
        }
    }

    private record Site(double score, int y, int heightDiff, boolean biomeMatch, int structures, double rough) {}

    /**
     * Average height step between neighbouring points of a 9x9 grid over the town (spacing about r/4):
     * the five-point check misses hills and ravines between its samples, this catches broken, cliffy ground.
     */
    private static double roughness(ServerLevel level, ChunkGenerator gen, RandomState rs, int x, int z, int r) {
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
        return (double) sum / pairs;
    }

    private static List<Holder<net.minecraft.world.level.levelgen.structure.StructureSet>> surfaceSets;
    private static List<Holder<net.minecraft.world.level.levelgen.structure.StructureSet>> villageSets;

    /** Structure sets that hold a village (vanilla tag or a "village" id): a town never goes on top of one. */
    private static List<Holder<net.minecraft.world.level.levelgen.structure.StructureSet>> villageSets(ServerLevel level) {
        if (villageSets == null) {
            villageSets = new ArrayList<>();
            level.registryAccess().registryOrThrow(Registries.STRUCTURE_SET).holders().forEach(h -> {
                boolean village = h.value().structures().stream().anyMatch(e -> e.structure().is(net.minecraft.tags.StructureTags.VILLAGE)
                        || e.structure().unwrapKey().map(k -> k.location().getPath().contains("village")).orElse(false));
                if (village) villageSets.add(h);
            });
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
            surfaceSets = new ArrayList<>();
            level.registryAccess().registryOrThrow(Registries.STRUCTURE_SET).holders().forEach(h -> {
                boolean surface = h.value().structures().stream().anyMatch(e -> {
                    var step = e.structure().value().step();
                    return step == net.minecraft.world.level.levelgen.GenerationStep.Decoration.SURFACE_STRUCTURES;
                });
                if (surface) surfaceSets.add(h);
            });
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
        double rough = roughness(level, gen, rs, x, z, r);
        double score = (match ? 100 : 0) - diff * 4.0 - rough * 40.0 - structures * 150.0 - (village ? 400 : 0) - (diff > def.maxHeightDiff() * 2 ? 200 : 0)
                - (rough > 3.0 ? 300 : 0);
        return new Site(score, centerY, diff, match, structures, rough);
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
    public static List<KingdomsData.Planned> layout(ServerLevel level, KingdomDef def, BlockPos center) {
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
