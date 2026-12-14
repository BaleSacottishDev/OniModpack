package dev.dragonfall.kingdoms;

import dev.dragonfall.kingdoms.compat.Compat;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;

import java.util.ArrayList;
import java.util.List;

/** Placement, territory lookups and the abstract growth of the kingdoms. */
public final class Kingdoms {
    public enum Zone { CORE, TERRITORY, BUFFER }

    public record Hit(KingdomDef def, KingdomsData.State state, Zone zone) {}

    /** How many more blocks from the centre until the governed land ends (where colonies are allowed). */
    public static int blocksToLeave(Hit hit, BlockPos pos) {
        if (hit.state().landReady()) return LandPlanner.blocksToLeave(hit.state(), pos);
        double dx = pos.getX() - hit.state().center.getX(), dz = pos.getZ() - hit.state().center.getZ();
        return Math.max(1, (int) Math.ceil(Tiers.territory(hit.def(), hit.state()) - Math.sqrt(dx * dx + dz * dz)) + 1);
    }

    /** Places every kingdom that has no site yet. Returns how many were placed. */
    public static int placeAll(MinecraftServer server) {
        int n = 0;
        for (KingdomDef def : KingdomDefs.all()) {
            KingdomsData.State s = KingdomsData.get(server).state(def.id());
            if (!s.placed() && place(server, def, null)) n++;
        }
        return n;
    }

    /** Places one kingdom. at == null means: pick a site on its distance ring. */
    public static boolean place(MinecraftServer server, KingdomDef def, BlockPos at) {
        return place(server, def, at, null);
    }

    /**
     * keepOut: structure pieces the town must leave alone (from the site search); null = work them out here
     * (a site given by an admin is never moved, its structures are just kept out).
     */
    public static boolean place(MinecraftServer server, KingdomDef def, BlockPos at, List<net.minecraft.world.level.levelgen.structure.BoundingBox> keepOut) {
        long t0 = System.nanoTime();
        ServerLevel level = server.overworld();
        KingdomsData data = KingdomsData.get(server);
        KingdomsData.State s = data.state(def.id());
        BlockPos center = at;
        if (center == null) {
            TownPlanner.SiteSearch search = TownPlanner.findSite(level, def, otherCenters(data, def.id()));
            center = search.result();
            keepOut = search.keepOut();
        }
        if (center == null) {
            DragonfallKingdoms.LOG.error("[Dragonfall] kingdoms: could not find a site for {}", def.id());
            return false;
        }
        long t1 = System.nanoTime();
        s.center = center.immutable();
        s.keepOut.clear();
        if (keepOut == null) {
            for (StructureProbe.Hit h : StructureProbe.hits(level, center.getX(), center.getZ(), TownPlanner.buildRadius(def), center.getY())) s.keepOut.add(h.box());
        } else s.keepOut.addAll(keepOut);
        if (!s.keepOut.isEmpty()) DragonfallKingdoms.LOG.info("[Dragonfall] kingdom {}: keeping out of {} structure pieces", def.id(), s.keepOut.size());
        s.layout.clear();
        s.layout.addAll(TownPlanner.layout(level, def, center, s.keepOut));
        s.buildIndex = 0;
        s.blockCursor = 0;
        s.built = s.layout.isEmpty();
        if (s.population <= 0) s.population = def.population();
        if (s.army <= 0) s.army = def.army();
        data.setDirty();
        String display = def.factionName(); // the dedicated server has no mod lang files
        Compat.ensureFaction(level, def, display);
        s.land.clear();
        s.core.clear();
        s.border.clear();
        LandPlanner.start(level, data, s, def);
        DragonfallKingdoms.LOG.info("[Dragonfall] kingdom {} placed at {} {} with {} buildings (site {} ms, layout {} ms)", def.id(), center.getX(), center.getZ(),
                s.layout.size(), (t1 - t0) / 1_000_000, (System.nanoTime() - t1) / 1_000_000);
        return true;
    }

    public static List<BlockPos> otherCenters(KingdomsData data, String except) {
        List<BlockPos> others = new ArrayList<>();
        for (KingdomsData.State o : data.kingdoms.values()) if (o.placed() && !o.id.equals(except)) others.add(o.center);
        return others;
    }

    /** The kingdom whose land contains pos (closest one wins), or null. Overworld only. */
    /** Inside a town's walls (tier 4-5) or its core (tier 1-3): no natural monster spawns there (kingdoms.33). */
    public static boolean inTown(MinecraftServer server, double x, double z) {
        KingdomsData data = KingdomsData.get(server);
        for (KingdomsData.State s : data.kingdoms.values()) {
            if (!s.placed()) continue;
            KingdomDef def = KingdomDefs.get(s.id);
            if (def == null) continue;
            double r = s.tier >= 4 ? Tiers.gateRadius(def, s.tier) : Tiers.core(def, s);
            double dx = x - s.center.getX(), dz = z - s.center.getZ();
            if (dx * dx + dz * dz <= r * r) return true;
        }
        return false;
    }

    public static Hit at(MinecraftServer server, ServerLevel level, BlockPos pos) {
        if (level != server.overworld()) return null;
        KingdomsData data = KingdomsData.get(server);
        Hit best = null;
        double bestD = Double.MAX_VALUE;
        for (KingdomsData.State s : data.kingdoms.values()) {
            if (!s.placed()) continue;
            KingdomDef def = KingdomDefs.get(s.id);
            if (def == null) continue;
            double d = Math.hypot(pos.getX() - s.center.getX(), pos.getZ() - s.center.getZ());
            if (s.landReady()) {
                long ch = net.minecraft.world.level.ChunkPos.asLong(pos.getX() >> 4, pos.getZ() >> 4);
                Zone z = s.core.contains(ch) ? Zone.CORE : s.land.contains(ch) ? Zone.TERRITORY : s.border.contains(ch) ? Zone.BUFFER : null;
                // land beats someone else's border; otherwise the closer centre wins
                double rank = z == null ? 0 : (z == Zone.BUFFER ? 1e9 : 0) + d;
                if (z != null && rank < bestD) {
                    bestD = rank;
                    best = new Hit(def, s, z);
                }
                continue;
            }
            int core = Tiers.core(def, s), land = Tiers.territory(def, s);
            Zone z = d <= core ? Zone.CORE
                    : d <= land ? Zone.TERRITORY
                    : d <= land + def.bufferRadius() ? Zone.BUFFER : null;
            if (z != null && d < bestD) {
                bestD = d;
                best = new Hit(def, s, z);
            }
        }
        return best;
    }

    private Kingdoms() {}
}
