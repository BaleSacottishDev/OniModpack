package dev.dragonfall.dice;

import com.cyberday1.neoorigins.client.ClientOriginState;
import com.cyberday1.neoorigins.screen.PickerScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.contents.TranslatableContents;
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
    private static boolean unconfirmed(){return !ClientOriginState.isHadAllOrigins()&&ClientOriginState.getOrigin(DiceServer.ORIGIN)==null&&ClientOriginState.getOrigin(DiceServer.CLASS)==null;}
    private static String key(Button b){return b.getMessage().getContents() instanceof TranslatableContents t?t.getKey():"";}
    @SubscribeEvent public static void renderPicker(ScreenEvent.Render.Pre event){
        if(!(event.getScreen() instanceof PickerScreen)||ClientOriginState.isHadAllOrigins())return;
        for(var child:event.getScreen().children())if(child instanceof Button b){
            if(key(b).equals("gui.neoorigins.button.back")&&unconfirmed())b.active=true;
            // Once an Origin is confirmed, keep class selection manual instead of exposing a second random system.
            if(key(b).equals("button.neoorigins.random")&&!unconfirmed())b.visible=false;
        }
    }
    public static boolean interceptButton(Button button){
        var screen=Minecraft.getInstance().screen;
        if(!(screen instanceof PickerScreen)||!unconfirmed())return false;
        String key=key(button);
        if(!key.equals("gui.neoorigins.button.back")&&!key.equals("button.neoorigins.random"))return false;
        normal=false;
        Minecraft.getInstance().setScreen(new FateScreen(true,key.equals("button.neoorigins.random")));
        return true;
    }
    static void request(int action){PacketDistributor.sendToServer(new DiceMod.Request(action));}
    public static void receive(DiceMod.Reply reply){
        state=reply;var mc=Minecraft.getInstance();
        if(reply.mode().equals("normal")){normal=true;ClientOriginState.openSelectionScreen(false,false);return;}
        if(reply.mode().equals("existing")){normal=true;ClientOriginState.openSelectionScreen(false,false);return;}
        if(reply.mode().equals("done")){mc.setScreen(null);return;}
        if(mc.screen instanceof FateScreen screen)screen.receive(reply);
    }
}
