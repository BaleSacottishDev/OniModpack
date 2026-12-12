package dev.dragonfall.kingdoms.net;

import dev.dragonfall.kingdoms.DragonfallKingdoms;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/**
 * What a notice board shows, sent to the client that opened it. Tabs hold entries (one notice each); an entry has
 * text, a cost/reward column and up to two buttons that the client answers with {@link BoardAction}.
 */
public record BoardView(BlockPos pos, boolean hall, int color, Component title, Component header, List<Tab> tabs) implements CustomPacketPayload {
    public static final Type<BoardView> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(DragonfallKingdoms.MODID, "board_view"));

    public record Tab(String key, ItemStack icon, Component title, Component tag, List<Entry> entries) {}

    public record Entry(String key, Component title, Component tag, List<Component> lines, Component sideTitle,
                        List<ItemStack> sideItems, List<Component> sideLabels, Component primary, boolean primaryOn,
                        Component secondary, boolean secondaryOn) {}

    private static final StreamCodec<RegistryFriendlyByteBuf, Component> TEXT = ComponentSerialization.TRUSTED_STREAM_CODEC;

    private static void writeList(RegistryFriendlyByteBuf b, List<Component> l) {
        b.writeVarInt(l.size());
        for (Component c : l) TEXT.encode(b, c);
    }

    private static List<Component> readList(RegistryFriendlyByteBuf b) {
        int n = b.readVarInt();
        List<Component> l = new ArrayList<>(n);
        for (int i = 0; i < n; i++) l.add(TEXT.decode(b));
        return l;
    }

    public static final StreamCodec<RegistryFriendlyByteBuf, BoardView> CODEC = StreamCodec.of((b, v) -> {
        b.writeBlockPos(v.pos);
        b.writeBoolean(v.hall);
        b.writeInt(v.color);
        TEXT.encode(b, v.title);
        TEXT.encode(b, v.header);
        b.writeVarInt(v.tabs.size());
        for (Tab t : v.tabs) {
            b.writeUtf(t.key);
            ItemStack.OPTIONAL_STREAM_CODEC.encode(b, t.icon);
            TEXT.encode(b, t.title);
            TEXT.encode(b, t.tag);
            b.writeVarInt(t.entries.size());
            for (Entry e : t.entries) {
                b.writeUtf(e.key);
                TEXT.encode(b, e.title);
                TEXT.encode(b, e.tag);
                writeList(b, e.lines);
                TEXT.encode(b, e.sideTitle);
                b.writeVarInt(e.sideItems.size());
                for (ItemStack st : e.sideItems) ItemStack.OPTIONAL_STREAM_CODEC.encode(b, st);
                writeList(b, e.sideLabels);
                TEXT.encode(b, e.primary);
                b.writeBoolean(e.primaryOn);
                TEXT.encode(b, e.secondary);
                b.writeBoolean(e.secondaryOn);
            }
        }
    }, b -> {
        BlockPos pos = b.readBlockPos();
        boolean hall = b.readBoolean();
        int color = b.readInt();
        Component title = TEXT.decode(b), header = TEXT.decode(b);
        int nt = b.readVarInt();
        List<Tab> tabs = new ArrayList<>(nt);
        for (int i = 0; i < nt; i++) {
            String key = b.readUtf();
            ItemStack icon = ItemStack.OPTIONAL_STREAM_CODEC.decode(b);
            Component tt = TEXT.decode(b), tag = TEXT.decode(b);
            int ne = b.readVarInt();
            List<Entry> entries = new ArrayList<>(ne);
            for (int j = 0; j < ne; j++) {
                String ek = b.readUtf();
                Component et = TEXT.decode(b), etag = TEXT.decode(b);
                List<Component> lines = readList(b);
                Component side = TEXT.decode(b);
                int ni = b.readVarInt();
                List<ItemStack> items = new ArrayList<>(ni);
                for (int k = 0; k < ni; k++) items.add(ItemStack.OPTIONAL_STREAM_CODEC.decode(b));
                List<Component> labels = readList(b);
                Component pr = TEXT.decode(b);
                boolean prOn = b.readBoolean();
                Component se = TEXT.decode(b);
                boolean seOn = b.readBoolean();
                entries.add(new Entry(ek, et, etag, lines, side, items, labels, pr, prOn, se, seOn));
            }
            tabs.add(new Tab(key, icon, tt, tag, entries));
        }
        return new BoardView(pos, hall, color, title, header, tabs);
    });

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
