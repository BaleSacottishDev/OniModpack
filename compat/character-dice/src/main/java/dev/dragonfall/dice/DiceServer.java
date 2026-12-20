package dev.dragonfall.dice;

import com.cyberday1.neoorigins.attachment.OriginAttachments;
import com.cyberday1.neoorigins.attachment.PlayerOriginData;
import com.cyberday1.neoorigins.api.origin.OriginLayer;
import com.cyberday1.neoorigins.config.ContentTogglesConfig;
import com.cyberday1.neoorigins.config.AdminConfig;
import com.cyberday1.neoorigins.data.LayerDataManager;
import com.cyberday1.neoorigins.data.OriginDataManager;
import com.cyberday1.neoorigins.network.NeoOriginsNetwork;
import com.cyberday1.neoorigins.network.payload.ChooseOriginPayload;
import dev.dragonfall.dice.mixin.ChoiceInvoker;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import java.util.*;

/**
 * First-join character choice with two separate dice: one for the race (Origin layer) and one for the Class.
 * Each layer is either rolled (race: 2 rolls, Class: 4 rolls) or chosen by hand in the Neo Origins picker, never both:
 * a layer that was rolled can no longer be chosen by hand, and a layer chosen by hand cannot be rolled.
 * The race is settled (rolled or chosen) before the Class, because the Class pool can depend on the race.
 */
public final class DiceServer {
    public static final ResourceLocation ORIGIN=ResourceLocation.parse("neoorigins:origin"), CLASS=ResourceLocation.parse("neoorigins:class");
    public static final int ORIGIN_ROLLS=2, CLASS_ROLLS=4;
    private static final long REVEAL_MS=6000;
    private static final String KEY="dragonfall_character_dice";
    private static final ThreadLocal<Boolean> COMMIT = ThreadLocal.withInitial(()->false);
    private static CompoundTag state(ServerPlayer p){var entity=p.getPersistentData();if(!entity.contains(net.minecraft.world.entity.player.Player.PERSISTED_NBT_TAG))entity.put(net.minecraft.world.entity.player.Player.PERSISTED_NBT_TAG,new CompoundTag());var root=entity.getCompound(net.minecraft.world.entity.player.Player.PERSISTED_NBT_TAG);if(!root.contains(KEY))root.put(KEY,new CompoundTag());return root.getCompound(KEY);}
    private static void save(ServerPlayer p){((dev.dragonfall.dice.mixin.PlayerSave)p.getServer().getPlayerList()).dragonfall$save(p);}
    private static boolean finished(ServerPlayer p,PlayerOriginData data){return data.isHadAllOrigins()||"done".equals(state(p).getString("mode"));}

    /** A layer that was rolled may only be committed by this mod, never chosen in the picker. */
    public static boolean blocksManualChoice(ServerPlayer p,ResourceLocation layer){
        if(COMMIT.get())return false;
        var data=p.getData(OriginAttachments.originData());if(finished(p,data))return false;
        var s=state(p);
        return ORIGIN.equals(layer)&&s.getInt("originRolls")>0||CLASS.equals(layer)&&s.getInt("classRolls")>0;
    }
    /** True while this mod itself is committing a rolled result through Neo Origins' handler. */
    public static boolean committing(){return COMMIT.get();}
    /** After a choice made in the picker during the first-join flow: back to the fate screen, or finish. */
    public static void afterManualChoice(ServerPlayer p){
        if(COMMIT.get())return;
        var data=p.getData(OriginAttachments.originData());var s=state(p);
        if("done".equals(s.getString("mode")))return;
        if(data.getOrigin(ORIGIN)!=null&&data.getOrigin(CLASS)!=null){s.putString("mode","done");save(p);return;}
        if(data.isHadAllOrigins())return;
        // A race chosen by hand with no Class roll: the picker was opened for both layers (action 3, v1.3.2) and is
        // turning to its Class page right now, so nothing is sent that would replace it with the fate screen.
        if(data.getOrigin(ORIGIN)!=null&&data.getOrigin(CLASS)==null&&s.getInt("classRolls")==0)return;
        send(p,data,s,"","");
    }
    private static List<ResourceLocation> pool(ResourceLocation layerId,Map<ResourceLocation,ResourceLocation> choices){
        OriginLayer layer=LayerDataManager.INSTANCE.getLayer(layerId);if(layer==null)return List.of();
        return layer.getAvailableOriginIds(choices).stream().filter(layer::isRandomCandidate).filter(id->!ContentTogglesConfig.isOriginDisabled(id)).filter(id->{var o=OriginDataManager.INSTANCE.getOrigin(id);return o!=null&&!o.unchoosable();}).toList();
    }
    /** The race the player has now: chosen by hand, else the last roll, else null. */
    private static ResourceLocation race(PlayerOriginData data,CompoundTag s){
        var chosen=data.getOrigin(ORIGIN);if(chosen!=null)return chosen;
        return rolled(s,"origin");
    }
    /** The id last rolled for "origin" or "class", or null when that die has no result. */
    private static ResourceLocation rolled(CompoundTag s,String key){
        String id=s.getString(key);return s.getInt(key+"Rolls")>0&&!id.isEmpty()?ResourceLocation.tryParse(id):null;
    }
    private static boolean rolling(CompoundTag s){long now=System.currentTimeMillis();return now<s.getLong("originRevealAt")||now<s.getLong("classRevealAt");}
    private static boolean commit(ResourceLocation layer,ResourceLocation id,PlayerOriginData data,IPayloadContext context){
        COMMIT.set(true);
        try{ChoiceInvoker.dragonfall$choose(new ChooseOriginPayload(layer,id),context);}finally{COMMIT.remove();}
        return id.equals(data.getOrigin(layer));
    }
    /** Commits the rolled race if it is not committed yet. Returns an error message, or "" when the race is set. */
    private static String commitRace(PlayerOriginData data,CompoundTag s,IPayloadContext context){
        if(data.getOrigin(ORIGIN)!=null)return "";
        var origin=rolled(s,"origin");
        if(origin==null)return "Roll or choose your race first.";
        if(!pool(ORIGIN,new HashMap<>(data.getOrigins())).contains(origin))return "Race availability changed. Ask an administrator to reset your selection.";
        return commit(ORIGIN,origin,data,context)?"":"The server refused this race. Ask an administrator.";
    }
    public static void handle(DiceMod.Request request,IPayloadContext context){
        if(!(context.player() instanceof ServerPlayer p))return;
        var data=p.getData(OriginAttachments.originData());var s=state(p);String message="";int action=request.action();
        // Finished characters must never be rerolled by this first-join feature.
        if(finished(p,data)){send(p,data,s,"existing","");return;}
        boolean unique=AdminConfig.isUniqueLayer(ORIGIN)||AdminConfig.isUniqueLayer(CLASS);
        if(action==1){
            if(data.getOrigin(ORIGIN)!=null)message="Your race is already chosen.";
            else if(s.getInt("originRolls")>=ORIGIN_ROLLS)message="All race rolls have been used.";
            else if(rolling(s))message="Wait for the dice to finish.";
            // Uniqueness requires reserving the choice; refuse rather than silently violate it.
            else if(unique)message="The dice require unique Origin/Class selection to be disabled by the server.";
            else{
                var choices=new HashMap<>(data.getOrigins());var origins=pool(ORIGIN,choices);
                if(origins.isEmpty())message="No available races.";
                else{
                    int oi=p.getRandom().nextInt(origins.size());var origin=origins.get(oi);
                    s.putInt("originRolls",s.getInt("originRolls")+1);s.putString("origin",origin.toString());s.putInt("originRoll",oi+1);s.putInt("originCount",origins.size());s.putLong("originRevealAt",System.currentTimeMillis()+REVEAL_MS);
                    // A Class rolled for the previous race stays only while the new race still allows it; otherwise that roll is handed back.
                    if(rolled(s,"class")!=null&&data.getOrigin(CLASS)==null){
                        choices.put(ORIGIN,origin);var clazz=rolled(s,"class");
                        if(clazz==null||!pool(CLASS,choices).contains(clazz)){s.putInt("classRolls",s.getInt("classRolls")-1);s.putString("class","");s.putInt("classRoll",0);message="Your Class does not fit the new race. Roll the Class die again (that roll was returned).";}
                    }
                    // Save the consumed chance immediately; disconnecting or restarting cannot reset it.
                    save(p);
                }
            }
        }else if(action==5){
            var race=race(data,s);
            if(data.getOrigin(CLASS)!=null)message="Your Class is already chosen.";
            else if(race==null)message="Roll or choose your race first.";
            else if(s.getInt("classRolls")>=CLASS_ROLLS)message="All Class rolls have been used.";
            else if(rolling(s))message="Wait for the dice to finish.";
            else if(unique)message="The dice require unique Origin/Class selection to be disabled by the server.";
            else{
                var choices=new HashMap<>(data.getOrigins());choices.put(ORIGIN,race);var classes=pool(CLASS,choices);
                if(classes.isEmpty())message="No available classes.";
                else{
                    int ci=p.getRandom().nextInt(classes.size());
                    s.putInt("classRolls",s.getInt("classRolls")+1);s.putString("class",classes.get(ci).toString());s.putInt("classRoll",ci+1);s.putInt("classCount",classes.size());s.putLong("classRevealAt",System.currentTimeMillis()+REVEAL_MS);
                    save(p);
                }
            }
        }else if(action==2){
            var clazz=rolled(s,"class");
            if(rolling(s))message="Wait for the reveal.";
            else if(race(data,s)==null)message="Roll or choose your race first.";
            else if(clazz==null)message="Roll the Class die, or choose your Class yourself.";
            else{
                message=commitRace(data,s,context);
                if(message.isEmpty()){
                    if(!pool(CLASS,new HashMap<>(data.getOrigins())).contains(clazz))message="Class availability changed. Ask an administrator to reset your selection.";
                    else if(!commit(CLASS,clazz,data,context))message="The server refused this Class. Ask an administrator.";
                }
                if(data.getOrigin(ORIGIN)!=null&&data.getOrigin(CLASS)!=null){s.putString("mode","done");save(p);send(p,data,s,"done",message);return;}
            }
        }else if(action==3){
            if(data.getOrigin(ORIGIN)!=null)message="Your race is already chosen.";
            else if(s.getInt("originRolls")>0)message="You rolled the race die, so the race can no longer be chosen by hand.";
            else if(rolling(s))message="Wait for the dice to finish.";
            else{
                // Race and Class in one picker (v1.3.2): Neo Origins turns the page from race to Class by itself.
                // A picker for the race alone closes after Confirm, and on closing Neo Origins makes a player who
                // has a race but no Class a Nitwit without asking. With a Class roll pending the picker stays on
                // the race only: the guard refuses that Nitwit and the fate screen returns for the rolled Class.
                send(p,data,s,"picker","");
                NeoOriginsNetwork.openSelectionScreen(p,false,false,s.getInt("classRolls")>0?List.of(ORIGIN):List.of(ORIGIN,CLASS));return;
            }
        }else if(action==6){
            if(data.getOrigin(CLASS)!=null)message="Your Class is already chosen.";
            else if(s.getInt("classRolls")>0)message="You rolled the Class die, so the Class can no longer be chosen by hand.";
            else if(rolling(s))message="Wait for the dice to finish.";
            else{
                // choosing the Class by hand locks in a rolled race first, so the picker offers the right Classes
                message=commitRace(data,s,context);
                if(message.isEmpty()){save(p);send(p,data,s,"picker","");NeoOriginsNetwork.openSelectionScreen(p,false,false,List.of(CLASS));return;}
            }
        }
        send(p,data,s,"",message);
    }
    private static void send(ServerPlayer p,PlayerOriginData data,CompoundTag s,String mode,String message){
        var origin=data.getOrigin(ORIGIN);var clazz=data.getOrigin(CLASS);
        PacketDistributor.sendToPlayer(p,new DiceMod.Reply(mode,s.getInt("originRolls"),s.getInt("classRolls"),
            origin!=null?origin.toString():s.getString("origin"),clazz!=null?clazz.toString():s.getString("class"),
            s.getInt("originRoll"),s.getInt("classRoll"),s.getInt("originCount"),s.getInt("classCount"),origin!=null,clazz!=null,message,s.getLong("originRevealAt"),s.getLong("classRevealAt")));
    }
}
