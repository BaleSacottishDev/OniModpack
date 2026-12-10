package dev.dragonfall.dice;

import com.cyberday1.neoorigins.attachment.OriginAttachments;
import com.cyberday1.neoorigins.api.origin.OriginLayer;
import com.cyberday1.neoorigins.config.ContentTogglesConfig;
import com.cyberday1.neoorigins.config.AdminConfig;
import com.cyberday1.neoorigins.data.LayerDataManager;
import com.cyberday1.neoorigins.data.OriginDataManager;
import com.cyberday1.neoorigins.network.payload.ChooseOriginPayload;
import dev.dragonfall.dice.mixin.ChoiceInvoker;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import java.util.*;

public final class DiceServer {
    public static final ResourceLocation ORIGIN=ResourceLocation.parse("neoorigins:origin"), CLASS=ResourceLocation.parse("neoorigins:class");
    private static final String KEY="dragonfall_character_dice";
    private static final ThreadLocal<Boolean> COMMIT = ThreadLocal.withInitial(()->false);
    private static CompoundTag state(ServerPlayer p){var entity=p.getPersistentData();if(!entity.contains(net.minecraft.world.entity.player.Player.PERSISTED_NBT_TAG))entity.put(net.minecraft.world.entity.player.Player.PERSISTED_NBT_TAG,new CompoundTag());var root=entity.getCompound(net.minecraft.world.entity.player.Player.PERSISTED_NBT_TAG);if(!root.contains(KEY))root.put(KEY,new CompoundTag());return root.getCompound(KEY);}
    public static boolean blocksManualChoice(ServerPlayer p){return !COMMIT.get()&&"random".equals(state(p).getString("mode"));}
    private static List<ResourceLocation> pool(ServerPlayer p,ResourceLocation layerId,Map<ResourceLocation,ResourceLocation> choices,int cap){
        OriginLayer layer=LayerDataManager.INSTANCE.getLayer(layerId);if(layer==null)return List.of();
        return layer.getAvailableOriginIds(choices).stream().filter(layer::isRandomCandidate).filter(id->!ContentTogglesConfig.isOriginDisabled(id)).filter(id->{var o=OriginDataManager.INSTANCE.getOrigin(id);return o!=null&&!o.unchoosable();}).limit(cap).toList();
    }
    public static void handle(DiceMod.Request request,IPayloadContext context){
        if(!(context.player() instanceof ServerPlayer p))return;
        var data=p.getData(OriginAttachments.originData());var s=state(p);String message="";
        // Completed or partially selected characters must never be rerolled by this first-join feature.
        if(data.isHadAllOrigins()||data.getOrigin(ORIGIN)!=null||data.getOrigin(CLASS)!=null){send(p,s,"existing","");return;}
        // Browsing Normal is reversible until an Origin is actually confirmed.
        if(request.action()==4){
            if(s.getInt("rolls")==0){s.putString("mode","");send(p,s,"","");}
            else send(p,s,"random","");
            return;
        }
        if(request.action()==3){if(!s.getString("mode").equals("random")){s.putString("mode","normal");send(p,s,"normal","");}else send(p,s,"random","Your random choice is already committed.");return;}
        if(request.action()==1){
            if(s.getString("mode").equals("normal")){send(p,s,"normal","");return;}
            if(s.getInt("rolls")>=2){send(p,s,"random","Both rolls have been used.");return;}
            if(System.currentTimeMillis()<s.getLong("revealAt")){send(p,s,"random","Wait for the dice to finish.");return;}
            // Uniqueness requires reserving both choices; refuse rather than silently violate it.
            if(AdminConfig.isUniqueLayer(ORIGIN)||AdminConfig.isUniqueLayer(CLASS)){send(p,s,s.getString("mode"),"Random mode requires unique Origin/Class selection to be disabled by the server.");return;}
            var choices=new HashMap<>(data.getOrigins());var origins=pool(p,ORIGIN,choices,54);
            if(origins.isEmpty()){send(p,s,"","No available origins.");return;}
            int oi=p.getRandom().nextInt(origins.size());var origin=origins.get(oi);choices.put(ORIGIN,origin);
            var classes=pool(p,CLASS,choices,20);if(classes.isEmpty()){send(p,s,"","No available classes.");return;}
            int ci=p.getRandom().nextInt(classes.size());
            s.putString("mode","random");s.putInt("rolls",s.getInt("rolls")+1);s.putString("origin",origin.toString());s.putString("class",classes.get(ci).toString());s.putInt("originRoll",oi+1);s.putInt("classRoll",ci+1);s.putInt("originCount",origins.size());s.putInt("classCount",classes.size());s.putLong("revealAt",System.currentTimeMillis()+6000);
            // Save the consumed chance immediately; disconnecting or restarting cannot reset it.
            ((dev.dragonfall.dice.mixin.PlayerSave)p.getServer().getPlayerList()).dragonfall$save(p);
        }else if(request.action()==2&&s.getString("mode").equals("random")&&s.getInt("rolls")>0){
            if(System.currentTimeMillis()<s.getLong("revealAt")){send(p,s,"random","Wait for the reveal.");return;}
            var origin=ResourceLocation.tryParse(s.getString("origin"));var clazz=ResourceLocation.tryParse(s.getString("class"));
            var choices=new HashMap<>(data.getOrigins());
            if(origin==null||!pool(p,ORIGIN,choices,54).contains(origin)){send(p,s,"random","Origin availability changed. Ask an administrator to reset your selection.");return;}
            choices.put(ORIGIN,origin);
            if(clazz==null||!pool(p,CLASS,choices,20).contains(clazz)){send(p,s,"random","Class availability changed. Ask an administrator to reset your selection.");return;}
            COMMIT.set(true);
            try{ChoiceInvoker.dragonfall$choose(new ChooseOriginPayload(ORIGIN,origin),context);ChoiceInvoker.dragonfall$choose(new ChooseOriginPayload(CLASS,clazz),context);}finally{COMMIT.remove();}
            if(data.getOrigin(ORIGIN)!=null&&data.getOrigin(CLASS)!=null){s.putString("mode","done");((dev.dragonfall.dice.mixin.PlayerSave)p.getServer().getPlayerList()).dragonfall$save(p);}
        }
        send(p,s,s.getString("mode"),message);
    }
    private static void send(ServerPlayer p,CompoundTag s,String mode,String message){PacketDistributor.sendToPlayer(p,new DiceMod.Reply(mode,s.getInt("rolls"),s.getString("origin"),s.getString("class"),s.getInt("originRoll"),s.getInt("classRoll"),s.getInt("originCount"),s.getInt("classCount"),message,s.getLong("revealAt")));}
}
