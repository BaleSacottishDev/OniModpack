package dev.dragonfall.kingdoms;

import dev.dragonfall.kingdoms.compat.Compat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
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
        if (!s.placed() || !s.built) return;
        List<ServerPlayer> near = playersWithin(level, s.center, def.territoryRadius() + 48);
        if (near.isEmpty()) return;
        if (!loaded(level, s.center)) return;
        AABB box = new AABB(s.center).inflate(def.territoryRadius(), 96, def.territoryRadius());
        List<KingdomNpc> folk = level.getEntitiesOfClass(KingdomNpc.class, box, e -> e.kingdom().equals(def.id()));
        String tag = soldierTag(def);
        List<Mob> soldiers = level.getEntitiesOfClass(Mob.class, box, e -> e.getTags().contains(tag) && !e.getTags().contains(Raids.TAG) && !e.getTags().contains(Raids.BATTLE_TAG) && !e.getTags().contains(Caravans.TAG));
        for (Mob m : soldiers) if (!m.getTags().contains(NAMED_TAG)) nameSoldier(m, def);
        guard(data, def, soldiers, near);
        Boards.ensure(level, data, s, def);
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
        boolean hasMerchant = folk.stream().anyMatch(n -> n.role() == KingdomNpc.ROLE_MERCHANT);
        for (int i = 0; i < folkBatch && folk.size() + i < folkCap; i++) {
            int role = !hasMerchant && !def.trades().isEmpty() ? KingdomNpc.ROLE_MERCHANT : KingdomNpc.ROLE_TOWNSFOLK;
            hasMerchant |= role == KingdomNpc.ROLE_MERCHANT;
            spawnFolk(level, def, s, role, rnd);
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
                int r = Math.max(8, def.coreRadius() * 2 / 3);
                base = s.center.offset(rnd.nextInt(r * 2 + 1) - r, 0, rnd.nextInt(r * 2 + 1) - r);
            }
            if (!loaded(level, base)) continue;
            BlockPos top = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, base);
            if (!level.getFluidState(top.below()).isEmpty() || !level.getFluidState(top).isEmpty()) continue;
            return top;
        }
        return null;
    }

    private static final int MERCHANT_RADIUS = 12;

    private static BlockPos spotNear(ServerLevel level, BlockPos c, RandomSource rnd) {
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
    private static final String[] MERCHANT_SKINS = {"crafter%s1", "baker%s1", "blacksmith%s1"};
    private static final String[] TONES = {"_a", "_b", "_d", "_w"};

    private static void spawnFolk(ServerLevel level, KingdomDef def, KingdomsData.State s, int role, RandomSource rnd) {
        boolean merchant = role == KingdomNpc.ROLE_MERCHANT;
        BlockPos pos = merchant ? spotNear(level, s.center, rnd) : spot(level, def, s, rnd);
        if (pos == null) return;
        KingdomNpc npc = DragonfallKingdoms.TOWNSFOLK.get().create(level);
        if (npc == null) return;
        String[] pool = role == KingdomNpc.ROLE_MERCHANT ? MERCHANT_SKINS : FOLK_SKINS;
        String gender = rnd.nextBoolean() ? "female" : "male";
        String skin = def.skinSet() + "/" + String.format(pool[rnd.nextInt(pool.length)], gender) + TONES[rnd.nextInt(TONES.length)];
        npc.setup(def, role, skin, s.center, merchant ? MERCHANT_RADIUS : def.coreRadius()); // the merchant keeps to the town centre
        npc.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, rnd.nextFloat() * 360F, 0F);
        if (role == KingdomNpc.ROLE_MERCHANT) {
            npc.setCustomName(net.minecraft.network.chat.Component.translatable("entity.dragonfall_kingdoms.merchant", def.name()));
        }
        level.addFreshEntity(npc);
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
        if (mob instanceof PathfinderMob pm) pm.restrictTo(s.center, def.territoryRadius());
        if (!level.addFreshEntity(mob)) return;
        Compat.enlist(level, mob, def);
    }

    /** /kingdoms refresh: the look-after part of the upkeep, for a loaded town with nobody near. */
    static int refresh(ServerLevel level, KingdomsData data, KingdomsData.State s, KingdomDef def) {
        if (!s.placed() || !s.built || !loaded(level, s.center)) return 0;
        AABB box = new AABB(s.center).inflate(def.territoryRadius(), 96, def.territoryRadius());
        String tag = soldierTag(def);
        int n = 0;
        for (Mob m : level.getEntitiesOfClass(Mob.class, box, e -> e.getTags().contains(tag) && !e.getTags().contains(NAMED_TAG))) {
            nameSoldier(m, def);
            n++;
        }
        // redo the roads (bridges over water) and the tree clearing, for towns built by an older version
        s.paved.clear();
        s.cleared = false;
        s.clearCursor = 0;
        data.setDirty();
        Boards.ensure(level, data, s, def);
        return n;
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
