package dev.dragonfall.kingdoms;

import dev.dragonfall.kingdoms.compat.Compat;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.HashMap;
import java.util.Map;

/** Per-player reputation with each kingdom and the status it gives. */
public final class Reputation {

    public static int get(KingdomsData data, ServerPlayer p, KingdomDef def) {
        Map<String, Integer> m = data.reputation.computeIfAbsent(Family.id(data, p), u -> new HashMap<>());
        Integer v = m.get(def.id());
        if (v == null) {
            v = starting(p, def);
            m.put(def.id(), v);
            data.setDirty();
        }
        return v;
    }

    /** Kingdom base value + race (Neo Origins) + Vampirism faction modifiers. */
    public static int starting(ServerPlayer p, KingdomDef def) {
        int v = def.startRep();
        String origin = Compat.origin(p);
        if (origin != null) v += def.originRep().getOrDefault(origin, 0);
        String faction = Compat.vampirismFaction(p);
        if (faction != null) v += def.vampirismRep().getOrDefault(faction, 0);
        return v;
    }

    public static Status status(KingdomsData data, ServerPlayer p, KingdomDef def) {
        int rep = get(data, p, def);
        if (rep <= KConfig.REP_ENEMY.get()) return Status.ENEMY;
        Map<String, Status> ranks = data.ranks.get(Family.id(data, p));
        Status rank = ranks == null ? null : ranks.get(def.id());
        return rank != null ? rank : Status.STRANGER;
    }

    public static void set(KingdomsData data, ServerPlayer p, KingdomDef def, int value) {
        Status before = status(data, p, def);
        int old = get(data, p, def);
        data.reputation.computeIfAbsent(Family.id(data, p), u -> new HashMap<>()).put(def.id(), value);
        data.setDirty();
        if (value != old) {
            int d = value - old;
            p.displayClientMessage(Component.translatable("msg.dragonfall_kingdoms.rep_changed", def.name(),
                    (d > 0 ? "+" : "") + d, value, status(data, p, def).label()), true);
        }
        announce(data, p, def, before);
        if (old < KConfig.REP_CITIZEN.get()) joinHint(data, p, def); // only when it just got high enough
    }

    private static final Map<String, Long> lastHint = new HashMap<>();

    /** Tells a stranger their reputation is enough to swear in; at most once per 10 minutes per kingdom. */
    public static void joinHint(KingdomsData data, ServerPlayer p, KingdomDef def) {
        String key = p.getUUID() + ":" + def.id();
        long now = p.serverLevel().getGameTime();
        Long last = lastHint.get(key);
        if (last != null && now - last < 12000 && now >= last) return;
        if (def.joinable() && status(data, p, def) == Status.STRANGER && get(data, p, def) >= KConfig.REP_CITIZEN.get()) {
            lastHint.put(key, now);
            p.sendSystemMessage(Component.translatable("msg.dragonfall_kingdoms.can_join", def.name()));
        }
    }

    public static void add(KingdomsData data, ServerPlayer p, KingdomDef def, int delta) {
        if (delta == 0) return;
        set(data, p, def, get(data, p, def) + delta);
    }

    public static void setRank(KingdomsData data, ServerPlayer p, KingdomDef def, Status rank) {
        Status before = status(data, p, def);
        Map<String, Status> m = data.ranks.computeIfAbsent(Family.id(data, p), u -> new HashMap<>());
        if (rank == null || rank == Status.STRANGER || rank == Status.ENEMY) m.remove(def.id());
        else m.put(def.id(), rank);
        if (rank == Status.ENEMY) set(data, p, def, Math.min(get(data, p, def), KConfig.REP_ENEMY.get()));
        data.setDirty();
        if (rank == Status.CITIZEN || rank == Status.NOBLE || rank == Status.RULER) Advancements.grant(p, "citizen");
        if (rank == Status.NOBLE || rank == Status.RULER) Advancements.grant(p, "noble");
        announce(data, p, def, before);
    }

    private static void announce(KingdomsData data, ServerPlayer p, KingdomDef def, Status before) {
        Status after = status(data, p, def);
        if (after != before) {
            p.sendSystemMessage(Component.translatable("msg.dragonfall_kingdoms.status_changed", def.name(), after.label()));
        }
    }

    private Reputation() {}
}
