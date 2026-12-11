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
    private static final int CLAIM_HALF = 3;

    static UUID leaderId(KingdomDef def) {
        return UUID.nameUUIDFromBytes(("dragonfall_kingdoms:" + def.id()).getBytes());
    }

    static void ensureFaction(ServerLevel level, KingdomDef def, String displayName) {
        var fm = FactionEvents.recruitsFactionManager;
        if (fm == null) return;
        String team = def.teamId();
        PlayerTeam pt = level.getScoreboard().getPlayerTeam(team);
        if (pt == null) {
            pt = level.getScoreboard().addPlayerTeam(team);
            pt.setDisplayName(net.minecraft.network.chat.Component.literal(displayName));
            pt.setAllowFriendlyFire(false);
        }
        ChatFormatting color = nearest(def.color());
        pt.setColor(color);
        byte unit = unitColor(def.color());
        Tag bannerTag = new ItemStack(banner(def.color())).save(level.registryAccess());
        CompoundTag banner = bannerTag instanceof CompoundTag c ? c : new CompoundTag();
        var f = fm.getFactionByStringID(team);
        if (f == null) {
            fm.addTeam(team, displayName, leaderId(def), displayName, banner, unit, color);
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

    static void claimCore(ServerLevel level, KingdomDef def, BlockPos center, String displayName) {
        var cm = ClaimEvents.recruitsClaimManager;
        var fm = FactionEvents.recruitsFactionManager;
        if (cm == null || fm == null) return;
        RecruitsFaction faction = fm.getFactionByStringID(def.teamId());
        if (faction == null) return;
        ChunkPos c = new ChunkPos(center);
        if (cm.getClaim(c) != null) return;
        RecruitsClaim claim = new RecruitsClaim(displayName, faction);
        claim.setCenter(c);
        for (int dx = -CLAIM_HALF; dx <= CLAIM_HALF; dx++)
            for (int dz = -CLAIM_HALF; dz <= CLAIM_HALF; dz++) {
                ChunkPos p = new ChunkPos(c.x + dx, c.z + dz);
                if (cm.getClaim(p) == null) claim.addChunk(p);
            }
        claim.setBlockBreakingAllowed(false);
        claim.setBlockPlacementAllowed(false);
        claim.setBlockInteractionAllowed(true);
        cm.addOrUpdateClaim(level, claim);
        cm.save(level);
        cm.broadcastClaimsToAll(level);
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

    private RecruitsCompat() {}

    static java.util.UUID owner(net.minecraft.world.entity.Entity e) {
        return e instanceof com.talhanation.recruits.entities.AbstractRecruitEntity r && r.isOwned() ? r.getOwnerUUID() : null;
    }
}
