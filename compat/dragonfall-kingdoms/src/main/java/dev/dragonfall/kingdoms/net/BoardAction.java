package dev.dragonfall.kingdoms.net;

import dev.dragonfall.kingdoms.DragonfallKingdoms;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** A button pressed on a notice board screen: tab + entry key, button 0 = primary, 1 = secondary. */
public record BoardAction(BlockPos pos, String tab, String entry, int button) implements CustomPacketPayload {
    public static final Type<BoardAction> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(DragonfallKingdoms.MODID, "board_action"));
    public static final StreamCodec<FriendlyByteBuf, BoardAction> CODEC = StreamCodec.of((b, a) -> {
        b.writeBlockPos(a.pos);
        b.writeUtf(a.tab, 64);
        b.writeUtf(a.entry, 64);
        b.writeVarInt(a.button);
    }, b -> new BoardAction(b.readBlockPos(), b.readUtf(64), b.readUtf(64), b.readVarInt()));

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
