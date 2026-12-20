package dev.dragonfall.kingdoms;

import dev.dragonfall.kingdoms.compat.Compat;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Raids: a hostile kingdom attacks another kingdom (as numbers, or live when a player is in the target's land),
 * the illager horde attacks player colonies (live, at most once per colonyRaidDays per colony, only with a player
 * near) and levied players fight live battles of their kingdom's war. Raiders never spawn in a town core and
 * never break blocks.
 */
public final class Raids {
    public static final String TAG = "dfk_raider";
    private static final String ID_TAG = "dfk_raid_";
    /** Enemy soldiers raised for a levy battle; not town soldiers, so they don't count for sieges or the garrison. */
    public static final String BATTLE_TAG = "dfk_battle_def";

    public enum Kind { KINGDOM, COLONY, BATTLE }

    static final class Live {
        int id;
        Kind kind;
        String attacker;
        String target;          // kingdom id (KINGDOM, BATTLE) or colony key
        Component targetName;
        BlockPos goal;
        final List<UUID> raiders = new ArrayList<>();
        final List<UUID> defenders = new ArrayList<>();
        int spawned;
        int defSpawned;
        long started;
        int idle;
        final Map<UUID, Integer> kills = new HashMap<>();
    }

    private static final List<Live> live = new ArrayList<>();
    private static int nextId = 1;
    private static final Map<String, Long> lastBattle = new HashMap<>();

    public static void clear() {
        live.clear();
        lastBattle.clear();
    }

    public static boolean busy(String kingdomOrColony) {
        for (Live r : live) if (r.target.equals(kingdomOrColony) || r.attacker.equals(kingdomOrColony)) return true;
        return false;
    }

    // ---------------------------------------------------------------- daily: kingdoms raid each other

    public static void daily(MinecraftServer server, KingdomsData data) {
        RandomSource rnd = server.overworld().random;
        List<KingdomDef> all = Diplomacy.placed(data);
        for (KingdomDef a : all) {
            if (a.soldierTypes().isEmpty()) continue;
            List<KingdomDef> foes = new ArrayList<>();
            for (KingdomDef t : all) {
                if (t == a || Diplomacy.hasTreaty(data, a.id(), t.id())) continue;
                if (Diplomacy.stance(data, a.id(), t.id()) == Diplomacy.Stance.HOSTILE) foes.add(t);
            }
            if (foes.isEmpty() || rnd.nextDouble() >= KConfig.RAID_CHANCE.get()) continue;
            raid(server, data, a, foes.get(rnd.nextInt(foes.size())));
        }
    }

    /** Raids a kingdom: live if a player is in its land, otherwise settled as numbers. Returns true when live. */
    public static boolean raid(MinecraftServer server, KingdomsData data, KingdomDef a, KingdomDef t) {
        KingdomsData.State st = data.state(t.id());
        if (!st.placed()) return false;
        if (!busy(t.id()) && playerInLand(server, t) && startLive(server, data, Kind.KINGDOM, a, t.id(), t.name(), st.center, 0)) return true;
        settle(server, data, a, t);
        return false;
    }

    private static boolean playerInLand(MinecraftServer server, KingdomDef t) {
        for (ServerPlayer p : server.overworld().players()) {
            if (p.isSpectator()) continue;
            Kingdoms.Hit hit = Kingdoms.at(server, p.serverLevel(), p.blockPosition());
            if (hit != null && hit.def() == t && hit.zone() != Kingdoms.Zone.BUFFER) return true;
        }
        return false;
    }

    /** A raid nobody saw: the stronger side (defenders get a bonus) wins. */
    static void settle(MinecraftServer server, KingdomsData data, KingdomDef a, KingdomDef t) {
        RandomSource rnd = server.overworld().random;
        KingdomsData.State sa = data.state(a.id()), st = data.state(t.id());
        double pa = sa.army * (0.7 + 0.6 * rnd.nextDouble()) * 0.5, pt = st.army * (0.8 + 0.4 * rnd.nextDouble()) * 0.6;
        boolean won = pa > pt;
        outcome(server, data, a, t, won);
        sa.army = Math.max(1, Math.round(sa.army * (won ? 0.99 : 0.96)));
        st.army = Math.max(1, Math.round(st.army * (won ? 0.97 : 0.99)));
        Economy.news(server, data, t, Component.translatable(won ? "news.dragonfall_kingdoms.raid_lost" : "news.dragonfall_kingdoms.raid_held", a.name(), t.name()));
        DragonfallKingdoms.LOG.info("[Dragonfall] kingdoms: raid {} -> {} settled as numbers, attacker {}", a.id(), t.id(), won ? "won" : "lost");
    }

    private static void outcome(MinecraftServer server, KingdomsData data, KingdomDef a, KingdomDef t, boolean attackerWon) {
        KingdomsData.State sa = data.state(a.id()), st = data.state(t.id());
        if (attackerWon) {
            long gold = st.treasury / 10, food = st.food / 10;
            st.treasury -= gold;
            st.food -= food;
            sa.treasury += gold / 2;
            sa.food = Math.min(Economy.cap(sa), sa.food + food / 2);
            st.satisfaction = Math.max(0, st.satisfaction - 5);
            st.unrestUntil = Math.max(st.unrestUntil, st.ecoDay + 3); // round C: burnt fields slow the town for 3 days
            Diplomacy.add(server, data, a.id(), t.id(), -10);
        } else {
            st.satisfaction = Math.min(100, st.satisfaction + 5);
            Diplomacy.add(server, data, a.id(), t.id(), -5);
        }
        data.setDirty();
    }

    // ---------------------------------------------------------------- live raids

    /** Spawns raiders outside the target's core (outside its land when those chunks are loaded) walking to goal. */
    static boolean startLive(MinecraftServer server, KingdomsData data, Kind kind, KingdomDef a, String target, Component targetName, BlockPos goal, int extra) {
        return startLive(server, data, kind, a, target, targetName, goal, extra, null);
    }

    static boolean startLive(MinecraftServer server, KingdomsData data, Kind kind, KingdomDef a, String target, Component targetName, BlockPos goal, int extra, ServerPlayer near) {
        ServerLevel level = server.overworld();
        if (a.soldierTypes().isEmpty()) return false;
        double side = level.getRandom().nextDouble() * Math.PI * 2;
        if (near != null) goal = near.blockPosition();
        BlockPos at = near != null ? spotNear(level, near.blockPosition(), side) : spawnPoint(level, kind, target, goal);
        if (at == null) {
            DragonfallKingdoms.LOG.info("[Dragonfall] kingdoms: no loaded spot for a {} raid on {}", a.id(), target);
            return false;
        }
        KingdomsData.State sa = data.state(a.id());
        int count = kind == Kind.COLONY ? 5 + extra : Math.max(4, (int) Math.min(KConfig.MAX_RAIDERS.get(), 4 + sa.army / 80));
        count = Math.min(count, KConfig.MAX_RAIDERS.get());
        Live r = new Live();
        r.id = nextId++;
        r.kind = kind;
        r.attacker = a.id();
        r.target = target;
        r.targetName = targetName;
        r.goal = goal;
        r.started = level.getGameTime();
        RandomSource rnd = level.getRandom();
        for (int i = 0; i < count; i++) {
            Mob mob = soldier(level, a, at, rnd);
            if (mob == null) continue;
            mob.addTag(TAG);
            mob.addTag(ID_TAG + r.id);
            if (level.addFreshEntity(mob)) {
                Compat.enlist(level, mob, a);
                r.raiders.add(mob.getUUID());
            }
        }
        if (r.raiders.isEmpty()) return false;
        r.spawned = r.raiders.size();
        KingdomDef t = KingdomDefs.get(target);
        if (kind == Kind.BATTLE && near != null && t != null && !t.soldierTypes().isEmpty()) {
            // the enemy answers from the other side of the player, so the clash happens in front of them
            BlockPos dat = spotNear(level, near.blockPosition(), side + Math.PI);
            if (dat == null) dat = at;
            for (int i = 0; i < count; i++) {
                Mob mob = soldier(level, t, dat, rnd);
                if (mob == null) continue;
                mob.addTag(BATTLE_TAG);
                mob.addTag(ID_TAG + r.id);
                if (level.addFreshEntity(mob)) {
                    Compat.enlist(level, mob, t);
                    r.defenders.add(mob.getUUID());
                }
            }
        }
        r.defSpawned = r.defenders.size();
        live.add(r);
        Component msg = kind == Kind.BATTLE
                ? Component.translatable("msg.dragonfall_kingdoms.battle_start", a.name(), targetName, r.spawned, r.defenders.size()).withStyle(ChatFormatting.GOLD)
                : Component.translatable("msg.dragonfall_kingdoms.raid_start", a.name(), targetName, r.spawned).withStyle(ChatFormatting.RED);
        for (ServerPlayer p : level.players()) if (p.distanceToSqr(goal.getX(), p.getY(), goal.getZ()) < 256 * 256) p.sendSystemMessage(msg);
        DragonfallKingdoms.LOG.info("[Dragonfall] kingdoms: live {} raid {} by {} on {} with {} raiders from {}", kind, r.id, a.id(), target, r.spawned, at.toShortString());
        return true;
    }

    private static Mob soldier(ServerLevel level, KingdomDef def, BlockPos at, RandomSource rnd) {
        ResourceLocation id = def.soldierTypes().get(rnd.nextInt(def.soldierTypes().size()));
        EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getOptional(id).orElse(null);
        if (type == null) return null;
        Entity e = type.create(level);
        if (!(e instanceof Mob mob)) {
            if (e != null) e.discard();
            return null;
        }
        BlockPos p = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, at.offset(rnd.nextInt(7) - 3, 0, rnd.nextInt(7) - 3));
        mob.moveTo(p.getX() + 0.5, p.getY(), p.getZ() + 0.5, rnd.nextFloat() * 360, 0);
        try {
            mob.finalizeSpawn(level, level.getCurrentDifficultyAt(p), MobSpawnType.EVENT, null);
        } catch (Exception ignored) {
            // fine without
        }
        mob.setPersistenceRequired();
        mob.addTag(NpcManager.SOLDIER_TAG);
        mob.addTag(NpcManager.soldierTag(def));
        NpcManager.nameSoldier(mob, def);
        if (mob instanceof net.minecraft.world.entity.raid.Raider raider) raider.setCanJoinRaid(false);
        return mob;
    }

    /** Dry ground 14-26 blocks from a player, in the given direction (tries the nearby angles too). */
    private static BlockPos spotNear(ServerLevel level, BlockPos center, double angle) {
        for (int r = 18; r >= 10; r -= 4) {
            for (int i = 0; i < 7; i++) {
                double ang = angle + (i % 2 == 0 ? 1 : -1) * ((i + 1) / 2) * 0.35;
                BlockPos base = center.offset((int) Math.round(Math.cos(ang) * r), 0, (int) Math.round(Math.sin(ang) * r));
                if (!level.isPositionEntityTicking(base)) continue;
                BlockPos top = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, base);
                if (!level.getFluidState(top.below()).isEmpty()) continue;
                if (Math.abs(top.getY() - center.getY()) > 12) continue;
                return top;
            }
        }
        return null;
    }

    private static BlockPos spawnPoint(ServerLevel level, Kind kind, String target, BlockPos goal) {
        int rMax, rMin;
        KingdomDef t = KingdomDefs.get(target);
        if (kind == Kind.COLONY || t == null) {
            rMax = 64;
            rMin = 32;
        } else {
            rMax = t.territoryRadius() + 60;
            rMin = t.coreRadius() + 12;
        }
        RandomSource rnd = level.getRandom();
        double a0 = rnd.nextDouble() * Math.PI * 2;
        for (int r = rMax; r >= rMin; r -= 12) {
            for (int i = 0; i < 12; i++) {
                double ang = a0 + Math.PI * 2 * i / 12;
                BlockPos base = goal.offset((int) Math.round(Math.cos(ang) * r), 0, (int) Math.round(Math.sin(ang) * r));
                if (!level.isPositionEntityTicking(base)) continue;
                BlockPos top = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, base);
                if (!level.getFluidState(top.below()).isEmpty()) continue;
                Kingdoms.Hit hit = Kingdoms.at(level.getServer(), level, top);
                if (hit != null && hit.zone() == Kingdoms.Zone.CORE) continue;
                boolean close = false;
                for (ServerPlayer p : level.players()) if (p.distanceToSqr(top.getX(), top.getY(), top.getZ()) < 24 * 24) close = true;
                if (!close) return top;
            }
        }
        return null;
    }

    /** Every second. */
    public static void tick(ServerLevel level, KingdomsData data) {
        for (Iterator<Live> it = live.iterator(); it.hasNext(); ) {
            Live r = it.next();
            try {
                if (step(level, data, r)) it.remove();
            } catch (Exception ex) {
                DragonfallKingdoms.LOG.error("[Dragonfall] kingdoms: raid {} failed: {}", r.id, ex.toString());
                for (UUID u : r.defenders) {
                    Entity e = level.getEntity(u);
                    if (e != null) e.discard();
                }
                for (UUID u : r.raiders) {
                    Entity e = level.getEntity(u);
                    if (e != null) e.discard();
                }
                it.remove();
            }
        }
    }

    private static boolean step(ServerLevel level, KingdomsData data, Live r) {
        List<Mob> alive = new ArrayList<>();
        for (Iterator<UUID> it = r.raiders.iterator(); it.hasNext(); ) {
            Entity e = level.getEntity(it.next());
            if (e instanceof Mob m && m.isAlive()) alive.add(m);
            else if (e == null || !e.isAlive()) it.remove();
        }
        List<Mob> defs = new ArrayList<>();
        for (Iterator<UUID> it = r.defenders.iterator(); it.hasNext(); ) {
            Entity e = level.getEntity(it.next());
            if (e instanceof Mob m && m.isAlive()) defs.add(m);
            else if (e == null || !e.isAlive()) it.remove();
        }
        boolean anyone = false;
        for (ServerPlayer p : level.players()) if (!p.isSpectator() && p.distanceToSqr(r.goal.getX(), p.getY(), r.goal.getZ()) < 192 * 192) anyone = true;
        r.idle = anyone ? 0 : r.idle + 1;
        long age = level.getGameTime() - r.started;
        boolean timeUp = age > KConfig.RAID_SECONDS.get() * 20L;
        boolean battle = r.kind == Kind.BATTLE && r.defSpawned > 0;
        if (alive.isEmpty() || timeUp || r.idle > 30 || battle && defs.isEmpty()) {
            boolean attackerWon = battle
                    ? !alive.isEmpty() && (defs.isEmpty() || alive.size() * r.defSpawned > defs.size() * r.spawned)
                    : !alive.isEmpty() && alive.size() * 10 >= r.spawned * 4;
            for (Mob m : alive) m.discard();
            for (Mob m : defs) m.discard();
            finish(level, data, r, attackerWon);
            return true;
        }
        for (Mob m : defs) {
            LivingEntity tgt = m.getTarget();
            if (tgt != null && tgt.isAlive() && tgt.distanceToSqr(m) < 40 * 40) continue;
            Mob best = null;
            double bd = 48 * 48;
            for (Mob a : alive) {
                double d = a.distanceToSqr(m);
                if (d < bd) { bd = d; best = a; }
            }
            if (best != null) m.setTarget(best);
        }
        for (Mob m : alive) {
            LivingEntity tgt = m.getTarget();
            if (tgt != null && tgt.isAlive() && tgt.distanceToSqr(m) < 40 * 40) continue;
            LivingEntity d = defender(level, data, r, m);
            if (d != null) {
                m.setTarget(d);
                continue;
            }
            if (m.getNavigation().isDone() || age % 100 == 0) {
                double dx = r.goal.getX() - m.getX(), dz = r.goal.getZ() - m.getZ();
                double len = Math.max(1, Math.sqrt(dx * dx + dz * dz));
                double step = Math.min(len, 20);
                BlockPos wp = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                        BlockPos.containing(m.getX() + dx / len * step, m.getY(), m.getZ() + dz / len * step));
                m.getNavigation().moveTo(wp.getX() + 0.5, wp.getY(), wp.getZ() + 0.5, 1.0);
            }
        }
        return false;
    }

    private static LivingEntity defender(ServerLevel level, KingdomsData data, Live r, Mob m) {
        AABB box = m.getBoundingBox().inflate(24, 8, 24);
        LivingEntity best = null;
        double bd = Double.MAX_VALUE;
        if (r.kind == Kind.COLONY) {
            for (ServerPlayer p : level.getEntitiesOfClass(ServerPlayer.class, box, p -> !p.isCreative() && !p.isSpectator())) {
                double d = p.distanceToSqr(m);
                if (d < bd) { bd = d; best = p; }
            }
            for (Mob c : level.getEntitiesOfClass(Mob.class, box, e -> BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getNamespace().equals("minecolonies"))) {
                double d = c.distanceToSqr(m);
                if (d < bd) { bd = d; best = c; }
            }
            return best;
        }
        KingdomDef t = KingdomDefs.get(r.target);
        if (t == null) return null;
        String tag = NpcManager.soldierTag(t);
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, box, e -> e.isAlive() && !e.getTags().contains(TAG)
                && (e.getTags().contains(tag) || e instanceof KingdomNpc n && n.kingdom().equals(t.id())))) {
            double d = e.distanceToSqr(m);
            if (d < bd) { bd = d; best = e; }
        }
        if (best == null) {
            for (ServerPlayer p : level.getEntitiesOfClass(ServerPlayer.class, box, p -> !p.isCreative() && !p.isSpectator())) {
                Status st = Reputation.status(data, p, t);
                boolean levied = r.kind == Kind.BATTLE && r.attacker.equals(data.levy.get(p.getUUID()));
                if (levied || st == Status.ENEMY) continue;
                double d = p.distanceToSqr(m);
                if (d < 12 * 12 && d < bd) { bd = d; best = p; }
            }
        }
        return best;
    }

    private static void finish(ServerLevel level, KingdomsData data, Live r, boolean attackerWon) {
        MinecraftServer server = level.getServer();
        KingdomDef a = KingdomDefs.get(r.attacker);
        Component msg = r.kind == Kind.BATTLE
                ? Component.translatable(attackerWon ? "msg.dragonfall_kingdoms.battle_won" : "msg.dragonfall_kingdoms.battle_lost",
                        a == null ? Component.literal("?") : a.name(), r.targetName).withStyle(ChatFormatting.GOLD)
                : Component.translatable(attackerWon ? "msg.dragonfall_kingdoms.raid_won" : "msg.dragonfall_kingdoms.raid_beaten",
                        a == null ? Component.literal("?") : a.name(), r.targetName).withStyle(attackerWon ? ChatFormatting.RED : ChatFormatting.GREEN);
        for (ServerPlayer p : level.players()) if (p.distanceToSqr(r.goal.getX(), p.getY(), r.goal.getZ()) < 256 * 256) p.sendSystemMessage(msg);
        KingdomDef t = KingdomDefs.get(r.target);
        if (r.kind == Kind.KINGDOM && a != null && t != null) outcome(server, data, a, t, attackerWon);
        if (r.kind == Kind.BATTLE && a != null && t != null) {
            KingdomsData.War w = Diplomacy.atWar(data, a.id(), t.id());
            if (w != null) {
                boolean aSide = w.a.equals(a.id()) == attackerWon;
                if (aSide) w.scoreA += 2;
                else w.scoreB += 2;
                data.setDirty();
            }
        }
        // rewards for defenders and levied players
        for (ServerPlayer p : level.players()) {
            int k = r.kills.getOrDefault(p.getUUID(), 0);
            boolean there = p.distanceToSqr(r.goal.getX(), p.getY(), r.goal.getZ()) < 96 * 96;
            if (k == 0 && !there) continue;
            if (r.kind == Kind.BATTLE) {
                KingdomDef mine = KingdomDefs.get(data.levy.getOrDefault(p.getUUID(), ""));
                if (mine != null && mine.id().equals(r.attacker) && attackerWon) {
                    Reputation.add(data, p, mine, 10 + 2 * k);
                    Economy.giveCoins(p, 8L * k + 16);
                }
                continue;
            }
            if (attackerWon || k == 0 && r.kind == Kind.COLONY) continue;
            if (t != null && Reputation.status(data, p, t) == Status.ENEMY) continue;
            if (t != null) Reputation.add(data, p, t, KConfig.REP_DEFEND.get());
            Economy.giveCoins(p, 10L * Math.max(1, k));
            Advancements.grant(p, "defend_raid");
            p.sendSystemMessage(Component.translatable("msg.dragonfall_kingdoms.defended", r.targetName, k).withStyle(ChatFormatting.GREEN));
        }
        DragonfallKingdoms.LOG.info("[Dragonfall] kingdoms: raid {} on {} ended, attacker {}", r.id, r.target, attackerWon ? "won" : "beaten");
    }

    /** A raider died: who killed it counts for the rewards. */
    public static void onRaiderDeath(Entity dead, ServerPlayer killer) {
        if (killer == null) return;
        for (Live r : live) {
            if (dead.getTags().contains(ID_TAG + r.id)) {
                r.kills.merge(killer.getUUID(), 1, Integer::sum);
                return;
            }
        }
    }

    // ---------------------------------------------------------------- the horde and player colonies (every 30 s)

    public static void colonyTick(ServerLevel level, KingdomsData data) {
        KingdomDef horde = null;
        for (KingdomDef d : Diplomacy.placed(data)) if (d.isHorde()) horde = d;
        if (horde == null) return;
        KingdomsData.State hs = data.state(horde.id());
        for (Compat.NewColony c : Compat.colonies(level)) {
            if (c.center() == null) continue;
            String key = c.dim().location() + "#" + c.id();
            long last = data.colonyRaids.getOrDefault(key, -1000L);
            if (data.day - last < KConfig.COLONY_RAID_DAYS.get() || busy(key)) continue;
            int range = KConfig.COLONY_RAID_RANGE.get();
            if (range > 0 && hs.center.distSqr(c.center()) > (double) range * range) continue;
            Kingdoms.Hit hit = Kingdoms.at(level.getServer(), level, c.center());
            if (hit != null && hit.zone() != Kingdoms.Zone.BUFFER) continue;
            int near = 0;
            for (ServerPlayer p : level.players()) if (!p.isSpectator() && p.distanceToSqr(c.center().getX(), p.getY(), c.center().getZ()) < 96 * 96) near++;
            if (near == 0 || level.getRandom().nextDouble() >= KConfig.COLONY_RAID_CHANCE.get()) continue;
            if (colonyRaid(level, data, horde, c, key, near)) return;
        }
    }

    static boolean colonyRaid(ServerLevel level, KingdomsData data, KingdomDef horde, Compat.NewColony c, String key, int players) {
        if (!startLive(level.getServer(), data, Kind.COLONY, horde, key, Component.translatable("msg.dragonfall_kingdoms.your_colony"), c.center(), 2 * Math.max(0, players - 1))) return false;
        data.colonyRaids.put(key, data.day);
        data.setDirty();
        return true;
    }

    /**
     * Admin/test: raid the colony nearest to pos now (ignores the cooldown). Returns null when it started, else the
     * reason: "no_horde", "no_colony" or "no_spot" (kingdoms.33, one message used to cover all three).
     */
    public static String colonyRaidNear(ServerLevel level, KingdomsData data, BlockPos pos) {
        KingdomDef horde = null;
        for (KingdomDef d : Diplomacy.placed(data)) if (d.isHorde()) horde = d;
        if (horde == null) return "no_horde";
        Compat.NewColony best = null;
        double bd = Double.MAX_VALUE;
        for (Compat.NewColony c : Compat.colonies(level)) {
            if (c.center() == null) continue;
            double d = c.center().distSqr(pos);
            if (d < bd) { bd = d; best = c; }
        }
        if (best == null) return "no_colony";
        return colonyRaid(level, data, horde, best, best.dim().location() + "#" + best.id(), 1) ? null : "no_spot";
    }

    // ---------------------------------------------------------------- war battles (every 5 s)

    public static void battleTick(ServerLevel level, KingdomsData data) {
        for (ServerPlayer p : level.players()) {
            String k = data.levy.get(p.getUUID());
            if (k == null) continue;
            KingdomsData.War w = Diplomacy.warOf(data, k);
            if (w == null) {
                data.levy.remove(p.getUUID());
                data.setDirty();
                continue;
            }
            Kingdoms.Hit hit = Kingdoms.at(level.getServer(), level, p.blockPosition());
            if (hit == null || !hit.def().id().equals(w.other(k)) || hit.zone() == Kingdoms.Zone.BUFFER || p.isSpectator()) continue;
            if (busy(hit.def().id())) {
                p.displayClientMessage(Component.translatable("msg.dragonfall_kingdoms.battle_busy", hit.def().name()), true);
                continue;
            }
            String key = w.a + "|" + w.b;
            long now = level.getGameTime();
            long wait = KConfig.BATTLE_COOLDOWN.get() * 20L - (now - lastBattle.getOrDefault(key, -100000L));
            if (wait > 0) {
                p.displayClientMessage(Component.translatable("msg.dragonfall_kingdoms.battle_wait", (wait + 19) / 20), true);
                continue;
            }
            KingdomDef mine = KingdomDefs.get(k);
            if (mine == null) continue;
            if (startLive(level.getServer(), data, Kind.BATTLE, mine, hit.def().id(), hit.def().name(), hit.state().center, 0, p)) lastBattle.put(key, now);
        }
    }

    private Raids() {}
}
