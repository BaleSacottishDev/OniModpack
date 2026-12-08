package dev.dragonfall.handsonapothic.mixin;

import com.pockyl.diegesis.api.station.StationType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * The plain enchanting table already matches Hands-On Vanilla's station (Apothic Enchanting swaps in its own block
 * class behind the vanilla id). Apothic's upgraded table has its own id but the same menu, so let it match too.
 */
@Mixin(value = StationType.class, remap = false)
abstract class StationTypeMixin {
    private static final ResourceLocation HANDSON_TABLE = ResourceLocation.fromNamespaceAndPath("handson_vanilla", "enchanting_table");
    private static final ResourceLocation APOTHIC_TABLE_BLOCK = ResourceLocation.fromNamespaceAndPath("apothic_enchanting", "apothic_enchanting_table");

    @Inject(method = "matches", at = @At("RETURN"), cancellable = true)
    private void handson_apothic$matchApothicTable(BlockState state, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValueZ() || state == null) return;
        if (!HANDSON_TABLE.equals(((StationType) (Object) this).id())) return;
        if (APOTHIC_TABLE_BLOCK.equals(BuiltInRegistries.BLOCK.getKey(state.getBlock()))) cir.setReturnValue(true);
    }
}
