package dev.dragonfall.dice;

import com.cyberday1.neoorigins.data.OriginDataManager;
import com.cyberday1.neoorigins.screen.detail.OriginDetailPanel;
import com.cyberday1.neoorigins.screen.model.OriginDetailViewModel;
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
    private Button normal,random,accept,reroll,originDetails,classDetails,backToResults;
    private OriginDetailPanel detailPanel;
    private boolean returningFromNormal,autoRoll,pendingReroll;
    private OriginDetailViewModel originModel=OriginDetailViewModel.EMPTY,classModel=OriginDetailViewModel.EMPTY;
    private long exitStart=0;
    private boolean waiting=true,confirmReroll=false;
    private int shownRolls=0;
    private long animationStart=0;
    private String message="Connecting to fate…";
    private final DiceMesh originMesh=DiceMesh.origin(),classMesh=DiceMesh.clazz();
    private SimpleSoundInstance sound;
    public FateScreen(){this(false,false);}
    public FateScreen(boolean returningFromNormal,boolean autoRoll){super(Component.literal("Choose Your Fate"));this.returningFromNormal=returningFromNormal;this.autoRoll=autoRoll;}
    @Override protected void init(){
        int y=height-38;
        normal=addRenderableWidget(Button.builder(Component.literal("Normal"),b->{waiting=true;DiceClient.request(3);}).bounds(width/2-145,y,135,20).build());
        random=addRenderableWidget(Button.builder(Component.literal("Random"),b->{waiting=true;DiceClient.request(1);}).bounds(width/2+10,y,135,20).build());
        accept=addRenderableWidget(Button.builder(Component.literal("Accept Fate"),b->{waiting=true;DiceClient.request(2);}).bounds(width/2-145,y,135,20).build());
        reroll=addRenderableWidget(Button.builder(Component.literal("Roll Again (1 left)"),b->{
            if(!confirmReroll){confirmReroll=true;reroll.setMessage(Component.literal("Confirm final roll"));message="Final roll replaces both. Confirm to continue.";}
            else{confirmReroll=false;waiting=true;pendingReroll=true;message="";exitStart=System.nanoTime();}
        }).bounds(width/2+10,y,135,20).build());
        originDetails=addRenderableWidget(Button.builder(Component.literal("View Details"),b->openDetails(false)).bounds(0,0,100,20).build());
        classDetails=addRenderableWidget(Button.builder(Component.literal("View Details"),b->openDetails(true)).bounds(0,0,100,20).build());
        backToResults=addRenderableWidget(Button.builder(Component.literal("Back to Results"),b->{detailPanel=null;updateButtons();}).bounds(width/2-80,y,160,20).build());
        if(detailPanel!=null)detailPanel.setBounds(12,18,width-24,height-72);
        updateButtons();DiceClient.request(returningFromNormal?4:0);returningFromNormal=false;
    }
    void receive(DiceMod.Reply reply){
        boolean newRoll=reply.rolls()>shownRolls;
        state=reply;waiting=false;pendingReroll=false;message=reply.message();
        if(autoRoll){autoRoll=false;if(reply.mode().isEmpty()&&reply.rolls()==0){waiting=true;DiceClient.request(1);}}
        if(newRoll){
            shownRolls=reply.rolls();
            originModel=OriginDetailViewModel.compute(ResourceLocation.parse(reply.origin()),false);
            classModel=OriginDetailViewModel.compute(ResourceLocation.parse(reply.clazz()),true);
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
    private void updateButtons(){if(normal==null)return;boolean rolled=state!=null&&state.rolls()>0,details=detailPanel!=null;
        normal.visible=random.visible=!rolled&&!details;accept.visible=reroll.visible=rolled&&!details;
        originDetails.visible=classDetails.visible=rolled&&!details&&panelProgress()>0;
        backToResults.visible=details;
        normal.active=random.active=!waiting;accept.active=rolled&&!waiting&&seconds()>=6.8&&exitStart==0;reroll.active=accept.active&&state.rolls()<2;
        originDetails.active=classDetails.active=accept.active;
        if(!confirmReroll)reroll.setMessage(Component.literal(state!=null&&state.rolls()>=2?"No rolls remaining":"Roll Again (1 left)"));
    }
    @Override public void tick(){
        if(exitStart!=0&&(System.nanoTime()-exitStart)/1_000_000_000d>=.35){exitStart=0;DiceClient.request(1);}
        updateButtons();
    }
    private double panelProgress(){
        if(state==null||state.rolls()==0)return 0;
        if(pendingReroll&&exitStart==0)return 0;
        if(exitStart!=0){double t=Math.min(1,(System.nanoTime()-exitStart)/350_000_000d);return 1-t*t*(3-2*t);}
        double t=Math.max(0,Math.min(1,(seconds()-6)/.8));return t*t*(3-2*t);
    }
    private void openDetails(boolean clazz){detailPanel=new OriginDetailPanel(font);detailPanel.setBounds(12,18,width-24,height-72);detailPanel.setOrigin(clazz?classModel:originModel);updateButtons();setFocused(backToResults);}
    @Override public boolean mouseScrolled(double x,double y,double horizontal,double vertical){return detailPanel!=null?detailPanel.mouseScrolled(x,y,vertical):super.mouseScrolled(x,y,horizontal,vertical);}
    @Override public boolean mouseClicked(double x,double y,int button){if(detailPanel!=null&&detailPanel.mouseClicked(x,y,button))return true;return super.mouseClicked(x,y,button);}
    @Override public boolean mouseDragged(double x,double y,int button,double dx,double dy){return detailPanel!=null&&detailPanel.mouseDragged(x,y,button)||super.mouseDragged(x,y,button,dx,dy);}
    @Override public boolean mouseReleased(double x,double y,int button){return detailPanel!=null&&detailPanel.mouseReleased(x,y,button)||super.mouseReleased(x,y,button);}
    @Override public boolean keyPressed(int key,int scan,int modifiers){if(key==256&&detailPanel!=null){detailPanel=null;updateButtons();return true;}return super.keyPressed(key,scan,modifiers);}
    @Override public boolean isPauseScreen(){return false;}
    @Override public boolean shouldCloseOnEsc(){return false;}
    @Override public void onClose(){}
    @Override public void renderBackground(GuiGraphics g,int mouseX,int mouseY,float partial){}
    @Override public void removed(){if(sound!=null)minecraft.getSoundManager().stop(sound);}
    @Override public void render(GuiGraphics g,int mouseX,int mouseY,float partial){
        g.fill(0,0,width,height,0xEE0B1018);
        if(detailPanel!=null){detailPanel.render(g);g.drawCenteredString(font,"Viewing details costs no rolls",width/2,height-52,0xB8B3A8);super.render(g,mouseX,mouseY,partial);return;}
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
            double time=seconds(),p=panelProgress();boolean highlight=time>=6;int x1=width/2-width/5,x2=width/2+width/5;
            float originalSize=Math.min(55,Math.min(width*.12f,(height-155)*.38f));
            float smallSize=Math.max(16,Math.min(30,(height-280)*.15f+16));
            float size=(float)(originalSize+(smallSize-originalSize)*p);
            int cy=(int)(Math.max(94,height/2-5)+(68+smallSize-Math.max(94,height/2-5))*p);
            int labelY=(int)(64-9*p);
            g.drawCenteredString(font,"Origin · D"+state.originCount(),x1,labelY,0xE4D7BC);g.drawCenteredString(font,"Class · D"+state.classCount(),x2,labelY,0xE4D7BC);
            originMesh.draw(g,font,x1,cy,size,time,state.originRoll(),state.originCount(),true,highlight);
            classMesh.draw(g,font,x2,cy,size,time,state.classRoll(),state.classCount(),true,highlight);
            int below=(int)(cy+size+16),color=highlight?0xFFE3A3:0xBBC2CE;
            if(p==0){g.drawCenteredString(font,time<3?"Rolling…":String.valueOf(state.originRoll()),x1,below,color);
            g.drawCenteredString(font,time<3?"Rolling…":String.valueOf(state.classRoll()),x2,below,color);}
            if(p>0){
                int gap=10,margin=12,cardW=(width-margin*2-gap)/2,top=(int)(68+2*smallSize+6),cardH=height-54-top;
                int shift=(int)((1-p)*(width/2+cardW));
                drawSummary(g,originModel,margin-shift,top,cardW,cardH,originDetails);
                drawSummary(g,classModel,margin+cardW+gap+shift,top,cardW,cardH,classDetails);
            }
            g.drawCenteredString(font,"Roll "+state.rolls()+" / 2",width/2,51,0xB8B3A8);
        }
        if(!message.isEmpty())g.drawCenteredString(font,message,width/2,height-12,0xE5C78D);
        super.render(g,mouseX,mouseY,partial);
    }
    private void drawSummary(GuiGraphics g,OriginDetailViewModel model,int x,int y,int w,int h,Button details){
        if(model.origin()==null)return;
        g.enableScissor(8,70,width-8,height-50);
        g.fill(x,y,x+w,y+h,0xFFE8D6AE);g.fill(x,y,x+w,y+1,0xFFB29561);g.fill(x,y+h-1,x+w,y+h,0xFFB29561);
        var origin=model.origin();g.renderItem(origin.icon(),x+6,y+5);
        var names=font.split(origin.name(),w-32);if(!names.isEmpty())g.drawString(font,names.getFirst(),x+27,y+5,0xFF382B1C,false);
        g.drawString(font,"Impact: "+origin.impact().toString().toLowerCase(java.util.Locale.ROOT),x+27,y+16,0xFF73572F,false);
        var lines=font.split(origin.description(),w-24);int available=Math.max(1,(h-55)/10);
        for(int i=0;i<Math.min(available,lines.size());i++)g.drawString(font,lines.get(i),x+8,y+29+i*10,0xFF493721,false);
        if(lines.size()>available)g.drawString(font,"…",x+w-12,y+29+(available-1)*10,0xFF493721,false);
        details.setPosition(x+(w-100)/2,y+h-23);
        g.disableScissor();
    }
    private void drawChoice(GuiGraphics g,String id,int cx,int y,int maxWidth){
        var origin=OriginDataManager.INSTANCE.getOrigin(ResourceLocation.parse(id));if(origin==null)return;
        List<FormattedCharSequence> lines=font.split(origin.name(),maxWidth);
        for(int i=0;i<Math.min(lines.size(),2);i++)g.drawCenteredString(font,lines.get(i),cx,y+i*10,0xF1DFB9);
    }
}
