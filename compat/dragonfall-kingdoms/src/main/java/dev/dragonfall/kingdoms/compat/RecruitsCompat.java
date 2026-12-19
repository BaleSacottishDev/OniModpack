package dev.dragonfall.kingdoms.compat;

import com.talhanation.recruits.ClaimEvents;
import com.talhanation.recruits.FactionEvents;
import com.talhanation.recruits.entities.AbstractRecruitEntity;
import com.talhanation.recruits.world.RecruitsClaim;
import com.talhanation.recruits.world.RecruitsFaction;
import dev.dragonfall.kingdoms.KingdomDef;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.scores.PlayerTeam;

import java.util.UUID;

/** Villager Recruits integration. Recruits has no formal API: this uses its public managers (pinned to 1.15.2). */
final class RecruitsCompat {
    /** Half-width in chunks of the core claim: 7x7 = 49 chunks, inside Recruits' 50-chunk claim limit. */

    static UUID leaderId(KingdomDef def) {
        return UUID.nameUUIDFromBytes(("dragonfall_kingdoms:" + def.id()).getBytes());
    }

    static void ensureFaction(ServerLevel level, KingdomDef def, String displayName) {
        ensureFaction(level, def.teamId(), displayName, leaderId(def), def.color(), unitColor(def.color()));
        // the outer land gets its own (grey) faction so the Recruits map shows town and land in different colours
        ensureFaction(level, landsTeam(def), displayName + " Lands", UUID.nameUUIDFromBytes(("dragonfall_kingdoms:lands:" + def.id()).getBytes()), 0x808080, (byte) 3);
    }

    static String landsTeam(KingdomDef def) {
        String t = "dfkl_" + def.id();
        return t.length() > 16 ? t.substring(0, 16) : t;
    }

    private static void ensureFaction(ServerLevel level, String team, String displayName, UUID leader, int rgb, byte unit) {
        var fm = FactionEvents.recruitsFactionManager;
        if (fm == null) return;
        PlayerTeam pt = level.getScoreboard().getPlayerTeam(team);
        if (pt == null) {
            pt = level.getScoreboard().addPlayerTeam(team);
            pt.setDisplayName(net.minecraft.network.chat.Component.literal(displayName));
            pt.setAllowFriendlyFire(false);
        }
        ChatFormatting color = nearest(rgb);
        pt.setColor(color);
        Tag bannerTag = new ItemStack(banner(rgb)).save(level.registryAccess());
        CompoundTag banner = bannerTag instanceof CompoundTag c ? c : new CompoundTag();
        var f = fm.getFactionByStringID(team);
        if (f == null) {
            fm.addTeam(team, displayName, leader, displayName, banner, unit, color);
        } else if (f.getUnitColor() != unit) {
            f.setUnitColor(unit); // older worlds had white, which made the claim panel unreadable
            f.setBanner(banner);
        } else {
            return;
        }
        fm.save(level);
        fm.broadcastFactionsToAll(level);
    }

    /** Recruits' unit colours (FactionEditScreen.unitColors); the claim panel is filled with it under white text, so light ones are left out. */
    private static final int[][] UNIT_COLORS = {{1, 0x000000}, {3, 0x808080}, {4, 0x404040}, {5, 0x337B9A}, {6, 0x335C9A}, {7, 0x15253E},
            {8, 0x269C08}, {9, 0x008000}, {10, 0x0E3903}, {11, 0xB91515}, {12, 0x941010}, {13, 0x4A0808}, {14, 0x8C4C18}, {15, 0x5E3B1D},
            {16, 0x3F2713}, {17, 0x009696}, {18, 0x174444}, {19, 0x0B2222}, {21, 0xE56A11}, {23, 0x570265}, {24, 0xDD9A19}};

    private static long dist(int a, int b) {
        long dr = ((a >> 16) & 255) - ((b >> 16) & 255), dg = ((a >> 8) & 255) - ((b >> 8) & 255), db = (a & 255) - (b & 255);
        return dr * dr + dg * dg + db * db;
    }

    static byte unitColor(int rgb) {
        int best = UNIT_COLORS[0][0];
        long bestD = Long.MAX_VALUE;
        for (int[] u : UNIT_COLORS) {
            long d = dist(u[1], rgb);
            if (d < bestD) { bestD = d; best = u[0]; }
        }
        return (byte) best;
    }

    private static net.minecraft.world.item.Item banner(int rgb) {
        net.minecraft.world.item.DyeColor best = net.minecraft.world.item.DyeColor.WHITE;
        long bestD = Long.MAX_VALUE;
        for (net.minecraft.world.item.DyeColor c : net.minecraft.world.item.DyeColor.values()) {
            long d = dist(c.getTextureDiffuseColor() & 0xFFFFFF, rgb);
            if (d < bestD) { bestD = d; best = c; }
        }
        return net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.withDefaultNamespace(best.getName() + "_banner"));
    }

    /**
     * A player who leaves a family leaves their soldiers with it (kingdoms.34). Recruits posts PlayerLeft before it
     * takes the leaver's soldiers out of the team, so handing them to the leader here keeps them in. Soldiers in
     * chunks that aren't loaded are handed over when they load (KingdomsData.soldierHandover).
     */
    static void registerFamilyKeepsSoldiers() {
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((com.talhanation.recruits.FactionEvent.PlayerLeft e) -> {
            try {
                if (e.wasLeader() || e.getPlayer() == null || e.getFaction() == null) return; // a leader leaving disbands it
                if (kingdomTeam(e.getFaction().getStringID())) return; // NPC kingdoms
                java.util.UUID leader = e.getFaction().getTeamLeaderUUID();
                java.util.UUID leaver = e.getPlayer().getUUID();
                if (leader == null || leader.equals(leaver)) return;
                ServerLevel level = e.getLevel();
                var data = dev.dragonfall.kingdoms.KingdomsData.get(level.getServer());
                int n = 0;
                for (ServerLevel l : level.getServer().getAllLevels()) {
                    for (net.minecraft.world.entity.Entity ent : l.getAllEntities()) {
                        if (ent instanceof AbstractRecruitEntity r && leaver.equals(r.getOwnerUUID()) && !r.getTags().contains(dev.dragonfall.kingdoms.NpcManager.SOLDIER_TAG)) {
                            handOver(level.getServer(), r, leader);
                            n++;
                        }
                    }
                }
                data.soldierHandover.put(leaver, leader + ";" + e.getFaction().getStringID());
                data.setDirty();
                dev.dragonfall.kingdoms.DragonfallKingdoms.LOG.info("[Dragonfall] kingdoms: {} left {}, {} loaded soldiers stay with the family", e.getPlayer().getName().getString(), e.getFaction().getStringID(), n);
            } catch (Throwable t) {
                dev.dragonfall.kingdoms.DragonfallKingdoms.LOG.warn("[Dragonfall] kingdoms: family soldier handover failed: {}", t.toString());
            }
        });
        // the leaver's soldiers that load later; a player who rejoins gets theirs back by hiring as usual
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.EntityJoinLevelEvent e) -> {
            if (e.getLevel().isClientSide() || !(e.getEntity() instanceof AbstractRecruitEntity r)) return;
            try {
                java.util.UUID owner = r.getOwnerUUID();
                if (owner == null) return;
                var server = e.getLevel().getServer();
                if (server == null) return;
                String h = dev.dragonfall.kingdoms.KingdomsData.get(server).soldierHandover.get(owner);
                if (h == null) return;
                String[] p = h.split(";", 2);
                // only soldiers still in the family's team (not ones hired after leaving)
                if (p.length < 2 || r.getTeam() == null || !r.getTeam().getName().equals(p[1])) return;
                java.util.UUID to = java.util.UUID.fromString(p[0]);
                server.execute(() -> handOver(server, r, to));
            } catch (Throwable t) {
                // never break entity loading
            }
        });
    }

    static void forEachSoldier(ServerLevel level, Compat.SoldierVisitor v) {
        for (net.minecraft.world.entity.Entity ent : level.getAllEntities()) {
            if (!(ent instanceof AbstractRecruitEntity r) || !r.isAlive()) continue;
            String town = null;
            if (r.getTags().contains(dev.dragonfall.kingdoms.NpcManager.SOLDIER_TAG)) {
                for (KingdomDef d : dev.dragonfall.kingdoms.KingdomDefs.all()) {
                    if (r.getTags().contains(dev.dragonfall.kingdoms.NpcManager.soldierTag(d))) { town = d.id(); break; }
                }
                if (town == null) continue;
            } else if (!r.getIsOwned()) continue;
            if (v.visit(r, town == null ? r.getOwnerUUID() : null, r.getHunger(), town)) r.setHunger(100f);
        }
    }

    // --- army (kingdoms.36) ---

    static java.util.List<Compat.GroupInfo> groups(java.util.function.Predicate<java.util.UUID> ownerOk) {
        java.util.List<Compat.GroupInfo> out = new java.util.ArrayList<>();
        var gm = com.talhanation.recruits.RecruitEvents.recruitsGroupsManager;
        if (gm == null) return out;
        for (com.talhanation.recruits.world.RecruitsGroup g : gm.getAllGroups()) {
            if (g == null || g.removed || g.getPlayerUUID() == null || !ownerOk.test(g.getPlayerUUID())) continue;
            out.add(new Compat.GroupInfo(g.getUUID(), g.getName(), g.getPlayerUUID(), g.getPlayerName(), g.members.size()));
        }
        return out;
    }

    static void forEachOwnedRecruit(ServerLevel level, java.util.function.Predicate<java.util.UUID> ownerOk, java.util.function.Consumer<Compat.SoldierInfo> v) {
        for (net.minecraft.world.entity.Entity ent : level.getAllEntities()) {
            if (!(ent instanceof AbstractRecruitEntity r) || !r.isAlive() || !r.getIsOwned()) continue;
            if (r.getTags().contains(dev.dragonfall.kingdoms.NpcManager.SOLDIER_TAG)) continue;
            java.util.UUID owner = r.getOwnerUUID();
            if (owner == null || !ownerOk.test(owner)) continue;
            String type = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(r.getType()).getPath();
            v.accept(new Compat.SoldierInfo(r, owner, r.getGroup(), type));
        }
    }

    static void moveToGroup(ServerLevel level, net.minecraft.server.level.ServerPlayer actor, java.util.List<Mob> mobs, java.util.UUID groupId) {
        var gm = com.talhanation.recruits.RecruitEvents.recruitsGroupsManager;
        if (gm == null) return;
        com.talhanation.recruits.world.RecruitsGroup to = gm.getGroup(groupId);
        if (to == null) return;
        java.util.Set<com.talhanation.recruits.world.RecruitsGroup> touched = new java.util.LinkedHashSet<>();
        for (Mob m : mobs) {
            if (!(m instanceof AbstractRecruitEntity r)) continue;
            java.util.UUID old = r.getGroup();
            if (groupId.equals(old)) continue;
            if (old != null) {
                com.talhanation.recruits.world.RecruitsGroup from = gm.getGroup(old);
                if (from != null) {
                    from.removeMember(r.getUUID());
                    touched.add(from);
                }
            }
            to.addMember(r.getUUID());
            r.setGroupUUID(groupId);
        }
        touched.add(to);
        for (com.talhanation.recruits.world.RecruitsGroup g : touched) gm.addOrUpdateGroup(level, actor, g);
        gm.broadCastGroupsToPlayer(actor);
    }

    static java.util.UUID createGroup(ServerLevel level, net.minecraft.server.level.ServerPlayer p, String name) {
        var gm = com.talhanation.recruits.RecruitEvents.recruitsGroupsManager;
        if (gm == null) return null;
        com.talhanation.recruits.world.RecruitsGroup g = new com.talhanation.recruits.world.RecruitsGroup(name, p, 0);
        gm.addOrUpdateGroup(level, p, g);
        return g.getUUID();
    }

    /** Recruits keeps gear in its own inventory and only copies into an empty slot, so both are set here. */
    static ItemStack gear(Mob m, net.minecraft.world.entity.EquipmentSlot slot) {
        if (!(m instanceof AbstractRecruitEntity r)) return m.getItemBySlot(slot);
        ItemStack in = r.getInventory().getItem(r.getInventorySlotIndex(slot));
        return in.isEmpty() ? m.getItemBySlot(slot) : in;
    }

    static ItemStack equip(Mob m, net.minecraft.world.entity.EquipmentSlot slot, ItemStack st) {
        ItemStack old = gear(m, slot).copy();
        if (m instanceof AbstractRecruitEntity r) r.getInventory().setItem(r.getInventorySlotIndex(slot), st);
        m.setItemSlot(slot, st.copy());
        return old;
    }

    /** The soldier's own storage slots (after its equipment slots). */
    static net.minecraft.world.Container storage(Mob m, int[] firstSlot) {
        if (!(m instanceof AbstractRecruitEntity r)) return null;
        int max = -1;
        for (net.minecraft.world.entity.EquipmentSlot s : net.minecraft.world.entity.EquipmentSlot.values()) {
            if (s == net.minecraft.world.entity.EquipmentSlot.BODY) continue;
            try {
                max = Math.max(max, r.getInventorySlotIndex(s));
            } catch (Throwable ignored) {
            }
        }
        firstSlot[0] = max + 1;
        return r.getInventory();
    }

    private static boolean kingdomTeam(String team) {
        for (KingdomDef d : dev.dragonfall.kingdoms.KingdomDefs.all()) if (d.teamId().equals(team) || landsTeam(d).equals(team)) return true;
        return false;
    }

    private static void handOver(net.minecraft.server.MinecraftServer server, AbstractRecruitEntity r, java.util.UUID to) {
        net.minecraft.server.level.ServerPlayer leader = server.getPlayerList().getPlayer(to);
        if (leader != null) {
            FactionEvents.assignToTeamMate(leader, to, r);
        } else {
            r.setOwnerUUID(java.util.Optional.of(to));
            r.setIsOwned(true);
        }
    }

    /** Kingdom soldiers can't be hired: Recruits opens the hire screen on the client, so the hire itself is stopped here. */
    static void registerHireGuard() {
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((com.talhanation.recruits.RecruitEvent.Hired e) -> {
            if (!e.getRecruit().getTags().contains(dev.dragonfall.kingdoms.NpcManager.SOLDIER_TAG)) return;
            if (e.getPlayer() != null && e.getPlayer().isCreative()) return;
            e.setCanceled(true);
            if (e.getPlayer() != null) {
                e.getPlayer().displayClientMessage(net.minecraft.network.chat.Component.translatable("msg.dragonfall_kingdoms.soldier_refuses_any"), true);
            }
        });
    }

    /**
     * Two Recruits claims from the land LandPlanner found: the town core (kingdom colour, no building) and the rest
     * of the land (grey "Lands" faction, building allowed; colonies are stopped by the add-on). Replaces older claims.
     */
    static void claimLand(ServerLevel level, KingdomDef def, dev.dragonfall.kingdoms.KingdomsData.State s, String displayName) {
        var cm = ClaimEvents.recruitsClaimManager;
        var fm = FactionEvents.recruitsFactionManager;
        if (cm == null || fm == null) return;
        RecruitsFaction faction = fm.getFactionByStringID(def.teamId());
        RecruitsFaction lands = fm.getFactionByStringID(landsTeam(def));
        if (faction == null) return;
        for (RecruitsClaim old : new java.util.ArrayList<>(cm.getAllClaims())) {
            String o = old.getOwnerFactionStringID();
            if (def.teamId().equals(o) || landsTeam(def).equals(o)) cm.removeClaim(old);
        }
        ChunkPos c = new ChunkPos(s.center);
        RecruitsClaim core = new RecruitsClaim(displayName, faction);
        core.setCenter(c);
        RecruitsClaim land = lands == null ? null : new RecruitsClaim(displayName + " Lands", lands);
        ChunkPos landCenter = null;
        double best = Double.MAX_VALUE;
        for (long l : s.land) {
            ChunkPos p = new ChunkPos(l);
            if (cm.getClaim(p) != null) continue;
            if (s.core.contains(l)) core.addChunk(p);
            else if (land != null) {
                land.addChunk(p);
                double d = Math.hypot(p.x - c.x, p.z - c.z);
                if (d < best) { best = d; landCenter = p; }
            }
        }
        core.setBlockBreakingAllowed(false);
        core.setBlockPlacementAllowed(false);
        core.setBlockInteractionAllowed(true);
        cm.addOrUpdateClaim(level, core);
        if (land != null && landCenter != null) {
            land.setCenter(landCenter);
            land.setBlockBreakingAllowed(true);
            land.setBlockPlacementAllowed(true);
            land.setBlockInteractionAllowed(true);
            cm.addOrUpdateClaim(level, land);
        }
        cm.save(level);
        cm.broadcastClaimsToAll(level);
    }

    static boolean hireFor(Mob mob, net.minecraft.world.entity.player.Player p) {
        if (!(mob instanceof AbstractRecruitEntity r)) return false;
        return r.hire(p, null, true);
    }

    /** Joins a freshly spawned recruit to the kingdom's faction. */
    static boolean enlist(ServerLevel level, Mob mob, KingdomDef def) {
        if (!(mob instanceof AbstractRecruitEntity r)) return false;
        PlayerTeam team = level.getScoreboard().getPlayerTeam(def.teamId());
        if (team == null) return false;
        FactionEvents.addRecruitToTeam(r, team, level);
        return true;
    }

    private static ChatFormatting nearest(int rgb) {
        ChatFormatting best = ChatFormatting.WHITE;
        long bestD = Long.MAX_VALUE;
        for (ChatFormatting f : ChatFormatting.values()) {
            if (!f.isColor() || f.getColor() == null) continue;
            int c = f.getColor();
            long dr = ((c >> 16) & 255) - ((rgb >> 16) & 255), dg = ((c >> 8) & 255) - ((rgb >> 8) & 255), db = (c & 255) - (rgb & 255);
            long d = dr * dr + dg * dg + db * db;
            if (d < bestD) { bestD = d; best = f; }
        }
        return best;
    }

    static void setRelation(ServerLevel level, String a, String b, String stance) {
        var dm = FactionEvents.recruitsDiplomacyManager;
        if (dm == null) return;
        var st = switch (stance) {
            case "ALLY" -> com.talhanation.recruits.world.RecruitsDiplomacyManager.DiplomacyStatus.ALLY;
            case "HOSTILE" -> com.talhanation.recruits.world.RecruitsDiplomacyManager.DiplomacyStatus.ENEMY;
            default -> com.talhanation.recruits.world.RecruitsDiplomacyManager.DiplomacyStatus.NEUTRAL;
        };
        if (dm.getRelation(a, b) == st && dm.getRelation(b, a) == st) return;
        dm.setRelation(a, b, st, level);
        dm.setRelation(b, a, st, level);
        dm.save(level);
        dm.broadcastDiplomacyMapToAll(level);
    }

    static boolean isLeader(net.minecraft.world.entity.player.Player p, String team) {
        var fm = FactionEvents.recruitsFactionManager;
        if (fm == null) return false;
        RecruitsFaction f = fm.getFactionByStringID(team);
        return f != null && p.getUUID().equals(f.getTeamLeaderUUID());
    }

    static void onSiegeSuccess(java.util.function.BiConsumer<String, java.util.List<UUID>> handler) {
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((com.talhanation.recruits.SiegeEvent.Success e) -> {
            RecruitsClaim c = e.getClaim();
            if (c == null) return;
            java.util.List<UUID> leaders = new java.util.ArrayList<>();
            if (c.attackingParties != null) for (RecruitsFaction f : c.attackingParties) if (f != null && f.getTeamLeaderUUID() != null) leaders.add(f.getTeamLeaderUUID());
            handler.accept(c.getOwnerFactionStringID(), leaders);
        });
    }

    static java.util.List<Compat.Faction> playerFactions() {
        var fm = FactionEvents.recruitsFactionManager;
        java.util.List<Compat.Faction> out = new java.util.ArrayList<>();
        if (fm == null) return null; // not loaded yet: callers must not treat this as "no factions"
        for (RecruitsFaction f : fm.getFactions()) {
            String id = f.getStringID();
            if (id == null || id.startsWith("dfk_") || id.startsWith("dfkl_")) continue;
            java.util.List<UUID> members = new java.util.ArrayList<>();
            if (f.getMembers() != null) for (var m : f.getMembers()) if (m != null && m.getUUID() != null) members.add(m.getUUID());
            if (f.getTeamLeaderUUID() != null && !members.contains(f.getTeamLeaderUUID())) members.add(f.getTeamLeaderUUID());
            String name = f.getTeamDisplayName() == null || f.getTeamDisplayName().isBlank() ? id : f.getTeamDisplayName();
            out.add(new Compat.Faction(id, name, f.getTeamLeaderUUID(), f.getTeamLeaderName() == null ? "" : f.getTeamLeaderName(), members));
        }
        return out;
    }

    private RecruitsCompat() {}

    static java.util.UUID owner(net.minecraft.world.entity.Entity e) {
        return e instanceof com.talhanation.recruits.entities.AbstractRecruitEntity r && r.isOwned() ? r.getOwnerUUID() : null;
    }
}
