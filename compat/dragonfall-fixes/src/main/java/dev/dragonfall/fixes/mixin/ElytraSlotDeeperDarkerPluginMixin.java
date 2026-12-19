package dev.dragonfall.fixes.mixin;

import dev.dragonfall.fixes.SoulElytraCooldown;
import com.illusivesoulworks.elytraslot.common.integration.deeperdarker.DeeperDarkerPlugin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Same stale field read as SoulElytraBoostPayloadMixin, in the elytra tick. */
@Mixin(value = DeeperDarkerPlugin.class, remap = false)
public abstract class ElytraSlotDeeperDarkerPluginMixin {
    @Redirect(method = "tick", require = 1, allow = 1,
            at = @At(value = "FIELD", target = "Lcom/kyanite/deeperdarker/DeeperDarkerConfig;soulElytraCooldown:I", opcode = org.objectweb.asm.Opcodes.GETSTATIC))
    private static int dragonfall$soulElytraCooldown() {
        return SoulElytraCooldown.get();
    }
}
