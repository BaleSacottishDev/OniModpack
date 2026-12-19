package dev.dragonfall.kingdoms.net;

import dev.dragonfall.kingdoms.DragonfallKingdoms;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** From the army screen (kingdoms.36): an operation with up to two text arguments and a list of soldiers. */
public record MilitaryAction(String op, String a, String b, List<UUID> ids) implements CustomPacketPayload {
    public static final Type<MilitaryAction> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(DragonfallKingdoms.MODID, "military_action"));
    public static final int MAX_IDS = 2048;
    public static final StreamCodec<FriendlyByteBuf, MilitaryAction> CODEC = StreamCodec.of((buf, x) -> {
        buf.writeUtf(x.op, 32);
        buf.writeUtf(x.a, 256);
        buf.writeUtf(x.b, 256);
        int n = Math.min(x.ids.size(), MAX_IDS);
        buf.writeVarInt(n);
        for (int i = 0; i < n; i++) buf.writeUUID(x.ids.get(i));
    }, buf -> {
        String op = buf.readUtf(32), a = buf.readUtf(256), b = buf.readUtf(256);
        int n = Math.min(buf.readVarInt(), MAX_IDS);
        List<UUID> ids = new ArrayList<>(n);
        for (int i = 0; i < n; i++) ids.add(buf.readUUID());
        return new MilitaryAction(op, a, b, ids);
    });

    public static MilitaryAction of(String op, String a, String b) {
        return new MilitaryAction(op, a, b, List.of());
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
