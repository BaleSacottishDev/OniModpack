package dev.dragonfall.kingdoms;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** World state of all kingdoms and every player's standing with them. Stored in the overworld's data folder. */
public final class KingdomsData extends SavedData {
    private static final String NAME = "dragonfall_kingdoms";

    /** A building of the layout: blueprint path inside the MineColonies jar and the world position of its corner. */
    public record Planned(String blueprint, BlockPos origin) {}

    public static final class State {
        public final String id;
        public BlockPos center;
        public final List<Planned> layout = new ArrayList<>();
        public int buildIndex;     // next building to paste
        public int blockCursor;    // next block inside that building
        public boolean built;
        public boolean cleared;    // trees inside the town cleared after building
        public int clearCursor;    // next chunk to clear
        public boolean flattened;  // town ground levelled before building
        public int flatCursor;     // next column to level
        public int flatY = Integer.MIN_VALUE;
        /** Structure pieces inside the build area that the town leaves alone (kingdoms.20, only when no clear site was found). */
        public final List<net.minecraft.world.level.levelgen.structure.BoundingBox> keepOut = new ArrayList<>();
        /** Game time until which dropped building litter is swept up now and then (kingdoms.20). */
        public long sweepUntil;
        /** Column of the site preparation being worked on, and how far down it got (not saved: a restart redoes the column). */
        public transient int prepCol = -1, prepY, prepTarget, prepGround;
        public transient net.minecraft.world.level.block.state.BlockState prepCover;

        /** Inside (or one block next to) a structure piece the town must not touch. */
        /** The highest top of the structure pieces kept out at (x, z), or Integer.MIN_VALUE where there are none. */
        public int keptTop(int x, int z) {
            int top = Integer.MIN_VALUE;
            for (var b : keepOut)
                if (x >= b.minX() - 1 && x <= b.maxX() + 1 && z >= b.minZ() - 1 && z <= b.maxZ() + 1) top = Math.max(top, b.maxY());
            return top;
        }

        public boolean keptOut(int x, int z) {
            for (var b : keepOut)
                if (x >= b.minX() - 1 && x <= b.maxX() + 1 && z >= b.minZ() - 1 && z <= b.maxZ() + 1) return true;
            return false;
        }

        public long population;
        public long army;
        public long lastTopUp;
        /** Governed land as chunk longs (core included), found by LandPlanner; empty until it ran. */
        public final java.util.Set<Long> land = new java.util.HashSet<>();
        /** The town core: chunks of land within the core radius plus every building's chunks. */
        public final java.util.Set<Long> core = new java.util.HashSet<>();
        /** Border chunks around the land (not saved, rebuilt from land). */
        public final java.util.Set<Long> border = new java.util.HashSet<>();
        public boolean landReady() { return !land.isEmpty(); }
        // --- economy (phase 2); ecoReady false = a world from phase 1, Economy fills the defaults on the first day
        public boolean ecoReady;
        public long treasury;
        public long food;
        /** Food units fed to soldiers and brought by supply depots today, and the totals of the last full day (kingdoms.34). */
        public long soldierFoodToday, depotFoodToday, soldierFoodDay, depotFoodDay;
        public int soldiersFedDay, soldiersFedToday;
        public long materials;
        public int satisfaction = 60;
        public int prosperity;
        /** Tax rate in percent of the base rate (events raise or cut it). */
        public int taxRate = 100;
        /** Economy days run so far (events end on these days, so /kingdoms sim step works too). */
        public long ecoDay;
        /** Economy day until which a raid's damage slows the town (round C). */
        public long unrestUntil;
        public final List<Event> events = new ArrayList<>();
        // --- phase 3: notice boards, rule by a player, sieges
        /** Notice boards placed in this town (pos -> true for the town hall board). */
        public final Map<BlockPos, Boolean> boards = new LinkedHashMap<>();
        /** Player who conquered and rules the kingdom, or null (NPC rule). */
        public UUID ruler;
        public String rulerName = "";
        /** Real time (ms) the ruler was last seen online. */
        public long rulerSeen;
        /** Tax rate in percent the ruler set (the base rate events move from). */
        public int baseTax = 100;
        /** Spurs owed to the ruler (their share of the kingdom's income), collected at the town hall board. */
        public long rulerPurse;
        public int unrestDays;
        /** Dragon roosts, caves and monster lairs found in the kingdom's land: {x, z, kind(0 dragon, 1 lair)} + structure id. */
        public final List<int[]> lairs = new ArrayList<>();
        public final List<String> lairIds = new ArrayList<>();
        public boolean lairsScanned;
        /** Gate boards that already got their path (kingdoms.11). */
        public final java.util.Set<Long> paved = new java.util.HashSet<>();
        /** Town tier 1-5 (kingdoms.26). Towns saved before tiers existed are tier 3. */
        public int tier = 3;
        /** Town NPC bookkeeping (kingdoms.60): rare goods sold today/this week, hires and enchants per day, bounties. */
        public net.minecraft.nbt.CompoundTag shop = new net.minecraft.nbt.CompoundTag();
        public long lastUpgradeDay;
        /** While an upgrade levels a wider ring: columns closer than this are left alone. 0 = level everything. */
        public int prepInner;
        /** Highest tier whose gates and towers were added to the layout (kingdoms.28), and the tier-5 town wall. */
        public int gatesTier;
        public boolean walled;
        public int wallCursor;
        /** kingdoms.29: wall version (1 = gaps by the gates filled), streets (ring road, lamps) and paths to buildings. */
        public int fortVersion;
        /** Old gate/tower pieces (and the wall beside them) still to take down after an upgrade (kingdoms.30). */
        public final List<net.minecraft.world.level.levelgen.structure.BoundingBox> demolish = new ArrayList<>();
        public int demolishCursor;
        public boolean streetsDone;
        public int streetCursor;
        public int roadsBuilt;
        /** Player colonies a growing town keeps clear of: x, z, radius. */
        public final List<int[]> guards = new ArrayList<>();
        /** Built, or built and growing (an upgrade keeps the old town working: NPCs, boards, sieges). */
        public boolean ready() { return built || prepInner > 0; }
        public boolean guarded(int x, int z) {
            for (int[] g : guards) {
                long dx = x - g[0], dz = z - g[1];
                if (dx * dx + dz * dz <= (long) g[2] * g[2]) return true;
            }
            return false;
        }
        // a running siege (not saved: a restart ends it)
        public UUID siegeBy;
        public int siegeKills;
        public int siegeHoldTicks;
        public long siegeLastSeen;

        State(String id) { this.id = id; }

        CompoundTag save() {
            CompoundTag t = new CompoundTag();
            t.putString("id", id);
            if (center != null) t.put("center", NbtUtils.writeBlockPos(center));
            ListTag l = new ListTag();
            for (Planned p : layout) {
                CompoundTag pt = new CompoundTag();
                pt.putString("bp", p.blueprint());
                pt.put("pos", NbtUtils.writeBlockPos(p.origin()));
                l.add(pt);
            }
            t.put("layout", l);
            t.putInt("buildIndex", buildIndex);
            t.putInt("blockCursor", blockCursor);
            t.putBoolean("built", built);
            t.putBoolean("cleared", cleared);
            t.putInt("clearCursor", clearCursor);
            t.putBoolean("flattened", flattened);
            t.putInt("flatCursor", flatCursor);
            t.putInt("flatY", flatY);
            int[] ko = new int[keepOut.size() * 6];
            for (int i = 0; i < keepOut.size(); i++) {
                var b = keepOut.get(i);
                ko[i * 6] = b.minX(); ko[i * 6 + 1] = b.minY(); ko[i * 6 + 2] = b.minZ();
                ko[i * 6 + 3] = b.maxX(); ko[i * 6 + 4] = b.maxY(); ko[i * 6 + 5] = b.maxZ();
            }
            t.putIntArray("keepOut", ko);
            int[] dm = new int[demolish.size() * 6];
            for (int i = 0; i < demolish.size(); i++) {
                var b = demolish.get(i);
                dm[i * 6] = b.minX(); dm[i * 6 + 1] = b.minY(); dm[i * 6 + 2] = b.minZ();
                dm[i * 6 + 3] = b.maxX(); dm[i * 6 + 4] = b.maxY(); dm[i * 6 + 5] = b.maxZ();
            }
            t.putIntArray("demolish", dm);
            t.putInt("demolishCursor", demolishCursor);
            t.putLong("sweepUntil", sweepUntil);
            t.putLong("population", population);
            t.putLong("army", army);
            t.putLongArray("land", land.stream().mapToLong(Long::longValue).toArray());
            t.putLongArray("core", core.stream().mapToLong(Long::longValue).toArray());
            t.putBoolean("ecoReady", ecoReady);
            t.putLong("treasury", treasury);
            t.putLong("food", food);
            t.putLongArray("supply", new long[] {soldierFoodToday, depotFoodToday, soldierFoodDay, depotFoodDay, soldiersFedDay, soldiersFedToday});
            t.putLong("materials", materials);
            t.putInt("satisfaction", satisfaction);
            t.putInt("prosperity", prosperity);
            t.putInt("taxRate", taxRate);
            t.putLong("ecoDay", ecoDay);
            t.putLong("unrestUntil", unrestUntil);
            ListTag ev = new ListTag();
            for (Event e : events) ev.add(e.save());
            t.put("events", ev);
            ListTag bl = new ListTag();
            boards.forEach((pos, hall) -> {
                CompoundTag b = new CompoundTag();
                b.put("pos", NbtUtils.writeBlockPos(pos));
                b.putBoolean("hall", hall);
                bl.add(b);
            });
            t.put("boards", bl);
            if (ruler != null) t.putUUID("ruler", ruler);
            t.putString("rulerName", rulerName);
            t.putLong("rulerSeen", rulerSeen);
            t.putInt("baseTax", baseTax);
            t.putLong("rulerPurse", rulerPurse);
            t.putInt("unrestDays", unrestDays);
            ListTag lr = new ListTag();
            for (int i = 0; i < lairs.size(); i++) {
                CompoundTag lt = new CompoundTag();
                lt.putIntArray("p", lairs.get(i));
                lt.putString("id", lairIds.get(i));
                lr.add(lt);
            }
            t.put("lairs", lr);
            t.putBoolean("lairsScanned", lairsScanned);
            t.putLongArray("paved2", paved.stream().mapToLong(Long::longValue).toArray());
            t.putInt("tier", tier);
            t.put("shop", shop);
            t.putLong("lastUpgradeDay", lastUpgradeDay);
            t.putInt("prepInner", prepInner);
            t.putInt("gatesTier", gatesTier);
            t.putBoolean("walled", walled);
            t.putInt("wallCursor", wallCursor);
            t.putInt("fortVersion", fortVersion);
            t.putBoolean("streetsDone", streetsDone);
            t.putInt("streetCursor", streetCursor);
            t.putInt("roadsBuilt", roadsBuilt);
            int[] ga = new int[guards.size() * 3];
            for (int i = 0; i < guards.size(); i++) System.arraycopy(guards.get(i), 0, ga, i * 3, 3);
            t.putIntArray("guards", ga);
            return t;
        }

        static State load(CompoundTag t) {
            State s = new State(t.getString("id"));
            NbtUtils.readBlockPos(t, "center").ifPresent(p -> s.center = p);
            for (Tag e : t.getList("layout", Tag.TAG_COMPOUND)) {
                CompoundTag pt = (CompoundTag) e;
                NbtUtils.readBlockPos(pt, "pos").ifPresent(p -> s.layout.add(new Planned(pt.getString("bp"), p)));
            }
            s.buildIndex = t.getInt("buildIndex");
            s.blockCursor = t.getInt("blockCursor");
            s.built = t.getBoolean("built");
            s.cleared = t.getBoolean("cleared");
            s.clearCursor = t.getInt("clearCursor");
            // towns saved before kingdoms.17 that already started building are never levelled
            s.flattened = t.contains("flattened") ? t.getBoolean("flattened") : (s.built || s.buildIndex > 0 || s.blockCursor > 0);
            s.flatCursor = t.getInt("flatCursor");
            s.flatY = t.contains("flatY") ? t.getInt("flatY") : Integer.MIN_VALUE;
            int[] ko = t.getIntArray("keepOut");
            for (int i = 0; i + 5 < ko.length; i += 6)
                s.keepOut.add(new net.minecraft.world.level.levelgen.structure.BoundingBox(ko[i], ko[i + 1], ko[i + 2], ko[i + 3], ko[i + 4], ko[i + 5]));
            int[] dm = t.getIntArray("demolish");
            for (int i = 0; i + 5 < dm.length; i += 6)
                s.demolish.add(new net.minecraft.world.level.levelgen.structure.BoundingBox(dm[i], dm[i + 1], dm[i + 2], dm[i + 3], dm[i + 4], dm[i + 5]));
            s.demolishCursor = t.getInt("demolishCursor");
            s.sweepUntil = t.getLong("sweepUntil");
            s.population = t.getLong("population");
            s.army = t.getLong("army");
            for (long c : t.getLongArray("land")) s.land.add(c);
            for (long c : t.getLongArray("core")) s.core.add(c);
            s.ecoReady = t.getBoolean("ecoReady");
            s.treasury = t.getLong("treasury");
            s.food = t.getLong("food");
            long[] sup = t.getLongArray("supply");
            if (sup.length >= 6) {
                s.soldierFoodToday = sup[0]; s.depotFoodToday = sup[1]; s.soldierFoodDay = sup[2]; s.depotFoodDay = sup[3];
                s.soldiersFedDay = (int) sup[4]; s.soldiersFedToday = (int) sup[5];
            }
            s.materials = t.getLong("materials");
            if (t.contains("satisfaction")) s.satisfaction = t.getInt("satisfaction");
            s.prosperity = t.getInt("prosperity");
            if (t.contains("taxRate")) s.taxRate = t.getInt("taxRate");
            s.ecoDay = t.getLong("ecoDay");
            s.unrestUntil = t.getLong("unrestUntil");
            for (Tag e : t.getList("events", Tag.TAG_COMPOUND)) s.events.add(Event.load((CompoundTag) e));
            for (Tag e : t.getList("boards", Tag.TAG_COMPOUND)) {
                CompoundTag b = (CompoundTag) e;
                NbtUtils.readBlockPos(b, "pos").ifPresent(pos -> s.boards.put(pos, b.getBoolean("hall")));
            }
            if (t.hasUUID("ruler")) s.ruler = t.getUUID("ruler");
            s.rulerName = t.getString("rulerName");
            s.rulerSeen = t.getLong("rulerSeen");
            if (t.contains("baseTax")) s.baseTax = t.getInt("baseTax");
            s.rulerPurse = t.getLong("rulerPurse");
            s.unrestDays = t.getInt("unrestDays");
            for (Tag e : t.getList("lairs", Tag.TAG_COMPOUND)) {
                CompoundTag l = (CompoundTag) e;
                int[] a = l.getIntArray("p");
                if (a.length == 3) {
                    s.lairs.add(a);
                    s.lairIds.add(l.getString("id"));
                }
            }
            s.lairsScanned = t.getBoolean("lairsScanned");
            for (long v : t.getLongArray("paved2")) s.paved.add(v);
            s.shop = t.getCompound("shop");
            if (t.contains("tier")) s.tier = Math.max(1, Math.min(5, t.getInt("tier")));
            s.lastUpgradeDay = t.getLong("lastUpgradeDay");
            s.prepInner = t.getInt("prepInner");
            s.gatesTier = t.getInt("gatesTier");
            s.walled = t.getBoolean("walled");
            s.wallCursor = t.getInt("wallCursor");
            s.fortVersion = t.getInt("fortVersion");
            s.streetsDone = t.getBoolean("streetsDone");
            s.streetCursor = t.getInt("streetCursor");
            s.roadsBuilt = t.getInt("roadsBuilt");
            int[] ga = t.getIntArray("guards");
            for (int i = 0; i + 2 < ga.length; i += 3) s.guards.add(new int[] {ga[i], ga[i + 1], ga[i + 2]});
            return s;
        }

        public boolean placed() { return center != null; }
    }

    /** A running kingdom event: kind (see Economy.EventKind), the day it ends, progress toward its goal and who helped. */
    public static final class Event {
        public String kind;
        public long endsDay;
        public long goal;
        public long progress;
        /** Where a threat is (lair or the kingdom centre); what = structure or mob group id. Unused by other events. */
        public int x, z;
        public String what = "";
        public final Map<UUID, Long> helpers = new HashMap<>();
        public final java.util.Set<UUID> rewarded = new java.util.HashSet<>();

        CompoundTag save() {
            CompoundTag t = new CompoundTag();
            t.putString("kind", kind);
            t.putLong("endsDay", endsDay);
            t.putLong("goal", goal);
            t.putLong("progress", progress);
            t.putInt("x", x);
            t.putInt("z", z);
            t.putString("what", what);
            CompoundTag h = new CompoundTag();
            helpers.forEach((u, v) -> h.putLong(u.toString(), v));
            t.put("helpers", h);
            ListTag r = new ListTag();
            for (UUID u : rewarded) r.add(net.minecraft.nbt.StringTag.valueOf(u.toString()));
            t.put("rewarded", r);
            return t;
        }

        static Event load(CompoundTag t) {
            Event e = new Event();
            e.kind = t.getString("kind");
            e.endsDay = t.getLong("endsDay");
            e.goal = t.getLong("goal");
            e.progress = t.getLong("progress");
            e.x = t.getInt("x");
            e.z = t.getInt("z");
            e.what = t.getString("what");
            CompoundTag h = t.getCompound("helpers");
            for (String k : h.getAllKeys()) e.helpers.put(UUID.fromString(k), h.getLong(k));
            for (Tag x : t.getList("rewarded", Tag.TAG_STRING)) e.rewarded.add(UUID.fromString(x.getAsString()));
            return e;
        }
    }

    /** One player's dealings with one kingdom beyond reputation: taxes, service, visits. */
    public static final class PlayerK {
        public long debt;        // spurs owed
        public int daysOwed;     // tax days not paid in full
        public int taxDays;      // tax days charged so far
        public int paidDays;     // tax days settled so far
        public int service;      // service points (events helped)
        public boolean visited;
        public long envoyDay = -100;

        CompoundTag save() {
            CompoundTag t = new CompoundTag();
            t.putLong("debt", debt);
            t.putInt("daysOwed", daysOwed);
            t.putInt("taxDays", taxDays);
            t.putInt("paidDays", paidDays);
            t.putInt("service", service);
            t.putBoolean("visited", visited);
            t.putLong("envoyDay", envoyDay);
            return t;
        }

        static PlayerK load(CompoundTag t) {
            PlayerK k = new PlayerK();
            k.debt = t.getLong("debt");
            k.daysOwed = t.getInt("daysOwed");
            k.taxDays = t.getInt("taxDays");
            k.paidDays = t.getInt("paidDays");
            k.service = t.getInt("service");
            k.visited = t.getBoolean("visited");
            if (t.contains("envoyDay")) k.envoyDay = t.getLong("envoyDay");
            return k;
        }
    }

    public final Map<String, State> kingdoms = new LinkedHashMap<>();

    // --- phase 3: diplomacy, wars, caravans, raids
    /** Days since phase 3 started counting (one per in-game day). */
    public long day;
    /** "a|b" (sorted ids) -> relation score -100..100. */
    public final Map<String, Integer> relations = new HashMap<>();
    /** "a|b" -> the day a peace treaty ends. */
    public final Map<String, Long> treaties = new HashMap<>();
    public final List<War> wars = new ArrayList<>();
    public final List<Caravan> caravans = new ArrayList<>();
    public int nextCaravanId = 1;
    /** "dimension#colonyId" -> day of the last illager raid on that colony. */
    public final Map<String, Long> colonyRaids = new HashMap<>();
    /** player -> kingdom id whose war levy they joined. */
    public final Map<UUID, String> levy = new HashMap<>();
    /** Soldiers of a player who left a family stay with it (kingdoms.34): old owner -> "new owner;family team", for soldiers not loaded then. */
    public final Map<UUID, String> soldierHandover = new HashMap<>();
    /** Army uniforms (kingdoms.36): family -> its uniform templates. */
    public final Map<UUID, List<Army.Uniform>> uniforms = new HashMap<>();
    /** Recruits group -> uniform id it wears. */
    public final Map<UUID, String> groupUniform = new HashMap<>();

    public static String pair(String a, String b) {
        return a.compareTo(b) < 0 ? a + "|" + b : b + "|" + a;
    }

    public static final class War {
        public String a, b;
        public long startDay;
        public int scoreA, scoreB;
        public long armyA, armyB;
        public long lastBattleDay = -1;

        public boolean involves(String k) { return a.equals(k) || b.equals(k); }
        public String other(String k) { return a.equals(k) ? b : a; }

        CompoundTag save() {
            CompoundTag t = new CompoundTag();
            t.putString("a", a);
            t.putString("b", b);
            t.putLong("start", startDay);
            t.putInt("sa", scoreA);
            t.putInt("sb", scoreB);
            t.putLong("aa", armyA);
            t.putLong("ab", armyB);
            t.putLong("lb", lastBattleDay);
            return t;
        }

        static War load(CompoundTag t) {
            War w = new War();
            w.a = t.getString("a");
            w.b = t.getString("b");
            w.startDay = t.getLong("start");
            w.scoreA = t.getInt("sa");
            w.scoreB = t.getInt("sb");
            w.armyA = t.getLong("aa");
            w.armyB = t.getLong("ab");
            w.lastBattleDay = t.getLong("lb");
            return w;
        }
    }

    /** Goods on the road between two kingdoms. progress 0..1 along the straight line from -> to. */
    public static final class Caravan {
        public int id;
        public String from, to, tag;
        public long amount, value;
        public double progress;
        /** Live entities while a player is near (not saved). */
        public final List<UUID> live = new ArrayList<>();
        public final java.util.Set<UUID> escorts = new java.util.HashSet<>();

        CompoundTag save() {
            CompoundTag t = new CompoundTag();
            t.putInt("id", id);
            t.putString("from", from);
            t.putString("to", to);
            t.putString("tag", tag);
            t.putLong("amount", amount);
            t.putLong("value", value);
            t.putDouble("progress", progress);
            return t;
        }

        static Caravan load(CompoundTag t) {
            Caravan c = new Caravan();
            c.id = t.getInt("id");
            c.from = t.getString("from");
            c.to = t.getString("to");
            c.tag = t.getString("tag");
            c.amount = t.getLong("amount");
            c.value = t.getLong("value");
            c.progress = t.getDouble("progress");
            return c;
        }
    }
    /** player -> kingdom -> taxes, service and visits. */
    public final Map<UUID, Map<String, PlayerK>> players = new HashMap<>();
    /** player -> ticks played since the last tax day (taxes only count while online). */
    public final Map<UUID, Integer> onlineTicks = new HashMap<>();
    /** Players who turned kingdom news off. */
    public final java.util.Set<UUID> newsOff = new java.util.HashSet<>();

    public PlayerK player(UUID u, String kingdom) {
        return players.computeIfAbsent(u, x -> new HashMap<>()).computeIfAbsent(kingdom, x -> new PlayerK());
    }
    /** player -> kingdom -> reputation. An entry exists once the starting value was applied. */
    public final Map<UUID, Map<String, Integer>> reputation = new HashMap<>();
    /** player -> kingdom -> granted rank (citizen / noble / ruler). */
    public final Map<UUID, Map<String, Status>> ranks = new HashMap<>();
    public boolean autoPlacementDone;

    /** A family = one player Recruits faction. Its reputation, ranks, taxes and rule are kept under its own id. */
    public static final class FamilyRec {
        public String faction = "";
        public String name = "";
        public String pendingName = "";   // a new faction name waiting for the leader's confirmation
        public UUID leader;
        public String leaderName = "";

        CompoundTag save() {
            CompoundTag t = new CompoundTag();
            t.putString("faction", faction);
            t.putString("name", name);
            t.putString("pendingName", pendingName);
            if (leader != null) t.putUUID("leader", leader);
            t.putString("leaderName", leaderName);
            return t;
        }

        static FamilyRec load(CompoundTag t) {
            FamilyRec f = new FamilyRec();
            f.faction = t.getString("faction");
            f.name = t.getString("name");
            f.pendingName = t.getString("pendingName");
            if (t.hasUUID("leader")) f.leader = t.getUUID("leader");
            f.leaderName = t.getString("leaderName");
            return f;
        }
    }
    /** family id -> its record. */
    public final Map<UUID, FamilyRec> families = new HashMap<>();
    /** player -> the family they currently belong to (absent = a family of one, keyed by the player's own id). */
    public final Map<UUID, UUID> familyOf = new HashMap<>();
    public boolean familiesMigrated;

    public State state(String id) {
        return kingdoms.computeIfAbsent(id, State::new);
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag ks = new ListTag();
        for (State s : kingdoms.values()) ks.add(s.save());
        tag.put("kingdoms", ks);
        CompoundTag rep = new CompoundTag();
        reputation.forEach((u, m) -> {
            CompoundTag pm = new CompoundTag();
            m.forEach(pm::putInt);
            rep.put(u.toString(), pm);
        });
        tag.put("reputation", rep);
        CompoundTag rk = new CompoundTag();
        ranks.forEach((u, m) -> {
            CompoundTag pm = new CompoundTag();
            m.forEach((k, v) -> pm.putString(k, v.name()));
            rk.put(u.toString(), pm);
        });
        tag.put("ranks", rk);
        tag.putBoolean("autoPlacementDone", autoPlacementDone);
        CompoundTag fam = new CompoundTag();
        families.forEach((u, f) -> fam.put(u.toString(), f.save()));
        tag.put("families", fam);
        CompoundTag fo = new CompoundTag();
        familyOf.forEach((u, f) -> fo.putUUID(u.toString(), f));
        tag.put("familyOf", fo);
        tag.putBoolean("familiesMigrated", familiesMigrated);
        CompoundTag pl = new CompoundTag();
        players.forEach((u, m) -> {
            CompoundTag pm = new CompoundTag();
            m.forEach((k, v) -> pm.put(k, v.save()));
            pl.put(u.toString(), pm);
        });
        tag.put("players", pl);
        CompoundTag on = new CompoundTag();
        onlineTicks.forEach((u, v) -> on.putInt(u.toString(), v));
        tag.put("onlineTicks", on);
        ListTag no = new ListTag();
        for (UUID u : newsOff) no.add(net.minecraft.nbt.StringTag.valueOf(u.toString()));
        tag.put("newsOff", no);
        tag.putLong("day", day);
        CompoundTag rel = new CompoundTag();
        relations.forEach(rel::putInt);
        tag.put("relations", rel);
        CompoundTag tr = new CompoundTag();
        treaties.forEach(tr::putLong);
        tag.put("treaties", tr);
        ListTag wl = new ListTag();
        for (War w : wars) wl.add(w.save());
        tag.put("wars", wl);
        ListTag cl = new ListTag();
        for (Caravan c : caravans) cl.add(c.save());
        tag.put("caravans", cl);
        tag.putInt("nextCaravanId", nextCaravanId);
        CompoundTag cr = new CompoundTag();
        colonyRaids.forEach(cr::putLong);
        tag.put("colonyRaids", cr);
        CompoundTag lv = new CompoundTag();
        levy.forEach((u, k) -> lv.putString(u.toString(), k));
        tag.put("levy", lv);
        CompoundTag ho = new CompoundTag();
        soldierHandover.forEach((u, v) -> ho.putString(u.toString(), v));
        tag.put("soldierHandover", ho);
        CompoundTag un = new CompoundTag();
        uniforms.forEach((fid, list) -> {
            ListTag l = new ListTag();
            for (Army.Uniform u : list) l.add(u.save(registries));
            un.put(fid.toString(), l);
        });
        tag.put("uniforms", un);
        CompoundTag gu = new CompoundTag();
        groupUniform.forEach((g, id) -> gu.putString(g.toString(), id));
        tag.put("groupUniform", gu);
        return tag;
    }

    private static KingdomsData load(CompoundTag tag, HolderLookup.Provider registries) {
        KingdomsData d = new KingdomsData();
        for (Tag e : tag.getList("kingdoms", Tag.TAG_COMPOUND)) {
            State s = State.load((CompoundTag) e);
            d.kingdoms.put(s.id, s);
        }
        CompoundTag rep = tag.getCompound("reputation");
        for (String k : rep.getAllKeys()) {
            CompoundTag pm = rep.getCompound(k);
            Map<String, Integer> m = new HashMap<>();
            for (String kid : pm.getAllKeys()) m.put(kid, pm.getInt(kid));
            d.reputation.put(UUID.fromString(k), m);
        }
        CompoundTag rk = tag.getCompound("ranks");
        for (String k : rk.getAllKeys()) {
            CompoundTag pm = rk.getCompound(k);
            Map<String, Status> m = new HashMap<>();
            for (String kid : pm.getAllKeys()) {
                try { m.put(kid, Status.valueOf(pm.getString(kid))); } catch (IllegalArgumentException ignored) {}
            }
            d.ranks.put(UUID.fromString(k), m);
        }
        d.autoPlacementDone = tag.getBoolean("autoPlacementDone");
        CompoundTag fam = tag.getCompound("families");
        for (String k : fam.getAllKeys()) d.families.put(UUID.fromString(k), FamilyRec.load(fam.getCompound(k)));
        CompoundTag fo = tag.getCompound("familyOf");
        for (String k : fo.getAllKeys()) d.familyOf.put(UUID.fromString(k), fo.getUUID(k));
        d.familiesMigrated = tag.getBoolean("familiesMigrated");
        CompoundTag pl = tag.getCompound("players");
        for (String k : pl.getAllKeys()) {
            CompoundTag pm = pl.getCompound(k);
            Map<String, PlayerK> m = new HashMap<>();
            for (String kid : pm.getAllKeys()) m.put(kid, PlayerK.load(pm.getCompound(kid)));
            d.players.put(UUID.fromString(k), m);
        }
        CompoundTag on = tag.getCompound("onlineTicks");
        for (String k : on.getAllKeys()) d.onlineTicks.put(UUID.fromString(k), on.getInt(k));
        for (Tag x : tag.getList("newsOff", Tag.TAG_STRING)) d.newsOff.add(UUID.fromString(x.getAsString()));
        d.day = tag.getLong("day");
        CompoundTag rel = tag.getCompound("relations");
        for (String k : rel.getAllKeys()) d.relations.put(k, rel.getInt(k));
        CompoundTag tr = tag.getCompound("treaties");
        for (String k : tr.getAllKeys()) d.treaties.put(k, tr.getLong(k));
        for (Tag e : tag.getList("wars", Tag.TAG_COMPOUND)) d.wars.add(War.load((CompoundTag) e));
        for (Tag e : tag.getList("caravans", Tag.TAG_COMPOUND)) d.caravans.add(Caravan.load((CompoundTag) e));
        d.nextCaravanId = Math.max(1, tag.getInt("nextCaravanId"));
        CompoundTag cr = tag.getCompound("colonyRaids");
        for (String k : cr.getAllKeys()) d.colonyRaids.put(k, cr.getLong(k));
        CompoundTag lv = tag.getCompound("levy");
        for (String k : lv.getAllKeys()) d.levy.put(UUID.fromString(k), lv.getString(k));
        CompoundTag ho = tag.getCompound("soldierHandover");
        for (String k : ho.getAllKeys()) d.soldierHandover.put(UUID.fromString(k), ho.getString(k));
        CompoundTag un = tag.getCompound("uniforms");
        for (String k : un.getAllKeys()) {
            List<Army.Uniform> list = new ArrayList<>();
            for (Tag e : un.getList(k, Tag.TAG_COMPOUND)) list.add(Army.Uniform.load((CompoundTag) e, registries));
            d.uniforms.put(UUID.fromString(k), list);
        }
        CompoundTag gu = tag.getCompound("groupUniform");
        for (String k : gu.getAllKeys()) d.groupUniform.put(UUID.fromString(k), gu.getString(k));
        return d;
    }

    public static KingdomsData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(new SavedData.Factory<>(KingdomsData::new, KingdomsData::load, null), NAME);
    }
}
