package dev.dragonfall.kingdoms;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.Arrays;
import java.util.Locale;

/**
 * /kingdoms list | info <id> | join <id> | leave <id> | pay <id> | petition <id> | events | news on|off
 * admin: /kingdoms place [id] [pos] | reset <id> | tp <id> | rep <player> <id> <value> | status <player> <id> <status>
 *        | sim <id> [step <days>] | event <id> <kind> [days] | debt <player> <id> <value> | service <player> <id> <value>
 */
public final class KingdomCommands {
    private static final SimpleCommandExceptionType UNKNOWN = new SimpleCommandExceptionType(Component.translatable("cmd.dragonfall_kingdoms.unknown"));
    private static final SuggestionProvider<CommandSourceStack> IDS = (c, b) -> SharedSuggestionProvider.suggest(KingdomDefs.all().stream().map(KingdomDef::id), b);
    private static final SuggestionProvider<CommandSourceStack> EVENTS = (c, b) -> SharedSuggestionProvider.suggest(Arrays.stream(Economy.EventKind.values()).map(Economy.EventKind::key), b);
    private static final SuggestionProvider<CommandSourceStack> STATUSES = (c, b) -> SharedSuggestionProvider.suggest(Arrays.stream(Status.values()).map(s -> s.name().toLowerCase(Locale.ROOT)), b);

    public static void register(CommandDispatcher<CommandSourceStack> d) {
        d.register(Commands.literal("kingdoms")
                .then(Commands.literal("list").executes(KingdomCommands::list))
                .then(Commands.literal("info").then(Commands.argument("id", StringArgumentType.word()).suggests(IDS).executes(KingdomCommands::info)))
                .then(Commands.literal("join").then(Commands.argument("id", StringArgumentType.word()).suggests(IDS).executes(KingdomCommands::join)))
                .then(Commands.literal("leave").then(Commands.argument("id", StringArgumentType.word()).suggests(IDS).executes(KingdomCommands::leave)))
                .then(Commands.literal("pay").then(Commands.argument("id", StringArgumentType.word()).suggests(IDS).executes(KingdomCommands::pay)))
                .then(Commands.literal("petition").then(Commands.argument("id", StringArgumentType.word()).suggests(IDS).executes(KingdomCommands::petition)))
                .then(Commands.literal("events").executes(KingdomCommands::events))
                .then(Commands.literal("news")
                        .then(Commands.literal("on").executes(c -> news(c, true)))
                        .then(Commands.literal("off").executes(c -> news(c, false))))
                .then(Commands.literal("sim").requires(s -> s.hasPermission(2))
                        .then(Commands.argument("id", StringArgumentType.word()).suggests(IDS).executes(c -> sim(c, 0))
                                .then(Commands.literal("step").executes(c -> sim(c, 1))
                                        .then(Commands.argument("days", IntegerArgumentType.integer(1, 365)).executes(c -> sim(c, IntegerArgumentType.getInteger(c, "days")))))))
                .then(Commands.literal("event").requires(s -> s.hasPermission(2))
                        .then(Commands.argument("id", StringArgumentType.word()).suggests(IDS)
                                .then(Commands.argument("kind", StringArgumentType.word()).suggests(EVENTS).executes(c -> event(c, 2))
                                        .then(Commands.argument("days", IntegerArgumentType.integer(1, 30)).executes(c -> event(c, IntegerArgumentType.getInteger(c, "days")))))))
                .then(Commands.literal("debt").requires(s -> s.hasPermission(2))
                        .then(Commands.argument("player", EntityArgument.player())
                                .then(Commands.argument("id", StringArgumentType.word()).suggests(IDS)
                                        .then(Commands.argument("value", IntegerArgumentType.integer(0)).executes(c -> setPlayerK(c, true))))))
                .then(Commands.literal("service").requires(s -> s.hasPermission(2))
                        .then(Commands.argument("player", EntityArgument.player())
                                .then(Commands.argument("id", StringArgumentType.word()).suggests(IDS)
                                        .then(Commands.argument("value", IntegerArgumentType.integer(0)).executes(c -> setPlayerK(c, false))))))
                .then(Commands.literal("place").requires(s -> s.hasPermission(2))
                        .executes(c -> placeAll(c))
                        .then(Commands.argument("id", StringArgumentType.word()).suggests(IDS)
                                .executes(c -> placeOne(c, null))
                                .then(Commands.argument("pos", BlockPosArgument.blockPos()).executes(c -> placeOne(c, BlockPosArgument.getBlockPos(c, "pos"))))))
                .then(Commands.literal("reset").requires(s -> s.hasPermission(2))
                        .then(Commands.argument("id", StringArgumentType.word()).suggests(IDS).executes(KingdomCommands::reset)))
                .then(Commands.literal("tp").requires(s -> s.hasPermission(2))
                        .then(Commands.argument("id", StringArgumentType.word()).suggests(IDS).executes(KingdomCommands::tp)))
                .then(Commands.literal("rep").requires(s -> s.hasPermission(2))
                        .then(Commands.argument("player", EntityArgument.player()).executes(KingdomCommands::showRep)
                                .then(Commands.argument("id", StringArgumentType.word()).suggests(IDS)
                                        .then(Commands.argument("value", IntegerArgumentType.integer()).executes(KingdomCommands::setRep)))))
                .then(Commands.literal("status").requires(s -> s.hasPermission(2))
                        .then(Commands.argument("player", EntityArgument.player())
                                .then(Commands.argument("id", StringArgumentType.word()).suggests(IDS)
                                        .then(Commands.argument("status", StringArgumentType.word()).suggests(STATUSES).executes(KingdomCommands::setStatus))))));
    }

    private static KingdomDef def(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        KingdomDef def = KingdomDefs.get(StringArgumentType.getString(c, "id"));
        if (def == null) throw UNKNOWN.create();
        return def;
    }

    private static String direction(BlockPos from, BlockPos to) {
        double a = Math.toDegrees(Math.atan2(to.getX() - from.getX(), from.getZ() - to.getZ()));
        String[] dirs = {"n", "ne", "e", "se", "s", "sw", "w", "nw"};
        return dirs[(int) Math.floorMod(Math.round(a / 45.0), 8)];
    }

    private static int list(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        KingdomsData data = KingdomsData.get(p.server);
        for (KingdomDef def : KingdomDefs.all()) {
            KingdomsData.State s = data.kingdoms.get(def.id());
            Component where;
            if (s == null || !s.placed()) {
                where = Component.translatable("cmd.dragonfall_kingdoms.not_placed");
            } else {
                int dist = (int) Math.round(Math.hypot(s.center.getX() - p.getX(), s.center.getZ() - p.getZ()) / 100.0) * 100;
                where = Component.translatable("cmd.dragonfall_kingdoms.where", dist,
                        Component.translatable("dir.dragonfall_kingdoms." + direction(p.blockPosition(), s.center)));
            }
            c.getSource().sendSuccess(() -> Component.translatable("cmd.dragonfall_kingdoms.list_line",
                    def.name().copy().withColor(def.color()), Reputation.status(data, p, def).label(), where), false);
        }
        return KingdomDefs.all().size();
    }

    private static int info(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        KingdomDef def = def(c);
        CommandSourceStack src = c.getSource();
        KingdomsData data = KingdomsData.get(src.getServer());
        KingdomsData.State s = data.kingdoms.get(def.id());
        long pop = s == null ? def.population() : s.population;
        long army = s == null ? def.army() : s.army;
        src.sendSuccess(() -> Component.translatable("cmd.dragonfall_kingdoms.info", def.name().copy().withColor(def.color()), pop, army,
                Component.translatable(def.joinable() ? "cmd.dragonfall_kingdoms.joinable" : "cmd.dragonfall_kingdoms.not_joinable")), false);
        if (s != null && s.placed()) {
            if (!s.ecoReady) Economy.init(s, def);
            src.sendSuccess(() -> Component.translatable("cmd.dragonfall_kingdoms.info_eco", Economy.treasuryBand(s, def),
                    Economy.stockBand(Economy.level(s, "food")), Economy.stockBand(Economy.level(s, "material")), s.satisfaction, s.taxRate), false);
            for (KingdomsData.Event ev : s.events) {
                Economy.EventKind k = Economy.EventKind.of(ev.kind);
                if (k == null) continue;
                long left = Math.max(0, ev.endsDay - s.ecoDay);
                src.sendSuccess(() -> k.tag != null
                        ? Component.translatable("cmd.dragonfall_kingdoms.event_goal_line", k.label(), left, ev.progress, ev.goal)
                        : Component.translatable("cmd.dragonfall_kingdoms.event_line", k.label(), left), false);
            }
        }
        if (src.getEntity() instanceof ServerPlayer p) {
            src.sendSuccess(() -> Component.translatable("cmd.dragonfall_kingdoms.your_rep", Reputation.get(data, p, def), Reputation.status(data, p, def).label()), false);
            KingdomsData.PlayerK pk = data.player(p.getUUID(), def.id());
            src.sendSuccess(() -> Component.translatable("cmd.dragonfall_kingdoms.your_dues", pk.debt, pk.daysOwed, pk.service, KConfig.NOBLE_SERVICE.get()), false);
        }
        if (src.hasPermission(2) && s != null && s.placed()) {
            src.sendSuccess(() -> Component.literal("center " + s.center.toShortString() + ", built " + s.buildIndex + "/" + s.layout.size()), false);
        }
        return 1;
    }

    private static int join(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        KingdomDef def = def(c);
        KingdomsData data = KingdomsData.get(p.server);
        if (!def.joinable()) {
            c.getSource().sendFailure(Component.translatable("cmd.dragonfall_kingdoms.join_closed", def.name()));
            return 0;
        }
        Status st = Reputation.status(data, p, def);
        if (st.ordinal() >= Status.CITIZEN.ordinal()) {
            c.getSource().sendFailure(Component.translatable("cmd.dragonfall_kingdoms.already", st.label()));
            return 0;
        }
        int rep = Reputation.get(data, p, def);
        if (st == Status.ENEMY || rep < KConfig.REP_CITIZEN.get()) {
            c.getSource().sendFailure(Component.translatable("cmd.dragonfall_kingdoms.join_need", KConfig.REP_CITIZEN.get(), rep));
            return 0;
        }
        Kingdoms.Hit hit = Kingdoms.at(p.server, p.serverLevel(), p.blockPosition());
        if (hit == null || hit.def() != def || hit.zone() == Kingdoms.Zone.BUFFER) {
            c.getSource().sendFailure(Component.translatable("cmd.dragonfall_kingdoms.join_there", def.name()));
            return 0;
        }
        Reputation.setRank(data, p, def, Status.CITIZEN);
        return 1;
    }

    private static int leave(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        KingdomDef def = def(c);
        KingdomsData data = KingdomsData.get(p.server);
        if (Reputation.status(data, p, def).ordinal() < Status.CITIZEN.ordinal()) return 0;
        KingdomsData.PlayerK pk = data.player(p.getUUID(), def.id());
        if (pk.debt > 0) {
            c.getSource().sendFailure(Component.translatable("cmd.dragonfall_kingdoms.leave_debt", pk.debt));
            return 0;
        }
        Reputation.setRank(data, p, def, Status.STRANGER);
        return 1;
    }

    private static int placeAll(CommandContext<CommandSourceStack> c) {
        int n = Kingdoms.placeAll(c.getSource().getServer());
        KingdomsData data = KingdomsData.get(c.getSource().getServer());
        data.autoPlacementDone = true;
        data.setDirty();
        c.getSource().sendSuccess(() -> Component.translatable("cmd.dragonfall_kingdoms.placed", n), true);
        return n;
    }

    private static int placeOne(CommandContext<CommandSourceStack> c, BlockPos at) throws CommandSyntaxException {
        KingdomDef def = def(c);
        boolean ok = Kingdoms.place(c.getSource().getServer(), def, at);
        c.getSource().sendSuccess(() -> Component.translatable("cmd.dragonfall_kingdoms.placed", ok ? 1 : 0), true);
        return ok ? 1 : 0;
    }

    private static int reset(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        KingdomDef def = def(c);
        KingdomsData data = KingdomsData.get(c.getSource().getServer());
        data.kingdoms.remove(def.id());
        LandPlanner.cancel(def.id());
        data.setDirty();
        c.getSource().sendSuccess(() -> Component.translatable("cmd.dragonfall_kingdoms.reset", def.name()), true);
        return 1;
    }

    private static int tp(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        KingdomDef def = def(c);
        KingdomsData.State s = KingdomsData.get(p.server).kingdoms.get(def.id());
        if (s == null || !s.placed()) {
            c.getSource().sendFailure(Component.translatable("cmd.dragonfall_kingdoms.not_placed"));
            return 0;
        }
        p.teleportTo(p.server.overworld(), s.center.getX() + 0.5, Math.max(s.center.getY(), 64) + 30, s.center.getZ() + 0.5, p.getYRot(), p.getXRot());
        return 1;
    }

    /** Admin: one player's reputation and status with every kingdom. */
    private static int showRep(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer p = EntityArgument.getPlayer(c, "player");
        KingdomsData data = KingdomsData.get(p.server);
        for (KingdomDef def : KingdomDefs.all()) {
            int rep = Reputation.get(data, p, def);
            Status st = Reputation.status(data, p, def);
            c.getSource().sendSuccess(() -> Component.translatable("cmd.dragonfall_kingdoms.rep_line", p.getDisplayName(), def.name(), rep, st.label()), false);
        }
        return 1;
    }

    private static int setRep(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer p = EntityArgument.getPlayer(c, "player");
        KingdomDef def = def(c);
        int v = IntegerArgumentType.getInteger(c, "value");
        Reputation.set(KingdomsData.get(p.server), p, def, v);
        c.getSource().sendSuccess(() -> Component.translatable("cmd.dragonfall_kingdoms.rep_set", p.getDisplayName(), def.name(), v), true);
        return 1;
    }

    private static int setStatus(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer p = EntityArgument.getPlayer(c, "player");
        KingdomDef def = def(c);
        Status st;
        try {
            st = Status.valueOf(StringArgumentType.getString(c, "status").toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw UNKNOWN.create();
        }
        KingdomsData data = KingdomsData.get(p.server);
        if (st != Status.ENEMY && Reputation.get(data, p, def) <= KConfig.REP_ENEMY.get()) Reputation.set(data, p, def, 0);
        Reputation.setRank(data, p, def, st);
        c.getSource().sendSuccess(() -> Component.translatable("cmd.dragonfall_kingdoms.status_set", p.getDisplayName(), def.name(), st.label()), true);
        return 1;
    }

    private static int pay(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        KingdomDef def = def(c);
        KingdomsData data = KingdomsData.get(p.server);
        KingdomsData.PlayerK pk = data.player(p.getUUID(), def.id());
        if (pk.debt <= 0) {
            c.getSource().sendFailure(Component.translatable("cmd.dragonfall_kingdoms.no_debt", def.name()));
            return 0;
        }
        long paid = Economy.pay(p.server, data, p, def);
        if (paid <= 0) {
            c.getSource().sendFailure(Component.translatable("cmd.dragonfall_kingdoms.no_coins", pk.debt));
            return 0;
        }
        c.getSource().sendSuccess(() -> Component.translatable("cmd.dragonfall_kingdoms.paid", paid, def.name(), pk.debt), false);
        return (int) Math.min(Integer.MAX_VALUE, paid);
    }

    private static int petition(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        KingdomDef def = def(c);
        KingdomsData data = KingdomsData.get(p.server);
        Status st = Reputation.status(data, p, def);
        if (st != Status.CITIZEN) {
            c.getSource().sendFailure(Component.translatable(st.ordinal() > Status.CITIZEN.ordinal() ? "cmd.dragonfall_kingdoms.already" : "cmd.dragonfall_kingdoms.petition_citizen", st.label()));
            return 0;
        }
        int rep = Reputation.get(data, p, def);
        KingdomsData.PlayerK pk = data.player(p.getUUID(), def.id());
        if (rep < KConfig.REP_NOBLE.get() || pk.service < KConfig.NOBLE_SERVICE.get() || pk.debt > 0) {
            c.getSource().sendFailure(Component.translatable("cmd.dragonfall_kingdoms.petition_need", KConfig.REP_NOBLE.get(), rep,
                    KConfig.NOBLE_SERVICE.get(), pk.service, pk.debt));
            return 0;
        }
        Economy.petition(data, p, def);
        return 1;
    }

    private static int events(CommandContext<CommandSourceStack> c) {
        KingdomsData data = KingdomsData.get(c.getSource().getServer());
        int n = 0;
        for (KingdomDef def : KingdomDefs.all()) {
            KingdomsData.State s = data.kingdoms.get(def.id());
            if (s == null) continue;
            for (KingdomsData.Event ev : s.events) {
                Economy.EventKind k = Economy.EventKind.of(ev.kind);
                if (k == null) continue;
                long left = Math.max(0, ev.endsDay - s.ecoDay);
                c.getSource().sendSuccess(() -> Component.translatable("cmd.dragonfall_kingdoms.events_line", def.name(), k.tag != null
                        ? Component.translatable("cmd.dragonfall_kingdoms.event_goal_line", k.label(), left, ev.progress, ev.goal)
                        : Component.translatable("cmd.dragonfall_kingdoms.event_line", k.label(), left)), false);
                n++;
            }
        }
        if (n == 0) c.getSource().sendSuccess(() -> Component.translatable("cmd.dragonfall_kingdoms.no_events"), false);
        return n;
    }

    private static int news(CommandContext<CommandSourceStack> c, boolean on) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        KingdomsData data = KingdomsData.get(p.server);
        if (on) data.newsOff.remove(p.getUUID());
        else data.newsOff.add(p.getUUID());
        data.setDirty();
        c.getSource().sendSuccess(() -> Component.translatable(on ? "cmd.dragonfall_kingdoms.news_on" : "cmd.dragonfall_kingdoms.news_off"), false);
        return 1;
    }

    /** Admin: exact economy numbers; with days > 0 runs that many economy days at once. */
    private static int sim(CommandContext<CommandSourceStack> c, int days) throws CommandSyntaxException {
        KingdomDef def = def(c);
        KingdomsData data = KingdomsData.get(c.getSource().getServer());
        KingdomsData.State s = data.kingdoms.get(def.id());
        if (s == null || !s.placed()) {
            c.getSource().sendFailure(Component.translatable("cmd.dragonfall_kingdoms.not_placed"));
            return 0;
        }
        if (!s.ecoReady) Economy.init(s, def);
        for (int i = 0; i < days; i++) Economy.daily(c.getSource().getServer(), data, s, def);
        data.setDirty();
        long cap = Economy.cap(s);
        StringBuilder ev = new StringBuilder();
        for (KingdomsData.Event e : s.events) ev.append(' ').append(e.kind.toLowerCase(Locale.ROOT)).append("(ends ").append(e.endsDay).append(", ").append(e.progress).append('/').append(e.goal).append(')');
        String line = String.format(Locale.ROOT, "%s day %d: population %d, army %d, treasury %d, food %d/%d, materials %d/%d, satisfaction %d, prosperity %d, tax %d%%, events:%s",
                def.id(), s.ecoDay, s.population, s.army, s.treasury, s.food, cap, s.materials, cap, s.satisfaction, s.prosperity, s.taxRate, ev.length() == 0 ? " none" : ev);
        c.getSource().sendSuccess(() -> Component.literal(line), false);
        DragonfallKingdoms.LOG.info("[Dragonfall] kingdoms sim: {}", line);
        return 1;
    }

    private static int event(CommandContext<CommandSourceStack> c, int days) throws CommandSyntaxException {
        KingdomDef def = def(c);
        Economy.EventKind k = Economy.EventKind.of(StringArgumentType.getString(c, "kind").toUpperCase(Locale.ROOT));
        if (k == null) throw UNKNOWN.create();
        KingdomsData data = KingdomsData.get(c.getSource().getServer());
        KingdomsData.State s = data.kingdoms.get(def.id());
        if (s == null || !s.placed()) {
            c.getSource().sendFailure(Component.translatable("cmd.dragonfall_kingdoms.not_placed"));
            return 0;
        }
        if (!s.ecoReady) Economy.init(s, def);
        Economy.startEvent(c.getSource().getServer(), data, s, def, k, days);
        return 1;
    }

    private static int setPlayerK(CommandContext<CommandSourceStack> c, boolean debt) throws CommandSyntaxException {
        ServerPlayer p = EntityArgument.getPlayer(c, "player");
        KingdomDef def = def(c);
        int v = IntegerArgumentType.getInteger(c, "value");
        KingdomsData data = KingdomsData.get(p.server);
        KingdomsData.PlayerK pk = data.player(p.getUUID(), def.id());
        if (debt) {
            pk.debt = v;
            if (v == 0) pk.daysOwed = 0;
        } else {
            pk.service = v;
            Economy.nobleHint(data, p, def);
        }
        data.setDirty();
        c.getSource().sendSuccess(() -> Component.literal((debt ? "debt " : "service ") + p.getGameProfile().getName() + " " + def.id() + " = " + v), true);
        return 1;
    }

    private KingdomCommands() {}
}
