package dev.dragonfall.kingdoms.compat;

import dev.dragonfall.kingdoms.DragonfallKingdoms;
import net.minecraft.world.entity.player.Player;
import net.neoforged.fml.ModList;

/** Safe entry points to optional mods: each mod's classes are touched only when it is loaded. */
public final class Compat {
    public static final boolean ORIGINS = ModList.get().isLoaded("neoorigins");
    public static final boolean VAMPIRISM = ModList.get().isLoaded("vampirism");
    public static final boolean RECRUITS = ModList.get().isLoaded("recruits");
    public static final boolean MINECOLONIES = ModList.get().isLoaded("minecolonies");
    private static boolean hooked;

    /** A colony MineColonies just founded: id, dimension, center (town hall) and owner (may be null). */
    public record NewColony(int id, net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dim, net.minecraft.core.BlockPos center, java.util.UUID owner) {}

    /** A loaded Recruits soldier: its owner (null for none), hunger 0-100, the kingdom id it serves (null for a player's). */
    public interface SoldierVisitor {
        /** Returns true when the soldier was fed (its hunger is then set to full). */
        boolean visit(net.minecraft.world.entity.Mob soldier, java.util.UUID owner, float hunger, String ownTown);
    }

    /** A Recruits group (kingdoms.36). */
    public record GroupInfo(java.util.UUID id, String name, java.util.UUID owner, String ownerName, int members) {}

    /** A loaded soldier owned by a player: its group may be null; type is the entity id path (recruit, bowman, ...). */
    public record SoldierInfo(net.minecraft.world.entity.Mob mob, java.util.UUID owner, java.util.UUID group, String type) {}

    public static java.util.List<GroupInfo> groups(java.util.function.Predicate<java.util.UUID> ownerOk) {
        if (!RECRUITS) return java.util.List.of();
        try {
            return RecruitsCompat.groups(ownerOk);
        } catch (Throwable t) {
            DragonfallKingdoms.LOG.warn("[Dragonfall] kingdoms: reading Recruits groups failed: {}", t.toString());
            return java.util.List.of();
        }
    }

    public static void forEachOwnedRecruit(net.minecraft.server.level.ServerLevel level, java.util.function.Predicate<java.util.UUID> ownerOk, java.util.function.Consumer<SoldierInfo> v) {
        if (!RECRUITS) return;
        try {
            RecruitsCompat.forEachOwnedRecruit(level, ownerOk, v);
        } catch (Throwable t) {
            DragonfallKingdoms.LOG.warn("[Dragonfall] kingdoms: reading soldiers failed: {}", t.toString());
        }
    }

    public static void moveToGroup(net.minecraft.server.level.ServerLevel level, Player actor, java.util.List<net.minecraft.world.entity.Mob> mobs, java.util.UUID groupId) {
        if (!RECRUITS || !(actor instanceof net.minecraft.server.level.ServerPlayer sp)) return;
        try {
            RecruitsCompat.moveToGroup(level, sp, mobs, groupId);
        } catch (Throwable t) {
            DragonfallKingdoms.LOG.warn("[Dragonfall] kingdoms: moving soldiers failed: {}", t.toString());
        }
    }

    public static java.util.UUID createGroup(net.minecraft.server.level.ServerLevel level, Player p, String name) {
        if (!RECRUITS || !(p instanceof net.minecraft.server.level.ServerPlayer sp)) return null;
        try {
            return RecruitsCompat.createGroup(level, sp, name);
        } catch (Throwable t) {
            DragonfallKingdoms.LOG.warn("[Dragonfall] kingdoms: creating a group failed: {}", t.toString());
            return null;
        }
    }

    public static net.minecraft.world.item.ItemStack soldierGear(net.minecraft.world.entity.Mob m, net.minecraft.world.entity.EquipmentSlot slot) {
        if (!RECRUITS) return m.getItemBySlot(slot);
        return RecruitsCompat.gear(m, slot);
    }

    /** Puts a stack in a soldier's slot; returns what it held. */
    public static net.minecraft.world.item.ItemStack equipSoldier(net.minecraft.world.entity.Mob m, net.minecraft.world.entity.EquipmentSlot slot, net.minecraft.world.item.ItemStack st) {
        if (!RECRUITS) {
            net.minecraft.world.item.ItemStack old = m.getItemBySlot(slot).copy();
            m.setItemSlot(slot, st);
            return old;
        }
        return RecruitsCompat.equip(m, slot, st);
    }

    public static net.minecraft.world.Container soldierStorage(net.minecraft.world.entity.Mob m, int[] firstSlot) {
        if (!RECRUITS) return null;
        try {
            return RecruitsCompat.storage(m, firstSlot);
        } catch (Throwable t) {
            return null;
        }
    }

    public static void forEachSoldier(net.minecraft.server.level.ServerLevel level, SoldierVisitor v) {
        if (!RECRUITS) return;
        try {
            RecruitsCompat.forEachSoldier(level, v);
        } catch (Throwable t) {
            DragonfallKingdoms.LOG.warn("[Dragonfall] kingdoms: soldier feeding failed: {}", t.toString());
        }
    }

    /** Registers listeners on other mods' event buses once (server start, when their APIs are ready). */
    public static void hookOnce(java.util.function.Consumer<NewColony> colonyCreated) {
        if (hooked) return;
        hooked = true;
        if (RECRUITS) {
            try {
                RecruitsCompat.registerHireGuard();
                RecruitsCompat.registerFamilyKeepsSoldiers();
                DragonfallKingdoms.LOG.info("[Dragonfall] kingdoms: Recruits hire guard on");
            } catch (Throwable t) {
                DragonfallKingdoms.LOG.warn("[Dragonfall] kingdoms: Recruits hire guard failed: {}", t.toString());
            }
        }
        if (MINECOLONIES) {
            try {
                MineColoniesCompat.onColonyCreated(c -> colonyCreated.accept(new NewColony(c.id(), c.dim(), c.center(), c.owner())));
                DragonfallKingdoms.LOG.info("[Dragonfall] kingdoms: MineColonies colony guard on");
            } catch (Throwable t) {
                DragonfallKingdoms.LOG.warn("[Dragonfall] kingdoms: MineColonies colony hook failed: {}", t.toString());
            }
        }
    }

    /** A player Recruits faction: its stable id, shown name, leader and member UUIDs. */
    public record Faction(String id, String name, java.util.UUID leader, String leaderName, java.util.List<java.util.UUID> members) {}

    /** Player factions only (kingdom factions dfk_* / dfkl_* are left out); empty without Recruits. */
    /** Player factions of Recruits, or null when they can't be read right now (not loaded, error). */
    public static java.util.List<Faction> factions() {
        if (!RECRUITS) return null;
        try {
            return RecruitsCompat.playerFactions();
        } catch (Throwable t) {
            DragonfallKingdoms.LOG.warn("[Dragonfall] kingdoms: Recruits factions failed: {}", t.toString());
            return null;
        }
    }

    public static void deleteColony(int id, net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dim) {
        if (!MINECOLONIES) return;
        try {
            MineColoniesCompat.delete(id, dim);
        } catch (Throwable t) {
            DragonfallKingdoms.LOG.warn("[Dragonfall] kingdoms: deleting colony {} failed: {}", id, t.toString());
        }
    }

    public static String origin(Player p) {
        if (!ORIGINS) return null;
        try {
            return OriginsCompat.origin(p);
        } catch (Throwable t) {
            DragonfallKingdoms.LOG.warn("[Dragonfall] kingdoms: reading Neo Origins failed: {}", t.toString());
            return null;
        }
    }

    public static String vampirismFaction(Player p) {
        if (!VAMPIRISM) return null;
        try {
            return VampirismCompat.faction(p);
        } catch (Throwable t) {
            DragonfallKingdoms.LOG.warn("[Dragonfall] kingdoms: reading Vampirism failed: {}", t.toString());
            return null;
        }
    }

    public static void ensureFaction(net.minecraft.server.level.ServerLevel level, dev.dragonfall.kingdoms.KingdomDef def, String displayName) {
        if (!RECRUITS || !def.usesRecruits()) return;
        try {
            RecruitsCompat.ensureFaction(level, def, displayName);
        } catch (Throwable t) {
            DragonfallKingdoms.LOG.warn("[Dragonfall] kingdoms: Recruits faction for {} failed: {}", def.id(), t.toString());
        }
    }

    public static void claimLand(net.minecraft.server.level.ServerLevel level, dev.dragonfall.kingdoms.KingdomDef def, dev.dragonfall.kingdoms.KingdomsData.State s, String displayName) {
        if (!RECRUITS || !def.usesRecruits()) return;
        try {
            ensureFaction(level, def, displayName);
            RecruitsCompat.claimLand(level, def, s, displayName);
        } catch (Throwable t) {
            DragonfallKingdoms.LOG.warn("[Dragonfall] kingdoms: Recruits claim for {} failed: {}", def.id(), t.toString());
        }
    }

    public static boolean enlist(net.minecraft.server.level.ServerLevel level, net.minecraft.world.entity.Mob mob, dev.dragonfall.kingdoms.KingdomDef def) {
        if (!RECRUITS || !def.usesRecruits()) return false;
        try {
            return RecruitsCompat.enlist(level, mob, def);
        } catch (Throwable t) {
            DragonfallKingdoms.LOG.warn("[Dragonfall] kingdoms: enlisting a recruit for {} failed: {}", def.id(), t.toString());
            return false;
        }
    }

    /** A mercenary bought from a town captain: Recruits hires it to the player (owner, group, the player's faction). */
    public static boolean hireFor(net.minecraft.world.entity.Mob mob, Player p) {
        if (!RECRUITS) return false;
        try {
            return RecruitsCompat.hireFor(mob, p);
        } catch (Throwable t) {
            DragonfallKingdoms.LOG.warn("[Dragonfall] kingdoms: hiring a mercenary failed: {}", t.toString());
            return false;
        }
    }

    /** Owner of a Villager Recruits soldier, or null. */
    public static java.util.UUID recruitOwner(net.minecraft.world.entity.Entity e) {
        if (!RECRUITS) return null;
        try {
            return RecruitsCompat.owner(e);
        } catch (Throwable t) {
            return null;
        }
    }

    /** Recruits diplomacy between two factions: stance ALLY / NEUTRAL / HOSTILE (= ENEMY). Both directions. */
    public static void setRelation(net.minecraft.server.level.ServerLevel level, String a, String b, String stance) {
        if (!RECRUITS) return;
        try {
            RecruitsCompat.setRelation(level, a, b, stance);
        } catch (Throwable t) {
            DragonfallKingdoms.LOG.warn("[Dragonfall] kingdoms: Recruits relation {} {} failed: {}", a, b, t.toString());
        }
    }

    /** Same for a player's own Recruits faction, only when the player leads it. */
    public static void setPlayerFactionRelation(net.minecraft.server.level.ServerLevel level, Player p, String team, String kingdomTeam, String stance) {
        if (!RECRUITS) return;
        try {
            if (RecruitsCompat.isLeader(p, team)) RecruitsCompat.setRelation(level, team, kingdomTeam, stance);
        } catch (Throwable t) {
            DragonfallKingdoms.LOG.warn("[Dragonfall] kingdoms: Recruits relation {} {} failed: {}", team, kingdomTeam, t.toString());
        }
    }

    /** Hooks Recruits' siege success (claim conquered) once. handler gets (claim owner team, attacking leader UUIDs). */
    public static void onSiegeSuccess(java.util.function.BiConsumer<String, java.util.List<java.util.UUID>> handler) {
        if (!RECRUITS) return;
        try {
            RecruitsCompat.onSiegeSuccess(handler);
        } catch (Throwable t) {
            DragonfallKingdoms.LOG.warn("[Dragonfall] kingdoms: Recruits siege hook failed: {}", t.toString());
        }
    }

    /** Player colonies (MineColonies) in a level: id, centre, owner. Empty without MineColonies. */
    public static java.util.List<NewColony> colonies(net.minecraft.server.level.ServerLevel level) {
        if (!MINECOLONIES) return java.util.List.of();
        try {
            return MineColoniesCompat.colonies(level).stream().map(c -> new NewColony(c.id(), c.dim(), c.center(), c.owner())).toList();
        } catch (Throwable t) {
            DragonfallKingdoms.LOG.warn("[Dragonfall] kingdoms: listing colonies failed: {}", t.toString());
            return java.util.List.of();
        }
    }

    public record ColonyInfo(int id, net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dim, net.minecraft.core.BlockPos center, java.util.UUID owner,
                             String name, int hall, int citizens, double happiness, int buildings) {}

    /** Player colonies with the numbers the management screen shows (Town Hall level = town tier). */
    public static java.util.List<ColonyInfo> colonyInfos(net.minecraft.server.level.ServerLevel level) {
        if (!MINECOLONIES) return java.util.List.of();
        try {
            return MineColoniesCompat.infos(level).stream()
                    .map(c -> new ColonyInfo(c.id(), c.dim(), c.center(), c.owner(), c.name(), c.hall(), c.citizens(), c.happiness(), c.buildings())).toList();
        } catch (Throwable t) {
            DragonfallKingdoms.LOG.warn("[Dragonfall] kingdoms: reading colonies failed: {}", t.toString());
            return java.util.List.of();
        }
    }

    private Compat() {}
}
