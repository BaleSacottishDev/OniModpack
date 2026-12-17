package dev.dragonfall.kingdoms;

import com.mojang.datafixers.util.Pair;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Threats near a kingdom become notices on its boards: a dragon roost or dragon cave in its land (slay a dragon there),
 * a monster lair (cyclops / hydra cave, gorgon temple, graveyard, mausoleum: clear it) and an infestation (many monsters
 * in its land while a player is near: thin them out). Progress counts kills by players; helpers are paid and gain
 * reputation when the threat is lifted.
 */
public final class Threats {
    private static final String[] DRAGON_TAGS = {"iceandfire:dragon_roost", "iceandfire:dragon_cave"};
    private static final String[] LAIRS = {"iceandfire:cyclops_cave", "iceandfire:hydra_cave", "iceandfire:gorgon_temple",
            "iceandfire:graveyard", "iceandfire:mausoleum"};

    static long goal(Economy.EventKind k) {
        return switch (k) {
            case DRAGON_ROOST -> 1;
            case MONSTER_LAIR -> KConfig.LAIR_KILLS.get();
            default -> KConfig.INFEST_KILLS.get();
        };
    }

    /** How far from (x, z) a kill counts. */
    private static int radius(Economy.EventKind k, KingdomDef def) {
        return switch (k) {
            case DRAGON_ROOST -> 192;
            case MONSTER_LAIR -> 64;
            default -> def.coreRadius() + 96;
        };
    }

    /** Points the threat at a known lair (or the centre). */
    static void locate(KingdomsData.State s, KingdomDef def, Economy.EventKind k, KingdomsData.Event ev) {
        int want = k == Economy.EventKind.DRAGON_ROOST ? 0 : 1;
        if (k != Economy.EventKind.INFESTATION) {
            for (int i = 0; i < s.lairs.size(); i++) {
                int[] l = s.lairs.get(i);
                if (l[2] != want) continue;
                ev.x = l[0];
                ev.z = l[1];
                ev.what = s.lairIds.get(i);
                return;
            }
        }
        if (s.center != null) {
            ev.x = s.center.getX();
            ev.z = s.center.getZ();
        }
        ev.what = k == Economy.EventKind.INFESTATION ? "monsters" : "";
    }

    // ---------------------------------------------------------------- finding lairs

    /** Once per kingdom, after its land is known: the nearest dragon roost/cave and monster lair inside it. */
    static void scan(ServerLevel level, KingdomsData data, KingdomsData.State s, KingdomDef def) {
        if (s.lairsScanned || s.land.isEmpty() || s.center == null) return;
        s.lairsScanned = true;
        data.setDirty();
        if (!net.neoforged.fml.ModList.get().isLoaded("iceandfire")) return;
        long t0 = System.currentTimeMillis();
        var reg = level.registryAccess().registryOrThrow(Registries.STRUCTURE);
        List<Holder<Structure>> dragons = new ArrayList<>(), lairs = new ArrayList<>();
        for (String id : DRAGON_TAGS) reg.getTag(TagKey.create(Registries.STRUCTURE, ResourceLocation.parse(id))).ifPresent(h -> h.forEach(dragons::add));
        for (String id : LAIRS) reg.getHolder(ResourceKey.create(Registries.STRUCTURE, ResourceLocation.parse(id))).ifPresent(lairs::add);
        int chunks = Math.min(32, (landRadius(s) >> 4) + 1);
        find(level, s, dragons, chunks, 0);
        find(level, s, lairs, chunks, 1);
        DragonfallKingdoms.LOG.info("[Dragonfall] kingdoms: {} threats scan found {} lair(s) in {} ms", def.id(), s.lairs.size(), System.currentTimeMillis() - t0);
    }

    private static void find(ServerLevel level, KingdomsData.State s, List<Holder<Structure>> set, int chunks, int kind) {
        if (set.isEmpty()) return;
        try {
            Pair<BlockPos, Holder<Structure>> hit = level.getChunkSource().getGenerator()
                    .findNearestMapStructure(level, HolderSet.direct(set), s.center, chunks, false);
            if (hit == null) return;
            BlockPos p = hit.getFirst();
            if (!s.land.contains(ChunkPos.asLong(p.getX() >> 4, p.getZ() >> 4))) return;
            s.lairs.add(new int[]{p.getX(), p.getZ(), kind});
            s.lairIds.add(hit.getSecond().unwrapKey().map(k -> k.location().toString()).orElse("?"));
        } catch (Exception ex) {
            DragonfallKingdoms.LOG.warn("[Dragonfall] kingdoms: threat search failed: {}", ex.toString());
        }
    }

    private static int landRadius(KingdomsData.State s) {
        int cx = s.center.getX() >> 4, cz = s.center.getZ() >> 4, r = 0;
        for (long c : s.land) r = Math.max(r, Math.max(Math.abs(ChunkPos.getX(c) - cx), Math.abs(ChunkPos.getZ(c) - cz)));
        return (r + 1) * 16;
    }

    // ---------------------------------------------------------------- starting

    public static void daily(MinecraftServer server, KingdomsData data) {
        RandomSource rnd = server.overworld().random;
        for (KingdomDef def : KingdomDefs.all()) {
            KingdomsData.State s = data.kingdoms.get(def.id());
            if (s == null || !s.placed() || !s.ready()) continue;
            scan(server.overworld(), data, s, def);
            if (has(s)) continue;
            for (int[] l : s.lairs) {
                if (rnd.nextDouble() >= KConfig.THREAT_CHANCE.get()) continue;
                Economy.startEvent(server, data, s, def, l[2] == 0 ? Economy.EventKind.DRAGON_ROOST : Economy.EventKind.MONSTER_LAIR, KConfig.THREAT_DAYS.get());
                break;
            }
        }
    }

    private static boolean has(KingdomsData.State s) {
        for (KingdomsData.Event e : s.events) {
            Economy.EventKind k = Economy.EventKind.of(e.kind);
            if (k != null && k.threat) return true;
        }
        return false;
    }

    /** NPC upkeep (a player is near): many monsters in the town and around it start an infestation notice. */
    static void watch(ServerLevel level, KingdomsData data, KingdomsData.State s, KingdomDef def) {
        if (!s.ready() || Economy.has(s, Economy.EventKind.INFESTATION) || level.getGameTime() % 200 != 0) return;
        int r = Tiers.core(def, s) + 64;
        AABB box = new AABB(s.center).inflate(r, 48, r);
        int n = level.getEntitiesOfClass(LivingEntity.class, box, e -> e instanceof Enemy && e.isAlive() && !e.getTags().contains(Raids.TAG)).size();
        if (n < KConfig.INFEST_AT.get()) return;
        Economy.startEvent(level.getServer(), data, s, def, Economy.EventKind.INFESTATION, 2);
    }

    // ---------------------------------------------------------------- progress

    /** A mob died, killed by a player (or their pet / recruit). */
    static void onKill(ServerLevel level, LivingEntity dead, ServerPlayer killer) {
        if (killer == null || dead.getTags().contains(Raids.TAG) || dead.getTags().contains(Caravans.TAG)) return;
        boolean enemy = dead instanceof Enemy;
        ResourceLocation type = BuiltInRegistries.ENTITY_TYPE.getKey(dead.getType());
        boolean iaf = "iceandfire".equals(type.getNamespace());
        boolean dragon = iaf && type.getPath().endsWith("_dragon");
        if (!enemy && !dragon && !iaf) return;
        KingdomsData data = KingdomsData.get(level.getServer());
        for (KingdomDef def : KingdomDefs.all()) {
            KingdomsData.State s = data.kingdoms.get(def.id());
            if (s == null || !s.placed()) continue;
            for (KingdomsData.Event ev : new ArrayList<>(s.events)) {
                Economy.EventKind k = Economy.EventKind.of(ev.kind);
                if (k == null || !k.threat) continue;
                int r = radius(k, def);
                double dx = dead.getX() - ev.x, dz = dead.getZ() - ev.z;
                if (dx * dx + dz * dz > (double) r * r) continue;
                long add = switch (k) {
                    case DRAGON_ROOST -> dragon ? 1 : 0;
                    case MONSTER_LAIR -> iaf && !dragon ? goal(k) : enemy ? 1 : 0;
                    default -> enemy ? 1 : 0;
                };
                if (add <= 0) continue;
                ev.progress = Math.min(ev.goal, ev.progress + add);
                ev.helpers.merge(killer.getUUID(), add, Long::sum);
                data.setDirty();
                killer.displayClientMessage(Component.translatable("msg.dragonfall_kingdoms.threat_progress", k.label(), ev.progress, ev.goal).withStyle(ChatFormatting.GOLD), true);
                if (ev.progress >= ev.goal) lifted(level.getServer(), data, s, def, ev, k);
            }
        }
    }

    private static void lifted(MinecraftServer server, KingdomsData data, KingdomsData.State s, KingdomDef def, KingdomsData.Event ev, Economy.EventKind k) {
        s.events.remove(ev);
        long reward = switch (k) {
            case DRAGON_ROOST -> KConfig.THREAT_REWARD_DRAGON.get();
            case MONSTER_LAIR -> KConfig.THREAT_REWARD_LAIR.get();
            default -> KConfig.THREAT_REWARD_INFEST.get();
        };
        s.satisfaction = Math.min(100, s.satisfaction + 5);
        for (UUID u : ev.helpers.keySet()) {
            ServerPlayer p = server.getPlayerList().getPlayer(u);
            if (p == null) continue;
            long share = Math.max(1, reward * ev.helpers.get(u) / Math.max(1, ev.progress));
            Economy.giveCoins(p, share);
            p.sendSystemMessage(Component.translatable("msg.dragonfall_kingdoms.threat_reward", def.name(), k.label(), share).withStyle(ChatFormatting.GREEN));
            if (ev.rewarded.add(u)) Economy.helped(data, def, p, k);
            Advancements.grant(p, "lift_threat");
        }
        data.setDirty();
        DragonfallKingdoms.LOG.info("[Dragonfall] kingdoms: threat {} in {} lifted", k.key(), def.id());
        Economy.news(server, data, def, Component.translatable("news.dragonfall_kingdoms.resolved", def.name(), k.label()));
    }

    private Threats() {}
}
