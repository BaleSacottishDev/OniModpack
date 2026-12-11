package dev.dragonfall.kingdoms.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.dragonfall.kingdoms.DragonfallKingdoms;
import dev.dragonfall.kingdoms.KingdomNpc;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;

/**
 * Draws townsfolk with MineColonies' own citizen models and textures, so the kingdoms look like
 * MineColonies towns. Falls back to the vanilla player model if MineColonies' layers are not there.
 */
public class KingdomNpcRenderer extends HumanoidMobRenderer<KingdomNpc, HumanoidModel<KingdomNpc>> {
    private static final ResourceLocation FALLBACK = ResourceLocation.withDefaultNamespace("textures/entity/player/wide/steve.png");
    private final HumanoidModel<KingdomNpc> male;
    private final HumanoidModel<KingdomNpc> female;
    private final boolean colonies;

    public KingdomNpcRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new HumanoidModel<>(ctx.bakeLayer(ModelLayers.PLAYER)), 0.5F);
        HumanoidModel<KingdomNpc> m = model(ctx, "MALE_CITIZEN");
        HumanoidModel<KingdomNpc> f = model(ctx, "FEMALE_CITIZEN");
        colonies = m != null && f != null;
        male = colonies ? m : getModel();
        female = colonies ? f : getModel();
    }

    private static HumanoidModel<KingdomNpc> model(EntityRendererProvider.Context ctx, String field) {
        try {
            ModelLayerLocation loc = (ModelLayerLocation) Class.forName("com.minecolonies.core.event.ClientRegistryHandler").getField(field).get(null);
            return new HumanoidModel<>(ctx.bakeLayer(loc));
        } catch (Throwable t) {
            DragonfallKingdoms.LOG.warn("[Dragonfall] kingdoms: MineColonies citizen model {} not available: {}", field, t.toString());
            return null;
        }
    }

    @Override
    public void render(KingdomNpc npc, float yaw, float partialTicks, PoseStack pose, MultiBufferSource buffers, int light) {
        this.model = npc.female() ? female : male;
        super.render(npc, yaw, partialTicks, pose, buffers, light);
    }

    @Override
    public ResourceLocation getTextureLocation(KingdomNpc npc) {
        if (!colonies) return FALLBACK;
        return ResourceLocation.fromNamespaceAndPath("minecolonies", "textures/entity/citizen/" + npc.skin() + ".png");
    }
}
