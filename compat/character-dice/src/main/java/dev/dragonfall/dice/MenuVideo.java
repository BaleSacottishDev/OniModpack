package dev.dragonfall.dice;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.client.event.sound.PlaySoundEvent;
import org.jcodec.api.FrameGrab;
import org.jcodec.common.io.NIOUtils;
import org.jcodec.common.model.ColorSpace;
import org.jcodec.common.model.Picture;
import org.jcodec.scale.ColorUtil;
import java.nio.file.*;
import java.util.concurrent.atomic.AtomicReference;

/** Pure-Java video decode: no external player, native codec install, or network requests. */
@EventBusSubscriber(modid=DiceMod.ID,value=Dist.CLIENT)
public final class MenuVideo {
    private static final ResourceLocation TEXTURE=ResourceLocation.fromNamespaceAndPath(DiceMod.ID,"menu_video");
    private static final ResourceLocation SOUND=ResourceLocation.fromNamespaceAndPath(DiceMod.ID,"menu_theme");
    private static final AtomicReference<NativeImage> NEXT=new AtomicReference<>();
    private static volatile long generation=0,startNanos=0;
    private static boolean running=false,failed=false;
    private static DynamicTexture texture;
    private static SimpleSoundInstance audio;
    private static Thread decoder;

    public static boolean render(GuiGraphics g,int width,int height){
        if(failed)return false;
        if(!running)start();
        NativeImage frame=NEXT.getAndSet(null);
        if(frame!=null){
            if(texture==null){texture=new DynamicTexture(frame);Minecraft.getInstance().getTextureManager().register(TEXTURE,texture);}
            else{texture.setPixels(frame);texture.upload();}
            if(startNanos==0){
                Minecraft mc=Minecraft.getInstance();mc.getMusicManager().stopPlaying();
                startNanos=System.nanoTime();
                audio=new SimpleSoundInstance(SOUND,SoundSource.MUSIC,1,1,SoundInstance.createUnseededRandom(),true,0,SoundInstance.Attenuation.NONE,0,0,0,true);
                mc.getSoundManager().play(audio);
                LogUtils.getLogger().info("[Dragonfall] Main-menu video and soundtrack started");
            }
        }
        if(texture==null)return false;
        // Center-crop to fill every aspect ratio without stretching the supplied video.
        var image=texture.getPixels();if(image==null)return false;
        float factor=Math.max((float)width/image.getWidth(),(float)height/image.getHeight());
        int drawW=(int)Math.ceil(image.getWidth()*factor),drawH=(int)Math.ceil(image.getHeight()*factor);
        g.blit(TEXTURE,(width-drawW)/2,(height-drawH)/2,drawW,drawH,0,0,image.getWidth(),image.getHeight(),image.getWidth(),image.getHeight());
        return true;
    }
    private static void start(){
        running=true;startNanos=0;long token=++generation;
        decoder=new Thread(()->decode(token),"Dragonfall menu video");decoder.setDaemon(true);decoder.start();
    }
    private static void decode(long token){
        try{
            Path cache=FMLPaths.GAMEDIR.get().resolve(".dragonfall/menu-video-1.2.1.mp4");Files.createDirectories(cache.getParent());
            if(!Files.exists(cache)){
                try(var in=MenuVideo.class.getResourceAsStream("/assets/dragonfall_dice/menu/background.mp4")){
                    if(in==null)throw new java.io.IOException("Menu video resource missing");
                    Path temporary=cache.resolveSibling(cache.getFileName()+".tmp");Files.copy(in,temporary,StandardCopyOption.REPLACE_EXISTING);Files.move(temporary,cache,StandardCopyOption.REPLACE_EXISTING);
                }
            }
            try(var channel=NIOUtils.readableChannel(cache.toFile())){
                FrameGrab grab=FrameGrab.createFrameGrab(channel);long frameIndex=0,loopIndex=0;double duration=grab.getVideoTrack().getMeta().getTotalDuration();
                while(token==generation){
                    Picture picture=grab.getNativeFrame();
                    if(picture==null){grab.seekToFramePrecise(0);frameIndex=0;loopIndex++;continue;}
                    // Decode sequentially off the render thread, dropping late frames to keep audio in sync.
                    double at=loopIndex*duration+frameIndex++/30d;
                    if(startNanos!=0&&at+.04<(System.nanoTime()-startNanos)/1_000_000_000d)continue;
                    picture=picture.cropped();Picture rgb=Picture.create(picture.getWidth(),picture.getHeight(),ColorSpace.RGB);
                    ColorUtil.getTransform(picture.getColor(),ColorSpace.RGB).transform(picture,rgb);
                    NativeImage image=new NativeImage(rgb.getWidth(),rgb.getHeight(),false);byte[] bytes=rgb.getPlaneData(0);
                    for(int y=0,i=0;y<rgb.getHeight();y++)for(int x=0;x<rgb.getWidth();x++){
                        int r=bytes[i++]+128,green=bytes[i++]+128,b=bytes[i++]+128;
                        image.setPixelRGBA(x,y,0xFF000000|(b<<16)|(green<<8)|r);
                    }
                    while(token==generation&&startNanos!=0&&System.nanoTime()-startNanos<(long)(at*1_000_000_000d))Thread.sleep(2);
                    if(token!=generation){image.close();break;}
                    NativeImage old=NEXT.getAndSet(image);if(old!=null)old.close();
                    if(startNanos==0)while(token==generation&&startNanos==0)Thread.sleep(2);
                }
            }
        }catch(InterruptedException ignored){Thread.currentThread().interrupt();}
        catch(Exception error){
            if(token==generation){failed=true;Minecraft.getInstance().execute(MenuVideo::stop);LogUtils.getLogger().error("[Dragonfall] Menu video unavailable; using vanilla background",error);}
        }
    }
    private static void stop(){
        running=false;generation++;startNanos=0;if(decoder!=null)decoder.interrupt();
        if(audio!=null){Minecraft.getInstance().getSoundManager().stop(audio);audio=null;}
        NativeImage pending=NEXT.getAndSet(null);if(pending!=null)pending.close();
        if(texture!=null){Minecraft.getInstance().getTextureManager().release(TEXTURE);texture=null;}
    }
    @SubscribeEvent public static void opening(ScreenEvent.Opening event){if(!(event.getNewScreen() instanceof TitleScreen)&&running)stop();}
    @SubscribeEvent public static void music(PlaySoundEvent event){
        // Suppress only vanilla menu music. Gameplay music and sound-effect settings are untouched.
        if(Minecraft.getInstance().screen instanceof TitleScreen&&!failed&&event.getOriginalSound().getSource()==SoundSource.MUSIC&&!event.getOriginalSound().getLocation().equals(SOUND))event.setSound(null);
    }
}
