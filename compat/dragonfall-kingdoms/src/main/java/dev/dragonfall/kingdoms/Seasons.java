package dev.dragonfall.kingdoms;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.Level;

import java.lang.reflect.Method;
import java.util.Locale;

/**
 * Round C of PLAN-20261214-02: the kingdoms' economy follows Serene Seasons (read by reflection, so the add-on
 * still works without it) and reacts to raids, wars, dragons and high taxes.
 */
public final class Seasons {
    public enum Season {
        SPRING, SUMMER, AUTUMN, WINTER, NONE;

        public String key() { return name().toLowerCase(Locale.ROOT); }

        public Component label() { return Component.translatable("season.dragonfall_kingdoms." + key()); }
    }

    private static Method getState, getSeason;
    private static boolean looked;

    private Seasons() {}

    /** The overworld's season, or NONE without Serene Seasons (or when it is switched off). */
    public static Season current(MinecraftServer server) {
        if (!KConfig.SEASONS.get()) return Season.NONE;
        try {
            if (!looked) {
                looked = true;
                Class<?> helper = Class.forName("sereneseasons.api.season.SeasonHelper");
                getState = helper.getMethod("getSeasonState", Level.class);
                getSeason = Class.forName("sereneseasons.api.season.ISeasonState").getMethod("getSeason");
            }
            if (getState == null) return Season.NONE;
            Object state = getState.invoke(null, server.overworld());
            Object s = state == null ? null : getSeason.invoke(state);
            return s == null ? Season.NONE : Season.valueOf(s.toString());
        } catch (Throwable t) {
            getState = null;
            return Season.NONE;
        }
    }

    /** How much food a town grows this season. */
    public static double foodMake(Season s) {
        return switch (s) {
            case SPRING -> KConfig.SEASON_FOOD_SPRING.get();
            case SUMMER -> KConfig.SEASON_FOOD_SUMMER.get();
            case AUTUMN -> KConfig.SEASON_FOOD_AUTUMN.get();
            case WINTER -> KConfig.SEASON_FOOD_WINTER.get();
            case NONE -> 1.0;
        };
    }

    /** How much food people and soldiers eat this season (more in winter). */
    public static double foodNeed(Season s) {
        return s == Season.WINTER ? KConfig.SEASON_WINTER_NEED.get() : 1.0;
    }

    /** Food prices follow the harvest: cheap after it, dear in winter. */
    public static double foodPrice(Season s) {
        return switch (s) {
            case SUMMER -> 0.95;
            case AUTUMN -> 0.85;
            case WINTER -> 1.2;
            default -> 1.0;
        };
    }

    /** All that moves a town's food production today, as one factor. */
    public static double foodFactor(KingdomsData data, KingdomsData.State s, Season season) {
        double f = foodMake(season);
        if (Economy.has(s, Economy.EventKind.HARVEST_FESTIVAL)) f *= 1.3;
        if (Economy.has(s, Economy.EventKind.DROUGHT)) f *= 0.6;
        return f * unrest(data, s);
    }

    /** Raids and wars cut a town's work: fields burnt, men called away. */
    public static double unrest(KingdomsData data, KingdomsData.State s) {
        double f = 1.0;
        if (s.unrestUntil > s.ecoDay) f *= 0.7;
        if (Diplomacy.warOf(data, s.id) != null) f *= 0.8;
        return f;
    }

    /** High taxes slow trade and crafts. */
    public static double materialFactor(KingdomsData data, KingdomsData.State s) {
        double f = unrest(data, s);
        if (s.taxRate > 120) f *= 0.85;
        return f;
    }

    /** The board's season line: the season and what moves the town's output now. */
    public static MutableComponent line(MinecraftServer server, KingdomsData data, KingdomsData.State s) {
        Season season = current(server);
        Economy.seasonPrice = foodPrice(season);
        MutableComponent c = Component.translatable("board.dragonfall_kingdoms.season", season.label(),
                pct(foodFactor(data, s, season)), pct(foodNeed(season)));
        if (s.unrestUntil > s.ecoDay) c.append(" · ").append(Component.translatable("board.dragonfall_kingdoms.unrest", s.unrestUntil - s.ecoDay).withStyle(ChatFormatting.RED));
        if (s.taxRate > 120) c.append(" · ").append(Component.translatable("board.dragonfall_kingdoms.high_tax").withStyle(ChatFormatting.RED));
        if (Economy.has(s, Economy.EventKind.DRAGON_ROOST)) c.append(" · ").append(Component.translatable("board.dragonfall_kingdoms.leaving").withStyle(ChatFormatting.RED));
        return c;
    }

    private static String pct(double f) {
        return Math.round(f * 100) + "%";
    }
}
