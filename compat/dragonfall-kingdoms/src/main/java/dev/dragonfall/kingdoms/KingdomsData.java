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
        public long materials;
        public int satisfaction = 60;
        public int prosperity;
        /** Tax rate in percent of the base rate (events raise or cut it). */
        public int taxRate = 100;
        /** Economy days run so far (events end on these days, so /kingdoms sim step works too). */
        public long ecoDay;
        public final List<Event> events = new ArrayList<>();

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
            t.putLong("population", population);
            t.putLong("army", army);
            t.putLongArray("land", land.stream().mapToLong(Long::longValue).toArray());
            t.putLongArray("core", core.stream().mapToLong(Long::longValue).toArray());
            t.putBoolean("ecoReady", ecoReady);
            t.putLong("treasury", treasury);
            t.putLong("food", food);
            t.putLong("materials", materials);
            t.putInt("satisfaction", satisfaction);
            t.putInt("prosperity", prosperity);
            t.putInt("taxRate", taxRate);
            t.putLong("ecoDay", ecoDay);
            ListTag ev = new ListTag();
            for (Event e : events) ev.add(e.save());
            t.put("events", ev);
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
            s.population = t.getLong("population");
            s.army = t.getLong("army");
            for (long c : t.getLongArray("land")) s.land.add(c);
            for (long c : t.getLongArray("core")) s.core.add(c);
            s.ecoReady = t.getBoolean("ecoReady");
            s.treasury = t.getLong("treasury");
            s.food = t.getLong("food");
            s.materials = t.getLong("materials");
            if (t.contains("satisfaction")) s.satisfaction = t.getInt("satisfaction");
            s.prosperity = t.getInt("prosperity");
            if (t.contains("taxRate")) s.taxRate = t.getInt("taxRate");
            s.ecoDay = t.getLong("ecoDay");
            for (Tag e : t.getList("events", Tag.TAG_COMPOUND)) s.events.add(Event.load((CompoundTag) e));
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
        public final Map<UUID, Long> helpers = new HashMap<>();
        public final java.util.Set<UUID> rewarded = new java.util.HashSet<>();

        CompoundTag save() {
            CompoundTag t = new CompoundTag();
            t.putString("kind", kind);
            t.putLong("endsDay", endsDay);
            t.putLong("goal", goal);
            t.putLong("progress", progress);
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

        CompoundTag save() {
            CompoundTag t = new CompoundTag();
            t.putLong("debt", debt);
            t.putInt("daysOwed", daysOwed);
            t.putInt("taxDays", taxDays);
            t.putInt("paidDays", paidDays);
            t.putInt("service", service);
            t.putBoolean("visited", visited);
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
            return k;
        }
    }

    public final Map<String, State> kingdoms = new LinkedHashMap<>();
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
        return d;
    }

    public static KingdomsData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(new SavedData.Factory<>(KingdomsData::new, KingdomsData::load, null), NAME);
    }
}
