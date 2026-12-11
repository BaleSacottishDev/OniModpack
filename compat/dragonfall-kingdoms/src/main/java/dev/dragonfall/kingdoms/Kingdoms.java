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
        return Math.max(1, (int) Math.ceil(hit.def().territoryRadius() - Math.sqrt(dx * dx + dz * dz)) + 1);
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
        long t0 = System.nanoTime();
        ServerLevel level = server.overworld();
        KingdomsData data = KingdomsData.get(server);
        KingdomsData.State s = data.state(def.id());
        BlockPos center = at != null ? at : TownPlanner.findSite(level, def, otherCenters(data, def.id()));
        if (center == null) {
            DragonfallKingdoms.LOG.error("[Dragonfall] kingdoms: could not find a site for {}", def.id());
            return false;
        }
        long t1 = System.nanoTime();
        s.center = center.immutable();
        s.layout.clear();
        s.layout.addAll(TownPlanner.layout(level, def, center));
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
            Zone z = d <= def.coreRadius() ? Zone.CORE
                    : d <= def.territoryRadius() ? Zone.TERRITORY
                    : d <= def.territoryRadius() + def.bufferRadius() ? Zone.BUFFER : null;
            if (z != null && d < bestD) {
                bestD = d;
                best = new Hit(def, s, z);
            }
        }
        return best;
    }

    /** Once per in-game day: the abstract numbers grow slowly, up to 3x the starting size. */
    public static void dailyGrowth(MinecraftServer server) {
        KingdomsData data = KingdomsData.get(server);
        for (KingdomsData.State s : data.kingdoms.values()) {
            KingdomDef def = KingdomDefs.get(s.id);
            if (def == null || !s.placed()) continue;
            s.population = Math.min(def.population() * 3, Math.max(s.population + 1, Math.round(s.population * 1.005)));
            s.army = Math.min(def.army() * 3, Math.max(s.army + 1, Math.round(s.army * 1.003)));
        }
        data.setDirty();
    }

    private Kingdoms() {}
}
