package dev.dragonfall.kingdoms.mixin;

import dev.dragonfall.kingdoms.DragonGuard;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Ice and Fire asks this before a dragon breaks, burns or freezes a block; inside a kingdom's land the answer is no. */
@Pseudo
@Mixin(targets = "com.iafenvoy.iceandfire.entity.util.dragon.DragonUtils", remap = false)
public abstract class DragonUtilsMixin {
    @Inject(method = "canDragonBreak", at = @At("HEAD"), cancellable = true, require = 0, remap = false)
    private static void dragonfall$keepKingdoms(BlockState state, Entity dragon, CallbackInfoReturnable<Boolean> cir) {
        if (DragonGuard.protectedAt(dragon)) cir.setReturnValue(false);
    }
}
