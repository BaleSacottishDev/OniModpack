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
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.animal.horse.AbstractChestedHorse;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;

/**
 * Trade caravans between friendly kingdoms. On the road they are numbers (a point moving along the line between the
 * two towns); while a player is near that point the caravan walks as two pack mules and a few guards. Players can
 * escort one home (reputation, coins) or rob it (heavy reputation loss with the owner and its allies).
 */
public final class Caravans {
    public static final String TAG = "dfk_caravan";
    public static final String PACK_TAG = "dfk_caravan_pack";
    private static final String ID_TAG = "dfk_caravan_";
    private static final int LIVE_RANGE = 96;
    private static final int DESPAWN_RANGE = 144;

    // ---------------------------------------------------------------- daily: caravans set out

    public static void daily(MinecraftServer server, KingdomsData data) {
        RandomSource rnd = server.overworld().random;
        List<KingdomDef> all = Diplomacy.placed(data);
        for (int i = 0; i < all.size(); i++) {
            for (int j = i + 1; j < all.size(); j++) {
                KingdomDef a = all.get(i), b = all.get(j);
                if (a.isHorde() || b.isHorde() || data.caravans.size() >= 6) continue;
                if (Diplomacy.stance(data, a.id(), b.id()) == Diplomacy.Stance.HOSTILE) continue;
                // round C: a blizzard closes the roads, high taxes halve trade
                if (Economy.has(data.state(a.id()), Economy.EventKind.BLIZZARD) || Economy.has(data.state(b.id()), Economy.EventKind.BLIZZARD)) continue;
                double chance = KConfig.CARAVAN_CHANCE.get();
                if (data.state(a.id()).taxRate > 120 || data.state(b.id()).taxRate > 120) chance /= 2;
                if (rnd.nextDouble() >= chance) continue;
                boolean ab = rnd.nextBoolean();
                start(server, data, ab ? a : b, ab ? b : a);
            }
        }
    }

    /** Loads goods in one town for another. Returns the caravan or null when there is nothing to send. */
    public static KingdomsData.Caravan start(MinecraftServer server, KingdomsData data, KingdomDef from, KingdomDef to) {
        KingdomsData.State sf = data.state(from.id()), st = data.state(to.id());
        if (!sf.placed() || !st.placed()) return null;
        if (!sf.ecoReady) Economy.init(sf, from);
        if (!st.ecoReady) Economy.init(st, to);
        String tag = Economy.level(sf, "food") - Economy.level(st, "food") >= Economy.level(sf, "material") - Economy.level(st, "material") ? "food" : "material";
        long stock = "food".equals(tag) ? sf.food : sf.materials;
        long amount = Math.min(stock / 8, Economy.cap(sf) / 6);
        if (amount < 8) amount = Math.min(stock, 8);
        if (amount <= 0) return null;
        if ("food".equals(tag)) sf.food -= amount;
        else sf.materials -= amount;
        KingdomsData.Caravan c = new KingdomsData.Caravan();
        c.id = data.nextCaravanId++;
        c.from = from.id();
        c.to = to.id();
        c.tag = tag;
        c.amount = amount;
        c.value = amount * 2;
        data.caravans.add(c);
        data.setDirty();
        DragonfallKingdoms.LOG.info("[Dragonfall] kingdoms: caravan {} {} -> {} with {} {}", c.id, from.id(), to.id(), amount, tag);
        return c;
    }

    // ---------------------------------------------------------------- every 2 seconds

    public static void tick(ServerLevel level, KingdomsData data) {
        int live = 0;
        for (KingdomsData.Caravan c : data.caravans) if (!c.live.isEmpty()) live++;
        for (Iterator<KingdomsData.Caravan> it = data.caravans.iterator(); it.hasNext(); ) {
            KingdomsData.Caravan c = it.next();
            KingdomsData.State sf = data.kingdoms.get(c.from), st = data.kingdoms.get(c.to);
            if (sf == null || st == null || !sf.placed() || !st.placed()) {
                discard(level, c);
                it.remove();
                data.setDirty();
                continue;
            }
            double dist = Math.max(1, Math.hypot(st.center.getX() - sf.center.getX(), st.center.getZ() - sf.center.getZ()));
            if (!c.live.isEmpty()) {
                if (liveStep(level, data, c, sf, st, dist)) {
                    it.remove();
                    arrive(level.getServer(), data, c);
                } else if (c.live.isEmpty()) {
                    live--;
                }
                continue;
            }
            c.progress += 40.0 / (dist * KConfig.CARAVAN_TICKS_PER_BLOCK.get());
            if (c.progress >= 1) {
                it.remove();
                arrive(level.getServer(), data, c);
                continue;
            }
            if (live < KConfig.MAX_LIVE_CARAVANS.get()) {
                BlockPos at = where(sf, st, c.progress);
                if (NpcManager.loaded(level, at) && nearestPlayer(level, at, LIVE_RANGE) != null && spawn(level, data, c, at, sf, st)) live++;
            }
        }
    }

    static BlockPos where(KingdomsData.State sf, KingdomsData.State st, double t) {
        return new BlockPos((int) Math.round(sf.center.getX() + (st.center.getX() - sf.center.getX()) * t), 64,
                (int) Math.round(sf.center.getZ() + (st.center.getZ() - sf.center.getZ()) * t));
    }

    private static ServerPlayer nearestPlayer(ServerLevel level, BlockPos at, int r) {
        ServerPlayer best = null;
        double bd = (double) r * r;
        for (ServerPlayer p : level.players()) {
            if (p.isSpectator()) continue;
            double d = p.distanceToSqr(at.getX(), p.getY(), at.getZ());
            if (d <= bd) { bd = d; best = p; }
        }
        return best;
    }

    private static boolean spawn(ServerLevel level, KingdomsData data, KingdomsData.Caravan c, BlockPos at, KingdomsData.State sf, KingdomsData.State st) {
        KingdomDef from = KingdomDefs.get(c.from);
        if (from == null) return false;
        BlockPos ground = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, at);
        if (!level.getFluidState(ground.below()).isEmpty()) return false;
        RandomSource rnd = level.getRandom();
        List<UUID> ids = new ArrayList<>();
        for (int i = 0; i < 2; i++) {
            var mule = EntityType.MULE.create(level);
            if (mule == null) continue;
            mule.moveTo(ground.getX() + 0.5 + i, ground.getY(), ground.getZ() + 0.5, rnd.nextFloat() * 360, 0);
            mule.setChest(true);
            mule.setTamed(true);
            mule.setPersistenceRequired();
            mule.addTag(TAG);
            mule.addTag(PACK_TAG);
            mule.addTag(ID_TAG + c.id);
            mule.setCustomName(Component.translatable("entity.dragonfall_kingdoms.caravan", from.name()));
            if (level.addFreshEntity(mule)) ids.add(mule.getUUID());
        }
        int guards = 2 + rnd.nextInt(3);
        for (int i = 0; i < guards && !from.soldierTypes().isEmpty(); i++) {
            ResourceLocation id = from.soldierTypes().get(rnd.nextInt(from.soldierTypes().size()));
            EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getOptional(id).orElse(null);
            if (type == null) continue;
            Entity e = type.create(level);
            if (!(e instanceof Mob mob)) {
                if (e != null) e.discard();
                continue;
            }
            mob.moveTo(ground.getX() + 0.5 + rnd.nextInt(5) - 2, ground.getY(), ground.getZ() + 0.5 + rnd.nextInt(5) - 2, rnd.nextFloat() * 360, 0);
            try {
                mob.finalizeSpawn(level, level.getCurrentDifficultyAt(ground), MobSpawnType.EVENT, null);
            } catch (Exception ignored) {
                // some soldiers need more context; they still work without it
            }
            mob.setPersistenceRequired();
            mob.addTag(TAG);
            mob.addTag(ID_TAG + c.id);
            mob.addTag(NpcManager.SOLDIER_TAG);
            mob.addTag(NpcManager.soldierTag(from));
            NpcManager.nameSoldier(mob, from);
            if (level.addFreshEntity(mob)) {
                Compat.enlist(level, mob, from);
                ids.add(mob.getUUID());
            }
        }
        if (ids.isEmpty()) return false;
        c.live.clear();
        c.live.addAll(ids);
        c.escorts.clear();
        DragonfallKingdoms.LOG.info("[Dragonfall] kingdoms: caravan {} walks live at {} ({} entities)", c.id, ground.toShortString(), ids.size());
        return true;
    }

    /** Moves a live caravan. Returns true when it arrived; empties c.live when it went back to numbers. */
    private static boolean liveStep(ServerLevel level, KingdomsData data, KingdomsData.Caravan c, KingdomsData.State sf, KingdomsData.State st, double dist) {
        List<Mob> mobs = new ArrayList<>();
        Mob lead = null;
        for (UUID u : c.live) {
            Entity e = level.getEntity(u);
            if (e instanceof Mob m && m.isAlive()) {
                mobs.add(m);
                if (lead == null && m.getTags().contains(PACK_TAG)) lead = m;
            }
        }
        if (lead == null) {
            // the pack animals are gone (unloaded or killed without a robber): back to numbers
            for (Mob m : mobs) m.discard();
            c.live.clear();
            return false;
        }
        Vec3 a = Vec3.atCenterOf(sf.center), b = Vec3.atCenterOf(st.center);
        Vec3 ab = new Vec3(b.x - a.x, 0, b.z - a.z);
        double len = Math.max(1, ab.horizontalDistance());
        Vec3 dir = ab.scale(1 / len);
        c.progress = Math.max(c.progress, Math.min(1, ((lead.getX() - a.x) * dir.x + (lead.getZ() - a.z) * dir.z) / len));
        if (lead.distanceToSqr(b.x, lead.getY(), b.z) < 40 * 40 || c.progress >= 0.999) {
            for (Mob m : mobs) m.discard();
            c.live.clear();
            return true;
        }
        ServerPlayer near = nearestPlayer(level, lead.blockPosition(), DESPAWN_RANGE);
        if (near == null) {
            for (Mob m : mobs) m.discard();
            c.live.clear();
            return false;
        }
        KingdomDef from = KingdomDefs.get(c.from);
        for (ServerPlayer p : level.players()) {
            if (from != null && p.distanceToSqr(lead) < 32 * 32 && Reputation.status(data, p, from) != Status.ENEMY) c.escorts.add(p.getUUID());
        }
        double ahead = Math.min(len, (c.progress * len) + 20);
        BlockPos goal = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                BlockPos.containing(a.x + dir.x * ahead, 64, a.z + dir.z * ahead));
        for (Mob m : mobs) {
            if (m.getTarget() != null) continue;
            if (m != lead && m.distanceToSqr(lead) > 12 * 12) m.getNavigation().moveTo(lead, 1.2);
            else if (m.getNavigation().isDone() || level.getGameTime() % 200 < 40) m.getNavigation().moveTo(goal.getX() + 0.5, goal.getY(), goal.getZ() + 0.5, 1.0);
            if (m instanceof PathfinderMob pm) pm.clearRestriction();
        }
        return false;
    }

    private static void arrive(MinecraftServer server, KingdomsData data, KingdomsData.Caravan c) {
        KingdomsData.State st = data.state(c.to), sf = data.state(c.from);
        long cap = Economy.cap(st);
        if ("food".equals(c.tag)) st.food = Math.min(cap, st.food + c.amount);
        else st.materials = Math.min(cap, st.materials + c.amount);
        long pay = Math.min(st.treasury, c.value);
        st.treasury -= pay;
        sf.treasury += pay;
        Diplomacy.add(server, data, c.from, c.to, 2);
        KingdomDef from = KingdomDefs.get(c.from);
        if (from != null) {
            for (UUID u : c.escorts) {
                ServerPlayer p = server.getPlayerList().getPlayer(u);
                if (p == null) continue;
                Reputation.add(data, p, from, KConfig.REP_ESCORT.get());
                Economy.giveCoins(p, 16);
                Advancements.grant(p, "escort_caravan");
                p.sendSystemMessage(Component.translatable("msg.dragonfall_kingdoms.escorted", from.name(), KConfig.REP_ESCORT.get()).withStyle(ChatFormatting.GREEN));
            }
        }
        data.setDirty();
        DragonfallKingdoms.LOG.info("[Dragonfall] kingdoms: caravan {} arrived in {} ({} escorts)", c.id, c.to, c.escorts.size());
    }

    private static void discard(ServerLevel level, KingdomsData.Caravan c) {
        for (UUID u : c.live) {
            Entity e = level.getEntity(u);
            if (e != null) e.discard();
        }
        c.live.clear();
    }

    /** A pack mule died. Killed by a player and the last one: the caravan is robbed. */
    public static void onPackDeath(ServerLevel level, Entity dead, ServerPlayer killer) {
        KingdomsData data = KingdomsData.get(level.getServer());
        KingdomsData.Caravan c = byEntity(data, dead);
        if (c == null) return;
        boolean otherPack = false;
        for (UUID u : c.live) {
            Entity e = level.getEntity(u);
            if (e != null && e != dead && e.isAlive() && e.getTags().contains(PACK_TAG)) otherPack = true;
        }
        if (otherPack && killer == null) return;
        data.caravans.remove(c);
        data.setDirty();
        KingdomDef from = KingdomDefs.get(c.from);
        // guards stay to fight the robber, then leave
        for (UUID u : c.live) {
            Entity e = level.getEntity(u);
            if (e instanceof Mob m && e.isAlive()) {
                if (m.getTags().contains(PACK_TAG)) { m.discard(); continue; }
                if (killer != null) m.setTarget(killer);
                orphans.add(new Orphan(u, level.getGameTime() + 1200));
            }
        }
        c.live.clear();
        if (killer == null || from == null) return;
        Reputation.add(data, killer, from, KConfig.REP_ROB.get());
        for (KingdomDef o : Diplomacy.placed(data)) {
            if (o != from && Diplomacy.stance(data, from.id(), o.id()) == Diplomacy.Stance.ALLY) Reputation.add(data, killer, o, KConfig.REP_ROB_ALLY.get());
        }
        long loot = c.value / 3;
        Economy.giveCoins(killer, loot);
        int items = (int) Math.min(64, c.amount / 4);
        for (KingdomDef.Trade t : from.trades()) {
            if (items <= 0) break;
            if (!t.buy() || !c.tag.equals(t.tag())) continue;
            Item it = BuiltInRegistries.ITEM.getOptional(t.item()).orElse(null);
            if (it == null) continue;
            int n = Math.min(items, it.getDefaultMaxStackSize());
            net.minecraft.world.level.block.Block.popResource(level, dead.blockPosition(), new ItemStack(it, n));
            items -= n;
        }
        Advancements.grant(killer, "rob_caravan");
        killer.sendSystemMessage(Component.translatable("msg.dragonfall_kingdoms.robbed", from.name(), loot, KConfig.REP_ROB.get()).withStyle(ChatFormatting.RED));
        Economy.news(level.getServer(), data, from, Component.translatable("news.dragonfall_kingdoms.robbed", from.name(), killer.getDisplayName()));
        DragonfallKingdoms.LOG.info("[Dragonfall] kingdoms: caravan {} of {} robbed by {}", c.id, c.from, killer.getGameProfile().getName());
    }

    private static KingdomsData.Caravan byEntity(KingdomsData data, Entity e) {
        for (KingdomsData.Caravan c : data.caravans) if (e.getTags().contains(ID_TAG + c.id)) return c;
        return null;
    }

    private record Orphan(UUID id, long until) {}
    private static final List<Orphan> orphans = new ArrayList<>();

    /** Guards of a robbed caravan leave after a minute once they have no target. */
    public static void cleanOrphans(ServerLevel level) {
        long now = level.getGameTime();
        orphans.removeIf(o -> {
            Entity e = level.getEntity(o.id());
            if (e == null || !e.isAlive()) return true;
            if (now < o.until() || e instanceof Mob m && m.getTarget() != null && m.getTarget().isAlive()) return false;
            e.discard();
            return true;
        });
    }

    public static void clear() {
        orphans.clear();
    }

    private Caravans() {}
}
