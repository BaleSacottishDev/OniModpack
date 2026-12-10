package dev.dragonfall.dice.mixin;
import com.cyberday1.neoorigins.network.NeoOriginsNetwork;
import com.cyberday1.neoorigins.network.payload.ChooseOriginPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;
@Mixin(value=NeoOriginsNetwork.class,remap=false)
public interface ChoiceInvoker {
    @Invoker("handleChooseOrigin")
    static void dragonfall$choose(ChooseOriginPayload p,IPayloadContext context){throw new AssertionError();}
}
