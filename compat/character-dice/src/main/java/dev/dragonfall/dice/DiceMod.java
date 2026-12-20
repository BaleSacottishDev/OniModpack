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
        var registrar = event.registrar("3");
        registrar.playToServer(Request.TYPE, Request.CODEC, (p,c) -> c.enqueueWork(() -> DiceServer.handle(p,c)));
        registrar.playToClient(Reply.TYPE, Reply.CODEC, (p,c) -> c.enqueueWork(() -> DiceClient.receive(p)));
    }
    /** action: 0 state, 1 roll the race die, 2 accept, 3 choose the race by hand, 4 state (back from the picker), 5 roll the Class die, 6 choose the Class by hand. */
    public record Request(int action) implements CustomPacketPayload {
        public static final Type<Request> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ID,"request"));
        public static final StreamCodec<FriendlyByteBuf,Request> CODEC = StreamCodec.of((b,p)->b.writeVarInt(p.action), b->new Request(b.readVarInt()));
        public Type<Request> type(){return TYPE;}
    }
    /** State of the fate screen. mode: "" (choosing), "picker" (Neo Origins picker for one layer follows), "done", "existing". */
    public record Reply(String mode,int originRolls,int classRolls,String origin,String clazz,int originRoll,int classRoll,int originCount,int classCount,
                        boolean originChosen,boolean classChosen,String message,long originRevealAt,long classRevealAt) implements CustomPacketPayload {
        public static final Type<Reply> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ID,"reply"));
        public static final StreamCodec<FriendlyByteBuf,Reply> CODEC = StreamCodec.of((b,p)->{
            b.writeUtf(p.mode);b.writeVarInt(p.originRolls);b.writeVarInt(p.classRolls);b.writeUtf(p.origin);b.writeUtf(p.clazz);b.writeVarInt(p.originRoll);b.writeVarInt(p.classRoll);
            b.writeVarInt(p.originCount);b.writeVarInt(p.classCount);b.writeBoolean(p.originChosen);b.writeBoolean(p.classChosen);b.writeUtf(p.message);b.writeLong(p.originRevealAt);b.writeLong(p.classRevealAt);
        },b->new Reply(b.readUtf(32),b.readVarInt(),b.readVarInt(),b.readUtf(256),b.readUtf(256),b.readVarInt(),b.readVarInt(),b.readVarInt(),b.readVarInt(),b.readBoolean(),b.readBoolean(),b.readUtf(512),b.readLong(),b.readLong()));
        public Type<Reply> type(){return TYPE;}
    }
}
