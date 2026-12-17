package dev.dragonfall.kingdoms;

import dev.dragonfall.kingdoms.compat.Compat;
import dev.dragonfall.kingdoms.net.BoardView;
import dev.dragonfall.kingdoms.net.ManageAction;
import dev.dragonfall.kingdoms.net.ManageView;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * The management screen (key \ or the FTB Quests link): every kingdom the player's family rules, with the same tabs
 * as its town hall board but usable from anywhere, plus the family members' MineColonies colonies (read only).
 * Built and sent only when the screen opens or a button is pressed.
 */
public final class Manage {
    private static final int COLONY_COLOR = 0x3C8DBC;

    private static MutableComponent t(String key, Object... args) {
        return Component.translatable("manage.dragonfall_kingdoms." + key, args);
    }

    /** Opens (or refreshes) the screen for a player. */
    public static void open(ServerPlayer p) {
        if (!p.connection.hasChannel(ManageView.TYPE)) {
            p.sendSystemMessage(t("needs_client").withStyle(ChatFormatting.RED));
            return;
        }
        KingdomsData data = KingdomsData.get(p.server);
        UUID fam = Family.id(data, p);
        List<ManageView.Town> towns = new ArrayList<>();
        for (KingdomDef def : Diplomacy.placed(data)) {
            KingdomsData.State s = data.state(def.id());
            if (!fam.equals(s.ruler)) continue;
            try {
                BoardView v = Boards.build(p, def, hallPos(s), true).view();
                towns.add(new ManageView.Town("k:" + def.id(), def.name(), t("tag_kingdom"),
                        new BoardView(v.pos(), true, v.color(), t("title_kingdom", def.name()), v.header(), v.tabs())));
            } catch (Exception ex) {
                DragonfallKingdoms.LOG.error("[Dragonfall] kingdoms: management view of {} failed: {}", def.id(), ex.toString());
            }
        }
        for (ServerLevel level : p.server.getAllLevels()) {
            for (Compat.ColonyInfo c : Compat.colonyInfos(level)) {
                if (c.owner() == null || !fam.equals(Family.id(data, c.owner()))) continue;
                towns.add(colony(p, data, c));
            }
        }
        if (towns.isEmpty()) towns.add(none());
        PacketDistributor.sendToPlayer(p, new ManageView(t("title", Family.label(p.server, data, fam)), towns));
    }

    /** A button on a kingdom's tab: checked again (the family must still rule it), run, then the screen is resent. */
    public static void act(ServerPlayer p, ManageAction a) {
        if (a.town().isEmpty()) {
            open(p);
            return;
        }
        if (a.town().startsWith("k:")) {
            KingdomDef def = KingdomDefs.get(a.town().substring(2));
            KingdomsData data = KingdomsData.get(p.server);
            if (def != null && Family.id(data, p).equals(data.state(def.id()).ruler)) {
                Map<String, Runnable> actions = Boards.build(p, def, hallPos(data.state(def.id())), true).actions();
                Runnable r = actions.get(a.tab() + "/" + a.entry() + "/" + a.button());
                if (r != null) {
                    try {
                        r.run();
                    } catch (Exception ex) {
                        DragonfallKingdoms.LOG.error("[Dragonfall] kingdoms: management action failed: {}", ex.toString());
                    }
                }
            }
        }
        open(p);
    }

    private static BlockPos hallPos(KingdomsData.State s) {
        for (var e : s.boards.entrySet()) if (e.getValue()) return e.getKey();
        return s.center;
    }

    private static ManageView.Town colony(ServerPlayer p, KingdomsData data, Compat.ColonyInfo c) {
        String key = c.dim().location() + "#" + c.id();
        long last = data.colonyRaids.getOrDefault(key, -1L);
        List<Component> lines = new ArrayList<>();
        lines.add(t("colony_desc"));
        BlockPos at = c.center();
        lines.add(t("colony_at", at == null ? "?" : at.getX() + ", " + at.getY() + ", " + at.getZ()));
        lines.add(t("colony_tier", c.hall(), tierName(c.hall())));
        lines.add(t("colony_people", c.citizens(), c.buildings()));
        lines.add(t("colony_happy", String.format("%.1f", c.happiness())));
        Kingdoms.Hit hit = at == null ? null : Kingdoms.at(p.server, p.server.getLevel(c.dim()), at);
        if (hit != null && hit.zone() == Kingdoms.Zone.BUFFER) lines.add(t("colony_buffer", hit.def().name()).withStyle(ChatFormatting.DARK_RED));
        if (last < 0) lines.add(t("raid_never"));
        else lines.add(t("raid_last", data.day - last));
        lines.add(t("raid_next", Math.max(0, (last < 0 ? 0 : last + KConfig.COLONY_RAID_DAYS.get()) - data.day)));
        List<ItemStack> items = List.of(new ItemStack(Items.BELL), new ItemStack(Items.PLAYER_HEAD), new ItemStack(Items.POPPY));
        List<Component> labels = List.of(t("side_tier", c.hall()), t("side_people", c.citizens()), t("side_happy", String.format("%.1f", c.happiness())));
        BoardView.Entry e = new BoardView.Entry("colony", Component.literal(c.name()), t("tag_colony"), lines, t("side_colony"), items, labels,
                Component.empty(), false, Component.empty(), false);
        BoardView.Tab tab = new BoardView.Tab("colony", new ItemStack(Items.BELL), t("tab_colony"), t("tag_tier", c.hall()), List.of(e));
        BoardView v = new BoardView(at == null ? BlockPos.ZERO : at, false, COLONY_COLOR, t("title_colony", c.name()), t("colony_header"), List.of(tab));
        return new ManageView.Town("c:" + key, Component.literal(c.name()), t("tag_tier", c.hall()), v);
    }

    private static Component tierName(int hall) {
        return t("tier." + Math.max(0, Math.min(5, hall)));
    }

    private static ManageView.Town none() {
        List<Component> lines = List.of(t("none_desc"), t("none_rule"), t("none_colony"));
        BoardView.Entry e = new BoardView.Entry("none", t("none_title"), Component.empty(), lines, Component.empty(), List.of(), List.of(),
                Component.empty(), false, Component.empty(), false);
        BoardView.Tab tab = new BoardView.Tab("none", new ItemStack(Items.MAP), t("tab_none"), Component.empty(), List.of(e));
        return new ManageView.Town("none", t("none_title"), Component.empty(),
                new BoardView(BlockPos.ZERO, false, 0x8A6A3A, t("none_title"), Component.empty(), List.of(tab)));
    }

    private Manage() {}
}
