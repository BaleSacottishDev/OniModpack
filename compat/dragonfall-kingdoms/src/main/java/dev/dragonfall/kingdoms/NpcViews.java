package dev.dragonfall.kingdoms;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.dragonfall.kingdoms.compat.Compat;
import dev.dragonfall.kingdoms.net.BoardAction;
import dev.dragonfall.kingdoms.net.BoardView;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The board-style screens of the town NPCs that don't just trade (kingdoms.60): the lord's jobs (the old Bounty
 * Board), the smith's enchanting for coins and the mercenary captain's hiring. They reuse the notice board screen;
 * the view's position is a marker (x = entity id, y = {@link #MARK_Y}) so the button comes back here.
 */
public final class NpcViews {
    public static final int MARK_Y = -2048;

    static BlockPos mark(KingdomNpc npc) {
        return new BlockPos(npc.getId(), MARK_Y, 0);
    }

    public static boolean isMark(BlockPos pos) {
        return pos.getY() == MARK_Y;
    }

    public static void open(ServerPlayer p, KingdomNpc npc, KingdomDef def) {
        if (!p.connection.hasChannel(BoardView.TYPE)) {
            p.sendSystemMessage(Component.translatable("manage.dragonfall_kingdoms.needs_client").withStyle(ChatFormatting.RED));
            return;
        }
        PacketDistributor.sendToPlayer(p, build(p, npc, def).view());
    }

    public static void act(ServerPlayer p, BoardAction a) {
        Entity e = p.serverLevel().getEntity(a.pos().getX());
        if (!(e instanceof KingdomNpc npc) || !npc.isAlive() || p.distanceToSqr(npc) > 64) return;
        KingdomDef def = KingdomDefs.get(npc.kingdom());
        if (def == null) return;
        KingdomsData data = KingdomsData.get(p.server);
        if (Reputation.status(data, p, def) == Status.ENEMY) return;
        Runnable r = build(p, npc, def).actions().get(a.tab() + "/" + a.entry() + "/" + a.button());
        if (r != null) {
            try {
                r.run();
            } catch (Exception ex) {
                DragonfallKingdoms.LOG.error("[Dragonfall] kingdoms: town NPC action failed: {}", ex.toString());
            }
        }
        Runnable instead = INSTEAD.remove(p.getUUID());
        if (instead != null) {
            CURRENT.put(p.getUUID(), npc);
            instead.run(); // another screen (trading, management) replaces this one
            CURRENT.remove(p.getUUID());
            return;
        }
        PacketDistributor.sendToPlayer(p, build(p, npc, def).view());
    }

    /** A button that opens another screen instead of refreshing this one. */
    private static final Map<java.util.UUID, Runnable> INSTEAD = new HashMap<>();
    private static final Map<java.util.UUID, KingdomNpc> CURRENT = new HashMap<>();

    private static java.util.Optional<KingdomNpc> npcOf(ServerPlayer p) {
        return java.util.Optional.ofNullable(CURRENT.get(p.getUUID()));
    }

    private static MutableComponent t(String key, Object... args) {
        return Component.translatable("npc.dragonfall_kingdoms." + key, args);
    }

    static Boards.Built build(ServerPlayer p, KingdomNpc npc, KingdomDef def) {
        KingdomsData data = KingdomsData.get(p.server);
        KingdomsData.State s = data.state(def.id());
        if (!s.ecoReady) Economy.init(s, def);
        Status st = Reputation.status(data, p, def);
        Map<String, Runnable> actions = new HashMap<>();
        List<BoardView.Tab> tabs = new ArrayList<>();
        TownRole role = TownRole.of(npc.role());
        Component header = t("header", st.label(), Reputation.get(data, p, def), Economy.coinsText(Economy.coinsIn(p)));
        switch (role) {
            case LORD -> lord(p, data, def, s, st, tabs, actions);
            case SMITH -> enchant(p, data, def, s, st, tabs, actions);
            case CAPTAIN -> hire(p, npc, data, def, s, st, tabs, actions);
            default -> {}
        }
        return new Boards.Built(new BoardView(mark(npc), false, def.color(), role.title(def), header, tabs), actions);
    }

    // ---------------------------------------------------------------- lord: jobs

    private static void lord(ServerPlayer p, KingdomsData data, KingdomDef def, KingdomsData.State s, Status st,
                             List<BoardView.Tab> tabs, Map<String, Runnable> actions) {
        List<BoardView.Entry> jobs = new ArrayList<>();
        int active = Bounties.active(s, p);
        for (Bounties.Bounty b : Bounties.visible(p)) {
            Boards.E e = new Boards.E(b.key(), Bounties.name(b)).side(t("reward"))
                    .item(Boards.coinIcon(b.reward()), Economy.coinsText(b.reward()));
            Item item = b.kill() ? null : BuiltInRegistries.ITEM.get(ResourceLocation.parse(b.target()));
            if (b.kill()) {
                EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.parse(b.target()));
                e.line(t("hunt", b.count(), type.getDescription()));
                int n = Bounties.progress(s, p, b);
                if (n < 0) {
                    e.tag(t("tag_open"));
                    e.primary(t("take"), active < Bounties.MAX_ACTIVE, () -> Bounties.take(data, s, p, b));
                    if (active >= Bounties.MAX_ACTIVE) e.line(t("too_many", Bounties.MAX_ACTIVE).withStyle(ChatFormatting.GRAY));
                } else {
                    e.tag(t("tag_progress", Math.min(n, b.count()), b.count()));
                    e.line(t("progress", Math.min(n, b.count()), b.count()));
                    e.primary(t("claim"), n >= b.count(), () -> Bounties.claim(data, def, s, p, b));
                    e.secondary(t("drop"), true, () -> Bounties.drop(data, s, p, b));
                }
            } else {
                int have = Boards.count(p, item);
                e.line(t("deliver", b.count(), item.getDescription()));
                e.line(t("you_have", have, b.count()));
                e.tag(have >= b.count() ? t("tag_ready") : t("tag_open"));
                e.primary(t("hand_in"), have >= b.count(), () -> Bounties.claim(data, def, s, p, b));
            }
            e.item(Bounties.icon(b), Component.empty());
            jobs.add(e.done("jobs", actions));
        }
        if (jobs.isEmpty()) jobs.add(new Boards.E("none", t("no_jobs")).done("jobs", actions));
        tabs.add(new BoardView.Tab("jobs", new ItemStack(Items.WRITABLE_BOOK), t("tab_jobs"), t("tag_active", active, Bounties.MAX_ACTIVE), jobs));

        List<BoardView.Entry> town = new ArrayList<>();
        Boards.E hello = new Boards.E("hello", def.name().copy().withColor(def.color())).tag(st.label())
                .line(t("lord_greeting." + st.name().toLowerCase()))
                .line(t("lord_board"));
        hello.primary(t("shop"), true, () -> INSTEAD.put(p.getUUID(), () -> npcOf(p).ifPresent(n -> n.openShop(p))));
        java.util.UUID fam = Family.id(data, p);
        if (fam.equals(s.ruler)) hello.secondary(t("manage"), true, () -> INSTEAD.put(p.getUUID(), () -> Manage.open(p)));
        town.add(hello.done("town", actions));
        tabs.add(new BoardView.Tab("town", new ItemStack(Items.WHITE_BANNER), t("tab_town"), st.label(), town));
    }

    // ---------------------------------------------------------------- smith: enchanting for coins

    record Offer(int level, int price) {}

    private static List<Offer> offers(String key, int[][] def) {
        List<Offer> out = new ArrayList<>();
        Shops.RoleDef rd = Shops.role(TownRole.SMITH);
        if (rd != null && rd.extra().has(key)) {
            for (JsonElement e : rd.extra().getAsJsonArray(key)) {
                JsonObject o = e.getAsJsonObject();
                out.add(new Offer(GsonHelper.getAsInt(o, "level", 10), GsonHelper.getAsInt(o, "price", 64)));
            }
        }
        if (out.isEmpty()) for (int[] d : def) out.add(new Offer(d[0], d[1]));
        return out;
    }

    static int dayCount(KingdomsData.State s, String what) {
        String k = what + "@" + s.ecoDay;
        return s.shop.getInt(k);
    }

    static void bump(KingdomsData data, KingdomsData.State s, String what) {
        String k = what + "@" + s.ecoDay;
        s.shop.putInt(k, s.shop.getInt(k) + 1);
        for (String old : new java.util.HashSet<>(s.shop.getAllKeys())) {
            int at = old.lastIndexOf('@');
            if (at > 0 && !old.endsWith("@" + s.ecoDay)) s.shop.remove(old);
        }
        data.setDirty();
    }

    private static List<EnchantmentInstance> roll(ServerPlayer p, KingdomsData.State s, ItemStack stack, int level, int used) {
        var reg = p.server.registryAccess().registryOrThrow(Registries.ENCHANTMENT);
        var set = reg.getTag(EnchantmentTags.IN_ENCHANTING_TABLE);
        if (set.isEmpty()) return List.of();
        long seed = (p.getUUID().hashCode() * 31L + s.ecoDay) * 31L + BuiltInRegistries.ITEM.getKey(stack.getItem()).hashCode() * 7L + used * 1013L + level;
        return EnchantmentHelper.selectEnchantment(RandomSource.create(seed), stack, level, set.get().stream());
    }

    private static void enchant(ServerPlayer p, KingdomsData data, KingdomDef def, KingdomsData.State s, Status st,
                                List<BoardView.Tab> tabs, Map<String, Runnable> actions) {
        List<BoardView.Entry> list = new ArrayList<>();
        ItemStack held = p.getItemInHand(InteractionHand.MAIN_HAND);
        String who = "ench/" + p.getUUID();
        int used = dayCount(s, who);
        int max = KConfig.NPC_ENCHANTS_PER_DAY.get();
        boolean canHold = !held.isEmpty() && held.isEnchantable() && !held.is(Items.BOOK);
        if (!canHold) {
            list.add(new Boards.E("hold", t("enchant_hold")).line(t("enchant_how")).done("enchant", actions));
        } else if (used >= max) {
            list.add(new Boards.E("limit", t("enchant_limit", max)).done("enchant", actions));
        } else {
            int i = 0;
            for (Offer o : offers("enchant", new int[][] {{10, 64}, {20, 192}, {30, 512}})) {
                int price = Math.max(1, (int) Math.ceil(o.price() * st.priceFactor));
                List<EnchantmentInstance> got = roll(p, s, held, o.level(), used);
                Boards.E e = new Boards.E("e" + i++, t("enchant_level", o.level())).tag(Economy.coinsText(price))
                        .side(t("price")).item(Boards.coinIcon(price), Economy.coinsText(price));
                for (EnchantmentInstance in : got) e.line(Enchantment.getFullname(in.enchantment, in.level));
                if (got.isEmpty()) e.line(t("enchant_nothing").withStyle(ChatFormatting.GRAY));
                boolean afford = Economy.coinsIn(p) >= price;
                if (!afford) e.line(t("not_enough").withStyle(ChatFormatting.RED));
                e.primary(t("enchant_do"), afford && !got.isEmpty(), () -> {
                    ItemStack now = p.getItemInHand(InteractionHand.MAIN_HAND);
                    if (now != held || !now.isEnchantable() || dayCount(s, who) != used) return;
                    if (!Economy.spend(p, price)) return;
                    for (EnchantmentInstance in : got) now.enchant(in.enchantment, in.level);
                    bump(data, s, who);
                    s.treasury += price;
                    Reputation.add(data, p, def, KConfig.REP_TRADE.get());
                    p.serverLevel().playSound(null, p.blockPosition(), net.minecraft.sounds.SoundEvents.ENCHANTMENT_TABLE_USE, net.minecraft.sounds.SoundSource.PLAYERS, 1F, 1F);
                    DragonfallKingdoms.LOG.info("[Dragonfall] kingdoms: {} enchanted {} at {} (level {}, {} spurs)", p.getGameProfile().getName(), BuiltInRegistries.ITEM.getKey(now.getItem()), def.id(), o.level(), price);
                });
                e.item(held.copyWithCount(1), Component.empty());
                list.add(e.done("enchant", actions));
            }
        }
        tabs.add(new BoardView.Tab("enchant", new ItemStack(Items.ENCHANTING_TABLE), t("tab_enchant"), t("tag_uses", Math.max(0, max - used), max), list));
    }

    // ---------------------------------------------------------------- captain: hiring

    record Hire(String key, ResourceLocation entity, int price, double rare, Status min) {}

    static List<Hire> hires() {
        List<Hire> out = new ArrayList<>();
        Shops.RoleDef rd = Shops.role(TownRole.CAPTAIN);
        if (rd == null || !rd.extra().has("hire")) return out;
        int i = 0;
        for (JsonElement e : rd.extra().getAsJsonArray("hire")) {
            JsonObject o = e.getAsJsonObject();
            String min = GsonHelper.getAsString(o, "min", "");
            out.add(new Hire("h" + i++, ResourceLocation.parse(GsonHelper.getAsString(o, "entity")), GsonHelper.getAsInt(o, "price"),
                    GsonHelper.getAsDouble(o, "rare", 0), "citizen".equals(min) ? Status.CITIZEN : Status.STRANGER));
        }
        return out;
    }

    private static void hire(ServerPlayer p, KingdomNpc npc, KingdomsData data, KingdomDef def, KingdomsData.State s, Status st,
                             List<BoardView.Tab> tabs, Map<String, Runnable> actions) {
        List<BoardView.Entry> list = new ArrayList<>();
        int hired = dayCount(s, "hire");
        int max = KConfig.NPC_HIRES_PER_DAY.get();
        boolean friendly = st.ordinal() >= Status.CITIZEN.ordinal() || Reputation.get(data, p, def) >= Shops.FRIENDLY;
        if (!Compat.RECRUITS) {
            list.add(new Boards.E("none", t("hire_no_mod")).done("hire", actions));
        } else if (!friendly) {
            list.add(new Boards.E("none", t("hire_not_friendly", Shops.FRIENDLY)).done("hire", actions));
        } else {
            for (Hire h : hires()) {
                if (h.rare() > 0 && new java.util.Random(Shops.seed(def, s.ecoDay, "hire/" + h.key())).nextDouble() >= h.rare()) continue;
                EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getOptional(h.entity()).orElse(null);
                if (type == null) continue;
                if (st.ordinal() < h.min().ordinal()) continue;
                int price = Math.max(1, (int) Math.ceil(h.price() * st.priceFactor));
                Boards.E e = new Boards.E(h.key(), type.getDescription().copy()).tag(Economy.coinsText(price))
                        .side(t("price")).item(Boards.coinIcon(price), Economy.coinsText(price));
                if (h.rare() > 0) e.line(t("hire_rare").withStyle(ChatFormatting.GOLD));
                e.line(t("hire_line"));
                boolean afford = Economy.coinsIn(p) >= price;
                if (!afford) e.line(t("not_enough").withStyle(ChatFormatting.RED));
                boolean left = hired < max && s.army > 0;
                e.primary(t("hire_do"), afford && left, () -> {
                    if (dayCount(s, "hire") >= max || s.army <= 0) return;
                    if (h.rare() > 0 && dayCount(s, "hire/" + h.key()) > 0) return;
                    if (!Economy.spend(p, price)) return;
                    Mob m = spawnHire(p, npc, type);
                    if (m == null || !Compat.hireFor(m, p)) {
                        if (m != null) m.discard();
                        Economy.giveCoins(p, price);
                        p.sendSystemMessage(t("hire_failed").withStyle(ChatFormatting.RED));
                        return;
                    }
                    bump(data, s, "hire");
                    if (h.rare() > 0) bump(data, s, "hire/" + h.key());
                    s.army = Math.max(0, s.army - 1);
                    s.treasury += price;
                    Reputation.add(data, p, def, KConfig.REP_TRADE.get());
                    DragonfallKingdoms.LOG.info("[Dragonfall] kingdoms: {} hired a {} at {} ({} spurs)", p.getGameProfile().getName(), h.entity(), def.id(), price);
                });
                list.add(e.done("hire", actions));
            }
            if (list.isEmpty()) list.add(new Boards.E("none", t("hire_none")).done("hire", actions));
        }
        tabs.add(new BoardView.Tab("hire", new ItemStack(Items.IRON_SWORD), t("tab_hire"), t("tag_hires", Math.max(0, max - hired), max), list));
    }

    private static Mob spawnHire(ServerPlayer p, KingdomNpc npc, EntityType<?> type) {
        ServerLevel level = p.serverLevel();
        Entity e = type.create(level);
        if (!(e instanceof Mob m)) {
            if (e != null) e.discard();
            return null;
        }
        m.moveTo(npc.getX() + 0.5, npc.getY(), npc.getZ() + 0.5, npc.getYRot(), 0F);
        try {
            m.finalizeSpawn(level, level.getCurrentDifficultyAt(npc.blockPosition()), MobSpawnType.EVENT, null);
        } catch (Exception ex) {
            DragonfallKingdoms.LOG.debug("[Dragonfall] kingdoms: finalizeSpawn of hire failed: {}", ex.toString());
        }
        m.setPersistenceRequired();
        if (!level.addFreshEntity(m)) return null;
        return m;
    }

    private NpcViews() {}
}
