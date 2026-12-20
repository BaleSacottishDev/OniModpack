package dev.dragonfall.dice;

import com.cyberday1.neoorigins.screen.detail.OriginDetailPanel;
import com.cyberday1.neoorigins.screen.model.OriginDetailViewModel;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;

/**
 * First-join screen with two dice side by side: the race die (2 rolls) and the Class die (4 rolls).
 * Each side can also be chosen by hand in the Neo Origins picker, as long as its die was never rolled.
 */
public final class FateScreen extends Screen {
    private static final double REVEAL=6, SETTLED=6.8;
    /** One side of the screen: the race or the Class. */
    private final class Slot {
        final boolean clazz;final String title;final int maxRolls;
        Button roll,choose,details;
        OriginDetailViewModel model=OriginDetailViewModel.EMPTY;
        String shownId="";int shownRolls=0;long animationStart=0;boolean confirm=false;
        Slot(boolean clazz){this.clazz=clazz;title=clazz?"Class":"Race";maxRolls=clazz?DiceServer.CLASS_ROLLS:DiceServer.ORIGIN_ROLLS;}
        int rolls(){return state==null?0:clazz?state.classRolls():state.originRolls();}
        String id(){return state==null?"":clazz?state.clazz():state.origin();}
        boolean chosen(){return state!=null&&(clazz?state.classChosen():state.originChosen());}
        int value(){return clazz?state.classRoll():state.originRoll();}
        int count(){return clazz?state.classCount():state.originCount();}
        long revealAt(){return clazz?state.classRevealAt():state.originRevealAt();}
        /** A die result is on the table (not a hand-made choice). */
        boolean rolled(){return !chosen()&&rolls()>0&&!id().isEmpty();}
        boolean decided(){return chosen()||rolled();}
        double seconds(){return animationStart==0?99:(System.nanoTime()-animationStart)/1_000_000_000d;}
        boolean settled(){return seconds()>=SETTLED;}
        boolean revealed(){return chosen()||rolled()&&seconds()>=REVEAL;}
    }
    private final Slot race=new Slot(false),clazz=new Slot(true);
    private DiceMod.Reply state;
    private Button accept,backToResults;
    private OriginDetailPanel detailPanel;
    private boolean waiting=true;
    private String message="Connecting to fate…";
    private SimpleSoundInstance sound;
    public FateScreen(){super(Component.literal("Choose Your Fate"));}
    @Override protected void init(){
        for(Slot s:new Slot[]{race,clazz}){
            s.roll=addRenderableWidget(Button.builder(Component.literal("Roll"),b->pressRoll(s)).bounds(0,0,90,20).build());
            s.choose=addRenderableWidget(Button.builder(Component.literal("Choose myself"),b->pressChoose(s)).bounds(0,0,90,20).build());
            s.details=addRenderableWidget(Button.builder(Component.literal("View Details"),b->openDetails(s)).bounds(0,0,100,20).build());
        }
        accept=addRenderableWidget(Button.builder(Component.literal("Accept Fate"),b->{waiting=true;DiceClient.request(2);}).bounds(width/2-80,height-28,160,20).build());
        backToResults=addRenderableWidget(Button.builder(Component.literal("Back to Results"),b->{detailPanel=null;updateButtons();}).bounds(width/2-80,height-38,160,20).build());
        if(detailPanel!=null)detailPanel.setBounds(12,18,width-24,height-72);
        layout();updateButtons();
        if(state==null)DiceClient.request(0);
    }
    private int margin(){return 12;}
    private int columnWidth(){return (width-margin()*2-10)/2;}
    private int columnX(Slot s){return s.clazz?margin()+columnWidth()+10:margin();}
    private void layout(){
        int w=columnWidth(),bw=Math.min(120,(w-6)/2),y=height-54;
        for(Slot s:new Slot[]{race,clazz}){
            int cx=columnX(s)+w/2;
            s.roll.setWidth(bw);s.choose.setWidth(bw);
            s.roll.setPosition(cx-bw-3,y);s.choose.setPosition(cx+3,y);
        }
    }
    private void pressRoll(Slot s){
        // a roll that replaces a result on the table needs a second click
        if(s.rolled()&&!s.confirm){clearConfirm();s.confirm=true;message="This roll replaces your current "+s.title.toLowerCase(java.util.Locale.ROOT)+". Click again to confirm.";updateButtons();return;}
        clearConfirm();waiting=true;message="";DiceClient.request(s.clazz?5:1);
    }
    private void pressChoose(Slot s){
        // choosing the Class by hand locks in a rolled race first
        if(s.clazz&&race.rolled()&&!s.confirm){clearConfirm();s.confirm=true;message="This locks in your rolled race. Click again to confirm.";updateButtons();return;}
        clearConfirm();waiting=true;message="";DiceClient.request(s.clazz?6:3);
    }
    private void clearConfirm(){race.confirm=clazz.confirm=false;}
    void receive(DiceMod.Reply reply){
        state=reply;waiting=false;message=reply.message();clearConfirm();
        for(Slot s:new Slot[]{race,clazz}){
            String id=s.id();
            if(!id.equals(s.shownId)){
                s.shownId=id;
                var parsed=id.isEmpty()?null:ResourceLocation.tryParse(id);
                s.model=parsed==null?OriginDetailViewModel.EMPTY:OriginDetailViewModel.compute(parsed,s.clazz);
            }
            if(s.rolls()>s.shownRolls&&s.rolled()){
                // A reconnect displays the saved roll; it never consumes another chance.
                long remaining=Math.max(0,Math.min(6000,s.revealAt()-System.currentTimeMillis()));
                s.animationStart=System.nanoTime()-(6000-remaining)*1_000_000L;
                if(remaining>5500&&minecraft!=null){
                    if(sound!=null)minecraft.getSoundManager().stop(sound);
                    sound=SimpleSoundInstance.forUI(SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(DiceMod.ID,"roll")),1,1);
                    minecraft.getSoundManager().play(sound);
                }
            }
            s.shownRolls=s.rolls();
        }
        updateButtons();
    }
    private boolean busy(){return waiting||race.rolled()&&!race.settled()||clazz.rolled()&&!clazz.settled();}
    private void updateButtons(){
        if(accept==null)return;
        boolean details=detailPanel!=null,idle=!busy()&&state!=null;
        for(Slot s:new Slot[]{race,clazz}){
            int left=s.maxRolls-s.rolls();
            // the Class waits for the race: its pool can depend on it
            boolean open=!s.chosen()&&(!s.clazz||race.decided());
            s.roll.visible=!details&&!s.chosen();
            s.roll.active=idle&&open&&left>0;
            s.roll.setMessage(Component.literal(s.confirm&&s.rolled()?"Confirm roll":left<=0?"No rolls left":(s.rolls()>0?"Roll again":"Roll")+" ("+left+" left)"));
            // a die that was rolled can no longer be swapped for a hand-made choice
            s.choose.visible=!details&&!s.chosen()&&s.rolls()==0;
            s.choose.active=idle&&open;
            s.choose.setMessage(Component.literal(s.confirm&&!s.rolled()?"Confirm":"Choose myself"));
            s.details.visible=!details&&s.revealed()&&s.model.origin()!=null;
            s.details.active=!waiting;
        }
        accept.visible=!details;
        accept.active=idle&&race.decided()&&clazz.rolled();
        backToResults.visible=details;
    }
    @Override public void tick(){updateButtons();}
    private void openDetails(Slot s){detailPanel=new OriginDetailPanel(font);detailPanel.setBounds(12,18,width-24,height-72);detailPanel.setOrigin(s.model);updateButtons();setFocused(backToResults);}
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
        g.fill(left,14,right,15,0xFF9E855A);g.fill(left,height-60,right,height-59,0xFF796446);
        g.drawCenteredString(font,"ONITENSEI EMPIRES",width/2,20,0xB6A584);
        g.drawCenteredString(font,"Choose Your Fate",width/2,32,0xF1DFB9);
        drawSlot(g,race);drawSlot(g,clazz);
        if(!message.isEmpty())g.drawCenteredString(font,message,width/2,height-70,0xE5C78D);
        super.render(g,mouseX,mouseY,partial);
    }
    private void drawSlot(GuiGraphics g,Slot s){
        int w=columnWidth(),x=columnX(s),cx=x+w/2,top=46,bottom=height-74;
        String label=s.title;
        if(s.chosen())label+=" · chosen by you";
        else if(s.rolled())label+=" · D"+s.count()+" · roll "+s.rolls()+" / "+s.maxRolls;
        else label+=" · "+s.maxRolls+" rolls";
        g.drawCenteredString(font,label,cx,top,0xE4D7BC);
        s.details.setPosition(-200,-200);
        if(s.chosen()){drawSummary(g,s,x,top+14,w,bottom-top-14);return;}
        if(!s.rolled()){
            // nothing rolled yet: an idle die and a hint
            float size=Math.min(30,Math.max(16,(bottom-top-50)*.3f));int cy=(top+bottom)/2-10;
            DiceMesh.of(20).draw(g,font,cx,cy,size,0,0,20,false,false);
            String hint=s.clazz&&!race.decided()?"Settle your race first":s.rolls()>0?"Roll again":"Roll the die, or choose yourself";
            g.drawCenteredString(font,hint,cx,(int)(cy+size+14),0xB8B3A8);
            return;
        }
        double time=s.seconds();boolean highlight=time>=REVEAL;
        // the die shrinks to the top of its column while the summary card comes in
        double p=Math.max(0,Math.min(1,(time-REVEAL)/(SETTLED-REVEAL)));p=p*p*(3-2*p);
        float big=Math.min(48,Math.max(18,(bottom-top-40)*.36f)),small=Math.max(14,Math.min(22,(bottom-top)*.1f));
        float size=(float)(big+(small-big)*p);
        int cyBig=(top+bottom)/2,cySmall=(int)(top+16+small);
        int cy=(int)(cyBig+(cySmall-cyBig)*p);
        DiceMesh.of(s.count()).draw(g,font,cx,cy,size,time,s.value(),s.count(),true,highlight);
        if(p==0)g.drawCenteredString(font,time<3?"Rolling…":String.valueOf(s.value()),cx,(int)(cy+size+12),highlight?0xFFE3A3:0xBBC2CE);
        if(p>0){
            int cardTop=(int)(top+20+2*small+8),cardH=bottom-cardTop;
            int shift=(int)((1-p)*(w+margin()+10))*(s.clazz?1:-1);
            drawSummary(g,s,x+shift,cardTop,w,cardH);
        }
    }
    private void drawSummary(GuiGraphics g,Slot s,int x,int y,int w,int h){
        var model=s.model;if(model.origin()==null||h<30)return;
        g.enableScissor(8,44,width-8,height-62);
        g.fill(x,y,x+w,y+h,0xFFE8D6AE);g.fill(x,y,x+w,y+1,0xFFB29561);g.fill(x,y+h-1,x+w,y+h,0xFFB29561);
        var origin=model.origin();g.renderItem(origin.icon(),x+6,y+5);
        var names=font.split(origin.name(),w-32);if(!names.isEmpty())g.drawString(font,names.getFirst(),x+27,y+5,0xFF382B1C,false);
        g.drawString(font,"Impact: "+origin.impact().toString().toLowerCase(java.util.Locale.ROOT),x+27,y+16,0xFF73572F,false);
        var lines=font.split(origin.description(),w-24);int available=Math.max(1,(h-55)/10);
        for(int i=0;i<Math.min(available,lines.size());i++)g.drawString(font,lines.get(i),x+8,y+29+i*10,0xFF493721,false);
        if(lines.size()>available)g.drawString(font,"…",x+w-12,y+29+(available-1)*10,0xFF493721,false);
        s.details.setPosition(x+(w-100)/2,y+h-23);
        g.disableScissor();
    }
}
