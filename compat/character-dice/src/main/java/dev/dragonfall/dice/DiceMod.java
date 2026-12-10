package dev.dragonfall.dice;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

@Mod(DiceMod.ID)
public final class DiceMod {
    public static final String ID = "dragonfall_dice";
    public DiceMod(IEventBus bus) { bus.addListener(this::register); }
    private void register(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar("1");
        registrar.playToServer(Request.TYPE, Request.CODEC, (p,c) -> c.enqueueWork(() -> DiceServer.handle(p,c)));
        registrar.playToClient(Reply.TYPE, Reply.CODEC, (p,c) -> c.enqueueWork(() -> DiceClient.receive(p)));
    }
    public record Request(int action) implements CustomPacketPayload {
        public static final Type<Request> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ID,"request"));
        public static final StreamCodec<FriendlyByteBuf,Request> CODEC = StreamCodec.of((b,p)->b.writeVarInt(p.action), b->new Request(b.readVarInt()));
        public Type<Request> type(){return TYPE;}
    }
    public record Reply(String mode,int rolls,String origin,String clazz,int originRoll,int classRoll,int originCount,int classCount,String message,long revealAt) implements CustomPacketPayload {
        public static final Type<Reply> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ID,"reply"));
        public static final StreamCodec<FriendlyByteBuf,Reply> CODEC = StreamCodec.of((b,p)->{
            b.writeUtf(p.mode);b.writeVarInt(p.rolls);b.writeUtf(p.origin);b.writeUtf(p.clazz);b.writeVarInt(p.originRoll);b.writeVarInt(p.classRoll);b.writeVarInt(p.originCount);b.writeVarInt(p.classCount);b.writeUtf(p.message);b.writeLong(p.revealAt);
        },b->new Reply(b.readUtf(32),b.readVarInt(),b.readUtf(256),b.readUtf(256),b.readVarInt(),b.readVarInt(),b.readVarInt(),b.readVarInt(),b.readUtf(512),b.readLong()));
        public Type<Reply> type(){return TYPE;}
    }
}
