package dev.dragonfall.kingdoms;

import dev.dragonfall.kingdoms.compat.Compat;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * Town tiers (kingdoms.26): 1 camp, 2 village, 3 town (every town so far), 4 city, 5 capital. A tier sets the town's
 * build radius and land; an upgrade levels the wider ring around the old town, adds buildings there and grows the
 * land. Upgrades need prosperity, army and treasury, and wait a number of days after the last one. There are no
 * downgrades: a poor town simply stops growing.
 */
public final class Tiers {
    public static final int MAX = 5;
    private static final double[] CORE = {0.55, 0.75, 1.0, 1.2, 1.4};
    private static final double[] LAND = {0.6, 0.8, 1.0, 1.12, 1.24};
    /** How far a player colony is taken to reach from its centre (MineColonies' starting claim is 4 chunks). */
    public static final int COLONY_REACH = 64;

    private record Job(CompletableFuture<List<StructureProbe.Hit>> probe, List<int[]> guards, boolean free, long started) {}

    private static final Map<String, Job> PENDING = new HashMap<>();

    private static int idx(int tier) {
        return Math.max(1, Math.min(MAX, tier)) - 1;
    }

    public static int core(KingdomDef def, int tier) {
        return (int) Math.round(def.coreRadius() * CORE[idx(tier)]);
    }

    public static int core(KingdomDef def, KingdomsData.State s) {
        return core(def, s.tier);
    }

    public static int territory(KingdomDef def, int tier) {
        return (int) Math.round(def.territoryRadius() * LAND[idx(tier)]);
    }

    public static int territory(KingdomDef def, KingdomsData.State s) {
        return territory(def, s.tier);
    }

    public static long cost(int toTier) {
        return toTier >= 5 ? KConfig.T5_TREASURY.get() : toTier == 4 ? KConfig.T4_TREASURY.get() : 0;
    }

    public static int prosperityNeed(int toTier) {
        return toTier >= 5 ? KConfig.T5_PROSPERITY.get() : toTier == 4 ? KConfig.T4_PROSPERITY.get() : 0;
    }

    public static long armyNeed(KingdomDef def, int toTier) {
        int pct = toTier >= 5 ? KConfig.T5_ARMY.get() : toTier == 4 ? KConfig.T4_ARMY.get() : 0;
        return def.army() * pct / 100;
    }

    public static int waitDays(KingdomsData.State s) {
        return s.ruler != null ? KConfig.GROW_DAYS_RULED.get() : KConfig.GROW_DAYS_NPC.get();
    }

    public static boolean busy(KingdomsData.State s) {
        return PENDING.containsKey(s.id) || !s.built || s.prepInner > 0;
    }

    /** Why the town can't move up a tier now, or null when it can. */
    public static Component blocker(KingdomsData data, KingdomsData.State s, KingdomDef def) {
        if (!KConfig.GROWTH.get()) return Component.translatable("tier.dragonfall_kingdoms.off");
        if (s.tier >= MAX) return Component.translatable("tier.dragonfall_kingdoms.max");
        if (busy(s)) return Component.translatable("tier.dragonfall_kingdoms.building");
        int to = s.tier + 1;
        long left = s.lastUpgradeDay + waitDays(s) - data.day;
        if (s.lastUpgradeDay > 0 && left > 0) return Component.translatable("tier.dragonfall_kingdoms.wait", left);
        if (s.prosperity < prosperityNeed(to)) return Component.translatable("tier.dragonfall_kingdoms.need_prosperity", s.prosperity, prosperityNeed(to));
        if (s.army < armyNeed(def, to)) return Component.translatable("tier.dragonfall_kingdoms.need_army", s.army, armyNeed(def, to));
        if (s.treasury < cost(to)) return Component.translatable("tier.dragonfall_kingdoms.need_treasury", s.treasury, cost(to));
        return null;
    }

    /**
     * Starts an upgrade: looks for structures in the wider ring on a worker thread; the town changes once that is
     * done (see tick). free = an admin's upgrade, no conditions and no cost.
     */
    public static boolean start(MinecraftServer server, KingdomsData data, KingdomsData.State s, KingdomDef def, boolean free) {
        if (!s.placed() || s.tier >= MAX || PENDING.containsKey(s.id)) return false;
        if (!free && blocker(data, s, def) != null) return false;
        ServerLevel level = server.overworld();
        List<int[]> guards = new ArrayList<>();
        int gap = KConfig.COLONY_GAP.get();
        for (Compat.NewColony c : Compat.colonies(level)) {
            if (!c.dim().equals(level.dimension())) continue;
            guards.add(new int[] {c.center().getX(), c.center().getZ(), COLONY_REACH + gap});
        }
        int r = TownBuilder.prepRadius(def, s.tier + 1);
        int x = s.center.getX(), z = s.center.getZ(), y = s.center.getY();
        CompletableFuture<List<StructureProbe.Hit>> probe = CompletableFuture.supplyAsync(() -> StructureProbe.hits(level, x, z, r, y), Workers.PLANNER);
        PENDING.put(s.id, new Job(probe, guards, free, System.nanoTime()));
        DragonfallKingdoms.LOG.info("[Dragonfall] kingdom {}: upgrade to tier {} started (checking structures within {} blocks)", s.id, s.tier + 1, r);
        return true;
    }

    /** Every couple of seconds: applies upgrades whose structure check finished. */
    public static void tick(MinecraftServer server, KingdomsData data) {
        retrofit(server, data);
        if (PENDING.isEmpty()) return;
        var it = PENDING.entrySet().iterator();
        while (it.hasNext()) {
            var e = it.next();
            Job job = e.getValue();
            if (!job.probe().isDone()) continue;
            it.remove();
            KingdomsData.State s = data.kingdoms.get(e.getKey());
            KingdomDef def = KingdomDefs.get(e.getKey());
            if (s == null || def == null || !s.placed()) continue;
            List<StructureProbe.Hit> hits;
            try {
                hits = job.probe().join();
            } catch (Exception ex) {
                DragonfallKingdoms.LOG.error("[Dragonfall] kingdom {}: upgrade structure check failed: {}", s.id, ex.toString());
                continue;
            }
            try {
                apply(server, data, s, def, hits, job);
            } catch (Exception ex) {
                DragonfallKingdoms.LOG.error("[Dragonfall] kingdom {}: upgrade failed: {}", s.id, ex.toString());
            }
        }
    }

    public static void clear() {
        PENDING.clear();
    }

    // ---------------------------------------------------------------- gates, towers and the wall (kingdoms.28)

    /** Gates (and the tier-5 wall) stand on this circle round the centre, just inside the levelled ground. */
    public static int gateRadius(KingdomDef def, int tier) {
        return core(def, tier) - 3;
    }

    /** Ground boxes of every planned building (y ignored). */
    public static List<BoundingBox> layoutBoxes(ServerLevel level, KingdomsData.State s, KingdomDef def) {
        List<BoundingBox> out = new ArrayList<>();
        for (KingdomsData.Planned p : s.layout) {
            int[] size = Blueprints.size(def.style(), p.blueprint(), level.registryAccess());
            if (size == null) { // keeps the index in step with s.layout
                out.add(new BoundingBox(30_000_000, -64, 30_000_000, 30_000_000, 320, 30_000_000));
                continue;
            }
            out.add(new BoundingBox(p.origin().getX(), -64, p.origin().getZ(), p.origin().getX() + size[0] - 1, 320, p.origin().getZ() + size[2] - 1));
        }
        return out;
    }

    /**
     * MineColonies gate and tower pieces for a city (tier 4: a gate on each road with a tower either side) or a
     * capital (tier 5: the same on the wider circle plus 12 towers along the wall). The dwarves borrow the medieval
     * oak stone pieces (their style has none); the illagers use the nordic palisade. Pieces that would land on a
     * building, a kept-out structure or near a player colony are left out.
     */
    static List<KingdomsData.Planned> fortifications(ServerLevel level, KingdomsData.State s, KingdomDef def, int tier) {
        List<KingdomsData.Planned> out = new ArrayList<>();
        if (tier < 4) return out;
        String gate, tower;
        if (def.style().equals("nordic")) {
            gate = "walls/palisade/palisade_gate";
            tower = "walls/palisade/palisade_corner";
        } else {
            String pre = def.style().equals("truedwarven") ? "medievaloak:" : "";
            gate = pre + "walls/gate/gate" + tier;
            tower = pre + "walls/tower/tower" + tier;
        }
        List<BoundingBox> used = layoutBoxes(level, s, def);
        used.addAll(s.keepOut);
        for (int[] g : s.guards) used.add(new BoundingBox(g[0] - g[2], -64, g[1] - g[2], g[0] + g[2], 320, g[1] + g[2]));
        int r = gateRadius(def, tier), cx = s.center.getX(), cz = s.center.getZ();
        int[][] dirs = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        for (int[] d : dirs) {
            boolean ns = d[0] == 0; // a gate's passage runs east-west as drawn; north and south gates are turned
            int gx = cx + d[0] * r, gz = cz + d[1] * r;
            add(level, def, out, used, gate + (ns ? "@90" : ""), gx, gz);
            for (int k : new int[] {-7, 7}) {
                int tx = gx + (ns ? k : 0), tz = gz + (ns ? 0 : k);
                add(level, def, out, used, tower + facing(tower, tx, tz, cx, cz), tx, tz);
            }
        }
        if (tier >= 5) {
            for (int i = 0; i < 12; i++) {
                double a = Math.toRadians(15 + 30 * i);
                int tx = cx + (int) Math.round(r * Math.cos(a)), tz = cz + (int) Math.round(r * Math.sin(a));
                add(level, def, out, used, tower + facing(tower, tx, tz, cx, cz), tx, tz);
            }
        }
        return out;
    }

    private static void add(ServerLevel level, KingdomDef def, List<KingdomsData.Planned> out, List<BoundingBox> used, String path, int x, int z) {
        int[] size = Blueprints.size(def.style(), path, level.registryAccess());
        if (size == null) return;
        int ox = x - size[0] / 2, oz = z - size[2] / 2;
        BoundingBox box = new BoundingBox(ox, -64, oz, ox + size[0] - 1, 320, oz + size[2] - 1);
        for (BoundingBox b : used) {
            if (b.intersects(box)) {
                DragonfallKingdoms.LOG.info("[Dragonfall] kingdom {}: no room for {} at {} {}", def.id(), path, x, z);
                return;
            }
        }
        used.add(box);
        out.add(new KingdomsData.Planned(path, new net.minecraft.core.BlockPos(ox, TownPlanner.UNSET_Y, oz)));
    }

    /**
     * The turn that puts a tower's door towards the town centre (kingdoms.32). MineColonies draws its wall towers
     * with the door on the +x side; a quarter turn clockwise moves it to +z. Palisade corners have no door.
     */
    static String facing(String tower, int x, int z, int cx, int cz) {
        if (!tower.contains("walls/tower/")) return "";
        int dx = cx - x, dz = cz - z;
        if (Math.abs(dx) >= Math.abs(dz)) return dx >= 0 ? "" : "@180";
        return dz >= 0 ? "@90" : "@270";
    }

    /**
     * Towers built before kingdoms.32 all faced east. The ones whose door points away from the centre are retired
     * (taken down) and a turned copy is added at the end of the layout so the builder puts it up again.
     */
    static int reorientTowers(ServerLevel level, KingdomsData.State s, KingdomDef def) {
        int cx = s.center.getX(), cz = s.center.getZ();
        int ref = s.flatY != Integer.MIN_VALUE ? s.flatY : s.center.getY() - 1;
        int n = 0, size0 = s.layout.size();
        for (int i = 0; i < size0; i++) {
            KingdomsData.Planned p = s.layout.get(i);
            String bp = p.blueprint();
            if (bp.startsWith("-") || !bp.contains("walls/tower/")) continue;
            int[] size = Blueprints.size(def.style(), bp, level.registryAccess());
            if (size == null) continue;
            int mx = p.origin().getX() + size[0] / 2, mz = p.origin().getZ() + size[2] / 2;
            String want = Blueprints.base(bp) + facing(bp, mx, mz, cx, cz);
            if (want.equals(bp)) continue;
            int[] ns = Blueprints.size(def.style(), want, level.registryAccess());
            if (ns == null) continue;
            int top = (p.origin().getY() == TownPlanner.UNSET_Y ? ref : p.origin().getY()) + size[1] + 2;
            s.demolish.add(new BoundingBox(p.origin().getX(), ref, p.origin().getZ(), p.origin().getX() + size[0] - 1, Math.max(top, ref + 8), p.origin().getZ() + size[2] - 1));
            s.layout.set(i, new KingdomsData.Planned("-" + bp, p.origin()));
            s.layout.add(new KingdomsData.Planned(want, new net.minecraft.core.BlockPos(mx - ns[0] / 2, TownPlanner.UNSET_Y, mz - ns[2] / 2)));
            n++;
        }
        if (n > 0) s.demolishCursor = 0;
        return n;
    }

    /**
     * Gate and tower pieces left inside the wider circle after a capital upgrade come down (kingdoms.30): they are
     * renamed "-..." in the layout (indexes stay put) and their boxes, plus the short wall beside each old gate,
     * go on the town's demolish list. Returns how many pieces were retired.
     */
    static int retireOldForts(ServerLevel level, KingdomsData.State s, KingdomDef def) {
        if (s.gatesTier < 5) return 0;
        int r = gateRadius(def, s.gatesTier), cx = s.center.getX(), cz = s.center.getZ();
        int ref = s.flatY != Integer.MIN_VALUE ? s.flatY : s.center.getY() - 1;
        int n = 0;
        for (int i = 0; i < s.layout.size(); i++) {
            KingdomsData.Planned p = s.layout.get(i);
            String bp = p.blueprint();
            if (!bp.contains("walls/") || bp.startsWith("-")) continue;
            int[] size = Blueprints.size(def.style(), bp, level.registryAccess());
            if (size == null) continue;
            int ox = p.origin().getX(), oz = p.origin().getZ();
            double mx = ox + size[0] / 2.0, mz = oz + size[2] / 2.0;
            if (Math.hypot(mx - cx, mz - cz) > r - 10) continue; // on the current circle
            int top = (p.origin().getY() == TownPlanner.UNSET_Y ? ref : p.origin().getY()) + size[1] + 2;
            s.demolish.add(new BoundingBox(ox, ref, oz, ox + size[0] - 1, Math.max(top, ref + 8), oz + size[2] - 1));
            if (bp.contains("walls/gate/") || bp.contains("palisade_gate")) {
                int gx = (int) mx, gz = (int) mz, h = ref + TownBuilder.WALL_HEIGHT + 3;
                if (Blueprints.rotated(bp)) s.demolish.add(new BoundingBox(gx - 11, ref, gz - 2, gx + 11, h, gz + 2));
                else s.demolish.add(new BoundingBox(gx - 2, ref, gz - 11, gx + 2, h, gz + 11));
            }
            s.layout.set(i, new KingdomsData.Planned("-" + bp, p.origin()));
            n++;
        }
        if (n > 0) s.demolishCursor = 0;
        return n;
    }

    /** Towns that reached tier 4-5 before kingdoms.28 get their gates, towers and wall now (no new world needed). */
    private static void retrofit(MinecraftServer server, KingdomsData data) {
        ServerLevel level = server.overworld();
        for (KingdomsData.State s : data.kingdoms.values()) {
            if (!s.placed() || s.tier < 4 || s.gatesTier >= s.tier || !s.built || s.prepInner > 0 || PENDING.containsKey(s.id)) continue;
            KingdomDef def = KingdomDefs.get(s.id);
            if (def == null) continue;
            List<KingdomsData.Planned> forts = fortifications(level, s, def, s.tier);
            s.gatesTier = s.tier;
            s.walled = false;
            s.wallCursor = 0;
            s.fortVersion = 4;
            s.streetsDone = false;
            s.streetCursor = 0;
            s.layout.addAll(forts);
            // the ring is levelled already: build straight away, the town keeps working meanwhile
            s.flattened = true;
            s.cleared = true;
            s.prepInner = Math.max(1, core(def, s.tier) - 4);
            s.built = false;
            data.setDirty();
            DragonfallKingdoms.LOG.info("[Dragonfall] kingdom {}: adding {} gate and tower pieces{} to the tier {} town", s.id, forts.size(), s.tier >= 5 ? " and the town wall" : "", s.tier);
        }
    }

    private static void apply(MinecraftServer server, KingdomsData data, KingdomsData.State s, KingdomDef def, List<StructureProbe.Hit> hits, Job job) {
        ServerLevel level = server.overworld();
        int from = s.tier, to = from + 1;
        if (!job.free()) {
            if (blocker(data, s, def) != null) return; // something changed while the check ran
            s.treasury = Math.max(0, s.treasury - cost(to));
        }
        int added = 0;
        for (StructureProbe.Hit h : hits) {
            if (!s.keepOut.contains(h.box())) { s.keepOut.add(h.box()); added++; }
        }
        s.guards.clear();
        s.guards.addAll(job.guards());
        s.tier = to;
        s.lastUpgradeDay = Math.max(1, data.day);
        // the old town stays as it is; only the ring outside its buildings is levelled
        s.prepInner = Math.max(0, core(def, from) - 4);
        // gates and towers first, so the new buildings keep clear of them
        List<KingdomsData.Planned> forts = fortifications(level, s, def, to);
        s.layout.addAll(forts);
        s.gatesTier = to;
        if (to >= 4) { s.walled = false; s.wallCursor = 0; s.fortVersion = 4; }
        int retired = retireOldForts(level, s, def);
        s.streetsDone = false;
        s.streetCursor = 0;
        List<BoundingBox> avoid = new ArrayList<>(s.keepOut);
        for (int[] g : s.guards) avoid.add(new BoundingBox(g[0] - g[2], -64, g[1] - g[2], g[0] + g[2], 320, g[1] + g[2]));
        List<KingdomsData.Planned> more = TownPlanner.layoutMore(level, def, s.center, avoid, s.layout, extraBuildings(def, to), s.prepInner * 3 / 4, core(def, to) - 4);
        s.layout.addAll(more);
        for (KingdomsData.Planned p : more) DragonfallKingdoms.LOG.info("[Dragonfall] kingdom {}: new {} at {} {}", s.id, p.blueprint(), p.origin().getX(), p.origin().getZ());
        s.built = false;
        s.flattened = false;
        s.flatCursor = 0;
        s.prepCol = -1;
        s.cleared = false;
        s.clearCursor = 0;
        data.setDirty();
        LandPlanner.start(level, data, s, def);
        DragonfallKingdoms.LOG.info("[Dragonfall] kingdom {} upgraded to tier {} ({} gate/tower pieces, {} new buildings, {} more structure pieces kept out, {} colonies guarded, {} ms check, {} old pieces to take down)",
                s.id, to, forts.size(), more.size(), added, s.guards.size(), (System.nanoTime() - job.started()) / 1_000_000, retired);
        Economy.newsAll(server, data, Component.translatable("news.dragonfall_kingdoms.upgraded", def.name(),
                Component.translatable("manage.dragonfall_kingdoms.tier." + to)).withStyle(ChatFormatting.GOLD));
    }

    /** NPC towns move up on their own once they meet the conditions (checked once a day). */
    public static void daily(MinecraftServer server, KingdomsData data) {
        for (KingdomsData.State s : data.kingdoms.values()) {
            if (s.ruler != null || !s.placed()) continue;
            KingdomDef def = KingdomDefs.get(s.id);
            if (def == null || blocker(data, s, def) != null) continue;
            start(server, data, s, def, false);
        }
    }

    /**
     * The buildings a tier adds: the kingdom's own list again (no town hall, no square), one blueprint level up for
     * a city and two for a capital where the style has them; 6 for a city, 8 for a capital.
     */
    static List<String> extraBuildings(KingdomDef def, int tier) {
        List<String> base = new ArrayList<>();
        for (int i = 1; i < def.buildings().size(); i++) {
            String p = def.buildings().get(i);
            if (!TownPlanner.plaza(p)) base.add(p);
        }
        int want = tier >= 5 ? 8 : 6, bump = tier >= 5 ? 2 : 1;
        List<String> out = new ArrayList<>();
        for (int i = 0; i < want && !base.isEmpty(); i++) out.add(levelUp(base.get(i % base.size()), bump));
        return out;
    }

    /** "fundamentals/baker2" one level up is "fundamentals/baker3" (capped at 5). */
    static String levelUp(String path, int by) {
        int end = path.length(), i = end;
        while (i > 0 && Character.isDigit(path.charAt(i - 1))) i--;
        if (i == end) return path;
        int lvl = Integer.parseInt(path.substring(i));
        return path.substring(0, i) + Math.min(5, lvl + by);
    }

    private Tiers() {}
}
