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
 * /kingdoms list | info <id> | join <id> | leave <id>
 * admin: /kingdoms place [id] [pos] | reset <id> | tp <id> | rep <player> <id> <value> | status <player> <id> <status>
 */
public final class KingdomCommands {
    private static final SimpleCommandExceptionType UNKNOWN = new SimpleCommandExceptionType(Component.translatable("cmd.dragonfall_kingdoms.unknown"));
    private static final SuggestionProvider<CommandSourceStack> IDS = (c, b) -> SharedSuggestionProvider.suggest(KingdomDefs.all().stream().map(KingdomDef::id), b);
    private static final SuggestionProvider<CommandSourceStack> STATUSES = (c, b) -> SharedSuggestionProvider.suggest(Arrays.stream(Status.values()).map(s -> s.name().toLowerCase(Locale.ROOT)), b);

    public static void register(CommandDispatcher<CommandSourceStack> d) {
        d.register(Commands.literal("kingdoms")
                .then(Commands.literal("list").executes(KingdomCommands::list))
                .then(Commands.literal("info").then(Commands.argument("id", StringArgumentType.word()).suggests(IDS).executes(KingdomCommands::info)))
                .then(Commands.literal("join").then(Commands.argument("id", StringArgumentType.word()).suggests(IDS).executes(KingdomCommands::join)))
                .then(Commands.literal("leave").then(Commands.argument("id", StringArgumentType.word()).suggests(IDS).executes(KingdomCommands::leave)))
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
        if (src.getEntity() instanceof ServerPlayer p) {
            src.sendSuccess(() -> Component.translatable("cmd.dragonfall_kingdoms.your_rep", Reputation.get(data, p, def), Reputation.status(data, p, def).label()), false);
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

    private KingdomCommands() {}
}
