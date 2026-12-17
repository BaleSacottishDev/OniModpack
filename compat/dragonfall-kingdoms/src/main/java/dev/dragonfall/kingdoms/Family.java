package dev.dragonfall.kingdoms;

import dev.dragonfall.kingdoms.compat.Compat;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.Style;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Families: one player Recruits faction is one family. Its members share reputation, ranks, taxes and debt, and the
 * kingdoms it rules. A player outside any faction is a family of one, keyed by their own id.
 * Joining adds 25% of the newcomer's own reputation to the family's; leaving takes a copy of the family's reputation
 * along (debt stays); a disbanded family's towns go to its last leader; a renamed faction keeps its data and the
 * leader confirms the new name before the kingdoms use it.
 */
public final class Family {
    private static final double JOIN_SHARE = 0.25;
    private static final Set<UUID> asked = new HashSet<>();
    private static final Map<UUID, Integer> MISSING = new HashMap<>();

    public static UUID fid(String faction) {
        return UUID.nameUUIDFromBytes(("dragonfall_kingdoms:family:" + faction).getBytes());
    }

    /** The family a player belongs to (their own id when in none). */
    public static UUID id(KingdomsData data, UUID player) {
        return data.familyOf.getOrDefault(player, player);
    }

    public static UUID id(KingdomsData data, ServerPlayer p) {
        return id(data, p.getUUID());
    }

    public static boolean isFamily(KingdomsData data, UUID id) {
        return data.families.containsKey(id);
    }

    /** A family's shown name: the faction name, or the player's own name. */
    public static String name(MinecraftServer server, KingdomsData data, UUID id) {
        KingdomsData.FamilyRec f = data.families.get(id);
        if (f != null) return f.name;
        ServerPlayer p = server.getPlayerList().getPlayer(id);
        if (p != null) return p.getGameProfile().getName();
        var prof = server.getProfileCache() == null ? null : server.getProfileCache().get(id).orElse(null);
        return prof != null ? prof.getName() : "?";
    }

    /** "House X" for a family, the player's name for a family of one. */
    public static Component label(MinecraftServer server, KingdomsData data, UUID id) {
        String n = name(server, data, id);
        return isFamily(data, id) ? Component.translatable("family.dragonfall_kingdoms.house", n) : Component.literal(n);
    }

    public static List<ServerPlayer> online(MinecraftServer server, KingdomsData data, UUID id) {
        List<ServerPlayer> out = new java.util.ArrayList<>();
        for (ServerPlayer p : server.getPlayerList().getPlayers()) if (id.equals(id(data, p))) out.add(p);
        return out;
    }

    /** Every 2 seconds: picks up faction changes (join, leave, disband, rename). */
    public static void tick(MinecraftServer server, KingdomsData data) {
        if (!Compat.RECRUITS) return;
        List<Compat.Faction> fs = Compat.factions();
        if (fs == null) return; // unreadable now: change nothing
        if (!data.familiesMigrated) {
            migrate(server, data, fs);
            data.familiesMigrated = true;
            data.setDirty();
        }
        Map<UUID, UUID> now = new HashMap<>();
        Set<UUID> live = new HashSet<>();
        for (Compat.Faction f : fs) {
            UUID fam = fid(f.id());
            live.add(fam);
            KingdomsData.FamilyRec rec = data.families.get(fam);
            if (rec == null) {
                rec = new KingdomsData.FamilyRec();
                rec.faction = f.id();
                rec.name = f.name();
                data.families.put(fam, rec);
                data.setDirty();
            }
            if (f.leader() != null && !f.leader().equals(rec.leader)) {
                rec.leader = f.leader();
                rec.leaderName = f.leaderName();
                data.setDirty();
            }
            renamed(server, data, fam, rec, f.name());
            for (UUID m : f.members()) now.put(m, fam);
        }
        // a family missing from the list is only gone after 3 checks in a row (6 s), so a hiccup never splits it
        for (UUID fam : data.families.keySet()) {
            if (live.contains(fam)) MISSING.remove(fam);
            else MISSING.merge(fam, 1, Integer::sum);
        }
        Set<UUID> players = new HashSet<>(data.familyOf.keySet());
        players.addAll(now.keySet());
        for (UUID u : players) {
            UUID before = data.familyOf.get(u), after = now.get(u);
            if (java.util.Objects.equals(before, after)) continue;
            if (after == null && before != null && !live.contains(before) && MISSING.getOrDefault(before, 0) < 3) continue;
            if (before != null) leave(server, data, u, before);
            if (after != null) join(server, data, u, after);
        }
        for (UUID fam : new java.util.ArrayList<>(data.families.keySet()))
            if (!live.contains(fam) && MISSING.getOrDefault(fam, 0) >= 3) {
                MISSING.remove(fam);
                disband(server, data, fam);
            }
    }

    /** First run on an older world: each faction's members are merged into their family (average reputation). */
    private static void migrate(MinecraftServer server, KingdomsData data, List<Compat.Faction> fs) {
        for (Compat.Faction f : fs) {
            UUID fam = fid(f.id());
            KingdomsData.FamilyRec rec = data.families.computeIfAbsent(fam, x -> new KingdomsData.FamilyRec());
            rec.faction = f.id();
            rec.name = f.name();
            rec.leader = f.leader();
            rec.leaderName = f.leaderName();
            Map<String, long[]> sum = new HashMap<>();
            Map<String, Status> ranks = new HashMap<>();
            for (UUID m : f.members()) {
                Map<String, Integer> rep = data.reputation.get(m);
                if (rep != null) rep.forEach((k, v) -> { long[] a = sum.computeIfAbsent(k, x -> new long[2]); a[0] += v; a[1]++; });
                Map<String, Status> rk = data.ranks.get(m);
                if (rk != null) rk.forEach((k, v) -> { if (v != Status.RULER && (ranks.get(k) == null || v.ordinal() > ranks.get(k).ordinal())) ranks.put(k, v); });
                mergeDealings(data, m, fam);
                for (KingdomsData.State s : data.kingdoms.values())
                    if (m.equals(s.ruler)) { s.ruler = fam; s.rulerName = rec.name; ranks.put(s.id, Status.RULER); }
                data.familyOf.put(m, fam);
            }
            Map<String, Integer> rep = data.reputation.computeIfAbsent(fam, x -> new HashMap<>());
            sum.forEach((k, a) -> rep.put(k, (int) Math.round((double) a[0] / a[1])));
            data.ranks.computeIfAbsent(fam, x -> new HashMap<>()).putAll(ranks);
            DragonfallKingdoms.LOG.info("[Dragonfall] kingdoms: family {} ({}) formed from {} members", rec.name, f.id(), f.members().size());
        }
    }

    /** Taxes, debt and service of a player added to a family's. */
    private static void mergeDealings(KingdomsData data, UUID player, UUID fam) {
        Map<String, KingdomsData.PlayerK> mine = data.players.get(player);
        if (mine == null) return;
        mine.forEach((k, pk) -> {
            KingdomsData.PlayerK f = data.player(fam, k);
            f.debt += pk.debt;
            f.daysOwed = Math.max(f.daysOwed, pk.daysOwed);
            f.taxDays = Math.max(f.taxDays, pk.taxDays);
            f.paidDays = Math.max(f.paidDays, pk.paidDays);
            f.service += pk.service;
            f.visited |= pk.visited;
            pk.debt = 0;
            pk.daysOwed = 0;
        });
    }

    private static void join(MinecraftServer server, KingdomsData data, UUID u, UUID fam) {
        KingdomsData.FamilyRec rec = data.families.get(fam);
        Map<String, Integer> mine = data.reputation.getOrDefault(u, Map.of());
        Map<String, Integer> famRep = data.reputation.get(fam);
        if (famRep == null || famRep.isEmpty()) {
            // the first member: the family starts from their standing
            data.reputation.put(fam, new HashMap<>(mine));
            Map<String, Status> rk = new HashMap<>(data.ranks.getOrDefault(u, Map.of()));
            data.ranks.put(fam, rk);
        } else {
            mine.forEach((k, v) -> {
                Integer cur = famRep.get(k);
                famRep.put(k, cur == null ? v : cur + (int) Math.round(v * JOIN_SHARE));
            });
        }
        mergeDealings(data, u, fam);
        for (KingdomsData.State s : data.kingdoms.values())
            if (u.equals(s.ruler)) {
                s.ruler = fam;
                s.rulerName = rec == null ? s.rulerName : rec.name;
                data.ranks.computeIfAbsent(fam, x -> new HashMap<>()).put(s.id, Status.RULER);
            }
        data.familyOf.put(u, fam);
        data.setDirty();
        ServerPlayer p = server.getPlayerList().getPlayer(u);
        if (p != null && rec != null) p.sendSystemMessage(Component.translatable("msg.dragonfall_kingdoms.family_joined", rec.name).withStyle(ChatFormatting.GOLD));
        DragonfallKingdoms.LOG.info("[Dragonfall] kingdoms: {} joined family {}", u, rec == null ? fam : rec.name);
    }

    private static void leave(MinecraftServer server, KingdomsData data, UUID u, UUID fam) {
        // a copy of the family's standing goes along; the debt stays with the family
        data.reputation.put(u, new HashMap<>(data.reputation.getOrDefault(fam, Map.of())));
        Map<String, Status> rk = new HashMap<>(data.ranks.getOrDefault(fam, Map.of()));
        rk.values().removeIf(v -> v == Status.RULER);
        data.ranks.put(u, rk);
        Map<String, KingdomsData.PlayerK> famK = data.players.get(fam);
        if (famK != null) famK.forEach((k, pk) -> {
            KingdomsData.PlayerK mine = data.player(u, k);
            mine.service = pk.service;
            mine.visited = pk.visited;
        });
        data.familyOf.remove(u);
        data.setDirty();
        KingdomsData.FamilyRec rec = data.families.get(fam);
        ServerPlayer p = server.getPlayerList().getPlayer(u);
        if (p != null && rec != null) p.sendSystemMessage(Component.translatable("msg.dragonfall_kingdoms.family_left", rec.name));
        DragonfallKingdoms.LOG.info("[Dragonfall] kingdoms: {} left family {}", u, rec == null ? fam : rec.name);
    }

    /** The faction is gone: the kingdoms it ruled pass to its last leader. */
    private static void disband(MinecraftServer server, KingdomsData data, UUID fam) {
        KingdomsData.FamilyRec rec = data.families.remove(fam);
        if (rec == null) return;
        for (KingdomsData.State s : data.kingdoms.values()) {
            if (!fam.equals(s.ruler)) continue;
            if (rec.leader != null) {
                s.ruler = rec.leader;
                s.rulerName = rec.leaderName;
                data.ranks.computeIfAbsent(rec.leader, x -> new HashMap<>()).put(s.id, Status.RULER);
            } else {
                KingdomDef def = KingdomDefs.get(s.id);
                if (def != null) Rule.depose(server, data, def, "vacancy");
            }
        }
        data.familyOf.values().removeIf(fam::equals);
        data.setDirty();
        DragonfallKingdoms.LOG.info("[Dragonfall] kingdoms: family {} disbanded, its towns go to {}", rec.name, rec.leaderName);
    }

    /** A faction got a new name: ask its leader once per session before the kingdoms use it. */
    private static void renamed(MinecraftServer server, KingdomsData data, UUID fam, KingdomsData.FamilyRec rec, String now) {
        if (now.equals(rec.name)) {
            if (!rec.pendingName.isEmpty()) { rec.pendingName = ""; data.setDirty(); }
            return;
        }
        if (!now.equals(rec.pendingName)) {
            rec.pendingName = now;
            asked.remove(fam);
            data.setDirty();
        }
        if (rec.leader == null || asked.contains(fam)) return;
        ServerPlayer leader = server.getPlayerList().getPlayer(rec.leader);
        if (leader == null) return;
        asked.add(fam);
        Component yes = Component.translatable("msg.dragonfall_kingdoms.family_rename_yes").withStyle(Style.EMPTY.withColor(ChatFormatting.GREEN)
                .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/kingdoms family rename yes"))
                .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.literal(now))));
        Component no = Component.translatable("msg.dragonfall_kingdoms.family_rename_no").withStyle(Style.EMPTY.withColor(ChatFormatting.RED)
                .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/kingdoms family rename no")));
        leader.sendSystemMessage(Component.translatable("msg.dragonfall_kingdoms.family_rename_ask", rec.name, now, yes, no).withStyle(ChatFormatting.GOLD));
    }

    /** The leader's answer to a rename: yes = the kingdoms use the new name, no = they keep the old one. */
    public static Component answerRename(MinecraftServer server, KingdomsData data, ServerPlayer p, boolean yes) {
        UUID fam = id(data, p);
        KingdomsData.FamilyRec rec = data.families.get(fam);
        if (rec == null || rec.pendingName.isEmpty()) return Component.translatable("msg.dragonfall_kingdoms.family_rename_none");
        if (!p.getUUID().equals(rec.leader)) return Component.translatable("msg.dragonfall_kingdoms.family_rename_not_leader");
        String old = rec.name;
        if (yes) {
            rec.name = rec.pendingName;
            for (KingdomsData.State s : data.kingdoms.values()) if (fam.equals(s.ruler)) s.rulerName = rec.name;
        }
        rec.pendingName = yes ? "" : rec.pendingName;
        if (!yes) asked.add(fam); // not asked again this session
        data.setDirty();
        DragonfallKingdoms.LOG.info("[Dragonfall] kingdoms: family {} rename {}", old, yes ? "to " + rec.name : "declined");
        return yes ? Component.translatable("msg.dragonfall_kingdoms.family_renamed", old, rec.name)
                : Component.translatable("msg.dragonfall_kingdoms.family_rename_kept", old);
    }

    private Family() {}
}
