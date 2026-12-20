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
import net.minecraft.server.level.ServerLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.Arrays;
import java.util.Locale;

/**
 * /kingdoms list | info <id> | join <id> | leave <id> | pay <id> | petition <id> | events | news on|off
 *          | relations | rule <id> tax <percent>   (join/leave/pay/petition are for operators when requireBoard is on)
 * admin: /kingdoms place [id] [pos] | reset <id> | tp <id> | rep <player> <id> <value> | status <player> <id> <status>
 *        | sim <id> [step <days>] | event <id> <kind> [days] | debt <player> <id> <value> | service <player> <id> <value>
 *        | day [count] | relation <a> <b> <value> | raid <attacker> <target> | raid colony | caravan <from> <to>
 *        | war <a> <b> | peace <a> <b> | boards <id> | conquer <id> | depose <id>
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
                .then(Commands.literal("relations").executes(KingdomCommands::relations))
                .then(Commands.literal("rule").then(Commands.argument("id", StringArgumentType.word()).suggests(IDS)
                        .then(Commands.literal("tax").then(Commands.argument("percent", IntegerArgumentType.integer(50, 150)).executes(KingdomCommands::ruleTax)))))
                .then(Commands.literal("day").requires(s -> s.hasPermission(2)).executes(c -> day(c, 1))
                        .then(Commands.argument("count", IntegerArgumentType.integer(1, 60)).executes(c -> day(c, IntegerArgumentType.getInteger(c, "count")))))
                .then(Commands.literal("relation").requires(s -> s.hasPermission(2))
                        .then(Commands.argument("a", StringArgumentType.word()).suggests(IDS).then(Commands.argument("b", StringArgumentType.word()).suggests(IDS)
                                .then(Commands.argument("value", IntegerArgumentType.integer(-100, 100)).executes(KingdomCommands::setRelation)))))
                .then(Commands.literal("raid").requires(s -> s.hasPermission(2))
                        .then(Commands.literal("colony").executes(KingdomCommands::raidColony))
                        .then(Commands.argument("a", StringArgumentType.word()).suggests(IDS).then(Commands.argument("b", StringArgumentType.word()).suggests(IDS)
                                .executes(KingdomCommands::raid).then(Commands.literal("live").executes(KingdomCommands::raidLive)))))
                .then(Commands.literal("grow").requires(s -> s.hasPermission(2))
                        .then(Commands.argument("id", StringArgumentType.word()).suggests(IDS).executes(KingdomCommands::grow)
                                .then(Commands.literal("ready").executes(KingdomCommands::growReady))))
                .then(Commands.literal("refresh").requires(s -> s.hasPermission(2))
                        .then(Commands.argument("id", StringArgumentType.word()).suggests(IDS).executes(KingdomCommands::refresh)))
                .then(Commands.literal("npcs").requires(s -> s.hasPermission(2))
                        .then(Commands.argument("id", StringArgumentType.word()).suggests(IDS).executes(KingdomCommands::npcs)))
                .then(Commands.literal("caravan").requires(s -> s.hasPermission(2))
                        .then(Commands.literal("list").executes(KingdomCommands::caravanList))
                        .then(Commands.argument("a", StringArgumentType.word()).suggests(IDS).then(Commands.argument("b", StringArgumentType.word()).suggests(IDS)
                                .executes(KingdomCommands::caravan))))
                .then(Commands.literal("war").requires(s -> s.hasPermission(2))
                        .then(Commands.argument("a", StringArgumentType.word()).suggests(IDS).then(Commands.argument("b", StringArgumentType.word()).suggests(IDS)
                                .executes(c -> war(c, true)))))
                .then(Commands.literal("peace").requires(s -> s.hasPermission(2))
                        .then(Commands.argument("a", StringArgumentType.word()).suggests(IDS).then(Commands.argument("b", StringArgumentType.word()).suggests(IDS)
                                .executes(c -> war(c, false)))))
                .then(Commands.literal("boards").requires(s -> s.hasPermission(2))
                        .then(Commands.argument("id", StringArgumentType.word()).suggests(IDS).executes(KingdomCommands::boards)))
                .then(Commands.literal("conquer").requires(s -> s.hasPermission(2))
                        .then(Commands.argument("id", StringArgumentType.word()).suggests(IDS).executes(KingdomCommands::conquer)))
                .then(Commands.literal("depose").requires(s -> s.hasPermission(2))
                        .then(Commands.argument("id", StringArgumentType.word()).suggests(IDS).executes(KingdomCommands::depose)))
                .then(Commands.literal("manage").executes(c -> {
                    Manage.open(c.getSource().getPlayerOrException());
                    return 1;
                }))
                .then(Commands.literal("army").executes(c -> {
                    Army.open(c.getSource().getPlayerOrException());
                    return 1;
                }))
                .then(Commands.literal("armytest").requires(s -> s.hasPermission(2))
                        .then(Commands.argument("family", StringArgumentType.word())
                                .then(Commands.argument("op", StringArgumentType.word())
                                        .then(Commands.argument("args", StringArgumentType.greedyString()).executes(KingdomCommands::armyTest))
                                        .executes(KingdomCommands::armyTest))))
                .then(Commands.literal("family").then(Commands.literal("rename")
                        .then(Commands.literal("yes").executes(c -> familyRename(c, true)))
                        .then(Commands.literal("no").executes(c -> familyRename(c, false)))))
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
                .then(Commands.literal("sitecheck").requires(s -> s.hasPermission(2)).executes(c -> siteCheck(c, null))
                        .then(Commands.argument("id", StringArgumentType.word()).suggests(IDS).executes(c -> siteCheck(c, StringArgumentType.getString(c, "id")))
                                .then(Commands.argument("x", IntegerArgumentType.integer()).then(Commands.argument("z", IntegerArgumentType.integer()).executes(c -> {
                                    KingdomDef def = KingdomDefs.get(StringArgumentType.getString(c, "id"));
                                    if (def == null) return 0;
                                    String line = TownPlanner.nudgeTest(c.getSource().getServer().overworld(), def, IntegerArgumentType.getInteger(c, "x"), IntegerArgumentType.getInteger(c, "z"));
                                    DragonfallKingdoms.LOG.info("[Dragonfall] kingdoms: sitecheck {}", line);
                                    c.getSource().sendSuccess(() -> Component.literal(line), false);
                                    return 1;
                                })))))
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

    /** Admin test of army orders as a family (kingdoms.36): runs the order with a fake player of that UUID and prints the result. */
    private static int armyTest(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerLevel level = c.getSource().getServer().overworld();
        java.util.UUID fam = java.util.UUID.fromString(StringArgumentType.getString(c, "family"));
        String op = StringArgumentType.getString(c, "op");
        String rest;
        try {
            rest = StringArgumentType.getString(c, "args");
        } catch (IllegalArgumentException e) {
            rest = "";
        }
        String[] parts = rest.isEmpty() ? new String[0] : rest.split(" ");
        java.util.List<java.util.UUID> ids = new java.util.ArrayList<>();
        for (int i = 2; i < parts.length; i++) ids.add(java.util.UUID.fromString(parts[i]));
        ServerPlayer fake = net.neoforged.neoforge.common.util.FakePlayerFactory.get(level, new com.mojang.authlib.GameProfile(fam, "dfk_army_test"));
        KingdomsData data = KingdomsData.get(c.getSource().getServer());
        if (op.equals("conquer") && parts.length > 0) {
            KingdomDef def = KingdomDefs.get(parts[0]);
            if (def != null) Rule.conquer(c.getSource().getServer(), data, def, fake);
            return 1;
        }
        if (op.equals("view")) {
            var v = Army.view(fake);
            c.getSource().sendSystemMessage(Component.literal("uniforms " + v.uniforms().size() + ", groups " + v.groups().size() + ", soldiers " + v.soldiers().size()));
            for (var g : v.groups()) c.getSource().sendSystemMessage(Component.literal("group " + g.name() + " " + g.members() + "/" + g.loaded() + " ").append(g.station()));
            for (var s : v.soldiers()) c.getSource().sendSystemMessage(s.name().copy().append(" " + s.type() + " ").append(s.station()));
            for (int i = 0; i < v.candidates().size(); i++) c.getSource().sendSystemMessage(Component.literal("slot " + i + ": " + v.candidates().get(i).size()));
            return 1;
        }
        if (op.equals("list")) {
            for (Army.Uniform u : data.uniforms.getOrDefault(fam, java.util.List.of())) c.getSource().sendSystemMessage(Component.literal("uniform " + u.id + " " + u.name));
            for (var g : dev.dragonfall.kingdoms.compat.Compat.groups(o -> fam.equals(Family.id(data, o))))
                c.getSource().sendSystemMessage(Component.literal("group " + g.id() + " " + g.name() + " " + g.members() + " -> " + data.groupUniform.getOrDefault(g.id(), "")));
            return 1;
        }
        Army.run(fake, new dev.dragonfall.kingdoms.net.MilitaryAction(op, parts.length > 0 ? parts[0] : "", parts.length > 1 ? parts[1] : "", ids));
        for (Component r : Army.lastReport(fam)) c.getSource().sendSystemMessage(r);
        return 1;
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
            src.sendSuccess(() -> Seasons.line(src.getServer(), data, s).append(" (food " + s.food + "/" + Economy.cap(s) + ", pop " + s.population + ")"), false);
            for (KingdomsData.Event ev : s.events) {
                Economy.EventKind k = Economy.EventKind.of(ev.kind);
                if (k == null) continue;
                long left = Math.max(0, ev.endsDay - s.ecoDay);
                src.sendSuccess(() -> k.tag != null
                        ? Component.translatable("cmd.dragonfall_kingdoms.event_goal_line", k.label(), left, ev.progress, ev.goal)
                        : Component.translatable("cmd.dragonfall_kingdoms.event_line", k.label(), left), false);
            }
        }
        if (s != null && !s.boards.isEmpty()) {
            net.minecraft.network.chat.MutableComponent list = Component.empty();
            boolean first = true;
            for (var e : s.boards.entrySet()) {
                if (!first) list.append(", ");
                first = false;
                BlockPos bp = e.getKey();
                String xyz = bp.getX() + " " + bp.getY() + " " + bp.getZ();
                list.append(Component.translatable(e.getValue() ? "cmd.dragonfall_kingdoms.board_hall" : "cmd.dragonfall_kingdoms.board_gate", xyz)
                        .withStyle(st -> src.hasPermission(2)
                                ? st.withColor(net.minecraft.ChatFormatting.AQUA).withClickEvent(new net.minecraft.network.chat.ClickEvent(net.minecraft.network.chat.ClickEvent.Action.RUN_COMMAND, "/tp @s " + bp.getX() + " " + (bp.getY() + 1) + " " + (bp.getZ() + 2)))
                                : st.withColor(net.minecraft.ChatFormatting.AQUA)));
            }
            src.sendSuccess(() -> Component.translatable("cmd.dragonfall_kingdoms.boards_line", list), false);
        }
        if (s != null && !s.lairs.isEmpty()) {
            net.minecraft.network.chat.MutableComponent list = Component.empty();
            for (int i = 0; i < s.lairs.size(); i++) {
                if (i > 0) list.append(", ");
                int[] l = s.lairs.get(i);
                list.append(Component.translatable("structure." + s.lairIds.get(i).replace(':', '.'))).append(" " + l[0] + " " + l[1]);
            }
            src.sendSuccess(() -> Component.translatable("cmd.dragonfall_kingdoms.lairs_line", list), false);
        }
        if (src.getEntity() instanceof ServerPlayer p) {
            src.sendSuccess(() -> Component.translatable("cmd.dragonfall_kingdoms.your_rep", Reputation.get(data, p, def), Reputation.status(data, p, def).label()), false);
            KingdomsData.PlayerK pk = data.player(Family.id(data, p), def.id());
            src.sendSuccess(() -> Component.translatable("cmd.dragonfall_kingdoms.your_dues", pk.debt, pk.daysOwed, pk.service, KConfig.NOBLE_SERVICE.get()), false);
        }
        if (src.hasPermission(2) && s != null && s.placed()) {
            String stage = s.built ? "done" : !s.flattened && (s.buildIndex == 0 || s.prepInner > 0) ? "levelling ground"
                    : !s.cleared && (s.buildIndex == 0 || s.prepInner > 0) ? "clearing leaves"
                    : s.buildIndex < s.layout.size() ? "building" : s.tier >= 5 && !s.walled ? "building the wall" : "finishing";
            src.sendSuccess(() -> Component.literal("center " + s.center.toShortString() + ", tier " + s.tier + ", built " + s.buildIndex + "/" + s.layout.size() + " (" + stage + ")"), false);
        }
        return 1;
    }

    private static int join(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        KingdomDef def = def(c);
        if (!boardAllowed(c)) return 0;
        Component fail = Boards.join(KingdomsData.get(p.server), p, def);
        if (fail != null) {
            c.getSource().sendFailure(fail);
            return 0;
        }
        return 1;
    }

    private static int leave(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        KingdomDef def = def(c);
        if (!boardAllowed(c)) return 0;
        Component fail = Boards.leave(KingdomsData.get(p.server), p, def);
        if (fail != null) {
            c.getSource().sendFailure(fail);
            return 0;
        }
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
        if (!boardAllowed(c)) return 0;
        Component fail = Boards.pay(KingdomsData.get(p.server), p, def);
        if (fail != null) {
            c.getSource().sendFailure(fail);
            return 0;
        }
        return 1;
    }

    private static int petition(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        KingdomDef def = def(c);
        if (!boardAllowed(c)) return 0;
        Component fail = Boards.petition(KingdomsData.get(p.server), p, def);
        if (fail != null) {
            c.getSource().sendFailure(fail);
            return 0;
        }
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
        KingdomsData.PlayerK pk = data.player(Family.id(data, p), def.id());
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

    /** With requireBoard on, players use the notice boards; operators keep the commands for testing. */
    private static boolean boardAllowed(CommandContext<CommandSourceStack> c) {
        if (!KConfig.REQUIRE_BOARD.get() || c.getSource().hasPermission(2)) return true;
        c.getSource().sendFailure(Component.translatable("cmd.dragonfall_kingdoms.use_board"));
        return false;
    }

    private static KingdomDef defArg(CommandContext<CommandSourceStack> c, String name) throws CommandSyntaxException {
        KingdomDef d = KingdomDefs.get(StringArgumentType.getString(c, name));
        if (d == null) throw UNKNOWN.create();
        return d;
    }

    private static int relations(CommandContext<CommandSourceStack> c) {
        MinecraftServer server = c.getSource().getServer();
        KingdomsData data = KingdomsData.get(server);
        var all = Diplomacy.placed(data);
        for (int i = 0; i < all.size(); i++) {
            for (int j = i + 1; j < all.size(); j++) {
                KingdomDef a = all.get(i), b = all.get(j);
                int v = Diplomacy.get(data, a.id(), b.id());
                Component extra = Diplomacy.atWar(data, a.id(), b.id()) != null ? Component.translatable("cmd.dragonfall_kingdoms.at_war")
                        : Diplomacy.hasTreaty(data, a.id(), b.id()) ? Component.translatable("cmd.dragonfall_kingdoms.treaty", data.treaties.get(KingdomsData.pair(a.id(), b.id())) - data.day)
                        : Component.empty();
                c.getSource().sendSuccess(() -> Component.translatable("cmd.dragonfall_kingdoms.relation_line", a.name(), b.name(), v,
                        Diplomacy.stanceLabel(Diplomacy.stance(data, a.id(), b.id())), extra), false);
            }
        }
        for (KingdomsData.Caravan cv : data.caravans) {
            KingdomDef f = KingdomDefs.get(cv.from), t = KingdomDefs.get(cv.to);
            if (f == null || t == null) continue;
            int pct = (int) Math.round(cv.progress * 100);
            c.getSource().sendSuccess(() -> Component.translatable("cmd.dragonfall_kingdoms.caravan_line", f.name(), t.name(), pct,
                    Component.translatable("band.dragonfall_kingdoms.goods_" + cv.tag), cv.live.isEmpty() ? Component.empty() : Component.translatable("cmd.dragonfall_kingdoms.caravan_live")), false);
        }
        return all.size();
    }

    private static int familyRename(CommandContext<CommandSourceStack> c, boolean yes) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        KingdomsData data = KingdomsData.get(c.getSource().getServer());
        Component r = Family.answerRename(c.getSource().getServer(), data, p, yes);
        c.getSource().sendSuccess(() -> r, false);
        return 1;
    }

    private static int ruleTax(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        KingdomDef def = def(c);
        KingdomsData data = KingdomsData.get(c.getSource().getServer());
        KingdomsData.State s = data.state(def.id());
        boolean ruler = c.getSource().getEntity() instanceof ServerPlayer p && Family.id(data, p).equals(s.ruler);
        if (!ruler && !c.getSource().hasPermission(2)) {
            c.getSource().sendFailure(Component.translatable("cmd.dragonfall_kingdoms.not_ruler", def.name()));
            return 0;
        }
        Rule.setTax(data, s, IntegerArgumentType.getInteger(c, "percent"));
        c.getSource().sendSuccess(() -> Component.translatable("cmd.dragonfall_kingdoms.tax_set", def.name(), s.baseTax), true);
        return 1;
    }

    private static int day(CommandContext<CommandSourceStack> c, int n) {
        for (int i = 0; i < n; i++) Economy.dailyAll(c.getSource().getServer());
        KingdomsData data = KingdomsData.get(c.getSource().getServer());
        c.getSource().sendSuccess(() -> Component.literal("kingdom day " + data.day + " (" + n + " run), wars " + data.wars.size() + ", caravans " + data.caravans.size()), true);
        return n;
    }

    private static int setRelation(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        KingdomDef a = defArg(c, "a"), b = defArg(c, "b");
        int v = IntegerArgumentType.getInteger(c, "value");
        Diplomacy.set(c.getSource().getServer(), KingdomsData.get(c.getSource().getServer()), a.id(), b.id(), v);
        c.getSource().sendSuccess(() -> Component.literal("relation " + a.id() + " / " + b.id() + " = " + v), true);
        return 1;
    }

    private static int raid(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        KingdomDef a = defArg(c, "a"), b = defArg(c, "b");
        boolean live = Raids.raid(c.getSource().getServer(), KingdomsData.get(c.getSource().getServer()), a, b);
        c.getSource().sendSuccess(() -> Component.literal("raid " + a.id() + " -> " + b.id() + (live ? " (live)" : " (settled as numbers: nobody in its land or no loaded spot)")), true);
        return 1;
    }

    /** Test: a live raid now, whoever is in the target's land (raiders still need loaded chunks outside its core). */
    private static int raidLive(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        KingdomDef a = defArg(c, "a"), b = defArg(c, "b");
        KingdomsData data = KingdomsData.get(c.getSource().getServer());
        KingdomsData.State s = data.state(b.id());
        boolean ok = s.placed() && Raids.startLive(c.getSource().getServer(), data, Raids.Kind.KINGDOM, a, b.id(), b.name(), s.center, 0);
        if (!ok) c.getSource().sendFailure(Component.literal("no live raid: no loaded spot outside the core of " + b.id()));
        else c.getSource().sendSuccess(() -> Component.literal("live raid " + a.id() + " -> " + b.id()), true);
        return ok ? 1 : 0;
    }

    private static int raidColony(CommandContext<CommandSourceStack> c) {
        String why = Raids.colonyRaidNear(c.getSource().getServer().overworld(), KingdomsData.get(c.getSource().getServer()), BlockPos.containing(c.getSource().getPosition()));
        boolean ok = why == null;
        if (!ok) c.getSource().sendFailure(Component.translatable("cmd.dragonfall_kingdoms.raid_colony_" + why));
        else c.getSource().sendSuccess(() -> Component.literal("illager raid on the nearest colony started"), true);
        return ok ? 1 : 0;
    }

    /** Boards, paths and soldier names of a loaded town, without waiting for a player to walk in. */
    /** Admin test: the next tier now, without its conditions, wait or cost. */
    private static int grow(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        KingdomDef def = def(c);
        KingdomsData data = KingdomsData.get(c.getSource().getServer());
        KingdomsData.State s = data.state(def.id());
        // the exact reason (kingdoms.28), not one message for all of them
        Component why = !s.placed() ? Component.translatable("cmd.dragonfall_kingdoms.grow_unplaced")
                : s.tier >= Tiers.MAX ? Component.translatable("tier.dragonfall_kingdoms.max")
                : Tiers.busy(s) ? Component.translatable("tier.dragonfall_kingdoms.building") : null;
        if (why != null || !Tiers.start(c.getSource().getServer(), data, s, def, true)) {
            c.getSource().sendFailure(Component.translatable("cmd.dragonfall_kingdoms.grow_failed", def.id(),
                    why != null ? why : Component.translatable("tier.dragonfall_kingdoms.building")));
            return 0;
        }
        c.getSource().sendSuccess(() -> Component.translatable("cmd.dragonfall_kingdoms.grow_started", def.id(), s.tier + 1), true);
        return 1;
    }

    /** Admin test: give the town what the next tier needs (prosperity, army, treasury, no wait), so its ruler can press the button. */
    private static int growReady(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        KingdomDef def = def(c);
        KingdomsData data = KingdomsData.get(c.getSource().getServer());
        KingdomsData.State s = data.state(def.id());
        int to = Math.min(Tiers.MAX, s.tier + 1);
        s.prosperity = Math.max(s.prosperity, Tiers.prosperityNeed(to));
        s.army = Math.max(s.army, Tiers.armyNeed(def, to));
        s.treasury = Math.max(s.treasury, Tiers.cost(to));
        s.lastUpgradeDay = 0;
        data.setDirty();
        c.getSource().sendSuccess(() -> Component.literal(def.id() + ": ready for tier " + to + " (prosperity " + s.prosperity + ", army " + s.army + ", treasury " + s.treasury + ")"), true);
        return 1;
    }

    private static int refresh(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        KingdomDef def = def(c);
        ServerLevel level = c.getSource().getServer().overworld();
        KingdomsData data = KingdomsData.get(c.getSource().getServer());
        KingdomsData.State s = data.state(def.id());
        int n = NpcManager.refresh(level, data, s, def);
        c.getSource().sendSuccess(() -> Component.literal(def.id() + ": boards " + s.boards.size() + ", paved " + s.paved.size() + ", soldiers named " + n), true);
        return 1;
    }

    /** Admin check of the town NPCs (kingdoms.60): spawns missing role NPCs of a loaded town and lists them. */
    private static int npcs(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        KingdomDef def = def(c);
        ServerLevel level = c.getSource().getServer().overworld();
        KingdomsData data = KingdomsData.get(c.getSource().getServer());
        KingdomsData.State s = data.state(def.id());
        for (String line : NpcManager.roleReport(level, s, def)) c.getSource().sendSuccess(() -> Component.literal(line), false);
        return 1;
    }

    private static int caravanList(CommandContext<CommandSourceStack> c) {
        KingdomsData data = KingdomsData.get(c.getSource().getServer());
        int n = 0;
        for (KingdomsData.Caravan cv : data.caravans) {
            KingdomDef f = KingdomDefs.get(cv.from), t = KingdomDefs.get(cv.to);
            KingdomsData.State sf = data.kingdoms.get(cv.from), st = data.kingdoms.get(cv.to);
            if (f == null || t == null || sf == null || st == null || !sf.placed() || !st.placed()) continue;
            BlockPos at = Caravans.where(sf, st, cv.progress);
            ServerLevel level = c.getSource().getServer().overworld();
            int y = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, at.getX(), at.getZ());
            if (y <= level.getMinBuildHeight()) y = 100;
            int fy = y;
            int pct = (int) Math.round(cv.progress * 100);
            c.getSource().sendSuccess(() -> Component.translatable("cmd.dragonfall_kingdoms.caravan_at", cv.id, f.name(), t.name(), pct, at.getX() + " " + fy + " " + at.getZ())
                    .withStyle(x -> x.withColor(net.minecraft.ChatFormatting.AQUA).withClickEvent(new net.minecraft.network.chat.ClickEvent(
                            net.minecraft.network.chat.ClickEvent.Action.RUN_COMMAND, "/tp @s " + at.getX() + " " + (fy + 1) + " " + at.getZ()))), false);
            n++;
        }
        if (n == 0) c.getSource().sendSuccess(() -> Component.translatable("cmd.dragonfall_kingdoms.no_caravans"), false);
        return n;
    }

    private static int caravan(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        KingdomDef a = defArg(c, "a"), b = defArg(c, "b");
        var cv = Caravans.start(c.getSource().getServer(), KingdomsData.get(c.getSource().getServer()), a, b);
        if (cv == null) {
            c.getSource().sendFailure(Component.literal("no caravan: a kingdom is not placed or has no stock"));
            return 0;
        }
        c.getSource().sendSuccess(() -> Component.literal("caravan " + cv.id + " " + a.id() + " -> " + b.id() + " with " + cv.amount + " " + cv.tag + " (walks live when a player is within 96 blocks of it)"), true);
        return 1;
    }

    private static int war(CommandContext<CommandSourceStack> c, boolean start) throws CommandSyntaxException {
        KingdomDef a = defArg(c, "a"), b = defArg(c, "b");
        MinecraftServer server = c.getSource().getServer();
        KingdomsData data = KingdomsData.get(server);
        KingdomsData.War w = Diplomacy.atWar(data, a.id(), b.id());
        if (start) {
            if (w == null) Diplomacy.declare(server, data, a, b);
        } else if (w != null) {
            w.scoreA = w.scoreB = 0;
            Diplomacy.end(server, data, w);
        }
        c.getSource().sendSuccess(() -> Component.literal((start ? "war " : "peace ") + a.id() + " / " + b.id()), true);
        return 1;
    }

    private static int boards(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        KingdomDef def = def(c);
        KingdomsData data = KingdomsData.get(c.getSource().getServer());
        KingdomsData.State s = data.state(def.id());
        Boards.ensure(c.getSource().getServer().overworld(), data, s, def);
        c.getSource().sendSuccess(() -> Component.literal(def.id() + " boards: " + s.boards.size() + " " + s.boards.keySet().stream().map(BlockPos::toShortString).toList()), false);
        return s.boards.size();
    }

    private static int conquer(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        KingdomDef def = def(c);
        Rule.conquer(p.server, KingdomsData.get(p.server), def, p);
        return 1;
    }

    private static int depose(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        KingdomDef def = def(c);
        Rule.depose(c.getSource().getServer(), KingdomsData.get(c.getSource().getServer()), def, "admin");
        return 1;
    }

    private KingdomCommands() {}

    /** Samples site spots for one kingdom (or all) and reports how many are clear of structures (kingdoms.20). */
    private static int siteCheck(CommandContext<CommandSourceStack> c, String id) {
        var level = c.getSource().getServer().overworld();
        int n = 0;
        for (KingdomDef def : KingdomDefs.all()) {
            if (id != null && !def.id().equals(id)) continue;
            long t0 = System.nanoTime();
            String line = TownPlanner.siteCheck(level, def, 24) + "\n  (" + (System.nanoTime() - t0) / 1_000_000 + " ms)";
            DragonfallKingdoms.LOG.info("[Dragonfall] kingdoms: sitecheck {}", line.replace("\n", " |"));
            c.getSource().sendSuccess(() -> Component.literal(line), false);
            n++;
        }
        if (n == 0) c.getSource().sendFailure(Component.literal("unknown kingdom " + id));
        return n;
    }
}
