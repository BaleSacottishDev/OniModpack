package dev.dragonfall.kingdoms;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Notice boards: one at the town hall and four at the edge of the town core. Players join, leave, petition, pay taxes,
 * read and answer event notices, carry envoy letters, join a war levy and (as ruler) govern here. The window is a
 * plain chest screen, so the client needs nothing from this mod to show it.
 */
public final class Boards {
    // ---------------------------------------------------------------- placement

    /** Places missing boards of a built town whose chunks are loaded. Called from the NPC upkeep (player near). */
    static void ensure(ServerLevel level, KingdomsData data, KingdomsData.State s, KingdomDef def) {
        if (!s.placed() || !s.built) return;
        BlockState board = DragonfallKingdoms.NOTICE_BOARD.get().defaultBlockState();
        // forget boards that are gone (only checked where the chunk is loaded)
        s.boards.entrySet().removeIf(e -> NpcManager.loaded(level, e.getKey()) && !level.getBlockState(e.getKey()).is(board.getBlock()));
        boolean hasHall = s.boards.containsValue(true);
        int gates = (int) s.boards.values().stream().filter(h -> !h).count();
        if (hasHall && gates >= 4) return;
        if (!hasHall) {
            BlockPos at = groundSpot(level, s.center, 5, 14, s.center.getY(), 4);
            if (at != null) place(level, data, s, at, true, facing(at, s.center));
        }
        if (gates < 4) {
            int r = Math.max(24, Math.min(def.coreRadius() - 10, 70));
            for (Direction d : Direction.Plane.HORIZONTAL) {
                BlockPos want = s.center.relative(d, r);
                boolean have = s.boards.entrySet().stream().anyMatch(e -> !e.getValue() && e.getKey().distSqr(want) < 30 * 30);
                if (have || !NpcManager.loaded(level, want)) continue;
                BlockPos at = groundSpot(level, want, 0, 8, Integer.MIN_VALUE, 0);
                if (at != null) place(level, data, s, at, false, d);
            }
        }
    }

    private static void place(ServerLevel level, KingdomsData data, KingdomsData.State s, BlockPos at, boolean hall, Direction facing) {
        BlockState st = DragonfallKingdoms.NOTICE_BOARD.get().defaultBlockState().setValue(NoticeBoardBlock.FACING, facing).setValue(NoticeBoardBlock.HALL, hall);
        level.setBlock(at, st, 3);
        s.boards.put(at.immutable(), hall);
        data.setDirty();
        DragonfallKingdoms.LOG.info("[Dragonfall] kingdoms: {} board for {} at {}", hall ? "town hall" : "gate", s.id, at.toShortString());
    }

    private static Direction facing(BlockPos from, BlockPos to) {
        int dx = to.getX() - from.getX(), dz = to.getZ() - from.getZ();
        if (Math.abs(dx) > Math.abs(dz)) return dx > 0 ? Direction.EAST : Direction.WEST;
        return dz > 0 ? Direction.SOUTH : Direction.NORTH;
    }

    /** A free spot on solid ground within [rMin, rMax] of c; with wantY set, only near that height (not on a roof). */
    private static BlockPos groundSpot(ServerLevel level, BlockPos c, int rMin, int rMax, int wantY, int maxDy) {
        for (int r = rMin; r <= rMax; r++) {
            for (int i = 0; i < 16; i++) {
                double a = Math.PI * 2 * i / 16;
                BlockPos base = c.offset((int) Math.round(Math.cos(a) * r), 0, (int) Math.round(Math.sin(a) * r));
                if (!NpcManager.loaded(level, base)) continue;
                BlockPos top = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, base);
                if (wantY != Integer.MIN_VALUE && Math.abs(top.getY() - wantY) > maxDy) continue;
                if (!level.getFluidState(top.below()).isEmpty() || !level.getBlockState(top.below()).isFaceSturdy(level, top.below(), Direction.UP)) continue;
                if (!level.getBlockState(top).canBeReplaced() || !level.getBlockState(top.above()).isAir()) continue;
                return top;
            }
        }
        return null;
    }

    // ---------------------------------------------------------------- shared actions (also used by the operator commands)

    /** null = success, otherwise why not. */
    public static Component join(KingdomsData data, ServerPlayer p, KingdomDef def) {
        if (!def.joinable()) return Component.translatable("cmd.dragonfall_kingdoms.join_closed", def.name());
        Status st = Reputation.status(data, p, def);
        if (st.ordinal() >= Status.CITIZEN.ordinal()) return Component.translatable("cmd.dragonfall_kingdoms.already", st.label());
        int rep = Reputation.get(data, p, def);
        if (st == Status.ENEMY || rep < KConfig.REP_CITIZEN.get()) return Component.translatable("cmd.dragonfall_kingdoms.join_need", KConfig.REP_CITIZEN.get(), rep);
        Reputation.setRank(data, p, def, Status.CITIZEN);
        return null;
    }

    public static Component leave(KingdomsData data, ServerPlayer p, KingdomDef def) {
        Status st = Reputation.status(data, p, def);
        if (st.ordinal() < Status.CITIZEN.ordinal()) return Component.translatable("cmd.dragonfall_kingdoms.not_citizen", def.name());
        if (st == Status.RULER) return Component.translatable("cmd.dragonfall_kingdoms.ruler_cannot_leave");
        KingdomsData.PlayerK pk = data.player(p.getUUID(), def.id());
        if (pk.debt > 0) return Component.translatable("cmd.dragonfall_kingdoms.leave_debt", pk.debt);
        Reputation.setRank(data, p, def, Status.STRANGER);
        data.levy.remove(p.getUUID(), def.id());
        return null;
    }

    public static Component pay(KingdomsData data, ServerPlayer p, KingdomDef def) {
        KingdomsData.PlayerK pk = data.player(p.getUUID(), def.id());
        if (pk.debt <= 0) return Component.translatable("cmd.dragonfall_kingdoms.no_debt", def.name());
        long paid = Economy.pay(p.server, data, p, def);
        if (paid <= 0) return Component.translatable("cmd.dragonfall_kingdoms.no_coins", pk.debt);
        p.sendSystemMessage(Component.translatable("cmd.dragonfall_kingdoms.paid", paid, def.name(), pk.debt));
        return null;
    }

    public static Component petition(KingdomsData data, ServerPlayer p, KingdomDef def) {
        Status st = Reputation.status(data, p, def);
        if (st != Status.CITIZEN) {
            return Component.translatable(st.ordinal() > Status.CITIZEN.ordinal() ? "cmd.dragonfall_kingdoms.already" : "cmd.dragonfall_kingdoms.petition_citizen", st.label());
        }
        int rep = Reputation.get(data, p, def);
        KingdomsData.PlayerK pk = data.player(p.getUUID(), def.id());
        if (rep < KConfig.REP_NOBLE.get() || pk.service < KConfig.NOBLE_SERVICE.get() || pk.debt > 0) {
            return Component.translatable("cmd.dragonfall_kingdoms.petition_need", KConfig.REP_NOBLE.get(), rep, KConfig.NOBLE_SERVICE.get(), pk.service, pk.debt);
        }
        Economy.petition(data, p, def);
        return null;
    }

    /** Sells every item of the event's kind the kingdom buys from the inventory (up to the goal). */
    static Component handIn(KingdomsData data, ServerPlayer p, KingdomDef def, KingdomsData.Event ev) {
        Economy.EventKind k = Economy.EventKind.of(ev.kind);
        if (k == null || k.tag == null) return Component.translatable("board.dragonfall_kingdoms.notice_only");
        KingdomsData.State s = data.state(def.id());
        Status st = Reputation.status(data, p, def);
        int gave = 0;
        long coins = 0;
        for (KingdomDef.Trade t : def.trades()) {
            if (t.buy() || !k.tag.equals(t.tag())) continue;
            Item item = BuiltInRegistries.ITEM.getOptional(t.item()).orElse(null);
            if (item == null) continue;
            while (ev.progress < ev.goal && count(p, item) >= t.count()) {
                int price = Economy.sellPrice(s, t, st);
                if (s.treasury < price) break;
                take(p, item, t.count());
                Economy.giveCoins(p, price);
                coins += price;
                gave += t.count();
                Economy.traded(p.server, data, def, p, t, price);
                if (!s.events.contains(ev)) break;
            }
        }
        if (gave == 0) return Component.translatable("board.dragonfall_kingdoms.nothing_to_give", k.label());
        p.sendSystemMessage(Component.translatable("board.dragonfall_kingdoms.handed_in", gave, coins).withStyle(ChatFormatting.GREEN));
        return null;
    }

    private static int count(ServerPlayer p, Item item) {
        int n = 0;
        for (ItemStack st : p.getInventory().items) if (st.is(item) && !st.has(DataComponents.CUSTOM_DATA)) n += st.getCount();
        return n;
    }

    private static void take(ServerPlayer p, Item item, int n) {
        for (ItemStack st : p.getInventory().items) {
            if (n <= 0) break;
            if (!st.is(item) || st.has(DataComponents.CUSTOM_DATA)) continue;
            int k = Math.min(n, st.getCount());
            st.shrink(k);
            n -= k;
        }
        p.getInventory().setChanged();
    }

    // ---------------------------------------------------------------- the window

    static void open(ServerPlayer p, BlockPos pos, boolean hall) {
        Kingdoms.Hit hit = Kingdoms.at(p.server, p.serverLevel(), pos);
        if (hit == null) {
            p.displayClientMessage(Component.translatable("board.dragonfall_kingdoms.no_kingdom"), true);
            return;
        }
        KingdomDef def = hit.def();
        KingdomsData data = KingdomsData.get(p.server);
        if (Reputation.status(data, p, def) == Status.ENEMY) {
            p.sendSystemMessage(Component.translatable("msg.dragonfall_kingdoms.npc_refuses", def.name()));
            return;
        }
        Component title = Component.translatable(hall ? "board.dragonfall_kingdoms.title_hall" : "board.dragonfall_kingdoms.title_gate", def.name());
        p.openMenu(new SimpleMenuProvider((id, inv, pl) -> new Menu(id, inv, def, pos, hall), title));
    }

    static final class Menu extends ChestMenu {
        private final SimpleContainer box;
        private final KingdomDef def;
        private final BlockPos pos;
        private final boolean hall;
        private final Map<Integer, Runnable> actions = new HashMap<>();
        private ServerPlayer player;

        Menu(int id, Inventory inv, KingdomDef def, BlockPos pos, boolean hall) {
            this(id, inv, new SimpleContainer(27), def, pos, hall);
        }

        private Menu(int id, Inventory inv, SimpleContainer box, KingdomDef def, BlockPos pos, boolean hall) {
            super(MenuType.GENERIC_9x3, id, inv, box, 3);
            this.box = box;
            this.def = def;
            this.pos = pos;
            this.hall = hall;
            if (inv.player instanceof ServerPlayer sp) {
                player = sp;
                refresh();
            }
        }

        @Override
        public boolean stillValid(Player p) {
            return p.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) < 64;
        }

        @Override
        public ItemStack quickMoveStack(Player p, int slot) {
            return ItemStack.EMPTY;
        }

        @Override
        public void clicked(int slot, int button, ClickType type, Player p) {
            if (player != null && slot >= 0 && slot < 27 && type == ClickType.PICKUP) {
                Runnable r = actions.get(slot);
                if (r != null) {
                    try {
                        r.run();
                    } catch (Exception ex) {
                        DragonfallKingdoms.LOG.error("[Dragonfall] kingdoms: board action failed: {}", ex.toString());
                    }
                    refresh();
                }
            }
            sendAllDataToRemote(); // undo what the client predicted
        }

        private void say(Component failure) {
            if (failure != null) player.sendSystemMessage(failure.copy().withStyle(ChatFormatting.RED));
        }

        private void refresh() {
            actions.clear();
            box.clearContent();
            MinecraftServer server = player.server;
            KingdomsData data = KingdomsData.get(server);
            KingdomsData.State s = data.state(def.id());
            if (!s.ecoReady) Economy.init(s, def);
            Status st = Reputation.status(data, player, def);
            int rep = Reputation.get(data, player, def);
            KingdomsData.PlayerK pk = data.player(player.getUUID(), def.id());

            List<Component> info = new ArrayList<>();
            info.add(Component.translatable("board.dragonfall_kingdoms.you", st.label(), rep));
            if (pk.debt > 0) info.add(Component.translatable("board.dragonfall_kingdoms.debt", pk.debt, pk.daysOwed).withStyle(ChatFormatting.RED));
            else if (st == Status.CITIZEN || st == Status.NOBLE) info.add(Component.translatable("board.dragonfall_kingdoms.no_debt").withStyle(ChatFormatting.GREEN));
            info.add(Component.translatable("board.dragonfall_kingdoms.treasury", Economy.treasuryBand(s, def)));
            info.add(Component.translatable("board.dragonfall_kingdoms.stocks", Economy.stockBand(Economy.level(s, "food")), Economy.stockBand(Economy.level(s, "material"))));
            info.add(Component.translatable("board.dragonfall_kingdoms.mood", s.satisfaction, s.taxRate));
            info.add(Component.translatable("board.dragonfall_kingdoms.ruled_by", s.ruler == null ? Component.translatable("board.dragonfall_kingdoms.crown") : Component.literal(s.rulerName)));
            KingdomsData.War war = Diplomacy.warOf(data, def.id());
            if (war != null) {
                KingdomDef foe = KingdomDefs.get(war.other(def.id()));
                if (foe != null) info.add(Component.translatable("board.dragonfall_kingdoms.at_war", foe.name()).withStyle(ChatFormatting.RED));
            }
            put(4, Items.WRITABLE_BOOK, def.name().copy().withColor(def.color()), info, null);

            // row 2: actions
            if (hall) {
                if (st.ordinal() < Status.CITIZEN.ordinal()) {
                    put(10, Items.EMERALD, Component.translatable("board.dragonfall_kingdoms.join"),
                            List.of(Component.translatable("board.dragonfall_kingdoms.join_need", KConfig.REP_CITIZEN.get(), rep)),
                            () -> say(join(data, player, def)));
                } else {
                    put(10, Items.BARRIER, Component.translatable("board.dragonfall_kingdoms.leave"), List.of(), () -> say(leave(data, player, def)));
                }
                put(11, Items.GOLDEN_HELMET, Component.translatable("board.dragonfall_kingdoms.petition"),
                        List.of(Component.translatable("board.dragonfall_kingdoms.petition_need", KConfig.REP_NOBLE.get(), rep, KConfig.NOBLE_SERVICE.get(), pk.service)),
                        () -> say(petition(data, player, def)));
            }
            put(hall ? 12 : 10, Items.GOLD_NUGGET, Component.translatable("board.dragonfall_kingdoms.pay"),
                    List.of(Component.translatable("board.dragonfall_kingdoms.pay_owed", pk.debt), Component.translatable("board.dragonfall_kingdoms.pay_coins", Economy.coinsIn(player))),
                    () -> say(pay(data, player, def)));
            List<Component> rel = new ArrayList<>();
            for (KingdomDef o : Diplomacy.placed(data)) {
                if (o == def) continue;
                rel.add(Component.translatable("board.dragonfall_kingdoms.relation_line", o.name(), Diplomacy.get(data, def.id(), o.id()),
                        Diplomacy.stanceLabel(Diplomacy.stance(data, def.id(), o.id()))));
            }
            put(hall ? 13 : 11, Items.SHIELD, Component.translatable("board.dragonfall_kingdoms.relations"), rel, null);

            String[] letter = Diplomacy.letterIn(player);
            if (letter != null && letter[1].equals(def.id())) {
                put(hall ? 14 : 12, Items.FILLED_MAP, Component.translatable("board.dragonfall_kingdoms.deliver"), List.of(),
                        () -> { if (!Diplomacy.deliver(server, data, player, def)) say(Component.translatable("board.dragonfall_kingdoms.no_letter")); });
            } else if (hall && !def.isHorde()) {
                put(14, Items.PAPER, Component.translatable("board.dragonfall_kingdoms.envoy"),
                        List.of(Component.translatable("board.dragonfall_kingdoms.envoy_lore")),
                        () -> {
                            if (rep < 0) { say(Component.translatable("board.dragonfall_kingdoms.envoy_rep")); return; }
                            KingdomDef to = Diplomacy.envoy(server, data, player, def);
                            if (to == null) say(Component.translatable("board.dragonfall_kingdoms.envoy_none"));
                            else player.sendSystemMessage(Component.translatable("msg.dragonfall_kingdoms.envoy_take", to.name()).withStyle(ChatFormatting.GOLD));
                        });
            }
            if (war != null && (st == Status.CITIZEN || st == Status.NOBLE || st == Status.RULER)) {
                boolean in = def.id().equals(data.levy.get(player.getUUID()));
                put(hall ? 15 : 13, Items.IRON_SWORD, Component.translatable(in ? "board.dragonfall_kingdoms.levy_in" : "board.dragonfall_kingdoms.levy"),
                        List.of(Component.translatable("board.dragonfall_kingdoms.levy_lore")),
                        () -> {
                            if (def.id().equals(data.levy.get(player.getUUID()))) data.levy.remove(player.getUUID());
                            else {
                                data.levy.put(player.getUUID(), def.id());
                                player.sendSystemMessage(Component.translatable("msg.dragonfall_kingdoms.levy_joined", def.name()).withStyle(ChatFormatting.GOLD));
                            }
                            data.setDirty();
                        });
            }
            boolean off = data.newsOff.contains(player.getUUID());
            put(hall ? 16 : 14, off ? Items.GRAY_DYE : Items.BELL, Component.translatable(off ? "board.dragonfall_kingdoms.news_off" : "board.dragonfall_kingdoms.news_on"), List.of(),
                    () -> {
                        if (data.newsOff.contains(player.getUUID())) data.newsOff.remove(player.getUUID());
                        else data.newsOff.add(player.getUUID());
                        data.setDirty();
                    });

            // row 3: event notices, ruler controls
            int slot = 18;
            for (KingdomsData.Event ev : new ArrayList<>(s.events)) {
                Economy.EventKind k = Economy.EventKind.of(ev.kind);
                if (k == null || slot > 22) continue;
                long left = Math.max(0, ev.endsDay - s.ecoDay);
                List<Component> lore = new ArrayList<>();
                lore.add(Component.translatable("board.dragonfall_kingdoms.days_left", left));
                if (k.tag != null) {
                    lore.add(Component.translatable("board.dragonfall_kingdoms.progress", ev.progress, ev.goal));
                    lore.add(Component.translatable("board.dragonfall_kingdoms.hand_in_hint").withStyle(ChatFormatting.YELLOW));
                }
                put(slot++, k.tag == null ? Items.PAPER : Items.MAP, k.label().copy(), lore, k.tag == null ? null : () -> say(handIn(data, player, def, ev)));
            }
            if (slot == 18) put(18, Items.PAPER, Component.translatable("board.dragonfall_kingdoms.no_notices"), List.of(), null);
            if (hall && st == Status.RULER && player.getUUID().equals(s.ruler)) {
                put(24, Items.GOLD_INGOT, Component.translatable("board.dragonfall_kingdoms.purse"),
                        List.of(Component.translatable("board.dragonfall_kingdoms.purse_lore", s.rulerPurse)),
                        () -> {
                            if (s.rulerPurse > 0) {
                                Economy.giveCoins(player, s.rulerPurse);
                                player.sendSystemMessage(Component.translatable("msg.dragonfall_kingdoms.purse_taken", s.rulerPurse));
                                s.rulerPurse = 0;
                                data.setDirty();
                            }
                        });
                put(25, Items.RED_DYE, Component.translatable("board.dragonfall_kingdoms.tax_down"),
                        List.of(Component.translatable("board.dragonfall_kingdoms.tax_now", s.baseTax)), () -> Rule.setTax(data, s, s.baseTax - 10));
                put(26, Items.LIME_DYE, Component.translatable("board.dragonfall_kingdoms.tax_up"),
                        List.of(Component.translatable("board.dragonfall_kingdoms.tax_now", s.baseTax)), () -> Rule.setTax(data, s, s.baseTax + 10));
            }
        }

        private void put(int slot, Item item, Component name, List<Component> lore, Runnable action) {
            ItemStack st = new ItemStack(item);
            MutableComponent n = name.copy().withStyle(x -> x.withItalic(false));
            st.set(DataComponents.CUSTOM_NAME, n);
            List<Component> l = new ArrayList<>();
            for (Component c : lore) l.add(c.copy().withStyle(x -> x.withItalic(false).withColor(x.getColor() == null ? net.minecraft.network.chat.TextColor.fromLegacyFormat(ChatFormatting.GRAY) : x.getColor())));
            st.set(DataComponents.LORE, new ItemLore(l));
            box.setItem(slot, st);
            if (action != null) actions.put(slot, action);
        }
    }

    private Boards() {}
}
