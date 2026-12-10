package dev.dragonfall.dice.mixin;

import dev.dragonfall.dice.DiceClient;
import net.minecraft.client.gui.components.Button;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Intercept onPress so mouse, keyboard and controller activation all use the same route. */
@Mixin(Button.class)
public abstract class NormalPickerButtons {
    @Inject(method="onPress",at=@At("HEAD"),cancellable=true)
    private void dragonfall$navigate(CallbackInfo ci){
        if(DiceClient.interceptButton((Button)(Object)this))ci.cancel();
    }
}
