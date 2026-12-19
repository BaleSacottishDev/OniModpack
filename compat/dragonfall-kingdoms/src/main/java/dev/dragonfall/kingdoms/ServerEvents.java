package dev.dragonfall.kingdoms;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Game-bus listeners: placement on start, the builder and NPC ticks, territory rules, reputation and the dragon guard. */
public final class ServerEvents {
    private static final Map<UUID, String> lastZone = new HashMap<>();
    private static long lastDay = -1;
    private static boolean pendingAutoPlace;
    private static TownPlanner.SiteSearch search;
    private static final java.util.Set<String> autoTried = new java.util.HashSet<>();

    @SubscribeEvent
    public static void onReload(AddReloadListenerEvent e) {
        e.addListener(new KingdomDefs());
        e.addListener(new Shops());
    }

    @SubscribeEvent
    public static void onCommands(RegisterCommandsEvent e) {
        KingdomCommands.register(e.getDispatcher());
    }

    private static final java.util.List<dev.dragonfall.kingdoms.compat.Compat.NewColony> newColonies = new java.util.ArrayList<>();

    private static boolean siegeHooked;

    @SubscribeEvent
    public static void onStarted(ServerStartedEvent e) {
        try {
            Shops.check(e.getServer());
        } catch (Exception ex) {
            DragonfallKingdoms.LOG.error("[Dragonfall] kingdoms: town shop check failed: {}", ex.toString());
        }
        MinecraftServer server = e.getServer();
        if (!siegeHooked) {
            siegeHooked = true;
            dev.dragonfall.kingdoms.compat.Compat.onSiegeSuccess((team, leaders) -> {
                MinecraftServer sv = net.neoforged.neoforge.server.ServerLifecycleHooks.getCurrentServer();
                if (sv != null) sv.execute(() -> Rule.onRecruitsSiege(sv, team, leaders));
            });
        }
        try {
            Diplomacy.sync(server, KingdomsData.get(server));
        } catch (Exception ex) {
            DragonfallKingdoms.LOG.error("[Dragonfall] kingdoms: diplomacy sync failed: {}", ex.toString());
        }
        dev.dragonfall.kingdoms.compat.Compat.hookOnce(c -> {
            synchronized (newColonies) {
                newColonies.add(c);
            }
        });
        try {
            KingdomsData data = KingdomsData.get(server);
            for (KingdomsData.State s : data.kingdoms.values()) {
                KingdomDef def = KingdomDefs.get(s.id);
                if (def == null || !s.placed()) continue;
                if (s.landReady()) LandPlanner.rebuildBorder(s, def);
                else LandPlanner.start(server.overworld(), data, s, def); // worlds from before terrain-based land
            }
            if (data.autoPlacementDone || KingdomDefs.all().isEmpty()) return;
            boolean isNew = server.overworld().getGameTime() <= KConfig.NEW_WORLD_MAX_AGE_TICKS.get();
            if ((isNew && KConfig.AUTO_PLACE_NEW_WORLDS.get()) || KConfig.AUTO_PLACE_EXISTING_WORLDS.get()) {
                pendingAutoPlace = true; // spread over ticks by autoPlaceStep, so the start does not stall
            } else {
                DragonfallKingdoms.LOG.info("[Dragonfall] kingdoms: existing world, not placing automatically (use /kingdoms place)");
                data.autoPlacementDone = true;
                data.setDirty();
            }
        } catch (Exception ex) {
            DragonfallKingdoms.LOG.error("[Dragonfall] kingdoms: placement on start failed: {}", ex.toString());
        }
    }

    @SubscribeEvent
    public static void onStopped(ServerStoppedEvent e) {
        lastZone.clear();
        lastDay = -1;
        pendingAutoPlace = false;
        search = null;
        autoTried.clear();
        LandPlanner.clear();
        TownPlanner.clearCache();
        StructureProbe.clearCache();
        Raids.clear();
        Caravans.clear();
        Tiers.clear();
        TownRoads.clear();
        synchronized (deniedHalls) {
            deniedHalls.clear();
        }
    }

    @SubscribeEvent
    public static void onTick(ServerTickEvent.Post e) {
        MinecraftServer server = e.getServer();
        ServerLevel level = server.overworld();
        KingdomsData data = KingdomsData.get(server);
        long t0 = System.nanoTime();
        if (pendingAutoPlace) autoPlaceStep(server, data);
        slow("site search", t0);
        if (data.kingdoms.isEmpty()) return;
        checkNewColonies(server, data);
        removeDeniedHalls(server);
        long t1 = System.nanoTime();
        try {
            LandPlanner.tick(level, data);
        } catch (Exception ex) {
            DragonfallKingdoms.LOG.error("[Dragonfall] kingdoms: land search failed: {}", ex.toString());
            LandPlanner.clear();
        }
        slow("land search", t1);
        long t2 = System.nanoTime();
        try {
            TownBuilder.tick(level, data);
        } catch (Exception ex) {
            DragonfallKingdoms.LOG.error("[Dragonfall] kingdoms: builder failed: {}", ex.toString());
        }
        slow("builder", t2);
        int t = server.getTickCount();
        if (t % 40 == 0) {
            for (KingdomsData.State s : data.kingdoms.values()) {
                KingdomDef def = KingdomDefs.get(s.id);
                if (def == null) continue;
                try {
                    NpcManager.tick(level, data, s, def);
                } catch (Exception ex) {
                    DragonfallKingdoms.LOG.error("[Dragonfall] kingdoms: NPC upkeep of {} failed: {}", s.id, ex.toString());
                }
            }
        }
        if (t % 20 == 10) {
            for (ServerPlayer p : server.getPlayerList().getPlayers()) territoryMessage(server, data, p);
        }
        phase3(level, data, t);
        long day = level.getDayTime() / 24000L;
        if (lastDay >= 0 && day > lastDay) Economy.dailyAll(server);
        if (t % 20 == 5) {
            for (ServerPlayer p : server.getPlayerList().getPlayers()) {
                try {
                    Economy.onlineTick(server, data, p, 20);
                } catch (Exception ex) {
                    DragonfallKingdoms.LOG.error("[Dragonfall] kingdoms: taxes failed: {}", ex.toString());
                }
            }
        }
        lastDay = day;
    }

    private static void phase3(ServerLevel level, KingdomsData data, int t) {
        // each part on its own: one failing must not stop the others (a caravan error used to stop sieges)
        if (t % 20 == 15) safe("raids", () -> Raids.tick(level, data));
        if (t % 40 == 25) {
            safe("caravans", () -> Caravans.tick(level, data));
            safe("caravan cleanup", () -> Caravans.cleanOrphans(level));
            safe("families", () -> Family.tick(level.getServer(), data));
            safe("tiers", () -> Tiers.tick(level.getServer(), data));
            safe("rule", () -> Rule.tick(level, data));
        }
        if (t % 100 == 35) safe("battles", () -> Raids.battleTick(level, data));
        if (t % 600 == 45) safe("colony raids", () -> Raids.colonyTick(level, data));
        if (t % (20 * KConfig.FEED_INTERVAL_SECONDS.get()) == 55) safe("soldier feeding", () -> Supplies.tick(level, data));
    }

    private static final java.util.Map<String, Long> lastError = new java.util.HashMap<>();

    /** Logs a phase of the add-on's tick that took over 250 ms (finding what makes a new world lag). */
    private static void slow(String what, long since) {
        long ms = (System.nanoTime() - since) / 1_000_000;
        if (ms > 250) DragonfallKingdoms.LOG.info("[Dragonfall] kingdoms: slow {} tick {} ms", what, ms);
    }

    private static void safe(String what, Runnable r) {
        try {
            r.run();
        } catch (Exception ex) {
            long now = System.currentTimeMillis();
            if (now - lastError.getOrDefault(what, 0L) > 60000) { // at most once a minute per part
                lastError.put(what, now);
                DragonfallKingdoms.LOG.error("[Dragonfall] kingdoms: {} failed: {}", what, ex.toString(), ex);
            }
        }
    }

    /** Searches a site a few candidates per tick, then places that kingdom; each kingdom is tried once per server start. */
    private static void autoPlaceStep(MinecraftServer server, KingdomsData data) {
        if (search == null && server.getTickCount() < KConfig.PLACE_DELAY_SECONDS.get() * 20) return;
        if (search == null) {
            for (KingdomDef def : KingdomDefs.all()) {
                KingdomsData.State st = data.kingdoms.get(def.id());
                if ((st != null && st.placed()) || !autoTried.add(def.id())) continue;
                search = new TownPlanner.SiteSearch(server.overworld(), def, Kingdoms.otherCenters(data, def.id()));
                return;
            }
            pendingAutoPlace = false;
            autoTried.clear();
            data.autoPlacementDone = true;
            data.setDirty();
            DragonfallKingdoms.LOG.info("[Dragonfall] kingdoms: automatic placement finished");
            return;
        }
        if (!search.step(2)) return;
        KingdomDef def = search.def();
        BlockPos site = search.result();
        var keepOut = search.keepOut();
        search = null;
        try {
            if (site == null || !Kingdoms.place(server, def, site, keepOut)) data.kingdoms.remove(def.id());
        } catch (Exception ex) {
            DragonfallKingdoms.LOG.error("[Dragonfall] kingdoms: placing {} failed: {}", def.id(), ex.toString());
            data.kingdoms.remove(def.id());
        }
    }

    private static void territoryMessage(MinecraftServer server, KingdomsData data, ServerPlayer p) {
        Kingdoms.Hit hit = Kingdoms.at(server, p.serverLevel(), p.blockPosition());
        String key = hit == null ? "" : hit.def().id() + ":" + (hit.zone() == Kingdoms.Zone.BUFFER ? "b" : "t");
        String before = lastZone.put(p.getUUID(), key);
        if (key.equals(before) || before == null && key.isEmpty()) return;
        DragonfallKingdoms.LOG.info("[Dragonfall] kingdoms: {} zone {} -> {}", p.getGameProfile().getName(), before, key);
        if (hit == null) {
            p.displayClientMessage(Component.translatable("msg.dragonfall_kingdoms.left_land"), true);
            return;
        }
        Status st = Reputation.status(data, p, hit.def());
        if (hit.zone() == Kingdoms.Zone.BUFFER) {
            p.displayClientMessage(Component.translatable("msg.dragonfall_kingdoms.border", hit.def().name()), true);
            return;
        }
        if (before != null && before.startsWith(hit.def().id() + ":t")) return;
        KingdomsData.PlayerK pk = data.player(Family.id(data, p), hit.def().id());
        if (!pk.visited) {
            pk.visited = true;
            data.setDirty();
            Advancements.grant(p, "root");
            Advancements.grant(p, "visit_" + hit.def().id());
        }
        p.connection.send(new ClientboundSetTitlesAnimationPacket(10, 50, 15));
        p.connection.send(new ClientboundSetTitleTextPacket(hit.def().name().copy().withColor(hit.def().color())));
        p.connection.send(new ClientboundSetSubtitleTextPacket(Component.translatable("msg.dragonfall_kingdoms.your_status", st.label())));
        p.sendSystemMessage(Component.translatable("msg.dragonfall_kingdoms.entered", hit.def().name(), st.label(), Reputation.get(data, p, hit.def())));
        Reputation.joinHint(data, p, hit.def());
    }

    /**
     * MineColonies founds a colony through its own build-tool/GUI flow, which ignores a cancelled place event.
     * A colony founded inside a kingdom's land (not its border) is removed again the next tick and the town hall returned.
     */
    private static void checkNewColonies(MinecraftServer server, KingdomsData data) {
        java.util.List<dev.dragonfall.kingdoms.compat.Compat.NewColony> todo;
        synchronized (newColonies) {
            if (newColonies.isEmpty()) return;
            todo = new java.util.ArrayList<>(newColonies);
            newColonies.clear();
        }
        for (var c : todo) {
            ServerLevel level = server.getLevel(c.dim());
            if (level == null || c.center() == null) continue;
            Kingdoms.Hit hit = Kingdoms.at(server, level, c.center());
            if (hit == null) continue;
            ServerPlayer owner = c.owner() == null ? null : server.getPlayerList().getPlayer(c.owner());
            if (hit.zone() == Kingdoms.Zone.BUFFER) {
                if (owner != null) {
                    Reputation.add(data, owner, hit.def(), KConfig.REP_BUFFER_COLONY.get());
                    owner.sendSystemMessage(Component.translatable("msg.dragonfall_kingdoms.colony_buffer", hit.def().name()));
                }
                continue;
            }
            if (owner != null && owner.isCreative()) continue;
            DragonfallKingdoms.LOG.info("[Dragonfall] kingdoms: colony {} at {} is inside {}, removing it", c.id(), c.center().toShortString(), hit.def().id());
            dev.dragonfall.kingdoms.compat.Compat.deleteColony(c.id(), c.dim());
            var hall = BuiltInRegistries.BLOCK.get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("minecolonies", "blockhuttownhall"));
            if (level.getBlockState(c.center()).is(hall)) {
                level.removeBlock(c.center(), false);
                net.minecraft.world.item.ItemStack back = new net.minecraft.world.item.ItemStack(hall.asItem());
                if (owner != null) {
                    if (!owner.getInventory().add(back)) owner.drop(back, false);
                } else {
                    net.minecraft.world.level.block.Block.popResource(level, c.center(), back);
                }
            }
            if (owner != null) owner.sendSystemMessage(Component.translatable("msg.dragonfall_kingdoms.colony_denied", hit.def().name(), Kingdoms.blocksToLeave(hit, c.center())));
        }
    }

    private record DeniedHall(net.minecraft.resources.ResourceKey<Level> dim, BlockPos pos, UUID player) {}
    private static final java.util.List<DeniedHall> deniedHalls = new java.util.ArrayList<>();

    /** MineColonies may set the town hall block itself even when the place event is cancelled: take it out again. */
    private static void removeDeniedHalls(MinecraftServer server) {
        java.util.List<DeniedHall> todo;
        synchronized (deniedHalls) {
            if (deniedHalls.isEmpty()) return;
            todo = new java.util.ArrayList<>(deniedHalls);
            deniedHalls.clear();
        }
        var hall = BuiltInRegistries.BLOCK.get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("minecolonies", "blockhuttownhall"));
        for (DeniedHall d : todo) {
            ServerLevel level = server.getLevel(d.dim());
            if (level == null || !level.getBlockState(d.pos()).is(hall)) continue;
            level.removeBlock(d.pos(), false);
            ServerPlayer p = server.getPlayerList().getPlayer(d.player());
            net.minecraft.world.item.ItemStack back = new net.minecraft.world.item.ItemStack(hall.asItem());
            if (p != null && !p.isCreative()) {
                if (!p.getInventory().add(back)) p.drop(back, false);
            } else if (p == null) {
                net.minecraft.world.level.block.Block.popResource(level, d.pos(), back);
            }
            DragonfallKingdoms.LOG.info("[Dragonfall] kingdoms: removed a town hall placed at {} inside a kingdom", d.pos().toShortString());
        }
    }

    // --- territory rules ---

    private static boolean mayBuildInCore(ServerPlayer p, KingdomsData data, KingdomDef def) {
        return p.isCreative() || Reputation.status(data, p, def) == Status.RULER;
    }

    @SubscribeEvent
    public static void onBreak(BlockEvent.BreakEvent e) {
        if (!(e.getPlayer() instanceof ServerPlayer p) || !(e.getLevel() instanceof ServerLevel level)) return;
        Kingdoms.Hit hit = Kingdoms.at(p.server, level, e.getPos());
        if (hit == null || hit.zone() != Kingdoms.Zone.CORE) return;
        if (mayBuildInCore(p, KingdomsData.get(p.server), hit.def())) return;
        e.setCanceled(true);
        p.displayClientMessage(Component.translatable("msg.dragonfall_kingdoms.protected", hit.def().name()), true);
    }

    @SubscribeEvent
    public static void onPlace(BlockEvent.EntityPlaceEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || !(e.getLevel() instanceof ServerLevel level)) return;
        BlockPos pos = e.getPos();
        Kingdoms.Hit hit = Kingdoms.at(p.server, level, pos);
        if (hit == null) return;
        KingdomsData data = KingdomsData.get(p.server);
        String id = BuiltInRegistries.BLOCK.getKey(e.getPlacedBlock().getBlock()).toString();
        if (id.equals("minecolonies:blockhuttownhall")) {
            if (hit.zone() != Kingdoms.Zone.BUFFER && !p.isCreative()) {
                e.setCanceled(true);
                synchronized (deniedHalls) {
                    deniedHalls.add(new DeniedHall(level.dimension(), pos.immutable(), p.getUUID()));
                }
                p.sendSystemMessage(Component.translatable("msg.dragonfall_kingdoms.colony_denied", hit.def().name(), Kingdoms.blocksToLeave(hit, pos)));
            }
            return;
        }
        if (hit.zone() == Kingdoms.Zone.CORE && !mayBuildInCore(p, data, hit.def())) {
            e.setCanceled(true);
            p.displayClientMessage(Component.translatable("msg.dragonfall_kingdoms.protected", hit.def().name()), true);
        }
    }

    /**
     * Recruits stops survival players from building in another faction's claims, and a town's land stays claimed by
     * the kingdom's faction after a family takes it over. Let the ruling family build in its own town (kingdoms.35).
     */
    @SubscribeEvent(priority = net.neoforged.bus.api.EventPriority.LOWEST, receiveCanceled = true)
    public static void onPlaceRuler(BlockEvent.EntityPlaceEvent e) {
        if (!e.isCanceled() || !(e.getEntity() instanceof ServerPlayer p) || !(e.getLevel() instanceof ServerLevel level)) return;
        if (BuiltInRegistries.BLOCK.getKey(e.getPlacedBlock().getBlock()).toString().equals("minecolonies:blockhuttownhall")) return;
        if (rulesHere(p, level, e.getPos())) e.setCanceled(false);
    }

    @SubscribeEvent(priority = net.neoforged.bus.api.EventPriority.LOWEST, receiveCanceled = true)
    public static void onBreakRuler(BlockEvent.BreakEvent e) {
        if (!e.isCanceled() || !(e.getPlayer() instanceof ServerPlayer p) || !(e.getLevel() instanceof ServerLevel level)) return;
        if (rulesHere(p, level, e.getPos())) e.setCanceled(false);
    }

    private static boolean rulesHere(ServerPlayer p, ServerLevel level, BlockPos pos) {
        try {
            Kingdoms.Hit hit = Kingdoms.at(p.server, level, pos);
            if (hit == null || hit.zone() == Kingdoms.Zone.BUFFER) return false;
            return Reputation.status(KingdomsData.get(p.server), p, hit.def()) == Status.RULER;
        } catch (Throwable t) {
            return false;
        }
    }

    @SubscribeEvent
    public static void onExplosion(ExplosionEvent.Detonate e) {
        if (!(e.getLevel() instanceof ServerLevel level)) return;
        MinecraftServer server = level.getServer();
        if (level != server.overworld()) return;
        e.getAffectedBlocks().removeIf(pos -> {
            Kingdoms.Hit hit = Kingdoms.at(server, level, pos);
            return hit != null && hit.zone() == Kingdoms.Zone.CORE;
        });
    }

    /** Kingdom soldiers belong to the kingdom: players can't hire, mount or command them. */
    @SubscribeEvent
    public static void onInteractEntity(net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.EntityInteract e) {
        if (e.getTarget().getTags().contains(Caravans.TAG) && !e.getEntity().isCreative()) {
            e.setCanceled(true);
            e.setCancellationResult(net.minecraft.world.InteractionResult.FAIL);
            return;
        }
        if (!e.getTarget().getTags().contains(NpcManager.SOLDIER_TAG) || e.getEntity().isCreative()) return;
        e.setCanceled(true);
        e.setCancellationResult(net.minecraft.world.InteractionResult.FAIL);
        if (e.getEntity() instanceof ServerPlayer p && e.getHand() == net.minecraft.world.InteractionHand.MAIN_HAND) {
            KingdomDef def = kingdomOf(e.getTarget());
            if (def != null) p.displayClientMessage(Component.translatable("msg.dragonfall_kingdoms.soldier_refuses", def.name()), true);
        }
    }

    @SubscribeEvent
    public static void onInteractEntitySpecific(net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.EntityInteractSpecific e) {
        if (!(e.getTarget().getTags().contains(NpcManager.SOLDIER_TAG) || e.getTarget().getTags().contains(Caravans.TAG)) || e.getEntity().isCreative()) return;
        e.setCanceled(true);
        e.setCancellationResult(net.minecraft.world.InteractionResult.FAIL);
    }

    // --- reputation from violence ---

    /** The player behind a kill: the player, or the owner of a tamed animal / recruit that did it. */
    private static ServerPlayer killer(net.minecraft.world.damagesource.DamageSource src, MinecraftServer server) {
        Entity a = src.getEntity();
        if (a instanceof ServerPlayer p) return p;
        if (a == null) return null;
        UUID owner = a instanceof OwnableEntity o ? o.getOwnerUUID() : dev.dragonfall.kingdoms.compat.Compat.recruitOwner(a);
        return owner == null ? null : server.getPlayerList().getPlayer(owner);
    }

    @SubscribeEvent
    public static void onDeath(LivingDeathEvent e) {
        LivingEntity dead = e.getEntity();
        if (dead.level().isClientSide) return;
        if (dead.level() instanceof ServerLevel sl) {
            try {
                ServerPlayer k = killer(e.getSource(), sl.getServer());
                if (dead.getTags().contains(Caravans.PACK_TAG)) Caravans.onPackDeath(sl, dead, k);
                if (dead.getTags().contains(Raids.TAG) || dead.getTags().contains(Raids.BATTLE_TAG)) Raids.onRaiderDeath(dead, k);
                Threats.onKill(sl, dead, k);
                if (k != null) Bounties.onKill(k, dead);
                KingdomDef sd = kingdomOf(dead);
                // siege: any soldier of the town counts (battle soldiers too), also when fire or a fall finished it
                ServerPlayer credit = k != null ? k : dead.getKillCredit() instanceof ServerPlayer kc ? kc : null;
                if (sd != null && !(dead instanceof KingdomNpc) && !dead.getTags().contains(Raids.TAG)) Rule.onSoldierKilled(KingdomsData.get(sl.getServer()), sd, credit);
                if (sd != null || dead.getTags().contains(Raids.TAG) || dead.getTags().contains(Caravans.TAG)) Corpses.died(sl, dead);
            } catch (Exception ex) {
                DragonfallKingdoms.LOG.error("[Dragonfall] kingdoms: death hook failed: {}", ex.toString());
            }
        }
        KingdomDef def = kingdomOf(dead);
        if (def == null) return;
        if (dead.level() instanceof ServerLevel level) {
            KingdomsData data = KingdomsData.get(level.getServer());
            KingdomsData.State s = data.kingdoms.get(def.id());
            if (s != null) {
                if (dead instanceof KingdomNpc) s.population = Math.max(0, s.population - 1);
                else s.army = Math.max(0, s.army - 1);
                data.setDirty();
            }
            if (e.getSource().getEntity() instanceof ServerPlayer p) {
                Reputation.add(data, p, def, dead instanceof KingdomNpc ? KConfig.REP_KILL_NPC.get() : KConfig.REP_KILL_SOLDIER.get());
            }
        }
    }

    private static KingdomDef kingdomOf(Entity e) {
        if (e instanceof KingdomNpc n) return KingdomDefs.get(n.kingdom());
        if (!e.getTags().contains(NpcManager.SOLDIER_TAG)) return null;
        for (String t : e.getTags()) {
            if (t.startsWith("dfk_soldier_")) return KingdomDefs.get(t.substring("dfk_soldier_".length()));
        }
        return null;
    }

    @SubscribeEvent
    public static void onDamage(LivingIncomingDamageEvent e) {
        LivingEntity victim = e.getEntity();
        Level level = victim.level();
        if (level.isClientSide) return;
        Entity attacker = e.getSource().getEntity();
        if (attacker == null) return;
        if (KConfig.DRAGON_FRIENDLY_FIRE_GUARD.get() && dragonFriendlyFire(attacker, victim)) {
            e.setCanceled(true);
            return;
        }
        if (victim instanceof KingdomNpc npc && attacker instanceof ServerPlayer p) {
            KingdomDef def = KingdomDefs.get(npc.kingdom());
            if (def != null) Reputation.add(KingdomsData.get(p.server), p, def, KConfig.REP_ATTACK.get());
        }
    }

    /** True when a tamed Ice and Fire creature would hit its owner, the owner's team or the owner's own pets/recruits. */
    static boolean dragonFriendlyFire(Entity attacker, LivingEntity victim) {
        if (!"iceandfire".equals(BuiltInRegistries.ENTITY_TYPE.getKey(attacker.getType()).getNamespace())) return false;
        if (!(attacker instanceof TamableAnimal dragon) || !dragon.isTame()) return false;
        UUID owner = dragon.getOwnerUUID();
        if (owner == null) return false;
        if (victim.getUUID().equals(owner)) return true;
        if (victim instanceof OwnableEntity o && owner.equals(o.getOwnerUUID())) return true;
        LivingEntity ownerEntity = dragon.getOwner();
        if (ownerEntity != null && (victim.isAlliedTo(ownerEntity) || ownerEntity.isAlliedTo(victim))) return true;
        // Recruits keep their owner in their own field
        return owner.equals(dev.dragonfall.kingdoms.compat.Compat.recruitOwner(victim));
    }

    /**
     * Raiders and caravans left in the world by a restart go (their raid/caravan lives on as numbers), and vanilla
     * raids and pillager patrols do not spawn inside a kingdom's land (the horde's own land excepted).
     */
    @SubscribeEvent
    public static void onJoin(net.neoforged.neoforge.event.entity.EntityJoinLevelEvent e) {
        if (!(e.getLevel() instanceof ServerLevel level)) return;
        Entity ent = e.getEntity();
        var tags = ent.getTags();
        if (Corpses.isDropOfKingdomSoldier(level, ent)) {
            e.setCanceled(true);
            return;
        }
        if (e.loadedFromDisk()) {
            if (tags.contains(Raids.TAG) || tags.contains(Raids.BATTLE_TAG) || tags.contains(Caravans.TAG)) e.setCanceled(true);
            return;
        }
        if (!(ent instanceof net.minecraft.world.entity.raid.Raider) || level != level.getServer().overworld()) return;
        for (String t : tags) if (t.startsWith("dfk")) return;
        try {
            Kingdoms.Hit hit = Kingdoms.at(level.getServer(), level, ent.blockPosition());
            if (hit != null && hit.zone() != Kingdoms.Zone.BUFFER && !hit.def().isHorde()) e.setCanceled(true);
        } catch (Exception ignored) {
            // no kingdom data yet
        }
    }

    /** Kingdom soldiers, raiders and caravan guards leave no loot: no free gear from the town's own garrison. */
    @SubscribeEvent
    public static void onDrops(net.neoforged.neoforge.event.entity.living.LivingDropsEvent e) {
        var tags = e.getEntity().getTags();
        if (tags.contains(NpcManager.SOLDIER_TAG) || tags.contains(Raids.TAG) || tags.contains(Raids.BATTLE_TAG) || tags.contains(Caravans.TAG)) e.setCanceled(true);
    }

    /** Natural monster spawns inside a town (kingdoms.33): within the walls of a tier 4-5 town, else its core. */
    @SubscribeEvent
    public static void onSpawnCheck(net.neoforged.neoforge.event.entity.living.MobSpawnEvent.PositionCheck e) {
        var type = e.getSpawnType();
        if (type != net.minecraft.world.entity.MobSpawnType.NATURAL && type != net.minecraft.world.entity.MobSpawnType.CHUNK_GENERATION) return;
        if (e.getEntity().getType().getCategory() != net.minecraft.world.entity.MobCategory.MONSTER) return;
        if (!(e.getLevel() instanceof ServerLevel level) || level.dimension() != Level.OVERWORLD) return;
        try {
            if (!KConfig.TOWN_SPAWN_GUARD.get()) return;
            if (Kingdoms.inTown(level.getServer(), e.getX(), e.getZ())) e.setResult(net.neoforged.neoforge.event.entity.living.MobSpawnEvent.PositionCheck.Result.FAIL);
        } catch (Exception ex) {
            // never break vanilla spawning
        }
    }

    @SubscribeEvent
    public static void onGrief(net.neoforged.neoforge.event.entity.EntityMobGriefingEvent e) {
        if (e.getEntity() != null && (e.getEntity().getTags().contains(Raids.TAG) || e.getEntity().getTags().contains(Raids.BATTLE_TAG))) e.setCanGrief(false);
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        try {
            Diplomacy.syncPlayer(p.server, KingdomsData.get(p.server), p);
        } catch (Exception ex) {
            DragonfallKingdoms.LOG.error("[Dragonfall] kingdoms: player diplomacy sync failed: {}", ex.toString());
        }
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent e) {
        lastZone.remove(e.getEntity().getUUID());
    }

    private ServerEvents() {}
}
