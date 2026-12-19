package dev.dragonfall.fixes.mixin;

import dev.dragonfall.fixes.SoulElytraCooldown;
import com.illusivesoulworks.elytraslot.common.integration.deeperdarker.SoulElytraBoostPayload;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Elytra Slot 9.0.2 was built against an older Deeper and Darker where soulElytraCooldown was a static int.
 * Deeper and Darker 1.4 made it a config value, so the boost handler threw NoSuchFieldError on every boost.
 */
@Mixin(value = SoulElytraBoostPayload.class, remap = false)
public abstract class SoulElytraBoostPayloadMixin {
    @Redirect(method = "lambda$handle$0", require = 1, allow = 2,
            at = @At(value = "FIELD", target = "Lcom/kyanite/deeperdarker/DeeperDarkerConfig;soulElytraCooldown:I", opcode = org.objectweb.asm.Opcodes.GETSTATIC))
    private static int dragonfall$soulElytraCooldown() {
        return SoulElytraCooldown.get();
    }
}
