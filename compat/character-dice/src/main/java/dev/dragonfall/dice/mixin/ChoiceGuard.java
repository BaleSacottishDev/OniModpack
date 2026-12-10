package dev.dragonfall.dice.mixin;

import com.cyberday1.neoorigins.network.NeoOriginsNetwork;
import com.cyberday1.neoorigins.network.payload.ChooseOriginPayload;
import dev.dragonfall.dice.DiceServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value=NeoOriginsNetwork.class, remap=false)
public abstract class ChoiceGuard {
    @Inject(method="handleChooseOrigin",at=@At("HEAD"),cancellable=true)
    private static void dragonfall$guard(ChooseOriginPayload p, IPayloadContext context, CallbackInfo ci) {
        // Enforce on the server thread before the original handler is allowed to execute.
        if (context.player() instanceof ServerPlayer player && DiceServer.blocksManualChoice(player)) ci.cancel();
    }
}
