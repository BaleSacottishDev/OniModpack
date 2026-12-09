package dev.dragonfall.handsonapothic.mixin;

import com.pockyl.diegesis.api.station.StationType;
import com.pockyl.diegesis.impl.StationRegistry;
import java.util.Optional;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * The plain enchanting table already finds Hands-On Vanilla's station (Apothic Enchanting swaps in its own block
 * class behind the vanilla id). Apothic's upgraded table has its own block id but opens the same menu,
 * so when nothing else claims it, hand it the same station.
 */
@Mixin(value = StationRegistry.class, remap = false)
abstract class StationRegistryMixin {
    private static final ResourceLocation HANDSON_TABLE = ResourceLocation.fromNamespaceAndPath("handson_vanilla", "enchanting_table");
    private static final ResourceLocation APOTHIC_TABLE_BLOCK = ResourceLocation.fromNamespaceAndPath("apothic_enchanting", "apothic_enchanting_table");

    @Inject(method = "find", at = @At("RETURN"), cancellable = true)
    private static void handson_apothic$findApothicTable(BlockState state, CallbackInfoReturnable<Optional<StationType>> cir) {
        if (state == null || cir.getReturnValue().isPresent()) return;
        if (!APOTHIC_TABLE_BLOCK.equals(BuiltInRegistries.BLOCK.getKey(state.getBlock()))) return;
        Optional<StationType> table = StationRegistry.byId(HANDSON_TABLE);
        if (table.isPresent()) cir.setReturnValue(table);
    }
}
