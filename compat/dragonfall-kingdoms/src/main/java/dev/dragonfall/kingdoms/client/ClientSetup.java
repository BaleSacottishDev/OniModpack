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

    @SubscribeEvent
    public static void colors(net.neoforged.neoforge.client.event.RegisterColorHandlersEvent.Block e) {
        e.register((state, level, pos, tint) -> tint == 0
                ? net.minecraft.world.item.DyeColor.byId(state.getValue(dev.dragonfall.kingdoms.NoticeBoardBlock.BANNER)).getTextureDiffuseColor()
                : -1, DragonfallKingdoms.NOTICE_BOARD.get());
    }

    /** Opens the kingdom management screen (default: backslash). */
    public static final net.minecraft.client.KeyMapping MANAGE_KEY = new net.minecraft.client.KeyMapping("key.dragonfall_kingdoms.manage",
            com.mojang.blaze3d.platform.InputConstants.Type.KEYSYM, org.lwjgl.glfw.GLFW.GLFW_KEY_BACKSLASH, "key.categories.dragonfall_kingdoms");

    /** Opens the army screen (kingdoms.36, default: semicolon). */
    public static final net.minecraft.client.KeyMapping ARMY_KEY = new net.minecraft.client.KeyMapping("key.dragonfall_kingdoms.army",
            com.mojang.blaze3d.platform.InputConstants.Type.KEYSYM, org.lwjgl.glfw.GLFW.GLFW_KEY_SEMICOLON, "key.categories.dragonfall_kingdoms");

    @SubscribeEvent
    public static void keys(net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent e) {
        e.register(MANAGE_KEY);
        e.register(ARMY_KEY);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.client.event.ClientTickEvent.Post t) -> {
            while (MANAGE_KEY.consumeClick()) {
                var mc = net.minecraft.client.Minecraft.getInstance();
                if (mc.player != null && mc.screen == null && mc.getConnection() != null && mc.getConnection().hasChannel(dev.dragonfall.kingdoms.net.ManageAction.TYPE))
                    net.neoforged.neoforge.network.PacketDistributor.sendToServer(dev.dragonfall.kingdoms.net.ManageAction.open());
            }
            while (ARMY_KEY.consumeClick()) {
                var mc = net.minecraft.client.Minecraft.getInstance();
                if (mc.player != null && mc.screen == null && mc.getConnection() != null && mc.getConnection().hasChannel(dev.dragonfall.kingdoms.net.MilitaryAction.TYPE))
                    net.neoforged.neoforge.network.PacketDistributor.sendToServer(dev.dragonfall.kingdoms.net.MilitaryAction.of("open", "", ""));
            }
        });
    }

    @SubscribeEvent
    public static void setup(net.neoforged.fml.event.lifecycle.FMLClientSetupEvent e) {
        if (net.neoforged.fml.ModList.get().isLoaded("recruits")) {
            try {
                RecruitsOverlayGuard.register();
            } catch (Throwable t) {
                DragonfallKingdoms.LOG.warn("[Dragonfall] kingdoms: Recruits overlay guard failed: {}", t.toString());
            }
        }
    }

    private ClientSetup() {}
}
