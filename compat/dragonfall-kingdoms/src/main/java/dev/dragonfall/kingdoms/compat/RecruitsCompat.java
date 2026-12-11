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
        if (fm.getFactionByStringID(team) == null) {
            Tag banner = new ItemStack(Items.WHITE_BANNER).save(level.registryAccess());
            fm.addTeam(team, displayName, leaderId(def), displayName, banner instanceof CompoundTag c ? c : new CompoundTag(), (byte) 0, color);
            fm.save(level);
            fm.broadcastFactionsToAll(level);
        }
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
