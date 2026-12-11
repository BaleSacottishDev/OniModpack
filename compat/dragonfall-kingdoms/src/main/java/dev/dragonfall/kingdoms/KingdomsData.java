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
            return s;
        }

        public boolean placed() { return center != null; }
    }

    public final Map<String, State> kingdoms = new LinkedHashMap<>();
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
        return d;
    }

    public static KingdomsData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(new SavedData.Factory<>(KingdomsData::new, KingdomsData::load, null), NAME);
    }
}
