package dev.dragonfall.kingdoms.net;

import dev.dragonfall.kingdoms.DragonfallKingdoms;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;

/** The management screen: every town the player's family rules or owns, each with its own board view. Sent only when opened or after a button. */
public record ManageView(Component title, List<Town> towns) implements CustomPacketPayload {
    public static final Type<ManageView> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(DragonfallKingdoms.MODID, "manage_view"));

    public record Town(String key, Component name, Component tag, BoardView view) {}

    private static final StreamCodec<RegistryFriendlyByteBuf, Component> TEXT = ComponentSerialization.TRUSTED_STREAM_CODEC;

    public static final StreamCodec<RegistryFriendlyByteBuf, ManageView> CODEC = StreamCodec.of((b, v) -> {
        TEXT.encode(b, v.title);
        b.writeVarInt(v.towns.size());
        for (Town t : v.towns) {
            b.writeUtf(t.key);
            TEXT.encode(b, t.name);
            TEXT.encode(b, t.tag);
            BoardView.CODEC.encode(b, t.view);
        }
    }, b -> {
        Component title = TEXT.decode(b);
        int n = b.readVarInt();
        List<Town> towns = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            String key = b.readUtf();
            Component name = TEXT.decode(b), tag = TEXT.decode(b);
            towns.add(new Town(key, name, tag, BoardView.CODEC.decode(b)));
        }
        return new ManageView(title, towns);
    });

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
