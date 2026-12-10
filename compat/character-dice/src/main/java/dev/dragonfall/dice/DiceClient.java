package dev.dragonfall.dice;

import com.cyberday1.neoorigins.client.ClientOriginState;
import com.cyberday1.neoorigins.screen.PickerScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.network.PacketDistributor;

@EventBusSubscriber(modid=DiceMod.ID,value=Dist.CLIENT)
public final class DiceClient {
    static boolean normal=false;
    static Screen original;
    static DiceMod.Reply state;
    @SubscribeEvent public static void opening(ScreenEvent.Opening event){
        if(event.getNewScreen() instanceof PickerScreen && !normal && !ClientOriginState.isHadAllOrigins()
                && ClientOriginState.getOrigin(DiceServer.ORIGIN)==null && ClientOriginState.getOrigin(DiceServer.CLASS)==null){
            original=event.getNewScreen();event.setNewScreen(new FateScreen());
        }
    }
    @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut event){normal=false;original=null;state=null;}
    static void request(int action){PacketDistributor.sendToServer(new DiceMod.Request(action));}
    public static void receive(DiceMod.Reply reply){
        state=reply;var mc=Minecraft.getInstance();
        if(reply.mode().equals("normal")||reply.mode().equals("existing")){normal=true;mc.setScreen(original);return;}
        if(reply.mode().equals("done")){mc.setScreen(null);return;}
        if(mc.screen instanceof FateScreen screen)screen.receive(reply);
    }
}
