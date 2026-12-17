package dev.dragonfall.kingdoms.net;

import dev.dragonfall.kingdoms.DragonfallKingdoms;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** From the management screen: open it (town empty), or a button on one town's tab/entry. */
public record ManageAction(String town, String tab, String entry, int button) implements CustomPacketPayload {
    public static final Type<ManageAction> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(DragonfallKingdoms.MODID, "manage_action"));
    public static final StreamCodec<FriendlyByteBuf, ManageAction> CODEC = StreamCodec.of((b, a) -> {
        b.writeUtf(a.town, 128);
        b.writeUtf(a.tab, 64);
        b.writeUtf(a.entry, 64);
        b.writeVarInt(a.button);
    }, b -> new ManageAction(b.readUtf(128), b.readUtf(64), b.readUtf(64), b.readVarInt()));

    public static ManageAction open() {
        return new ManageAction("", "", "", -1);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
