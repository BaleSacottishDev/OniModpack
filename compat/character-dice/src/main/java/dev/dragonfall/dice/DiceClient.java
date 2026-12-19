package dev.dragonfall.dice;

import com.cyberday1.neoorigins.client.ClientOriginState;
import com.cyberday1.neoorigins.screen.PickerScreen;
import net.minecraft.client.Minecraft;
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
    /** True while the Neo Origins picker is wanted: for one layer chosen by hand, or for an existing character. */
    static boolean picker=false;
    static DiceMod.Reply state;
    /** First-join flow still running: the character is not complete and a race or Class is missing. */
    private static boolean choosing(){return !ClientOriginState.isHadAllOrigins()&&(ClientOriginState.getOrigin(DiceServer.ORIGIN)==null||ClientOriginState.getOrigin(DiceServer.CLASS)==null);}
    @SubscribeEvent public static void opening(ScreenEvent.Opening event){
        if(event.getNewScreen() instanceof PickerScreen && !picker && choosing())event.setNewScreen(new FateScreen());
    }
    @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut event){picker=false;state=null;}
    private static String key(Button b){return b.getMessage().getContents() instanceof TranslatableContents t?t.getKey():"";}
    private static boolean leavesPicker(String key){return key.equals("gui.neoorigins.button.back")||key.equals("button.neoorigins.random");}
    @SubscribeEvent public static void renderPicker(ScreenEvent.Render.Pre event){
        if(!(event.getScreen() instanceof PickerScreen)||!choosing())return;
        for(var child:event.getScreen().children())if(child instanceof Button b&&key(b).equals("gui.neoorigins.button.back"))b.active=true;
    }
    /** In the first-join flow the picker's Back and Random buttons return to the fate screen (the dice live there). */
    public static boolean interceptButton(Button button){
        var screen=Minecraft.getInstance().screen;
        if(!(screen instanceof PickerScreen)||!choosing()||!leavesPicker(key(button)))return false;
        picker=false;
        Minecraft.getInstance().setScreen(new FateScreen());
        return true;
    }
    static void request(int action){PacketDistributor.sendToServer(new DiceMod.Request(action));}
    public static void receive(DiceMod.Reply reply){
        state=reply;var mc=Minecraft.getInstance();
        // "picker": the server opens the Neo Origins picker for one layer right after this reply
        if(reply.mode().equals("picker")){picker=true;return;}
        if(reply.mode().equals("existing")){picker=true;ClientOriginState.openSelectionScreen(false,false);return;}
        if(reply.mode().equals("done")){picker=false;mc.setScreen(null);return;}
        picker=false;
        if(mc.screen instanceof FateScreen screen)screen.receive(reply);
        else{var screen=new FateScreen();mc.setScreen(screen);screen.receive(reply);}
    }
}
