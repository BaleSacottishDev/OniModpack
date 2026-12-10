package dev.dragonfall.dice.mixin;
import dev.dragonfall.dice.MenuVideo;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.TitleScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(TitleScreen.class)
public abstract class MenuVideoBackground {
    @Inject(method="renderPanorama",at=@At("HEAD"),cancellable=true)
    private void dragonfall$video(GuiGraphics graphics,float partial,CallbackInfo ci){
        TitleScreen screen=(TitleScreen)(Object)this;
        if(MenuVideo.render(graphics,screen.width,screen.height))ci.cancel();
    }
}
