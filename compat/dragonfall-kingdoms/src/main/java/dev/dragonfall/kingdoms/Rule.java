package dev.dragonfall.kingdoms;

import dev.dragonfall.kingdoms.compat.Compat;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.AABB;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Conquest and player rule. An enemy of a kingdom who reaches its town centre starts a siege: defeat siegeKills of
 * its soldiers, then hold the centre with no defender near. A Recruits siege that takes the town's core claim counts
 * too. The conqueror rules: sets the tax, takes a share of the income. Rebellion, a lost war or a long absence ends
 * the rule (the kingdom is taken back, nothing is destroyed).
 */
public final class Rule {
    private static final int SIEGE_RADIUS = 24;

    /** Every 2 seconds. */
    public static void tick(ServerLevel level, KingdomsData data) {
        MinecraftServer server = level.getServer();
        long now = level.getGameTime();
        for (KingdomsData.State s : data.kingdoms.values()) {
            KingdomDef def = KingdomDefs.get(s.id);
            if (def == null || !s.placed() || !s.ready()) continue;
            if (s.ruler != null && !Family.online(server, data, s.ruler).isEmpty()) {
                s.rulerSeen = System.currentTimeMillis();
                data.setDirty();
            }
            if (s.siegeBy == null) {
                for (ServerPlayer p : level.players()) {
                    if (p.isCreative() || p.isSpectator() || Family.id(data, p).equals(s.ruler)) continue;
                    if (p.distanceToSqr(s.center.getX(), p.getY(), s.center.getZ()) > SIEGE_RADIUS * SIEGE_RADIUS) continue;
                    if (Reputation.status(data, p, def) != Status.ENEMY) continue;
                    s.siegeBy = p.getUUID();
                    s.siegeKills = 0;
                    s.siegeHoldTicks = 0;
                    s.siegeLastSeen = now;
                    p.sendSystemMessage(Component.translatable("msg.dragonfall_kingdoms.siege_start", def.name(), KConfig.SIEGE_KILLS.get(), KConfig.SIEGE_HOLD_SECONDS.get())
                            .withStyle(ChatFormatting.GOLD));
                    Economy.news(server, data, def, Component.translatable("news.dragonfall_kingdoms.siege", def.name(), p.getDisplayName()));
                    DragonfallKingdoms.LOG.info("[Dragonfall] kingdoms: {} besieges {}", p.getGameProfile().getName(), def.id());
                    break;
                }
                continue;
            }
            ServerPlayer p = server.getPlayerList().getPlayer(s.siegeBy);
            boolean near = p != null && p.serverLevel() == level && p.isAlive() && p.distanceToSqr(s.center.getX(), p.getY(), s.center.getZ()) < 96 * 96;
            if (near) {
                s.siegeLastSeen = now;
            } else if (now - s.siegeLastSeen > 1200) {
                if (p != null) p.sendSystemMessage(Component.translatable("msg.dragonfall_kingdoms.siege_failed", def.name()).withStyle(ChatFormatting.RED));
                endSiege(s);
                continue;
            }
            if (!near || s.siegeKills < KConfig.SIEGE_KILLS.get()) {
                if (p != null && near) p.displayClientMessage(Component.translatable("msg.dragonfall_kingdoms.siege_kills", s.siegeKills, KConfig.SIEGE_KILLS.get()), true);
                continue;
            }
            boolean atCenter = p.distanceToSqr(s.center.getX(), p.getY(), s.center.getZ()) < SIEGE_RADIUS * SIEGE_RADIUS;
            String tag = NpcManager.soldierTag(def);
            boolean defended = !level.getEntitiesOfClass(Mob.class, new AABB(s.center).inflate(SIEGE_RADIUS, 16, SIEGE_RADIUS),
                    m -> m.isAlive() && m.getTags().contains(tag) && !m.getTags().contains(Raids.TAG) && !m.getTags().contains(Raids.BATTLE_TAG)).isEmpty();
            if (atCenter && !defended) s.siegeHoldTicks += 40;
            int need = KConfig.SIEGE_HOLD_SECONDS.get() * 20;
            p.displayClientMessage(Component.translatable(defended ? "msg.dragonfall_kingdoms.siege_defended" : atCenter ? "msg.dragonfall_kingdoms.siege_hold" : "msg.dragonfall_kingdoms.siege_go_center",
                    s.siegeHoldTicks / 20, need / 20), true);
            if (s.siegeHoldTicks >= need) conquer(server, data, def, p);
        }
    }

    /** Siege soldiers do not come back while the besieger holds the centre. */
    public static boolean holding(KingdomsData.State s) {
        return s.siegeBy != null && s.siegeKills >= KConfig.SIEGE_KILLS.get();
    }

    /** A kingdom soldier died; during a siege a player's kill counts. */
    public static void onSoldierKilled(KingdomsData data, KingdomDef def, ServerPlayer killer) {
        KingdomsData.State s = data.kingdoms.get(def.id());
        if (s == null || s.siegeBy == null || killer == null) return;
        s.siegeKills++;
        s.army = Math.max(1, s.army - Math.max(1, s.army / 30));
        data.setDirty();
    }

    private static void endSiege(KingdomsData.State s) {
        s.siegeBy = null;
        s.siegeKills = 0;
        s.siegeHoldTicks = 0;
    }

    public static void conquer(MinecraftServer server, KingdomsData data, KingdomDef def, ServerPlayer p) {
        KingdomsData.State s = data.state(def.id());
        java.util.UUID fam = Family.id(data, p);
        if (s.ruler != null && !s.ruler.equals(fam)) depose(server, data, def, "conquest");
        endSiege(s);
        s.ruler = fam;
        s.rulerName = Family.name(server, data, fam);
        s.rulerSeen = System.currentTimeMillis();
        s.baseTax = 100;
        s.taxRate = 100;
        s.unrestDays = 0;
        s.rulerPurse = 0;
        s.army = Math.max(def.army() / 2, s.army);
        s.satisfaction = Math.max(30, s.satisfaction - 15);
        // straight to ruler: no "now a stranger" / "you can swear in" messages on the way
        if (Reputation.get(data, p, def) < 100) data.reputation.computeIfAbsent(fam, u -> new java.util.HashMap<>()).put(def.id(), 100);
        Reputation.setRank(data, p, def, Status.RULER);
        data.levy.remove(p.getUUID());
        for (KingdomDef o : Diplomacy.placed(data)) if (o != def) Diplomacy.add(server, data, def.id(), o.id(), -20);
        data.setDirty();
        Compat.claimLand(server.overworld(), def, s, def.factionName());
        Advancements.grant(p, "conquer");
        p.sendSystemMessage(Component.translatable("msg.dragonfall_kingdoms.conquered", def.name()).withStyle(ChatFormatting.GOLD));
        Economy.newsAll(server, data, Component.translatable("news.dragonfall_kingdoms.conquered", Family.label(server, data, fam), def.name()).withStyle(ChatFormatting.GOLD));
        DragonfallKingdoms.LOG.info("[Dragonfall] kingdoms: {} conquered {}", p.getGameProfile().getName(), def.id());
    }

    /** Ends a player's rule. reason: war, rebellion, vacancy, conquest, admin. */
    public static void depose(MinecraftServer server, KingdomsData data, KingdomDef def, String reason) {
        KingdomsData.State s = data.state(def.id());
        if (s.ruler == null) return;
        UUID u = s.ruler;
        String name = s.rulerName;
        s.ruler = null;
        s.rulerName = "";
        s.treasury += s.rulerPurse;
        s.rulerPurse = 0;
        s.baseTax = 100;
        if (!Economy.has(s, Economy.EventKind.TAX_RAISE) && !Economy.has(s, Economy.EventKind.TAX_CUT)) s.taxRate = 100;
        s.unrestDays = 0;
        Map<String, Status> ranks = data.ranks.get(u);
        if (ranks != null && ranks.get(def.id()) == Status.RULER) ranks.remove(def.id());
        Map<String, Integer> rep = data.reputation.computeIfAbsent(u, x -> new HashMap<>());
        rep.put(def.id(), "vacancy".equals(reason) || "admin".equals(reason) ? 0 : -150);
        data.setDirty();
        for (ServerPlayer p : Family.online(server, data, u)) p.sendSystemMessage(Component.translatable("msg.dragonfall_kingdoms.deposed." + reason, def.name()).withStyle(ChatFormatting.RED));
        Economy.newsAll(server, data, Component.translatable("news.dragonfall_kingdoms.deposed." + reason, Family.isFamily(data, u) ? Component.translatable("family.dragonfall_kingdoms.house", name) : Component.literal(name), def.name()));
        DragonfallKingdoms.LOG.info("[Dragonfall] kingdoms: {} lost the rule of {} ({})", name, def.id(), reason);
    }

    public static void setTax(KingdomsData data, KingdomsData.State s, int pct) {
        s.baseTax = Math.max(50, Math.min(150, pct));
        if (!Economy.has(s, Economy.EventKind.TAX_RAISE) && !Economy.has(s, Economy.EventKind.TAX_CUT)) s.taxRate = s.baseTax;
        data.setDirty();
    }

    public static void daily(MinecraftServer server, KingdomsData data) {
        long now = System.currentTimeMillis();
        for (KingdomsData.State s : data.kingdoms.values()) {
            KingdomDef def = KingdomDefs.get(s.id);
            if (def == null || s.ruler == null) continue;
            if (now - s.rulerSeen > KConfig.RULER_VACANCY_DAYS.get() * 86_400_000L) {
                depose(server, data, def, "vacancy");
                continue;
            }
            if (s.satisfaction < 25 || s.baseTax > 120) s.unrestDays++;
            else s.unrestDays = 0;
            if (s.unrestDays >= KConfig.UNREST_DAYS.get()) {
                ServerPlayer p = server.getPlayerList().getPlayer(s.ruler);
                if (server.overworld().random.nextDouble() < 0.3) depose(server, data, def, "rebellion");
                else if (p != null) p.sendSystemMessage(Component.translatable("msg.dragonfall_kingdoms.unrest", def.name()).withStyle(ChatFormatting.RED));
            }
        }
    }

    /** Recruits took the town's core claim in a siege: its attacking faction's leader conquers the kingdom. */
    public static void onRecruitsSiege(MinecraftServer server, String ownerTeam, java.util.List<UUID> leaders) {
        KingdomDef def = null;
        for (KingdomDef d : KingdomDefs.all()) if (d.teamId().equals(ownerTeam)) def = d;
        if (def == null) return;
        KingdomsData data = KingdomsData.get(server);
        for (UUID u : leaders) {
            ServerPlayer p = server.getPlayerList().getPlayer(u);
            if (p != null) {
                conquer(server, data, def, p);
                return;
            }
        }
        // nobody online to rule: the kingdom keeps its claim
        Compat.claimLand(server.overworld(), def, data.state(def.id()), def.factionName());
    }

    private Rule() {}
}
