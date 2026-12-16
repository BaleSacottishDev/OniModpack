package dev.dragonfall.kingdoms.net;

import dev.dragonfall.kingdoms.DragonfallKingdoms;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * The army screen (kingdoms.36): the family's uniform templates, its Recruits groups, its loaded soldiers, what the
 * depots of its towns hold for each uniform slot, and the result of the last order.
 */
public record MilitaryView(Component title, List<Uniform> uniforms, List<Group> groups, List<Soldier> soldiers,
                           List<List<ItemStack>> candidates, List<List<Integer>> stock, List<Component> report) implements CustomPacketPayload {
    public static final Type<MilitaryView> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(DragonfallKingdoms.MODID, "military_view"));
    public static final UUID NONE = new UUID(0, 0);
    public static final int SLOTS = 7;

    public record Uniform(String id, String name, List<ItemStack> items) {}

    /** items: the group's uniform (7 slots, empty = keep own); shortMask: slots the depots ran short of at the last issue. */
    public record Group(UUID id, String name, String owner, int members, int loaded, String uniform, Component station, List<ItemStack> items, int shortMask) {}

    public record Soldier(UUID id, Component name, String type, UUID group, Component station, float hp, float maxHp, ItemStack main) {}

    private static final StreamCodec<RegistryFriendlyByteBuf, Component> TEXT = ComponentSerialization.TRUSTED_STREAM_CODEC;
    private static final StreamCodec<RegistryFriendlyByteBuf, ItemStack> ITEM = ItemStack.OPTIONAL_STREAM_CODEC;

    private static void items(RegistryFriendlyByteBuf b, List<ItemStack> l) {
        b.writeVarInt(l.size());
        for (ItemStack s : l) ITEM.encode(b, s);
    }

    private static List<ItemStack> items(RegistryFriendlyByteBuf b) {
        int n = b.readVarInt();
        List<ItemStack> l = new ArrayList<>(n);
        for (int i = 0; i < n; i++) l.add(ITEM.decode(b));
        return l;
    }

    public static final StreamCodec<RegistryFriendlyByteBuf, MilitaryView> CODEC = StreamCodec.of((b, v) -> {
        TEXT.encode(b, v.title);
        b.writeVarInt(v.uniforms.size());
        for (Uniform u : v.uniforms) {
            b.writeUtf(u.id);
            b.writeUtf(u.name);
            items(b, u.items);
        }
        b.writeVarInt(v.groups.size());
        for (Group g : v.groups) {
            UUIDUtil.STREAM_CODEC.encode(b, g.id);
            b.writeUtf(g.name);
            b.writeUtf(g.owner);
            b.writeVarInt(g.members);
            b.writeVarInt(g.loaded);
            b.writeUtf(g.uniform);
            TEXT.encode(b, g.station);
            items(b, g.items);
            b.writeVarInt(g.shortMask);
        }
        b.writeVarInt(v.soldiers.size());
        for (Soldier s : v.soldiers) {
            UUIDUtil.STREAM_CODEC.encode(b, s.id);
            TEXT.encode(b, s.name);
            b.writeUtf(s.type);
            UUIDUtil.STREAM_CODEC.encode(b, s.group);
            TEXT.encode(b, s.station);
            b.writeFloat(s.hp);
            b.writeFloat(s.maxHp);
            ITEM.encode(b, s.main);
        }
        b.writeVarInt(v.candidates.size());
        for (List<ItemStack> l : v.candidates) items(b, l);
        b.writeVarInt(v.stock.size());
        for (List<Integer> l : v.stock) {
            b.writeVarInt(l.size());
            for (int n : l) b.writeVarInt(n);
        }
        b.writeVarInt(v.report.size());
        for (Component c : v.report) TEXT.encode(b, c);
    }, b -> {
        Component title = TEXT.decode(b);
        int nu = b.readVarInt();
        List<Uniform> us = new ArrayList<>(nu);
        for (int i = 0; i < nu; i++) us.add(new Uniform(b.readUtf(), b.readUtf(), items(b)));
        int ng = b.readVarInt();
        List<Group> gs = new ArrayList<>(ng);
        for (int i = 0; i < ng; i++)
            gs.add(new Group(UUIDUtil.STREAM_CODEC.decode(b), b.readUtf(), b.readUtf(), b.readVarInt(), b.readVarInt(), b.readUtf(), TEXT.decode(b), items(b), b.readVarInt()));
        int ns = b.readVarInt();
        List<Soldier> ss = new ArrayList<>(ns);
        for (int i = 0; i < ns; i++)
            ss.add(new Soldier(UUIDUtil.STREAM_CODEC.decode(b), TEXT.decode(b), b.readUtf(), UUIDUtil.STREAM_CODEC.decode(b), TEXT.decode(b), b.readFloat(), b.readFloat(), ITEM.decode(b)));
        int nc = b.readVarInt();
        List<List<ItemStack>> cs = new ArrayList<>(nc);
        for (int i = 0; i < nc; i++) cs.add(items(b));
        int nst = b.readVarInt();
        List<List<Integer>> stock = new ArrayList<>(nst);
        for (int i = 0; i < nst; i++) {
            int k = b.readVarInt();
            List<Integer> l = new ArrayList<>(k);
            for (int j = 0; j < k; j++) l.add(b.readVarInt());
            stock.add(l);
        }
        int nr = b.readVarInt();
        List<Component> rep = new ArrayList<>(nr);
        for (int i = 0; i < nr; i++) rep.add(TEXT.decode(b));
        return new MilitaryView(title, us, gs, ss, cs, stock, rep);
    });

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
