package dev.dragonfall.kingdoms;

import dev.dragonfall.kingdoms.compat.Compat;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Phase 3: relations between kingdoms (-100..100), synced to Villager Recruits' diplomacy (ALLY / NEUTRAL / ENEMY),
 * wars fought as numbers day by day, peace treaties and envoy letters.
 */
public final class Diplomacy {
    public enum Stance { ALLY, NEUTRAL, HOSTILE }

    public static int get(KingdomsData data, String a, String b) {
        if (a.equals(b)) return 100;
        Integer v = data.relations.get(KingdomsData.pair(a, b));
        if (v != null) return v;
        return base(a, b);
    }

    /** Starting relation from the kingdom files (average of both sides). */
    static int base(String a, String b) {
        KingdomDef da = KingdomDefs.get(a), db = KingdomDefs.get(b);
        int x = da == null ? 0 : da.relations().getOrDefault(b, 0);
        int y = db == null ? 0 : db.relations().getOrDefault(a, 0);
        return (x + y) / 2;
    }

    public static void set(MinecraftServer server, KingdomsData data, String a, String b, int v) {
        data.relations.put(KingdomsData.pair(a, b), Math.max(-100, Math.min(100, v)));
        data.setDirty();
        sync(server, data);
    }

    public static void add(MinecraftServer server, KingdomsData data, String a, String b, int d) {
        if (d == 0 || a.equals(b)) return;
        set(server, data, a, b, get(data, a, b) + d);
    }

    public static Stance stance(KingdomsData data, String a, String b) {
        if (atWar(data, a, b) != null) return Stance.HOSTILE;
        if (hasTreaty(data, a, b)) return Stance.NEUTRAL;
        int v = get(data, a, b);
        if (v >= KConfig.ALLY_AT.get()) return Stance.ALLY;
        if (v <= KConfig.HOSTILE_AT.get()) return Stance.HOSTILE;
        return Stance.NEUTRAL;
    }

    public static Component stanceLabel(Stance s) {
        ChatFormatting f = s == Stance.ALLY ? ChatFormatting.GREEN : s == Stance.HOSTILE ? ChatFormatting.RED : ChatFormatting.GRAY;
        return Component.translatable("stance.dragonfall_kingdoms." + s.name().toLowerCase()).withStyle(f);
    }

    public static boolean hasTreaty(KingdomsData data, String a, String b) {
        Long until = data.treaties.get(KingdomsData.pair(a, b));
        return until != null && until > data.day;
    }

    public static KingdomsData.War atWar(KingdomsData data, String a, String b) {
        for (KingdomsData.War w : data.wars) if (w.involves(a) && w.involves(b)) return w;
        return null;
    }

    public static KingdomsData.War warOf(KingdomsData data, String k) {
        for (KingdomsData.War w : data.wars) if (w.involves(k)) return w;
        return null;
    }

    public static List<KingdomDef> placed(KingdomsData data) {
        List<KingdomDef> out = new ArrayList<>();
        for (KingdomDef d : KingdomDefs.all()) {
            KingdomsData.State s = data.kingdoms.get(d.id());
            if (s != null && s.placed()) out.add(d);
        }
        return out;
    }

    /** Pushes every pair's stance to Recruits so the soldiers of hostile kingdoms fight and allies don't. */
    public static void sync(MinecraftServer server, KingdomsData data) {
        if (!Compat.RECRUITS) return;
        List<KingdomDef> all = placed(data);
        for (int i = 0; i < all.size(); i++) {
            for (int j = i + 1; j < all.size(); j++) {
                KingdomDef a = all.get(i), b = all.get(j);
                if (!a.usesRecruits() || !b.usesRecruits()) continue;
                Compat.setRelation(server.overworld(), a.teamId(), b.teamId(), stance(data, a.id(), b.id()).name());
            }
        }
    }

    /** Recruits faction of a player's leader: enemies of a kingdom are its ENEMY, nobles and rulers its ALLY. */
    public static void syncPlayer(MinecraftServer server, KingdomsData data, ServerPlayer p) {
        if (!Compat.RECRUITS || p.getTeam() == null) return;
        String team = p.getTeam().getName();
        if (team.startsWith("dfk")) return;
        for (KingdomDef def : placed(data)) {
            if (!def.usesRecruits()) continue;
            Status st = Reputation.status(data, p, def);
            String r = st == Status.ENEMY ? "HOSTILE" : st == Status.NOBLE || st == Status.RULER ? "ALLY" : "NEUTRAL";
            Compat.setPlayerFactionRelation(server.overworld(), p, team, def.teamId(), r);
        }
    }

    // ---------------------------------------------------------------- daily

    public static void daily(MinecraftServer server, KingdomsData data) {
        RandomSource rnd = server.overworld().random;
        List<KingdomDef> all = placed(data);
        // relations drift a point a day back toward the kingdom files' values
        for (int i = 0; i < all.size(); i++) {
            for (int j = i + 1; j < all.size(); j++) {
                String a = all.get(i).id(), b = all.get(j).id();
                int v = get(data, a, b), base = base(a, b);
                if (v != base && atWar(data, a, b) == null) data.relations.put(KingdomsData.pair(a, b), v + Integer.signum(base - v));
            }
        }
        data.treaties.values().removeIf(until -> until <= data.day);
        // battles of running wars
        for (KingdomsData.War w : new ArrayList<>(data.wars)) battle(server, data, w, rnd); // end() takes a finished war off the list
        // new wars
        for (int i = 0; i < all.size(); i++) {
            for (int j = i + 1; j < all.size(); j++) {
                KingdomDef a = all.get(i), b = all.get(j);
                if (warOf(data, a.id()) != null || warOf(data, b.id()) != null || hasTreaty(data, a.id(), b.id())) continue;
                if (get(data, a.id(), b.id()) > KConfig.WAR_AT.get()) continue;
                if (rnd.nextDouble() < KConfig.WAR_CHANCE.get()) declare(server, data, a, b);
            }
        }
        sync(server, data);
        data.setDirty();
    }

    public static KingdomsData.War declare(MinecraftServer server, KingdomsData data, KingdomDef a, KingdomDef b) {
        KingdomsData.War w = new KingdomsData.War();
        w.a = a.id();
        w.b = b.id();
        w.startDay = data.day;
        w.armyA = Math.max(1, data.state(a.id()).army);
        w.armyB = Math.max(1, data.state(b.id()).army);
        data.wars.add(w);
        data.treaties.remove(KingdomsData.pair(a.id(), b.id()));
        data.setDirty();
        DragonfallKingdoms.LOG.info("[Dragonfall] kingdoms: war {} vs {}", a.id(), b.id());
        Economy.newsAll(server, data, Component.translatable("news.dragonfall_kingdoms.war", a.name(), b.name()).withStyle(ChatFormatting.RED));
        sync(server, data);
        return w;
    }

    /** One day of a war fought as numbers. Returns true when the war ended. */
    static boolean battle(MinecraftServer server, KingdomsData data, KingdomsData.War w, RandomSource rnd) {
        KingdomsData.State sa = data.state(w.a), sb = data.state(w.b);
        if (w.lastBattleDay != data.day) {
            double pa = sa.army * (0.8 + 0.4 * rnd.nextDouble()), pb = sb.army * (0.8 + 0.4 * rnd.nextDouble());
            boolean aWins = pa >= pb;
            KingdomsData.State win = aWins ? sa : sb, lose = aWins ? sb : sa;
            lose.army = Math.max(1, Math.round(lose.army * 0.97));
            win.army = Math.max(1, Math.round(win.army * 0.99));
            if (aWins) w.scoreA++;
            else w.scoreB++;
            w.lastBattleDay = data.day;
        }
        boolean over = Math.abs(w.scoreA - w.scoreB) >= 4 || data.day - w.startDay >= KConfig.WAR_MAX_DAYS.get()
                || sa.army < w.armyA / 3 || sb.army < w.armyB / 3;
        if (!over) return false;
        end(server, data, w);
        return true;
    }

    /** Ends a war: the loser pays a fifth of its treasury, a treaty follows. A player ruler who loses is deposed. */
    public static void end(MinecraftServer server, KingdomsData data, KingdomsData.War w) {
        KingdomDef a = KingdomDefs.get(w.a), b = KingdomDefs.get(w.b);
        data.wars.remove(w);
        String winner = w.scoreA > w.scoreB ? w.a : w.scoreB > w.scoreA ? w.b : null;
        data.treaties.put(KingdomsData.pair(w.a, w.b), data.day + KConfig.TREATY_DAYS.get());
        data.relations.put(KingdomsData.pair(w.a, w.b), -20);
        if (a == null || b == null) return;
        if (winner == null) {
            Economy.newsAll(server, data, Component.translatable("news.dragonfall_kingdoms.war_draw", a.name(), b.name()));
        } else {
            String loser = w.other(winner);
            KingdomsData.State sw = data.state(winner), sl = data.state(loser);
            long pay = sl.treasury / 5;
            sl.treasury -= pay;
            sw.treasury += pay;
            sl.satisfaction = Math.max(0, sl.satisfaction - 10);
            KingdomDef dw = KingdomDefs.get(winner), dl = KingdomDefs.get(loser);
            Economy.newsAll(server, data, Component.translatable("news.dragonfall_kingdoms.war_won", dw.name(), dl.name(), pay).withStyle(ChatFormatting.GOLD));
            for (var e : new ArrayList<>(data.levy.entrySet())) {
                ServerPlayer p = server.getPlayerList().getPlayer(e.getKey());
                if (p == null) continue;
                if (e.getValue().equals(winner)) {
                    Reputation.add(data, p, dw, 40);
                    Economy.giveCoins(p, 64);
                    Advancements.grant(p, "war_victory");
                    p.sendSystemMessage(Component.translatable("msg.dragonfall_kingdoms.levy_won", dw.name()).withStyle(ChatFormatting.GOLD));
                }
            }
            if (sl.ruler != null) Rule.depose(server, data, dl, "war");
        }
        data.levy.values().removeIf(k -> k.equals(w.a) || k.equals(w.b));
        data.setDirty();
        sync(server, data);
        DragonfallKingdoms.LOG.info("[Dragonfall] kingdoms: war {} vs {} ended {}:{} winner {}", w.a, w.b, w.scoreA, w.scoreB, winner);
    }

    // ---------------------------------------------------------------- envoy letters

    private static final String LETTER = "dfk_envoy";

    /** Gives a sealed letter from one kingdom to another (one a day per player). Returns the target or null. */
    public static KingdomDef envoy(MinecraftServer server, KingdomsData data, ServerPlayer p, KingdomDef from) {
        KingdomsData.PlayerK pk = data.player(Family.id(data, p), from.id());
        if (pk.envoyDay == data.day || letterIn(p) != null) return null;
        List<KingdomDef> targets = new ArrayList<>();
        for (KingdomDef d : placed(data)) if (!d.id().equals(from.id()) && !d.isHorde() && atWar(data, from.id(), d.id()) == null) targets.add(d);
        if (targets.isEmpty()) return null;
        KingdomDef to = targets.get(p.getRandom().nextInt(targets.size()));
        ItemStack letter = new ItemStack(Items.PAPER);
        CompoundTag t = new CompoundTag();
        CompoundTag e = new CompoundTag();
        e.putString("from", from.id());
        e.putString("to", to.id());
        t.put(LETTER, e);
        letter.set(DataComponents.CUSTOM_DATA, CustomData.of(t));
        letter.set(DataComponents.CUSTOM_NAME, Component.translatable("item.dragonfall_kingdoms.envoy_letter", from.name(), to.name())
                .withStyle(s -> s.withItalic(false).withColor(ChatFormatting.GOLD)));
        letter.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
        if (!p.getInventory().add(letter)) p.drop(letter, false);
        pk.envoyDay = data.day;
        data.setDirty();
        return to;
    }

    /** {from, to} of the envoy letter in the inventory, or null. */
    public static String[] letterIn(ServerPlayer p) {
        for (ItemStack st : p.getInventory().items) {
            CustomData cd = st.get(DataComponents.CUSTOM_DATA);
            if (cd == null || !cd.contains(LETTER)) continue;
            CompoundTag e = cd.copyTag().getCompound(LETTER);
            return new String[]{e.getString("from"), e.getString("to")};
        }
        return null;
    }

    /** Hands the letter for this kingdom in. Returns true when one was delivered. */
    public static boolean deliver(MinecraftServer server, KingdomsData data, ServerPlayer p, KingdomDef at) {
        var items = p.getInventory().items;
        for (int i = 0; i < items.size(); i++) {
            CustomData cd = items.get(i).get(DataComponents.CUSTOM_DATA);
            if (cd == null || !cd.contains(LETTER)) continue;
            CompoundTag e = cd.copyTag().getCompound(LETTER);
            if (!at.id().equals(e.getString("to"))) continue;
            KingdomDef from = KingdomDefs.get(e.getString("from"));
            items.get(i).shrink(1);
            p.getInventory().setChanged();
            if (from != null) {
                add(server, data, from.id(), at.id(), 5);
                Reputation.add(data, p, from, KConfig.REP_ENVOY.get());
            }
            Reputation.add(data, p, at, KConfig.REP_ENVOY.get());
            Economy.giveCoins(p, 20);
            Advancements.grant(p, "envoy");
            p.sendSystemMessage(Component.translatable("msg.dragonfall_kingdoms.envoy_done", from == null ? Component.literal("?") : from.name(), at.name())
                    .withStyle(ChatFormatting.GREEN));
            return true;
        }
        return false;
    }

    public static String leaderName(MinecraftServer server, UUID u) {
        ServerPlayer p = server.getPlayerList().getPlayer(u);
        return p == null ? "?" : p.getGameProfile().getName();
    }

    private Diplomacy() {}
}
