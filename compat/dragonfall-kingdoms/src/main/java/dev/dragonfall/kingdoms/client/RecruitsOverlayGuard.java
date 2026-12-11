package dev.dragonfall.kingdoms.client;

import com.talhanation.recruits.client.api.ClientOverlayEvent;
import net.neoforged.neoforge.common.NeoForge;

/**
 * Skips the Recruits claim info panel inside kingdom land. Recruits draws it once per HUD layer, which costs a
 * fifth of the frame on slow CPUs; the add-on's own enter/leave message already names the kingdom.
 * Only loaded when Recruits is present.
 */
final class RecruitsOverlayGuard {
    static void register() {
        NeoForge.EVENT_BUS.addListener(ClientOverlayEvent.RenderPre.class, RecruitsOverlayGuard::onPre);
    }

    private static void onPre(ClientOverlayEvent.RenderPre e) {
        var claim = e.getClaim();
        String owner = claim == null ? null : claim.getOwnerFactionStringID();
        if (owner != null && (owner.startsWith("dfk_") || owner.startsWith("dfkl_"))) e.setCanceled(true);
    }

    private RecruitsOverlayGuard() {}
}
