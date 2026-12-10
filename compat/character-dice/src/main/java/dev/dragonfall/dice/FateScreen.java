package dev.dragonfall.dice;

import com.cyberday1.neoorigins.data.OriginDataManager;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.Items;
import net.minecraft.util.FormattedCharSequence;
import java.util.List;

public final class FateScreen extends Screen {
    private DiceMod.Reply state;
    private Button normal,random,accept,reroll;
    private boolean waiting=true,confirmReroll=false;
    private int shownRolls=0;
    private long animationStart=0;
    private String message="Connecting to fate…";
    private final DiceMesh originMesh=DiceMesh.origin(),classMesh=DiceMesh.clazz();
    private SimpleSoundInstance sound;
    public FateScreen(){super(Component.literal("Choose Your Fate"));}
    @Override protected void init(){
        int y=height-38;
        normal=addRenderableWidget(Button.builder(Component.literal("Normal"),b->{waiting=true;DiceClient.request(3);}).bounds(width/2-145,y,135,20).build());
        random=addRenderableWidget(Button.builder(Component.literal("Random"),b->{waiting=true;DiceClient.request(1);}).bounds(width/2+10,y,135,20).build());
        accept=addRenderableWidget(Button.builder(Component.literal("Accept Fate"),b->{waiting=true;DiceClient.request(2);}).bounds(width/2-145,y,135,20).build());
        reroll=addRenderableWidget(Button.builder(Component.literal("Roll Again (1 left)"),b->{
            if(!confirmReroll){confirmReroll=true;reroll.setMessage(Component.literal("Confirm final roll"));message="Final roll replaces both. Confirm to continue.";}
            else{confirmReroll=false;waiting=true;DiceClient.request(1);}
        }).bounds(width/2+10,y,135,20).build());
        updateButtons();DiceClient.request(0);
    }
    void receive(DiceMod.Reply reply){
        boolean newRoll=reply.rolls()>shownRolls;
        state=reply;waiting=false;message=reply.message();
        if(newRoll){
            shownRolls=reply.rolls();
            // A reconnect displays the saved roll; it never consumes another chance.
            long remaining=Math.max(0,Math.min(6000,reply.revealAt()-System.currentTimeMillis()));
            animationStart=System.nanoTime()-(6000-remaining)*1_000_000L;
            if(remaining>5500){
                if(sound!=null)minecraft.getSoundManager().stop(sound);
                sound=SimpleSoundInstance.forUI(SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(DiceMod.ID,"roll")),1,1);
                minecraft.getSoundManager().play(sound);
            }
        }
        updateButtons();
    }
    private double seconds(){return animationStart==0?0:(System.nanoTime()-animationStart)/1_000_000_000d;}
    private void updateButtons(){if(normal==null)return;boolean rolled=state!=null&&state.rolls()>0;normal.visible=random.visible=!rolled;accept.visible=reroll.visible=rolled;
        normal.active=random.active=!waiting;accept.active=rolled&&!waiting&&seconds()>=6;reroll.active=accept.active&&state.rolls()<2;
        if(!confirmReroll)reroll.setMessage(Component.literal(state!=null&&state.rolls()>=2?"No rolls remaining":"Roll Again (1 left)"));
    }
    @Override public void tick(){updateButtons();}
    @Override public boolean isPauseScreen(){return false;}
    @Override public boolean shouldCloseOnEsc(){return false;}
    @Override public void onClose(){}
    @Override public void renderBackground(GuiGraphics g,int mouseX,int mouseY,float partial){}
    @Override public void removed(){if(sound!=null)minecraft.getSoundManager().stop(sound);}
    @Override public void render(GuiGraphics g,int mouseX,int mouseY,float partial){
        g.fill(0,0,width,height,0xEE0B1018);
        int left=Math.max(10,width/2-230),right=width-left;
        g.fill(left,14,right,15,0xFF9E855A);g.fill(left,height-52,right,height-51,0xFF796446);
        g.drawCenteredString(font,"DRAGONFALL KINGDOM",width/2,23,0xB6A584);
        g.drawCenteredString(font,"Choose Your Fate",width/2,39,0xF1DFB9);
        boolean rolled=state!=null&&state.rolls()>0;
        if(!rolled){
            int cy=height/2-10;
            g.renderItem(Items.BOOK.getDefaultInstance(),width/2-88,cy-40);
            DiceMesh.clazz().draw(g,font,width/2+80,cy-25,24,0,0,20,false,false);
            g.drawCenteredString(font,"Normal",width/2-80,cy,0xF1DFB9);g.drawCenteredString(font,"Random",width/2+80,cy,0xF1DFB9);
            g.drawCenteredString(font,"Choose your Origin",width/2-80,cy+17,0xB8B3A8);g.drawCenteredString(font,"Two chances",width/2+80,cy+17,0xB8B3A8);
            g.drawCenteredString(font,"and Class yourself",width/2-80,cy+29,0xB8B3A8);g.drawCenteredString(font,"One Origin + Class per roll",width/2+80,cy+29,0xB8B3A8);
        }else{
            double time=seconds();boolean highlight=time>=6;int x1=width/2-width/5,x2=width/2+width/5;
            float size=Math.min(55,Math.min(width*.12f,(height-155)*.38f));int cy=Math.max(94,height/2-5);
            g.drawCenteredString(font,"Origin · D"+state.originCount(),x1,64,0xE4D7BC);g.drawCenteredString(font,"Class · D"+state.classCount(),x2,64,0xE4D7BC);
            originMesh.draw(g,font,x1,cy,size,time,state.originRoll(),state.originCount(),true,highlight);
            classMesh.draw(g,font,x2,cy,size,time,state.classRoll(),state.classCount(),true,highlight);
            int below=(int)(cy+size+16),color=highlight?0xFFE3A3:0xBBC2CE;
            g.drawCenteredString(font,time<3?"Rolling…":String.valueOf(state.originRoll()),x1,below,color);
            g.drawCenteredString(font,time<3?"Rolling…":String.valueOf(state.classRoll()),x2,below,color);
            if(highlight){drawChoice(g,state.origin(),x1,below+16,width/2-25);drawChoice(g,state.clazz(),x2,below+16,width/2-25);}
            g.drawCenteredString(font,"Roll "+state.rolls()+" / 2",width/2,51,0xB8B3A8);
        }
        if(!message.isEmpty())g.drawCenteredString(font,message,width/2,height-12,0xE5C78D);
        super.render(g,mouseX,mouseY,partial);
    }
    private void drawChoice(GuiGraphics g,String id,int cx,int y,int maxWidth){
        var origin=OriginDataManager.INSTANCE.getOrigin(ResourceLocation.parse(id));if(origin==null)return;
        List<FormattedCharSequence> lines=font.split(origin.name(),maxWidth);
        for(int i=0;i<Math.min(lines.size(),2);i++)g.drawCenteredString(font,lines.get(i),cx,y+i*10,0xF1DFB9);
    }
}
