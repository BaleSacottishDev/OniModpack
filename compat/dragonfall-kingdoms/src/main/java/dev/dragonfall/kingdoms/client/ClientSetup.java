package dev.dragonfall.kingdoms.client;

import dev.dragonfall.kingdoms.DragonfallKingdoms;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = DragonfallKingdoms.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientSetup {
    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers e) {
        e.registerEntityRenderer(DragonfallKingdoms.TOWNSFOLK.get(), KingdomNpcRenderer::new);
    }

    private ClientSetup() {}
}
