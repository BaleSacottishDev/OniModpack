package dev.dragonfall.kingdoms;

import dev.dragonfall.kingdoms.compat.Compat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;

import java.util.List;

/**
 * Keeps a small live crowd in each town while a player is near: a capped number of townsfolk and soldiers
 * stand in for the kingdom's abstract population and army. Missing ones come back a few at a time.
 */
public final class NpcManager {
    public static final String SOLDIER_TAG = "dfk_soldier";

    public static String soldierTag(KingdomDef def) {
        return "dfk_soldier_" + def.id();
    }

    /** Called every 2 seconds per kingdom. */
    public static void tick(ServerLevel level, KingdomsData data, KingdomsData.State s, KingdomDef def) {
        if (!s.placed() || !s.ready()) return;
        List<ServerPlayer> near = playersWithin(level, s.center, Tiers.territory(def, s) + 48);
        if (near.isEmpty()) return;
        if (!loaded(level, s.center)) return;
        AABB box = new AABB(s.center).inflate(Tiers.territory(def, s), 96, Tiers.territory(def, s));
        List<KingdomNpc> folk = level.getEntitiesOfClass(KingdomNpc.class, box, e -> e.kingdom().equals(def.id()));
        String tag = soldierTag(def);
        List<Mob> soldiers = level.getEntitiesOfClass(Mob.class, box, e -> e.getTags().contains(tag) && !e.getTags().contains(Raids.TAG) && !e.getTags().contains(Raids.BATTLE_TAG) && !e.getTags().contains(Caravans.TAG));
        for (Mob m : soldiers) if (!m.getTags().contains(NAMED_TAG)) nameSoldier(m, def);
        guard(data, def, soldiers, near);
        Boards.ensure(level, data, s, def);
        try {
            TownWaystone.ensure(level, s, def);
        } catch (Exception ex) {
            DragonfallKingdoms.LOG.warn("[Dragonfall] kingdoms: town waystone failed: {}", ex.toString());
        }
        try {
            Threats.watch(level, data, s, def);
        } catch (Exception ex) {
            DragonfallKingdoms.LOG.warn("[Dragonfall] kingdoms: threat watch failed: {}", ex.toString());
        }
        if (Rule.holding(s)) return; // a besieger holds the centre: no reinforcements

        long now = level.getGameTime();
        double scale = KConfig.NPC_SCALE.get();
        int folkCap = (int) Math.round(def.maxTownsfolk() * scale);
        int soldierCap = (int) Math.round(def.maxSoldiers() * scale);
        if (s.population < folkCap) folkCap = (int) s.population;
        if (s.army < soldierCap) soldierCap = (int) s.army;
        // Under siege the town keeps sending soldiers (at least 4 standing), so a besieger always has defenders to beat.
        boolean besieged = s.siegeBy != null;
        if (besieged) soldierCap = Math.max(soldierCap, 4);
        // A town that is mostly empty (just arrived, first visit) fills a few at a time every 2 s instead of all at once.
        boolean filling = besieged || folk.size() < folkCap / 2 || soldiers.size() < soldierCap / 2;
        if (!filling && now - s.lastTopUp < KConfig.NPC_RESPAWN_SECONDS.get() * 20L) return;
        s.lastTopUp = now;
        int folkBatch = Math.min(3, Math.max(1, folkCap / 4));
        int soldierBatch = Math.min(3, Math.max(1, soldierCap / 4));
        RandomSource rnd = level.getRandom();
        // one NPC per town role (kingdoms.60): lord, food merchant, smith, ... near a matching building
        int specials = 0;
        for (TownRole r : TownRole.values()) {
            if (r == TownRole.TOWNSFOLK || specials >= 2 || !Shops.present(def, s, r)) continue;
            if (folk.stream().anyMatch(n -> n.role() == r.id)) continue;
            spawnFolk(level, def, s, r, rnd);
            specials++;
        }
        for (KingdomNpc n : folk) {
            if (n.role() == TownRole.TOWNSFOLK.id) continue;
            nameRole(n, def);
            if (n.role() == TownRole.LORD.id && n.skin().contains("female")) n.setSkin(n.skin().replace("female", "male"));
            offRoof(level, s, n, home(s, TownRole.of(n.role())), rnd);
        }
        for (Mob m : soldiers) if (m.getTarget() == null && m instanceof PathfinderMob pm) offRoof(level, s, pm, null, rnd);
        long townsfolk = folk.stream().filter(n -> n.role() == TownRole.TOWNSFOLK.id).count();
        for (int i = 0; i < folkBatch && townsfolk + i < folkCap; i++) {
            spawnFolk(level, def, s, TownRole.TOWNSFOLK, rnd);
        }
        for (int i = 0; i < soldierBatch && soldiers.size() + i < soldierCap; i++) {
            spawnSoldier(level, def, s, rnd);
        }
    }

    /** Soldiers go after players who are enemies of their kingdom and inside its land. */
    private static void guard(KingdomsData data, KingdomDef def, List<Mob> soldiers, List<ServerPlayer> near) {
        if (soldiers.isEmpty()) return;
        for (ServerPlayer p : near) {
            if (p.isCreative() || p.isSpectator()) continue;
            if (Reputation.status(data, p, def) != Status.ENEMY) continue;
            for (Mob m : soldiers) {
                if (m.getTarget() == null && m.distanceToSqr(p) < 48 * 48) m.setTarget(p);
            }
        }
    }

    private static List<ServerPlayer> playersWithin(ServerLevel level, BlockPos c, int r) {
        double r2 = (double) r * r;
        return level.players().stream().filter(p -> {
            double dx = p.getX() - c.getX(), dz = p.getZ() - c.getZ();
            return dx * dx + dz * dz <= r2;
        }).toList();
    }

    private static BlockPos spot(ServerLevel level, KingdomDef def, KingdomsData.State s, RandomSource rnd) {
        for (int i = 0; i < 12; i++) {
            BlockPos base;
            if (!s.layout.isEmpty() && rnd.nextBoolean()) {
                base = s.layout.get(rnd.nextInt(s.layout.size())).origin();
                base = new BlockPos(base.getX() + rnd.nextInt(9) - 4, 0, base.getZ() + rnd.nextInt(9) - 4);
            } else {
                int r = Math.max(8, Tiers.core(def, s) * 2 / 3);
                base = s.center.offset(rnd.nextInt(r * 2 + 1) - r, 0, rnd.nextInt(r * 2 + 1) - r);
            }
            if (!loaded(level, base)) continue;
            BlockPos top = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, base);
            if (i < 9 && !street(s, top)) continue; // not on a roof (kingdoms.63), unless nothing else is found
            if (!level.getFluidState(top.below()).isEmpty() || !level.getFluidState(top).isEmpty()) continue;
            return top;
        }
        return null;
    }

    private static final int MERCHANT_RADIUS = 8;

    /** The y a person stands at on the town's levelled ground, or MIN_VALUE when the town has no levelled ground yet. */
    static int standY(KingdomsData.State s) {
        return s.flatY != Integer.MIN_VALUE ? s.flatY + 1 : Integer.MIN_VALUE;
    }

    /** False for a heightmap top that is a roof (well above the town's levelled ground). */
    private static boolean street(KingdomsData.State s, BlockPos top) {
        int y = standY(s);
        return y == Integer.MIN_VALUE || top.getY() <= y + 2;
    }

    private static BlockPos spotNear(ServerLevel level, KingdomsData.State s, BlockPos c, RandomSource rnd) {
        // the street around the building first (not its roof), then anything dry
        int ground = standY(s) != Integer.MIN_VALUE ? standY(s) : c.getY();
        for (int i = 0; i < 32; i++) {
            int reach = i < 16 ? 8 : 12;
            BlockPos base = c.offset(rnd.nextInt(reach * 2 + 1) - reach, 0, rnd.nextInt(reach * 2 + 1) - reach);
            if (!loaded(level, base)) continue;
            BlockPos top = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, base);
            if (top.getY() > ground + 2 || top.getY() < ground - 3) continue;
            if (!level.getFluidState(top.below()).isEmpty() || !level.getFluidState(top).isEmpty()) continue;
            return top;
        }
        for (int i = 0; i < 12; i++) {
            BlockPos base = c.offset(rnd.nextInt(17) - 8, 0, rnd.nextInt(17) - 8);
            if (!loaded(level, base)) continue;
            BlockPos top = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, base);
            if (!level.getFluidState(top.below()).isEmpty() || !level.getFluidState(top).isEmpty()) continue;
            return top;
        }
        return null;
    }

    private static final String[] FOLK_SKINS = {"citizen%s1", "citizen%s2", "citizen%s3", "settler%s1", "settler%s2", "settler%s3"};
    private static final String[] TONES = {"_a", "_b", "_d", "_w"};

    /** Where a role stands: the first building of the town whose blueprint path has one of the role's words, else the centre. */
    static BlockPos home(KingdomsData.State s, TownRole role) {
        if (role == TownRole.TOWNSFOLK) return s.center;
        Shops.RoleDef rd = Shops.role(role);
        if (rd != null) {
            for (String word : rd.near()) {
                for (KingdomsData.Planned pl : s.layout) {
                    if (pl.blueprint().contains(word)) return pl.origin();
                }
            }
        }
        return s.center;
    }

    /** Brings a town NPC or soldier standing on a roof down to the street (kingdoms.63); a role NPC gets a new home there. */
    private static void offRoof(ServerLevel level, KingdomsData.State s, PathfinderMob m, BlockPos home, RandomSource rnd) {
        int y = standY(s);
        if (y == Integer.MIN_VALUE || !m.onGround() || m.getBlockY() <= y + 3) return;
        if (Math.abs(m.getX() - s.center.getX()) > 160 || Math.abs(m.getZ() - s.center.getZ()) > 160) return;
        BlockPos to = spotNear(level, s, home != null ? home : m.blockPosition(), rnd);
        if (to == null || to.getY() > y + 2) return;
        m.getNavigation().stop();
        m.teleportTo(to.getX() + 0.5, to.getY(), to.getZ() + 0.5);
        if (home != null) m.restrictTo(to, MERCHANT_RADIUS);
        DragonfallKingdoms.LOG.info("[Dragonfall] kingdoms: moved {} off a roof in {} to {}", m.getName().getString(), s.id, to.toShortString());
    }

    private static void spawnFolk(ServerLevel level, KingdomDef def, KingdomsData.State s, TownRole role, RandomSource rnd) {
        boolean special = role != TownRole.TOWNSFOLK;
        BlockPos home = home(s, role);
        BlockPos pos = special ? spotNear(level, s, home, rnd) : spot(level, def, s, rnd);
        if (pos == null) return;
        KingdomNpc npc = DragonfallKingdoms.TOWNSFOLK.get().create(level);
        if (npc == null) return;
        Shops.RoleDef rd = special ? Shops.role(role) : null;
        String[] pool = rd != null && !rd.skins().isEmpty() ? rd.skins().toArray(new String[0]) : FOLK_SKINS;
        // female noble/aristocrat skins use MineColonies' dress model (128x128), which our humanoid model draws garbled
        String gender = role != TownRole.LORD && rnd.nextBoolean() ? "female" : "male";
        String skin = def.skinSet() + "/" + String.format(pool[rnd.nextInt(pool.length)], gender) + TONES[rnd.nextInt(TONES.length)];
        // town NPCs keep near their building, around the ground spot they spawn on (the blueprint origin can be inside it)
        npc.setup(def, role.id, skin, special ? pos : s.center, special ? MERCHANT_RADIUS : Tiers.core(def, s));
        npc.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, rnd.nextFloat() * 360F, 0F);
        if (special) nameRole(npc, def);
        level.addFreshEntity(npc);
        if (special) DragonfallKingdoms.LOG.info("[Dragonfall] kingdoms: {} {} spawned at {}", def.id(), role.key, pos.toShortString());
    }

    /** "Lord of Aldria" etc. Also renames merchants from before kingdoms.60. */
    static void nameRole(KingdomNpc npc, KingdomDef def) {
        Component want = TownRole.of(npc.role()).title(def);
        if (!want.equals(npc.getCustomName())) {
            npc.setCustomName(want);
            npc.setCustomNameVisible(true);
        }
    }

    private static void spawnSoldier(ServerLevel level, KingdomDef def, KingdomsData.State s, RandomSource rnd) {
        if (def.soldierTypes().isEmpty()) return;
        ResourceLocation id = def.soldierTypes().get(rnd.nextInt(def.soldierTypes().size()));
        EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getOptional(id).orElse(null);
        if (type == null) {
            DragonfallKingdoms.LOG.warn("[Dragonfall] missing entity {} for kingdom {}", id, def.id());
            return;
        }
        BlockPos pos = spot(level, def, s, rnd);
        if (pos == null) return;
        Entity e = type.create(level);
        if (!(e instanceof Mob mob)) {
            if (e != null) e.discard();
            return;
        }
        mob.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, rnd.nextFloat() * 360F, 0F);
        try {
            mob.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.EVENT, null);
        } catch (Exception ex) {
            DragonfallKingdoms.LOG.debug("[Dragonfall] kingdoms: finalizeSpawn of {} failed: {}", id, ex.toString());
        }
        mob.setPersistenceRequired();
        mob.addTag(SOLDIER_TAG);
        mob.addTag(soldierTag(def));
        nameSoldier(mob, def);
        if (mob instanceof PathfinderMob pm) pm.restrictTo(s.center, Tiers.territory(def, s));
        if (!level.addFreshEntity(mob)) return;
        Compat.enlist(level, mob, def);
    }

    /** /kingdoms refresh: the look-after part of the upkeep, for a loaded town with nobody near. */
    static int refresh(ServerLevel level, KingdomsData data, KingdomsData.State s, KingdomDef def) {
        if (!s.placed() || !s.ready() || !loaded(level, s.center)) return 0;
        AABB box = new AABB(s.center).inflate(Tiers.territory(def, s), 96, Tiers.territory(def, s));
        String tag = soldierTag(def);
        int n = 0;
        for (Mob m : level.getEntitiesOfClass(Mob.class, box, e -> e.getTags().contains(tag) && !e.getTags().contains(NAMED_TAG))) {
            nameSoldier(m, def);
            n++;
        }
        // redo the roads (bridges over water, the ring round the town hall); towns from before kingdoms.14 clear their trees by themselves
        s.paved.clear();
        data.setDirty();
        Boards.ensure(level, data, s, def);
        return n;
    }

    /** /kingdoms npcs: spawns the missing role NPCs of a loaded town (nobody needs to be near) and lists every role. */
    static List<String> roleReport(ServerLevel level, KingdomsData.State s, KingdomDef def) {
        List<String> out = new java.util.ArrayList<>();
        if (!s.placed() || !s.ready() || !loaded(level, s.center)) {
            out.add(def.id() + ": town not placed, not built or not loaded (forceload its centre " + (s.center == null ? "?" : s.center.toShortString()) + ")");
            return out;
        }
        AABB box = new AABB(s.center).inflate(Tiers.territory(def, s), 96, Tiers.territory(def, s));
        List<KingdomNpc> folk = level.getEntitiesOfClass(KingdomNpc.class, box, e -> e.kingdom().equals(def.id()));
        RandomSource rnd = level.getRandom();
        out.add(def.id() + ": tier " + s.tier + ", day " + s.ecoDay);
        for (TownRole r : TownRole.values()) {
            if (r == TownRole.TOWNSFOLK) continue;
            if (!Shops.present(def, s, r)) {
                out.add("  " + r.key + ": not in this town (or tier too low)");
                continue;
            }
            KingdomNpc n = folk.stream().filter(e -> e.role() == r.id).findFirst().orElse(null);
            boolean fresh = false;
            if (n == null) {
                spawnFolk(level, def, s, r, rnd);
                fresh = true;
                n = level.getEntitiesOfClass(KingdomNpc.class, box, e -> e.kingdom().equals(def.id()) && e.role() == r.id).stream().findFirst().orElse(null);
            }
            int lines = 0, have = 0, rare = 0;
            for (Shops.ShopTrade t : Shops.tradesFor(def, r)) {
                lines++;
                if (t.isRare()) { if (Shops.rolled(def, s, t)) rare++; continue; }
                if (t.loot() != null || BuiltInRegistries.ITEM.containsKey(t.variants().isEmpty() ? t.base().item() : t.variants().get(0))) have++;
            }
            out.add("  " + r.key + (fresh ? " (spawned)" : "") + ": " + (n == null ? "NOT SPAWNED" : n.blockPosition().toShortString() + " home " + home(s, r).toShortString() + " skin " + n.skin())
                    + ", lines " + lines + " (" + have + " regular items present, " + rare + " rare rolled today)");
        }
        return out;
    }

    /** Kingdom soldiers carry the kingdom's name, so they aren't mistaken for hireable recruits (shown when looked at). */
    public static void nameSoldier(Mob mob, KingdomDef def) {
        mob.setCustomName(net.minecraft.network.chat.Component.translatable("soldier.dragonfall_kingdoms." + def.id()).withColor(def.color()));
        mob.setCustomNameVisible(false);
        mob.addTag(NAMED_TAG);
    }

    private static final String NAMED_TAG = "dfk_named";

    /** True only for a fully generated, loaded chunk (Level.isLoaded is also true while it is still generating). */
    static boolean loaded(ServerLevel level, BlockPos pos) {
        return level.getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4) != null;
    }

    private NpcManager() {}
}
