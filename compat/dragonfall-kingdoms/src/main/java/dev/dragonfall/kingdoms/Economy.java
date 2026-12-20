package dev.dragonfall.kingdoms;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.Iterator;
import java.util.Locale;

/**
 * Phase 2: the kingdoms' economy as numbers (no extra live NPCs). Once per in-game day every kingdom produces and
 * eats food, makes and uses materials, collects taxes and pays its army, and its satisfaction and size move with it.
 * Players pay taxes (counted only while online), help in events and can petition for nobility.
 */
public final class Economy {
    public enum EventKind {
        FOOD_SHORTAGE("food"), MATERIAL_SHORTAGE("material"), FESTIVAL(null), TAX_RAISE(null), TAX_CUT(null),
        DRAGON_ROOST(null, true), MONSTER_LAIR(null, true), INFESTATION(null, true),
        // seasonal events (round C): harvest festival in autumn, blizzard in winter, drought and plague in summer
        HARVEST_FESTIVAL(null), BLIZZARD(null), DROUGHT("food"), PLAGUE(null);

        /** Merchant tag the event is about (shortages), or null. */
        public final String tag;
        /** A threat: solved by killing (see {@link Threats}), not by trading. */
        public final boolean threat;

        EventKind(String tag) { this(tag, false); }

        EventKind(String tag, boolean threat) { this.tag = tag; this.threat = threat; }

        public String key() { return name().toLowerCase(Locale.ROOT); }

        public Component label() { return Component.translatable("event.dragonfall_kingdoms." + key()); }

        public static EventKind of(String s) {
            try { return valueOf(s); } catch (Exception e) { return null; }
        }
    }

    // ---------------------------------------------------------------- stocks and prices

    /** Food price factor of the current season, refreshed once a day and at start-up. */
    static double seasonPrice = 1.0;

    public static long cap(KingdomsData.State s) {
        return Math.max(100, s.population / 2);
    }

    /** 0..1 fill level of a tagged stock; goods are always "normal" (0.5). */
    public static double level(KingdomsData.State s, String tag) {
        if ("food".equals(tag)) return Math.min(1.0, s.food / (double) cap(s));
        if ("material".equals(tag)) return Math.min(1.0, s.materials / (double) cap(s));
        return 0.5;
    }

    private static double stockFactor(KingdomsData.State s, String tag) {
        double e = KConfig.PRICE_ELASTICITY.get();
        return 1.0 + e * (1.0 - 2.0 * level(s, tag));
    }

    public static boolean has(KingdomsData.State s, EventKind k) {
        for (KingdomsData.Event e : s.events) if (k.name().equals(e.kind)) return true;
        return false;
    }

    /** Price the player pays when buying from the kingdom. */
    public static int buyPrice(KingdomsData.State s, KingdomDef.Trade t, Status st) {
        double f = st.priceFactor * stockFactor(s, t.tag());
        if (has(s, EventKind.FESTIVAL) || has(s, EventKind.HARVEST_FESTIVAL)) f *= 0.8;
        if ("food".equals(t.tag())) f *= seasonPrice;
        return Math.max(1, (int) Math.ceil(t.price() * f));
    }

    /** Price the kingdom pays when the player sells to it. */
    public static int sellPrice(KingdomsData.State s, KingdomDef.Trade t, Status st) {
        double f = stockFactor(s, t.tag()) / st.priceFactor;
        if ("food".equals(t.tag())) f *= seasonPrice;
        for (KingdomsData.Event e : s.events) {
            EventKind k = EventKind.of(e.kind);
            if (k != null && k.tag != null && k.tag.equals(t.tag())) f *= 1.25;
        }
        return Math.max(1, (int) Math.floor(t.price() * f));
    }

    /** Whether the kingdom can currently sell (has stock) or buy (has coins and room). */
    public static boolean available(KingdomsData.State s, KingdomDef.Trade t, int price) {
        if (t.buy()) {
            if ("food".equals(t.tag())) return s.food >= t.count();
            if ("material".equals(t.tag())) return s.materials >= t.count();
            return true;
        }
        if (s.treasury < price) return false;
        return level(s, t.tag()) < 1.0 || !"food".equals(t.tag()) && !"material".equals(t.tag());
    }

    /** A trade went through: stocks, treasury, events. */
    public static void traded(MinecraftServer server, KingdomsData data, KingdomDef def, ServerPlayer p, KingdomDef.Trade t, int price) {
        KingdomsData.State s = data.state(def.id());
        if (!s.ecoReady) init(s, def);
        long cap = cap(s);
        if (t.buy()) {
            s.treasury += price;
            if ("food".equals(t.tag())) s.food = Math.max(0, s.food - t.count());
            if ("material".equals(t.tag())) s.materials = Math.max(0, s.materials - t.count());
        } else {
            s.treasury = Math.max(0, s.treasury - price);
            if ("food".equals(t.tag())) s.food = Math.min(cap, s.food + t.count());
            if ("material".equals(t.tag())) s.materials = Math.min(cap, s.materials + t.count());
        }
        for (Iterator<KingdomsData.Event> it = s.events.iterator(); it.hasNext(); ) {
            KingdomsData.Event e = it.next();
            EventKind k = EventKind.of(e.kind);
            if (k == null) continue;
            if ((k == EventKind.FESTIVAL || k == EventKind.HARVEST_FESTIVAL) && !e.rewarded.contains(p.getUUID())) {
                e.rewarded.add(p.getUUID());
                Reputation.add(data, p, def, 5);
            }
            if (k.tag != null && !t.buy() && k.tag.equals(t.tag())) {
                e.progress += t.count();
                long mine = e.helpers.merge(p.getUUID(), (long) t.count(), Long::sum);
                if (mine >= Math.max(8, e.goal / 5) && e.rewarded.add(p.getUUID())) helped(data, def, p, k);
                if (e.progress >= e.goal) {
                    it.remove();
                    news(server, data, def, Component.translatable("news.dragonfall_kingdoms.resolved", def.name(), k.label()));
                }
            }
        }
        data.setDirty();
    }

    /** Service point, reputation, toast. */
    public static void helped(KingdomsData data, KingdomDef def, ServerPlayer p, EventKind k) {
        KingdomsData.PlayerK pk = data.player(Family.id(data, p), def.id());
        pk.service++;
        data.setDirty();
        p.sendSystemMessage(Component.translatable("msg.dragonfall_kingdoms.helped", def.name(), k.label(), KConfig.REP_EVENT_HELP.get(), pk.service)
                .withStyle(ChatFormatting.GREEN));
        Reputation.add(data, p, def, KConfig.REP_EVENT_HELP.get());
        Advancements.grant(p, "helped_event");
        nobleHint(data, p, def);
    }

    static void nobleHint(KingdomsData data, ServerPlayer p, KingdomDef def) {
        if (Reputation.status(data, p, def) != Status.CITIZEN) return;
        if (Reputation.get(data, p, def) < KConfig.REP_NOBLE.get() || data.player(Family.id(data, p), def.id()).service < KConfig.NOBLE_SERVICE.get()) return;
        p.sendSystemMessage(Component.translatable("msg.dragonfall_kingdoms.can_petition", def.name()));
    }

    // ---------------------------------------------------------------- daily simulation

    static void init(KingdomsData.State s, KingdomDef def) {
        s.ecoReady = true;
        s.treasury = def.eco().treasury();
        long cap = cap(s);
        s.food = cap * 6 / 10;
        s.materials = cap * 6 / 10;
        s.satisfaction = 60;
        s.taxRate = 100;
    }

    /** Once per in-game day for every placed kingdom. */
    public static void dailyAll(MinecraftServer server) {
        KingdomsData data = KingdomsData.get(server);
        Seasons.Season season = Seasons.current(server);
        seasonPrice = Seasons.foodPrice(season);
        for (KingdomsData.State s : data.kingdoms.values()) {
            KingdomDef def = KingdomDefs.get(s.id);
            if (def == null || !s.placed()) continue;
            try {
                daily(server, data, s, def);
            } catch (Exception ex) {
                DragonfallKingdoms.LOG.error("[Dragonfall] kingdoms: economy day of {} failed: {}", s.id, ex.toString());
            }
        }
        data.day++;
        try {
            Diplomacy.daily(server, data);
        } catch (Exception ex) {
            DragonfallKingdoms.LOG.error("[Dragonfall] kingdoms: diplomacy day failed: {}", ex.toString());
        }
        try {
            Caravans.daily(server, data);
        } catch (Exception ex) {
            DragonfallKingdoms.LOG.error("[Dragonfall] kingdoms: caravan day failed: {}", ex.toString());
        }
        try {
            Raids.daily(server, data);
        } catch (Exception ex) {
            DragonfallKingdoms.LOG.error("[Dragonfall] kingdoms: raid day failed: {}", ex.toString());
        }
        try {
            Tiers.daily(server, data);
        } catch (Exception ex) {
            DragonfallKingdoms.LOG.error("[Dragonfall] kingdoms: growth day failed: {}", ex.toString());
        }
        try {
            Threats.daily(server, data);
        } catch (Exception ex) {
            DragonfallKingdoms.LOG.error("[Dragonfall] kingdoms: threat day failed: {}", ex.toString());
        }
        try {
            Rule.daily(server, data);
        } catch (Exception ex) {
            DragonfallKingdoms.LOG.error("[Dragonfall] kingdoms: rule day failed: {}", ex.toString());
        }
        data.setDirty();
    }

    public static void daily(MinecraftServer server, KingdomsData data, KingdomsData.State s, KingdomDef def) {
        if (!s.ecoReady) init(s, def);
        // the day's supply figures for the management screen (kingdoms.34)
        s.soldierFoodDay = s.soldierFoodToday; s.depotFoodDay = s.depotFoodToday; s.soldiersFedDay = s.soldiersFedToday;
        s.soldierFoodToday = 0; s.depotFoodToday = 0; s.soldiersFedToday = 0;
        RandomSource rnd = server.overworld().random;
        KingdomDef.Eco e = def.eco();
        s.ecoDay++;
        long pop = s.population, army = s.army;
        long cap = cap(s);
        Seasons.Season season = Seasons.current(server);
        long made = Math.round(pop * e.foodMake() / 100.0 * Seasons.foodFactor(data, s, season));
        long eaten = Math.round((pop + army) * e.foodNeed() / 100.0 * Seasons.foodNeed(season));
        s.food = clamp(s.food + made - eaten, 0, cap);
        long built = Math.round(pop * e.materialMake() / 100.0 * Seasons.materialFactor(data, s));
        s.materials = clamp(s.materials + built - pop * e.materialNeed() / 100, 0, cap);
        long income = pop * e.taxPer100() / 100 * s.taxRate / 100 + army * e.raidPer100() / 100;
        long upkeep = army * e.upkeepPer100() / 100;
        if (s.ruler != null) {
            long share = income * KConfig.RULER_SHARE.get() / 100;
            s.rulerPurse += share;
            income -= share;
        }
        s.treasury = Math.max(0, s.treasury + income - upkeep);
        // imports from abroad (2 spurs a unit) keep a low stock near 30% while the treasury can pay
        s.food += importStock(s, s.food, cap);
        s.materials += importStock(s, s.materials, cap);
        double food = level(s, "food"), mat = level(s, "material");

        int target = (int) Math.round(35 + 40 * food + 15 * mat - (s.taxRate - 100) / 4.0 + (has(s, EventKind.FESTIVAL) ? 15 : 0)
                + (has(s, EventKind.HARVEST_FESTIVAL) ? 10 : 0) - (has(s, EventKind.PLAGUE) ? 15 : 0) - (has(s, EventKind.DRAGON_ROOST) ? 5 : 0));
        int diff = target - s.satisfaction;
        s.satisfaction = (int) clamp(s.satisfaction + (diff == 0 ? 0 : diff / 4 != 0 ? diff / 4 : Integer.signum(diff)), 0, 100);

        if (food >= 0.25 && s.satisfaction >= 45) s.population = Math.min(def.population() * 3, Math.max(pop + 1, Math.round(pop * 1.006)));
        else if (food < 0.05 || s.satisfaction < 20) s.population = Math.max(def.population() / 2, Math.round(pop * 0.99));
        if (s.treasury >= upkeep * 20 && s.satisfaction >= 45) s.army = Math.min(def.army() * 3, Math.max(army + 1, Math.round(army * 1.004)));
        else if (s.treasury == 0) s.army = Math.max(def.army() / 2, Math.round(army * 0.99));
        // plague kills, a dragon at the roost drives people away (round C)
        if (has(s, EventKind.PLAGUE)) s.population = Math.max(def.population() / 2, Math.round(s.population * 0.99));
        if (has(s, EventKind.DRAGON_ROOST)) s.population = Math.max(def.population() / 2, Math.round(s.population * 0.995));
        s.prosperity = (int) Math.max(0, s.prosperity + Math.round((s.satisfaction - 50) / 10.0) + (food > 0.3 ? 1 : -1));

        // events end
        for (Iterator<KingdomsData.Event> it = s.events.iterator(); it.hasNext(); ) {
            KingdomsData.Event ev = it.next();
            if (ev.endsDay > s.ecoDay) continue;
            it.remove();
            EventKind k = EventKind.of(ev.kind);
            if (k == EventKind.TAX_RAISE || k == EventKind.TAX_CUT) s.taxRate = s.baseTax;
            if (k != null) news(server, data, def, Component.translatable("news.dragonfall_kingdoms.ended", def.name(), k.label()));
        }
        // events start (at most one per day)
        EventKind start = null;
        double chance = KConfig.EVENT_CHANCE.get();
        if ((food < 0.2 || food < 0.35 && rnd.nextDouble() < chance) && !has(s, EventKind.FOOD_SHORTAGE) && def.joinable()) start = EventKind.FOOD_SHORTAGE;
        else if ((mat < 0.2 || mat < 0.35 && rnd.nextDouble() < chance) && !has(s, EventKind.MATERIAL_SHORTAGE) && def.joinable()) start = EventKind.MATERIAL_SHORTAGE;
        else if (rnd.nextDouble() < KConfig.EVENT_CHANCE.get() && def.joinable()) {
            if (s.satisfaction >= 65 && food >= 0.5 && !has(s, EventKind.FESTIVAL)) start = EventKind.FESTIVAL;
            else if (s.treasury < upkeep * 5 && !has(s, EventKind.TAX_RAISE) && !has(s, EventKind.TAX_CUT)) start = EventKind.TAX_RAISE;
            else if (s.treasury > Math.max(1, upkeep) * 30 && s.satisfaction < 50 && !has(s, EventKind.TAX_RAISE) && !has(s, EventKind.TAX_CUT)) start = EventKind.TAX_CUT;
        }
        if (start == null && def.joinable() && rnd.nextDouble() < KConfig.SEASON_EVENT_CHANCE.get()) start = seasonal(s, season, rnd);
        if (start != null) startEvent(server, data, s, def, start, 1 + rnd.nextInt(3));
        DragonfallKingdoms.LOG.debug("[Dragonfall] kingdoms: day {} {} pop {} army {} treasury {} food {}/{} materials {}/{} satisfaction {} tax {}% events {}",
                s.ecoDay, s.id, s.population, s.army, s.treasury, s.food, cap, s.materials, cap, s.satisfaction, s.taxRate, s.events.size());
    }

    /** The season's own event, if it is not running already. */
    private static EventKind seasonal(KingdomsData.State s, Seasons.Season season, RandomSource rnd) {
        EventKind k = switch (season) {
            case AUTUMN -> EventKind.HARVEST_FESTIVAL;
            case WINTER -> EventKind.BLIZZARD;
            case SUMMER -> rnd.nextInt(4) == 0 ? EventKind.PLAGUE : EventKind.DROUGHT;
            default -> null;
        };
        return k == null || has(s, k) ? null : k;
    }

    private static long importStock(KingdomsData.State s, long stock, long cap) {
        long need = cap * 3 / 10 - stock;
        if (need <= 0) return 0;
        long buy = Math.min(Math.min(need, cap / 5), s.treasury / 2);
        if (buy <= 0) return 0;
        s.treasury -= buy * 2;
        return buy;
    }

    public static void startEvent(MinecraftServer server, KingdomsData data, KingdomsData.State s, KingdomDef def, EventKind k, int days) {
        KingdomsData.Event ev = new KingdomsData.Event();
        ev.kind = k.name();
        ev.endsDay = s.ecoDay + days;
        ev.goal = k.tag != null ? Math.max(32, cap(s) * 3 / 10) : k.threat ? Threats.goal(k) : 0;
        if (k.threat) Threats.locate(s, def, k, ev);
        s.events.add(ev);
        if (k == EventKind.TAX_RAISE) s.taxRate = s.baseTax * 3 / 2;
        if (k == EventKind.TAX_CUT) s.taxRate = s.baseTax / 2;
        data.setDirty();
        DragonfallKingdoms.LOG.info("[Dragonfall] kingdoms: event {} in {} for {} day(s)", k.key(), def.id(), days);
        news(server, data, def, Component.translatable("news.dragonfall_kingdoms." + k.key(), def.name(), days, ev.goal, ev.x, ev.z));
    }

    /** Chat news to players who visited the kingdom and did not turn news off. */
    public static void news(MinecraftServer server, KingdomsData data, KingdomDef def, Component msg) {
        Component line = Component.translatable("news.dragonfall_kingdoms.prefix").withStyle(ChatFormatting.GOLD).append(" ").append(msg);
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            if (data.newsOff.contains(p.getUUID())) continue;
            var m = data.players.get(Family.id(data, p));
            KingdomsData.PlayerK pk = m == null ? null : m.get(def.id());
            if (pk != null && pk.visited) p.sendSystemMessage(line);
        }
    }

    /** Chat news to every online player who did not turn news off (wars, conquests). */
    static void newsAll(MinecraftServer server, KingdomsData data, Component msg) {
        Component line = Component.translatable("news.dragonfall_kingdoms.prefix").withStyle(ChatFormatting.GOLD).append(" ").append(msg);
        for (ServerPlayer p : server.getPlayerList().getPlayers()) if (!data.newsOff.contains(p.getUUID())) p.sendSystemMessage(line);
    }

    // ---------------------------------------------------------------- taxes

    private static final java.util.Map<java.util.UUID, Integer> TAX_SEEN = new java.util.HashMap<>();

    /** Called every second for every online player: a tax day passes after taxDayTicks of play. */
    public static void onlineTick(MinecraftServer server, KingdomsData data, ServerPlayer p, int ticks) {
        // a family's tax clock runs once per second however many members are online
        java.util.UUID fam = Family.id(data, p);
        int now = server.getTickCount();
        Integer last = TAX_SEEN.put(fam, now);
        if (last != null && now - last < 10) return;
        int t = data.onlineTicks.merge(fam, ticks, Integer::sum);
        if (t < KConfig.TAX_DAY_TICKS.get()) return;
        data.onlineTicks.put(fam, t - KConfig.TAX_DAY_TICKS.get());
        data.setDirty();
        for (KingdomDef def : KingdomDefs.all()) {
            try {
                taxDay(server, data, p, def);
            } catch (Exception ex) {
                DragonfallKingdoms.LOG.error("[Dragonfall] kingdoms: tax day of {} in {} failed: {}", p.getGameProfile().getName(), def.id(), ex.toString());
            }
        }
    }

    static void taxDay(MinecraftServer server, KingdomsData data, ServerPlayer p, KingdomDef def) {
        Status st = Reputation.status(data, p, def);
        if (st != Status.CITIZEN && st != Status.NOBLE) return;
        KingdomsData.State s = data.state(def.id());
        if (!s.ecoReady) init(s, def);
        KingdomsData.PlayerK pk = data.player(Family.id(data, p), def.id());
        long amount = (long) (st == Status.NOBLE ? KConfig.TAX_NOBLE.get() : KConfig.TAX_CITIZEN.get()) * s.taxRate / 100;
        if (pk.debt > 0) pk.daysOwed++;
        pk.debt += amount;
        pk.taxDays++;
        if (st == Status.NOBLE && s.treasury >= KConfig.NOBLE_STIPEND.get() && KConfig.NOBLE_STIPEND.get() > 0) {
            s.treasury -= KConfig.NOBLE_STIPEND.get();
            giveCoins(p, KConfig.NOBLE_STIPEND.get());
            p.sendSystemMessage(Component.translatable("msg.dragonfall_kingdoms.stipend", def.name(), KConfig.NOBLE_STIPEND.get()));
        }
        data.setDirty();
        if (pk.daysOwed >= KConfig.DEBT_DEMOTE_DAYS.get()) {
            pk.debt = 0;
            pk.daysOwed = 0;
            Reputation.setRank(data, p, def, Status.STRANGER);
            p.sendSystemMessage(Component.translatable("msg.dragonfall_kingdoms.debt_demoted", def.name()).withStyle(ChatFormatting.RED));
            return;
        }
        // no reminder: a citizen checks the notice board (town hall or a gate) for what they owe
        if (pk.daysOwed > KConfig.DEBT_GRACE_DAYS.get()) Reputation.add(data, p, def, KConfig.REP_DEBT_PER_DAY.get());
    }

    /** Pays as much of the debt as the coins in the inventory cover. Returns spurs paid. */
    public static long pay(MinecraftServer server, KingdomsData data, ServerPlayer p, KingdomDef def) {
        KingdomsData.PlayerK pk = data.player(Family.id(data, p), def.id());
        if (pk.debt <= 0) return 0;
        long have = coinsIn(p);
        if (have <= 0) return 0;
        long paid = Math.min(have, pk.debt);
        removeCoins(p);
        giveCoins(p, have - paid);
        pk.debt -= paid;
        KingdomsData.State s = data.state(def.id());
        s.treasury += paid;
        if (pk.debt == 0) {
            pk.daysOwed = 0;
            pk.paidDays = pk.taxDays;
            if (pk.paidDays >= 7) Advancements.grant(p, "taxes_7");
            for (KingdomsData.Event e : s.events) {
                if (EventKind.TAX_RAISE.name().equals(e.kind) && e.rewarded.add(p.getUUID())) helped(data, def, p, EventKind.TAX_RAISE);
            }
        }
        data.setDirty();
        return paid;
    }

    public static boolean petition(KingdomsData data, ServerPlayer p, KingdomDef def) {
        Reputation.setRank(data, p, def, Status.NOBLE);
        return true;
    }

    // ---------------------------------------------------------------- coins

    private static int value(ItemStack st) {
        for (String[] c : KingdomNpc.COINS) {
            Item it = KingdomNpc.coin(c[0]);
            if (it != null && st.is(it)) return Integer.parseInt(c[1]);
        }
        return 0;
    }

    public static long coinsIn(ServerPlayer p) {
        long sum = 0;
        for (ItemStack st : p.getInventory().items) sum += (long) value(st) * st.getCount();
        return sum;
    }

    private static void removeCoins(ServerPlayer p) {
        var items = p.getInventory().items;
        for (int i = 0; i < items.size(); i++) if (value(items.get(i)) > 0) items.set(i, ItemStack.EMPTY);
        p.getInventory().setChanged();
    }

    /** Takes a price in spurs from the player's coins (gives change). False when they don't have enough. */
    public static boolean spend(ServerPlayer p, long price) {
        long have = coinsIn(p);
        if (have < price) return false;
        removeCoins(p);
        giveCoins(p, have - price);
        return true;
    }

    /** "1 Cog 2 Bevel" for a price in spurs. */
    public static Component coinsText(long spurs) {
        net.minecraft.network.chat.MutableComponent out = Component.empty();
        boolean first = true;
        for (String[] c : KingdomNpc.COINS) {
            Item it = KingdomNpc.coin(c[0]);
            long v = Long.parseLong(c[1]);
            long n = spurs / v;
            if (n <= 0 || it == null) continue;
            spurs -= n * v;
            if (!first) out.append(" ");
            out.append(n + " ").append(it.getDescription());
            first = false;
        }
        return first ? Component.literal("0") : out;
    }

    /** Gives spurs as the largest coins, dropping what does not fit. */
    public static void giveCoins(ServerPlayer p, long spurs) {
        for (String[] c : KingdomNpc.COINS) {
            Item it = KingdomNpc.coin(c[0]);
            if (it == null) continue;
            long v = Long.parseLong(c[1]);
            long n = spurs / v;
            spurs -= n * v;
            while (n > 0) {
                int k = (int) Math.min(n, it.getDefaultMaxStackSize());
                ItemStack st = new ItemStack(it, k);
                if (!p.getInventory().add(st)) p.drop(st, false);
                n -= k;
            }
        }
    }

    // ---------------------------------------------------------------- display helpers

    static Component command(String cmd) {
        MutableComponent c = Component.literal(cmd).withStyle(s -> s.withColor(ChatFormatting.AQUA).withUnderlined(true)
                .withClickEvent(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, cmd))
                .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.literal(cmd))));
        return c;
    }

    public static Component stockBand(double level) {
        String k = level < 0.1 ? "starving" : level < 0.3 ? "short" : level < 0.7 ? "enough" : "plenty";
        ChatFormatting f = level < 0.1 ? ChatFormatting.RED : level < 0.3 ? ChatFormatting.GOLD : level < 0.7 ? ChatFormatting.WHITE : ChatFormatting.GREEN;
        return Component.translatable("band.dragonfall_kingdoms." + k).withStyle(f);
    }

    public static Component treasuryBand(KingdomsData.State s, KingdomDef def) {
        double r = s.treasury / (double) Math.max(1, def.eco().treasury());
        String k = s.treasury == 0 ? "empty" : r < 0.25 ? "poor" : r < 1.0 ? "modest" : r < 3.0 ? "rich" : "overflowing";
        return Component.translatable("band.dragonfall_kingdoms." + k);
    }

    static long clamp(long v, long lo, long hi) {
        return Math.max(lo, Math.min(hi, v));
    }

    private Economy() {}
}
