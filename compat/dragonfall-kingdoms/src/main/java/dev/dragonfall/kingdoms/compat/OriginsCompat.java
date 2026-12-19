package dev.dragonfall.kingdoms.compat;

import com.cyberday1.neoorigins.attachment.OriginAttachments;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;

/** Only loaded when Neo Origins is installed. */
final class OriginsCompat {
    private static final ResourceLocation ORIGIN_LAYER = ResourceLocation.parse("neoorigins:origin");

    static String origin(Player p) {
        ResourceLocation id = p.getData(OriginAttachments.originData()).getOrigin(ORIGIN_LAYER);
        return id == null ? null : id.toString();
    }

    private OriginsCompat() {}
}
