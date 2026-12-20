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
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.levelgen.Heightmap;

import dev.dragonfall.kingdoms.net.BoardAction;
import dev.dragonfall.kingdoms.net.BoardView;
import net.neoforged.neoforge.network.PacketDistributor;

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

    /** Places missing boards of a built town whose chunks are loaded and keeps their look current. Called from the NPC upkeep. */
    static void ensure(ServerLevel level, KingdomsData data, KingdomsData.State s, KingdomDef def) {
        if (!s.placed() || !s.ready()) return;
        Block board = DragonfallKingdoms.NOTICE_BOARD.get();
        // forget boards that are gone (only checked where the chunk is loaded)
        s.boards.entrySet().removeIf(e -> NpcManager.loaded(level, e.getKey()) && !level.getBlockState(e.getKey()).is(board));
        int r = gateBoardRadius(def, s.tier);
        if (s.built) moveGateBoards(level, data, s, r);
        refreshLook(level, s, def);
        pave(level, data, s);
        boolean hasHall = s.boards.containsValue(true);
        int gates = (int) s.boards.values().stream().filter(h -> !h).count();
        if (hasHall && gates >= 4) return;
        if (!hasHall) {
            int[] hb = hallBox(level, s, def);
            if (hb != null) {
                // on the ring road between the hall's front and the square, facing the square
                BlockPos front = new BlockPos((hb[0] + hb[2]) / 2 + 3, s.center.getY(), hb[3] + 3);
                BlockPos at = groundSpot(level, front, 0, 4, Integer.MIN_VALUE, 0);
                if (at != null) place(level, data, s, def, at, true, Direction.SOUTH);
            } else {
                BlockPos at = groundSpot(level, s.center, 5, 14, s.center.getY(), 4);
                if (at != null) place(level, data, s, def, at, true, facing(s.center, at));
            }
        }
        if (gates < 4) {
            for (Direction d : Direction.Plane.HORIZONTAL) {
                BlockPos want = s.center.relative(d, r);
                boolean have = s.boards.entrySet().stream().anyMatch(e -> !e.getValue() && e.getKey().distSqr(want) < 30 * 30);
                if (have || !NpcManager.loaded(level, want)) continue;
                BlockPos at = null;
                // on the axis itself (the road cross), sliding in or out, so the road beside it stays straight
                for (int k = 0; k <= 10 && at == null; k++) {
                    at = groundSpot(level, s.center.relative(d, r + k).relative(d.getClockWise(), 2), 0, 0, Integer.MIN_VALUE, 0);
                    if (at == null && k > 0) at = groundSpot(level, s.center.relative(d, r - k).relative(d.getClockWise(), 2), 0, 0, Integer.MIN_VALUE, 0);
                }
                if (at == null) at = groundSpot(level, want, 0, 8, Integer.MIN_VALUE, 0);
                if (at != null) place(level, data, s, def, at, false, d);
            }
        }
    }

    /** Gate boards stand just inside the town gates of a city or capital, as before in smaller towns. */
    static int gateBoardRadius(KingdomDef def, int tier) {
        if (tier >= 4) return Tiers.gateRadius(def, tier) - 7;
        return Math.max(24, Math.min(def.coreRadius() - 10, 70));
    }

    /** After a town grew (kingdoms.28): gate boards still at the old edge come down, new ones go up by the gates. */
    private static void moveGateBoards(ServerLevel level, KingdomsData data, KingdomsData.State s, int r) {
        Block board = DragonfallKingdoms.NOTICE_BOARD.get();
        var it = s.boards.entrySet().iterator();
        while (it.hasNext()) {
            var e = it.next();
            BlockPos pos = e.getKey();
            if (e.getValue() || !NpcManager.loaded(level, pos)) continue;
            double d = Math.hypot(pos.getX() - s.center.getX(), pos.getZ() - s.center.getZ());
            if (Math.abs(d - r) <= 8) continue;
            if (level.getBlockState(pos.above()).is(board)) level.removeBlock(pos.above(), false);
            if (level.getBlockState(pos).is(board)) level.removeBlock(pos, false);
            it.remove();
            s.paved.remove(pos.asLong());
            data.setDirty();
            DragonfallKingdoms.LOG.info("[Dragonfall] kingdoms: moved gate board of {} away from {} (town grew)", s.id, pos.toShortString());
        }
    }

    /** minX, minZ, maxX, maxZ, y of the town hall when it stands north of the square (kingdoms.18 layout), else null. */
    static int[] hallBox(ServerLevel level, KingdomsData.State s, KingdomDef def) {
        if (s.layout.isEmpty()) return null;
        KingdomsData.Planned h = s.layout.get(0);
        int[] size = Blueprints.size(def.style(), h.blueprint(), level.registryAccess());
        if (size == null) return null;
        int cx = h.origin().getX() + size[0] / 2, cz = h.origin().getZ() + size[2] / 2;
        if (Math.hypot(cx - s.center.getX(), cz - s.center.getZ()) < 8) return null; // older towns: the hall is the centre
        return new int[] {h.origin().getX(), h.origin().getZ(), h.origin().getX() + size[0] - 1, h.origin().getZ() + size[2] - 1, h.origin().getY()};
    }

    private static int notices(KingdomsData.State s) {
        return Math.min(3, s.events.size());
    }

    /** Upper half, pinned notices and banner colour of every loaded board (also upgrades boards from older versions). */
    private static void refreshLook(ServerLevel level, KingdomsData.State s, KingdomDef def) {
        int n = notices(s), banner = NoticeBoardBlock.bannerFor(def.color());
        for (Map.Entry<BlockPos, Boolean> e : s.boards.entrySet()) {
            BlockPos pos = e.getKey();
            if (!NpcManager.loaded(level, pos)) continue;
            BlockState st = level.getBlockState(pos);
            if (!st.is(DragonfallKingdoms.NOTICE_BOARD.get())) continue;
            if (st.getValue(NoticeBoardBlock.HALF) != DoubleBlockHalf.LOWER) continue;
            // the town hall board faces away from the hall, toward the square (boards before kingdoms.12 faced the hall)
            Direction face = e.getValue() ? (hallBox(level, s, def) != null ? Direction.SOUTH : facing(s.center, pos)) : st.getValue(NoticeBoardBlock.FACING);
            if (st.getValue(NoticeBoardBlock.NOTICES) != n || st.getValue(NoticeBoardBlock.BANNER) != banner || st.getValue(NoticeBoardBlock.FACING) != face) {
                st = st.setValue(NoticeBoardBlock.NOTICES, n).setValue(NoticeBoardBlock.BANNER, banner).setValue(NoticeBoardBlock.FACING, face);
                level.setBlock(pos, st, 3);
            }
            BlockPos up = pos.above();
            BlockState above = level.getBlockState(up);
            if (above.is(DragonfallKingdoms.NOTICE_BOARD.get())) {
                if (above.getValue(NoticeBoardBlock.FACING) != face) level.setBlock(up, st.setValue(NoticeBoardBlock.HALF, DoubleBlockHalf.UPPER), 3);
            } else if (above.canBeReplaced()) {
                level.setBlock(up, st.setValue(NoticeBoardBlock.HALF, DoubleBlockHalf.UPPER), 3);
            }
        }
    }

    private static void place(ServerLevel level, KingdomsData data, KingdomsData.State s, KingdomDef def, BlockPos at, boolean hall, Direction facing) {
        BlockState st = DragonfallKingdoms.NOTICE_BOARD.get().defaultBlockState().setValue(NoticeBoardBlock.FACING, facing)
                .setValue(NoticeBoardBlock.HALL, hall).setValue(NoticeBoardBlock.NOTICES, notices(s))
                .setValue(NoticeBoardBlock.BANNER, NoticeBoardBlock.bannerFor(def.color()));
        level.setBlock(at, st, 3);
        level.setBlock(at.above(), st.setValue(NoticeBoardBlock.HALF, DoubleBlockHalf.UPPER), 3);
        s.boards.put(at.immutable(), hall);
        data.setDirty();
        DragonfallKingdoms.LOG.info("[Dragonfall] kingdoms: {} board for {} at {}", hall ? "town hall" : "gate", s.id, at.toShortString());
    }

    /** Natural ground a path may replace; built floors (stone, planks) are left as they are. */
    private static boolean natural(BlockState b) {
        // modded grass, dirt and sand are usually only in the shovel tag (kingdoms.20)
        if (b.is(net.minecraft.tags.BlockTags.MINEABLE_WITH_SHOVEL) && !b.hasBlockEntity() && !b.is(net.minecraft.world.level.block.Blocks.DIRT_PATH)
                && !b.is(net.minecraft.world.level.block.Blocks.SNOW) && !b.is(net.minecraft.world.level.block.Blocks.SOUL_SAND) && !b.is(net.minecraft.world.level.block.Blocks.SOUL_SOIL)
                && b.isSolid()) return true;
        return b.is(net.minecraft.tags.BlockTags.SAND) || b.is(net.minecraft.tags.BlockTags.TERRACOTTA) || b.is(net.minecraft.world.level.block.Blocks.SNOW_BLOCK)
                || b.is(net.minecraft.world.level.block.Blocks.GRAVEL) || b.is(net.minecraft.world.level.block.Blocks.MUD) || b.is(net.minecraft.world.level.block.Blocks.MOSS_BLOCK)
                || (b.is(net.minecraft.tags.BlockTags.DIRT) && !b.is(net.minecraft.world.level.block.Blocks.DIRT_PATH))
                || b.is(net.minecraft.world.level.block.Blocks.GRASS_BLOCK) || b.is(net.minecraft.world.level.block.Blocks.DIRT)
                || b.is(net.minecraft.world.level.block.Blocks.COARSE_DIRT) || b.is(net.minecraft.world.level.block.Blocks.PODZOL)
                || b.is(net.minecraft.world.level.block.Blocks.MYCELIUM) || b.is(net.minecraft.world.level.block.Blocks.ROOTED_DIRT);
    }

    /**
     * Each gate board gets a dirt path once: a small square in front of it and a 3-wide road running out of town
     * and all the way in to the town centre (kingdoms.12). Only grass and dirt become path, so town floors and structures stay untouched.
     */
    /** One road column: dirt path on natural ground, a plank deck on water. */
    static void paveCell(ServerLevel level, KingdomsData.State s, BlockPos col, int refY) {
        if (s.keptOut(col.getX(), col.getZ())) return; // a structure's ground: the road just stops there
        BlockPos top = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, col);
        if (Math.abs(top.getY() - refY) > 16) return;
        BlockPos ground = top.below();
        // deep snow (layers) on the road: cleared down to the ground under it
        for (int i = 0; i < 2 && level.getBlockState(ground).is(net.minecraft.world.level.block.Blocks.SNOW); i++) {
            level.setBlock(ground, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
            top = ground;
            ground = ground.below();
        }
        BlockState g = level.getBlockState(ground);
        if (level.getFluidState(ground).is(net.minecraft.tags.FluidTags.WATER) || g.is(net.minecraft.tags.BlockTags.ICE)) {
            // a plank deck over water and over frozen water
            if (level.getBlockState(top).isAir() || level.getBlockState(top).is(net.minecraft.world.level.block.Blocks.SNOW))
                level.setBlock(ground, net.minecraft.world.level.block.Blocks.SPRUCE_PLANKS.defaultBlockState(), 2);
            if (level.getBlockState(top).is(net.minecraft.world.level.block.Blocks.SNOW)) level.setBlock(top, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
            return;
        }
        if (!natural(level.getBlockState(ground))) return;
        BlockState over = level.getBlockState(top);
        if (!over.isAir()) {
            if (!over.canBeReplaced() || !over.getFluidState().isEmpty()) return;
            level.setBlock(top, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
            if (level.getBlockState(top.above()).canBeReplaced() && level.getBlockState(top.above()).getFluidState().isEmpty())
                level.setBlock(top.above(), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
        }
        KingdomDef kd = KingdomDefs.get(s.id);
        level.setBlock(ground, TownRoads.road(kd == null ? "" : kd.style(), ground.getX(), ground.getZ()), 2);
    }

    /** The road all round the town hall (kingdoms.18 layout), joining the north road to the square. */
    /** False when the time ran out (done again next time). */
    private static boolean paveRing(ServerLevel level, KingdomsData data, KingdomsData.State s, KingdomDef def, long deadline) {
        int[] hb = hallBox(level, s, def);
        if (hb == null) return true;
        long key = new BlockPos(hb[0], 0, hb[1]).asLong() ^ 0x5A5A5A5AL;
        if (s.paved.contains(key)) return true;
        int minX = hb[0] - 4, maxX = hb[2] + 4, minZ = hb[1] - 4, maxZ = hb[3] + 4;
        for (int x = minX; x <= maxX; x++)
            for (int z = minZ; z <= maxZ; z++)
                if (!NpcManager.loaded(level, new BlockPos(x, 0, z))) return true;
        for (int x = minX; x <= maxX; x++)
            for (int z = minZ; z <= maxZ; z++) {
                if (System.nanoTime() > deadline) return false;
                boolean inner = x >= hb[0] - 1 && x <= hb[2] + 1 && z >= hb[1] - 1 && z <= hb[3] + 1;
                if (!inner) paveCell(level, s, new BlockPos(x, 0, z), hb[4] + 1);
            }
        s.paved.add(key);
        data.setDirty();
        return true;
    }

    private static void pave(ServerLevel level, KingdomsData data, KingdomsData.State s) {
        if (!s.cleared && KConfig.CLEAR_RADIUS.get() > 0) return; // trees first, or trunks leave gaps in the road
        // a few roads per call within the builder's time budget, so placing the boards never stalls a tick (kingdoms.20)
        long deadline = System.nanoTime() + KConfig.BUILD_MS_PER_TICK.get() * 1_000_000L;
        KingdomDef kdef = KingdomDefs.get(s.id);
        if (kdef != null && !paveRing(level, data, s, kdef, deadline)) return;
        boolean hallLayout = kdef != null && hallBox(level, s, kdef) != null;
        for (Map.Entry<BlockPos, Boolean> e : s.boards.entrySet()) {
            if (e.getValue()) continue;
            BlockPos at = e.getKey();
            if (s.paved.contains(at.asLong()) || !NpcManager.loaded(level, at)) continue;
            BlockState st = level.getBlockState(at);
            if (!st.is(DragonfallKingdoms.NOTICE_BOARD.get())) continue;
            Direction out = st.getValue(NoticeBoardBlock.FACING);
            Direction side = out.getClockWise();
            int reach = (int) Math.round(Math.sqrt(at.distSqr(new BlockPos(s.center.getX(), at.getY(), s.center.getZ())))) + 12;
            // kingdoms.19: every road is 3 wide and centred on the town's axis, so all four meet the square straight;
            // the board stands beside it. With the hall north of the square, the north side has only the hall's ring road.
            boolean ok = true;
            if (!(hallLayout && out == Direction.NORTH)) {
                for (int f = 4; f <= reach && ok; f++) {
                    for (int w = -1; w <= 1; w++) {
                        BlockPos col = s.center.relative(out, f).relative(side, w);
                        if (!NpcManager.loaded(level, col)) { ok = false; break; }
                        if (System.nanoTime() > deadline) { ok = false; break; } // the rest next time (paving is idempotent)
                        paveCell(level, s, col, at.getY());
                    }
                }
            }
            if (!ok) { DragonfallKingdoms.LOG.debug("[Dragonfall] kingdoms: road from {} waits for chunks", at.toShortString()); continue; }
            s.paved.add(at.asLong());
            data.setDirty();
        }
    }

    private static Direction facing(BlockPos from, BlockPos to) {
        int dx = to.getX() - from.getX(), dz = to.getZ() - from.getZ();
        if (Math.abs(dx) > Math.abs(dz)) return dx > 0 ? Direction.EAST : Direction.WEST;
        return dz > 0 ? Direction.SOUTH : Direction.NORTH;
    }

    /** A free spot (two blocks of air) on solid ground within [rMin, rMax] of c; with wantY set, only near that height. */
    private static BlockPos groundSpot(ServerLevel level, BlockPos c, int rMin, int rMax, int wantY, int maxDy) {
        for (int r = rMin; r <= rMax; r++) {
            for (int i = 0; i < 16; i++) {
                double a = Math.PI * 2 * i / 16;
                BlockPos base = c.offset((int) Math.round(Math.cos(a) * r), 0, (int) Math.round(Math.sin(a) * r));
                if (!NpcManager.loaded(level, base)) continue;
                BlockPos top = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, base);
                if (wantY != Integer.MIN_VALUE && Math.abs(top.getY() - wantY) > maxDy) continue;
                if (!level.getFluidState(top.below()).isEmpty() || !level.getBlockState(top.below()).isFaceSturdy(level, top.below(), Direction.UP)) continue;
                if (!level.getBlockState(top).canBeReplaced() || !level.getBlockState(top.above()).isAir() || !level.getBlockState(top.above(2)).isAir()) continue;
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
        KingdomsData.PlayerK pk = data.player(Family.id(data, p), def.id());
        if (pk.debt > 0) return Component.translatable("cmd.dragonfall_kingdoms.leave_debt", pk.debt);
        Reputation.setRank(data, p, def, Status.STRANGER);
        data.levy.remove(p.getUUID(), def.id());
        return null;
    }

    public static Component pay(KingdomsData data, ServerPlayer p, KingdomDef def) {
        KingdomsData.PlayerK pk = data.player(Family.id(data, p), def.id());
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
        KingdomsData.PlayerK pk = data.player(Family.id(data, p), def.id());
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

    static int count(ServerPlayer p, Item item) {
        int n = 0;
        for (ItemStack st : p.getInventory().items) if (st.is(item) && !st.has(DataComponents.CUSTOM_DATA)) n += st.getCount();
        return n;
    }

    static void take(ServerPlayer p, Item item, int n) {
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

    /** What a board shows a player, plus the server side of its buttons ("tab/entry/button" -> action). */
    record Built(BoardView view, Map<String, Runnable> actions) {}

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
        if (p.connection.hasChannel(BoardView.TYPE)) {
            PacketDistributor.sendToPlayer(p, build(p, def, pos, hall).view());
            return;
        }
        Component title = Component.translatable(hall ? "board.dragonfall_kingdoms.title_hall" : "board.dragonfall_kingdoms.title_gate", def.name());
        p.openMenu(new SimpleMenuProvider((id, inv, pl) -> new Menu(id, inv, def, pos, hall), title));
    }

    /** A button on the board screen. Checked again here: the board must be near and still belong to the kingdom. */
    public static void act(ServerPlayer p, BoardAction a) {
        if (NpcViews.isMark(a.pos())) {
            NpcViews.act(p, a);
            return;
        }
        if (p.distanceToSqr(a.pos().getX() + 0.5, a.pos().getY() + 0.5, a.pos().getZ() + 0.5) > 64) return;
        BlockState st = p.serverLevel().getBlockState(a.pos());
        if (!st.is(DragonfallKingdoms.NOTICE_BOARD.get())) return;
        Kingdoms.Hit hit = Kingdoms.at(p.server, p.serverLevel(), a.pos());
        if (hit == null) return;
        KingdomDef def = hit.def();
        KingdomsData data = KingdomsData.get(p.server);
        if (Reputation.status(data, p, def) == Status.ENEMY) return;
        boolean hall = st.getValue(NoticeBoardBlock.HALL);
        Runnable r = build(p, def, a.pos(), hall).actions().get(a.tab() + "/" + a.entry() + "/" + a.button());
        if (r != null) {
            try {
                r.run();
            } catch (Exception ex) {
                DragonfallKingdoms.LOG.error("[Dragonfall] kingdoms: board action failed: {}", ex.toString());
            }
        }
        PacketDistributor.sendToPlayer(p, build(p, def, a.pos(), hall).view());
    }

    static void say(ServerPlayer p, Component failure) {
        if (failure != null) p.sendSystemMessage(failure.copy().withStyle(ChatFormatting.RED));
    }

    static ItemStack coinIcon(long n) {
        Item spur = KingdomNpc.coin("numismatics:spur");
        ItemStack st = new ItemStack(spur == null ? Items.GOLD_NUGGET : spur);
        st.setCount((int) Math.max(1, Math.min(99, n)));
        return st;
    }

    /** Builder for one entry. */
    static final class E {
        final String key;
        Component title, tag = Component.empty(), side = Component.empty(), primary = Component.empty(), secondary = Component.empty();
        final List<Component> lines = new ArrayList<>(), labels = new ArrayList<>();
        final List<ItemStack> items = new ArrayList<>();
        Runnable onPrimary, onSecondary;
        boolean primaryOn = true, secondaryOn = true;

        E(String key, Component title) {
            this.key = key;
            this.title = title;
        }

        E line(Component c) { lines.add(c); return this; }
        E tag(Component c) { tag = c; return this; }
        E side(Component title) { side = title; return this; }
        E item(ItemStack st, Component label) { items.add(st); labels.add(label); return this; }
        E primary(Component label, boolean on, Runnable r) { primary = label; primaryOn = on; onPrimary = r; return this; }
        E secondary(Component label, boolean on, Runnable r) { secondary = label; secondaryOn = on; onSecondary = r; return this; }

        BoardView.Entry done(String tab, Map<String, Runnable> actions) {
            if (onPrimary != null) actions.put(tab + "/" + key + "/0", onPrimary);
            if (onSecondary != null) actions.put(tab + "/" + key + "/1", onSecondary);
            return new BoardView.Entry(key, title, tag, lines, side, items, labels, primary, primaryOn && onPrimary != null, secondary, secondaryOn && onSecondary != null);
        }
    }

    static MutableComponent t(String key, Object... args) {
        return Component.translatable("board.dragonfall_kingdoms." + key, args);
    }

    static Built build(ServerPlayer player, KingdomDef def, BlockPos pos, boolean hall) {
        MinecraftServer server = player.server;
        KingdomsData data = KingdomsData.get(server);
        KingdomsData.State s = data.state(def.id());
        if (!s.ecoReady) Economy.init(s, def);
        Status st = Reputation.status(data, player, def);
        int rep = Reputation.get(data, player, def);
        KingdomsData.PlayerK pk = data.player(Family.id(data, player), def.id());
        Map<String, Runnable> actions = new HashMap<>();
        List<BoardView.Tab> tabs = new ArrayList<>();
        KingdomsData.War war = Diplomacy.warOf(data, def.id());
        KingdomDef foe = war == null ? null : KingdomDefs.get(war.other(def.id()));
        boolean citizen = st == Status.CITIZEN || st == Status.NOBLE || st == Status.RULER;

        // --- town
        List<BoardView.Entry> town = new ArrayList<>();
        E ov = new E("overview", def.name().copy().withColor(def.color())).tag(st.label())
                .line(t("treasury", Economy.treasuryBand(s, def)))
                .line(t("stocks", Economy.stockBand(Economy.level(s, "food")), Economy.stockBand(Economy.level(s, "material"))))
                .line(t("mood", s.satisfaction, s.taxRate))
                .line(Seasons.line(player.server, data, s))
                .line(t("ruled_by", s.ruler == null ? t("crown") : Component.literal(s.rulerName)))
                .line(t("tier_line", Component.translatable("manage.dragonfall_kingdoms.tier." + s.tier), s.tier));
        if (foe != null) ov.line(t("at_war", foe.name()).withStyle(ChatFormatting.RED));
        // the ruler sees the food figures (kingdoms.34): store, brought by supply depots and fed to soldiers yesterday
        if (st == Status.RULER) ov.line(t("supply_line", s.food, Economy.cap(s), s.depotFoodDay, s.soldierFoodDay, s.soldiersFedDay));
        ov.side(t("side_you")).item(new ItemStack(Items.NAME_TAG), t("you", st.label(), rep));
        if (pk.service > 0) ov.item(new ItemStack(Items.EXPERIENCE_BOTTLE), t("services", pk.service));
        town.add(ov.done("town", actions));
        // market prices of the town's food right now (round C: they follow the season and the stock)
        E market = new E("market", t("market")).tag(Seasons.current(server).label()).line(t("market_desc"));
        market.side(t("side_market"));
        for (KingdomDef.Trade tr : def.trades()) {
            if (!"food".equals(tr.tag()) || market.items.size() >= 4) continue;
            Item item = BuiltInRegistries.ITEM.getOptional(tr.item()).orElse(null);
            if (item == null) continue;
            int price = tr.buy() ? Economy.buyPrice(s, tr, st) : Economy.sellPrice(s, tr, st);
            market.item(new ItemStack(item, Math.max(1, Math.min(99, tr.count()))), t(tr.buy() ? "market_buy" : "market_sell", price, tr.price()));
        }
        town.add(market.done("town", actions));
        if (hall && def.joinable()) {
            if (st.ordinal() < Status.CITIZEN.ordinal()) {
                town.add(new E("citizen", t("join")).tag(t("tag_rep", KConfig.REP_CITIZEN.get()))
                        .line(t("join_desc")).line(t("join_need", KConfig.REP_CITIZEN.get(), rep))
                        .side(t("side_needs")).item(new ItemStack(Items.NAME_TAG), t("rep_value", KConfig.REP_CITIZEN.get()))
                        .primary(t("btn_join"), rep >= KConfig.REP_CITIZEN.get(), () -> say(player, join(data, player, def)))
                        .done("town", actions));
            } else {
                town.add(new E("citizen", t("leave")).tag(st.label())
                        .line(t("leave_desc"))
                        .primary(t("btn_leave"), st != Status.RULER, () -> say(player, leave(data, player, def)))
                        .done("town", actions));
            }
            if (st.ordinal() <= Status.CITIZEN.ordinal()) {
                town.add(new E("noble", t("petition")).tag(t("tag_rep", KConfig.REP_NOBLE.get()))
                        .line(t("petition_desc"))
                        .line(t("petition_need", KConfig.REP_NOBLE.get(), rep, KConfig.NOBLE_SERVICE.get(), pk.service))
                        .side(t("side_needs")).item(new ItemStack(Items.NAME_TAG), t("rep_value", KConfig.REP_NOBLE.get()))
                        .item(new ItemStack(Items.EXPERIENCE_BOTTLE), t("services", KConfig.NOBLE_SERVICE.get()))
                        .primary(t("btn_petition"), st == Status.CITIZEN, () -> say(player, petition(data, player, def)))
                        .done("town", actions));
            }
        }
        if (hall && st == Status.RULER && Family.id(data, player).equals(s.ruler)) {
            town.add(new E("ruler", t("purse")).tag(t("tag_ruler"))
                    .line(t("purse_lore", s.rulerPurse)).line(t("tax_now", s.baseTax))
                    .side(t("side_purse")).item(coinIcon(s.rulerPurse), t("spurs", s.rulerPurse))
                    .primary(t("btn_collect"), s.rulerPurse > 0, () -> {
                        if (s.rulerPurse > 0) {
                            Economy.giveCoins(player, s.rulerPurse);
                            player.sendSystemMessage(Component.translatable("msg.dragonfall_kingdoms.purse_taken", s.rulerPurse));
                            s.rulerPurse = 0;
                            data.setDirty();
                        }
                    })
                    .done("town", actions));
            {
                Component why = Tiers.blocker(data, s, def);
                int to = s.tier + 1;
                E up = new E("upgrade", t("upgrade")).tag(Component.translatable("manage.dragonfall_kingdoms.tier." + s.tier))
                        .line(t("upgrade_desc"));
                if (s.tier < Tiers.MAX) {
                    up.line(t("upgrade_to", Component.translatable("manage.dragonfall_kingdoms.tier." + to)))
                            .line(t("upgrade_need", Tiers.prosperityNeed(to), Tiers.armyNeed(def, to), Tiers.cost(to), Tiers.waitDays(s)))
                            .line(t("upgrade_have", s.prosperity, s.army, s.treasury))
                            .side(t("side_cost")).item(coinIcon(Tiers.cost(to)), t("spurs", Tiers.cost(to)));
                }
                if (why != null) up.line(why.copy().withStyle(ChatFormatting.DARK_RED));
                up.primary(t("btn_upgrade"), why == null, () -> {
                    if (Tiers.start(player.getServer(), data, s, def, false))
                        player.sendSystemMessage(Component.translatable("msg.dragonfall_kingdoms.upgrade_started", def.name()));
                    else {
                        Component w = Tiers.blocker(data, s, def);
                        if (w != null) player.sendSystemMessage(w);
                    }
                });
                town.add(up.done("town", actions));
            }
            town.add(new E("taxrate", t("tax_rate")).tag(t("tag_percent", s.baseTax))
                    .line(t("tax_now", s.baseTax))
                    .primary(t("tax_up"), s.baseTax < 150, () -> Rule.setTax(data, s, s.baseTax + 10))
                    .secondary(t("tax_down"), s.baseTax > 50, () -> Rule.setTax(data, s, s.baseTax - 10))
                    .done("town", actions));
        }
        tabs.add(new BoardView.Tab("town", new ItemStack(Items.WRITABLE_BOOK), t("tab_town"), st.label(), town));

        // --- taxes
        List<BoardView.Entry> taxes = new ArrayList<>();
        long have = Economy.coinsIn(player);
        E pay = new E("pay", t("pay")).tag(pk.debt > 0 ? t("tag_owed", pk.debt) : t("tag_paid"));
        if (pk.debt > 0) pay.line(t("debt", pk.debt, pk.daysOwed).withStyle(ChatFormatting.DARK_RED));
        else pay.line(citizen ? t("no_debt") : t("tax_stranger"));
        pay.line(t("tax_rate_line", s.taxRate)).line(t("tax_desc"));
        pay.side(t("side_cost")).item(coinIcon(pk.debt), t("pay_owed", pk.debt)).item(coinIcon(have), t("pay_coins", have));
        pay.primary(t("btn_pay"), pk.debt > 0 && have > 0, () -> say(player, pay(data, player, def)));
        taxes.add(pay.done("taxes", actions));
        tabs.add(new BoardView.Tab("taxes", coinIcon(1), t("tab_taxes"), pk.debt > 0 ? t("tag_owed", pk.debt) : t("tag_paid"), taxes));

        // --- notices (events and threats)
        List<BoardView.Entry> notes = new ArrayList<>();
        int i = 0;
        for (KingdomsData.Event ev : new ArrayList<>(s.events)) {
            Economy.EventKind k = Economy.EventKind.of(ev.kind);
            if (k == null) continue;
            long left = Math.max(0, ev.endsDay - s.ecoDay);
            E n = new E("ev" + (i++), k.label().copy()).tag(t("days_left", left)).line(Component.translatable("notice.dragonfall_kingdoms." + k.key()));
            if (k.tag != null) {
                n.line(t("progress", ev.progress, ev.goal));
                n.side(t("side_wanted"));
                for (KingdomDef.Trade tr : def.trades()) {
                    if (tr.buy() || !k.tag.equals(tr.tag())) continue;
                    Item item = BuiltInRegistries.ITEM.getOptional(tr.item()).orElse(null);
                    if (item == null || n.items.size() >= 4) continue;
                    n.item(new ItemStack(item, Math.max(1, Math.min(99, tr.count()))), t("price_each", Economy.sellPrice(s, tr, st)));
                }
                n.primary(t("btn_hand_in"), true, () -> say(player, handIn(data, player, def, ev)));
            } else if (k.threat) {
                n.line(t("progress_kills", ev.progress, ev.goal));
                n.line(t("threat_where", ev.x, ev.z, (int) Math.round(Math.sqrt(player.distanceToSqr(ev.x, player.getY(), ev.z)))));
                if (!ev.what.isEmpty() && ev.what.contains(":")) n.line(t("threat_what", Component.translatable("structure." + ev.what.replace(':', '.'))));
                long reward = switch (k) {
                    case DRAGON_ROOST -> KConfig.THREAT_REWARD_DRAGON.get();
                    case MONSTER_LAIR -> KConfig.THREAT_REWARD_LAIR.get();
                    default -> KConfig.THREAT_REWARD_INFEST.get();
                };
                n.side(t("side_reward")).item(coinIcon(reward), t("spurs_shared", reward))
                        .item(new ItemStack(Items.NAME_TAG), t("rep_plus", KConfig.REP_EVENT_HELP.get()));
            } else {
                n.line(t("notice_only"));
            }
            notes.add(n.done("notices", actions));
        }
        if (notes.isEmpty()) notes.add(new E("none", t("no_notices")).line(t("no_notices_desc")).done("notices", actions));
        tabs.add(new BoardView.Tab("notices", new ItemStack(Items.MAP), t("tab_notices"), t("tag_open", s.events.size()), notes));

        // --- diplomacy
        List<BoardView.Entry> dip = new ArrayList<>();
        E rel = new E("relations", t("relations"));
        for (KingdomDef o : Diplomacy.placed(data)) {
            if (o == def) continue;
            rel.line(t("relation_line", o.name(), Diplomacy.get(data, def.id(), o.id()), Diplomacy.stanceLabel(Diplomacy.stance(data, def.id(), o.id()))));
        }
        dip.add(rel.done("diplomacy", actions));
        String[] letter = Diplomacy.letterIn(player);
        if (letter != null && letter[1].equals(def.id())) {
            dip.add(new E("deliver", t("deliver")).line(t("deliver_desc"))
                    .side(t("side_reward")).item(coinIcon(20), t("spurs", 20)).item(new ItemStack(Items.NAME_TAG), t("rep_plus", KConfig.REP_ENVOY.get()))
                    .primary(t("btn_deliver"), true, () -> { if (!Diplomacy.deliver(server, data, player, def)) say(player, t("no_letter")); })
                    .done("diplomacy", actions));
        } else if (hall && !def.isHorde()) {
            dip.add(new E("envoy", t("envoy")).line(t("envoy_lore"))
                    .side(t("side_reward")).item(coinIcon(20), t("spurs", 20)).item(new ItemStack(Items.NAME_TAG), t("rep_plus", KConfig.REP_ENVOY.get()))
                    .primary(t("btn_envoy"), rep >= 0, () -> {
                        if (rep < 0) { say(player, t("envoy_rep")); return; }
                        KingdomDef to = Diplomacy.envoy(server, data, player, def);
                        if (to == null) say(player, t("envoy_none"));
                        else player.sendSystemMessage(Component.translatable("msg.dragonfall_kingdoms.envoy_take", to.name()).withStyle(ChatFormatting.GOLD));
                    })
                    .done("diplomacy", actions));
        }
        tabs.add(new BoardView.Tab("diplomacy", new ItemStack(Items.SHIELD), t("tab_diplomacy"), foe != null ? t("tag_war") : t("tag_peace"), dip));

        // --- army
        List<BoardView.Entry> army = new ArrayList<>();
        if (foe != null) {
            boolean in = def.id().equals(data.levy.get(player.getUUID()));
            army.add(new E("levy", in ? t("levy_in") : t("levy")).tag(t("at_war", foe.name()))
                    .line(t("levy_lore")).line(citizen ? Component.empty() : t("levy_citizens"))
                    .primary(in ? t("btn_levy_leave") : t("btn_levy"), citizen, () -> {
                        if (def.id().equals(data.levy.get(player.getUUID()))) data.levy.remove(player.getUUID());
                        else {
                            data.levy.put(player.getUUID(), def.id());
                            player.sendSystemMessage(Component.translatable("msg.dragonfall_kingdoms.levy_joined", def.name()).withStyle(ChatFormatting.GOLD));
                        }
                        data.setDirty();
                    })
                    .done("army", actions));
        } else {
            army.add(new E("peace", t("army_peace")).line(t("army_peace_desc")).line(t("army_size", s.army)).done("army", actions));
        }
        tabs.add(new BoardView.Tab("army", new ItemStack(Items.IRON_SWORD), t("tab_army"), foe != null ? t("tag_war") : t("tag_peace"), army));

        // --- news
        boolean off = data.newsOff.contains(player.getUUID());
        List<BoardView.Entry> news = new ArrayList<>();
        news.add(new E("news", off ? t("news_off_title") : t("news_on_title")).line(t("news_desc"))
                .primary(off ? t("btn_news_on") : t("btn_news_off"), true, () -> {
                    if (data.newsOff.contains(player.getUUID())) data.newsOff.remove(player.getUUID());
                    else data.newsOff.add(player.getUUID());
                    data.setDirty();
                })
                .done("news", actions));
        tabs.add(new BoardView.Tab("news", new ItemStack(off ? Items.GRAY_DYE : Items.BELL), t("tab_news"), off ? t("tag_off") : t("tag_on"), news));

        Component title = Component.translatable(hall ? "board.dragonfall_kingdoms.title_hall" : "board.dragonfall_kingdoms.title_gate", def.name());
        Component header = pk.debt > 0 ? t("header_debt", st.label(), rep, pk.debt) : t("header", st.label(), rep);
        return new Built(new BoardView(pos, hall, def.color(), title, header, tabs), actions);
    }

    /** Fallback for a client without this mod's screen: every entry is a slot, clicking it presses its first button. */
    static final class Menu extends ChestMenu {
        private final SimpleContainer box;
        private final KingdomDef def;
        private final BlockPos pos;
        private final boolean hall;
        private final Map<Integer, Runnable> slots = new HashMap<>();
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
                Runnable r = slots.get(slot);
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

        private void refresh() {
            slots.clear();
            box.clearContent();
            Built b = build(player, def, pos, hall);
            int slot = 0;
            for (BoardView.Tab tab : b.view().tabs()) {
                for (BoardView.Entry e : tab.entries()) {
                    if (slot >= 27) break;
                    ItemStack st = tab.icon().copyWithCount(1);
                    st.set(DataComponents.CUSTOM_NAME, e.title().copy().withStyle(x -> x.withItalic(false)));
                    List<Component> lore = new ArrayList<>();
                    for (Component c : e.lines()) lore.add(c.copy().withStyle(x -> x.withItalic(false).withColor(x.getColor() == null ? net.minecraft.network.chat.TextColor.fromLegacyFormat(ChatFormatting.GRAY) : x.getColor())));
                    if (e.primaryOn()) lore.add(e.primary().copy().withStyle(ChatFormatting.YELLOW));
                    st.set(DataComponents.LORE, new ItemLore(lore));
                    box.setItem(slot, st);
                    Runnable r = b.actions().get(tab.key() + "/" + e.key() + "/0");
                    if (r != null && e.primaryOn()) slots.put(slot, r);
                    slot++;
                }
            }
        }
    }

    private Boards() {}
}
