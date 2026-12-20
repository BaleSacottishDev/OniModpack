package dev.dragonfall.kingdoms;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;

/**
 * The town lord's repeatable jobs (kingdoms.60), the old quest-book Bounty Board moved into the towns: hunts count
 * kills after the player takes the job, deliveries are handed in at once. They pay coins and reputation; more
 * open as the main story's Acts are finished (same quest keys as before; Nether jobs follow the Nether gate, act4_done
 * since PLAN-20261219-01).
 */
public final class Bounties {
    /** kill = entity id to hunt, else item id to deliver. reward in spurs. gate = quest key that unlocks it. */
    public record Bounty(String key, boolean kill, String target, int count, int reward, String gate, String icon) {}

    public static final List<Bounty> ALL = List.of(
            new Bounty("zombies", true, "minecraft:zombie", 20, 24, "", "minecraft:rotten_flesh"),
            new Bounty("skeletons", true, "minecraft:skeleton", 20, 24, "", "minecraft:bone"),
            new Bounty("spiders", true, "minecraft:spider", 15, 24, "", "minecraft:string"),
            new Bounty("creepers", true, "minecraft:creeper", 10, 32, "", "minecraft:gunpowder"),
            new Bounty("chaos", true, "born_in_chaos_v1:decaying_zombie", 15, 32, "", "minecraft:carved_pumpkin"),
            new Bounty("flesh", false, "minecraft:rotten_flesh", 64, 16, "", "minecraft:rotten_flesh"),
            new Bounty("bones", false, "minecraft:bone", 32, 16, "", "minecraft:bone"),
            new Bounty("gunpowder", false, "minecraft:gunpowder", 16, 24, "", "minecraft:gunpowder"),
            new Bounty("pillagers", true, "minecraft:pillager", 15, 64, "act1_done", "minecraft:crossbow"),
            new Bounty("marauders", true, "illagerinvasion:marauder", 10, 64, "act1_done", "minecraft:iron_axe"),
            new Bounty("endermen", true, "minecraft:enderman", 8, 64, "act1_done", "minecraft:ender_pearl"),
            new Bounty("ghouls", true, "graveyard:ghoul", 20, 64, "act2_done", "minecraft:skeleton_skull"),
            new Bounty("witches", true, "minecraft:witch", 5, 64, "act2_done", "minecraft:glass_bottle"),
            new Bounty("blazes", true, "minecraft:blaze", 10, 128, "act4_done", "minecraft:blaze_rod"),
            new Bounty("wither_skeletons", true, "minecraft:wither_skeleton", 10, 128, "act4_done", "minecraft:wither_skeleton_skull"),
            new Bounty("ghasts", true, "minecraft:ghast", 5, 128, "act4_done", "minecraft:ghast_tear"),
            new Bounty("shulkers", true, "minecraft:shulker", 5, 192, "dragon_done", "minecraft:shulker_shell"));

    /** Hunts one player may hold in one town at a time. */
    public static final int MAX_ACTIVE = 3;

    static CompoundTag tag(KingdomsData.State s) {
        if (!s.shop.contains("bounty")) s.shop.put("bounty", new CompoundTag());
        return s.shop.getCompound("bounty");
    }

    static String key(ServerPlayer p, Bounty b) {
        return p.getUUID() + "|" + b.key();
    }

    /** Kills so far, or -1 when the player has not taken this hunt in this town. */
    public static int progress(KingdomsData.State s, ServerPlayer p, Bounty b) {
        CompoundTag t = tag(s);
        String k = key(p, b);
        return t.contains(k) ? t.getInt(k) : -1;
    }

    public static int active(KingdomsData.State s, ServerPlayer p) {
        String pre = p.getUUID() + "|";
        int n = 0;
        for (String k : tag(s).getAllKeys()) if (k.startsWith(pre)) n++;
        return n;
    }

    public static boolean exists(Bounty b) {
        ResourceLocation id = ResourceLocation.parse(b.target());
        return b.kill() ? BuiltInRegistries.ENTITY_TYPE.containsKey(id) : BuiltInRegistries.ITEM.containsKey(id);
    }

    public static boolean open(ServerPlayer p, Bounty b) {
        return exists(b) && (b.gate().isEmpty() || QuestGate.done(p, b.gate()));
    }

    public static void take(KingdomsData data, KingdomsData.State s, ServerPlayer p, Bounty b) {
        if (progress(s, p, b) >= 0 || active(s, p) >= MAX_ACTIVE) return;
        tag(s).putInt(key(p, b), 0);
        data.setDirty();
    }

    public static void drop(KingdomsData data, KingdomsData.State s, ServerPlayer p, Bounty b) {
        tag(s).remove(key(p, b));
        data.setDirty();
    }

    /** Pays a finished hunt or a delivery. Returns false when it isn't done (or the items aren't there). */
    public static boolean claim(KingdomsData data, KingdomDef def, KingdomsData.State s, ServerPlayer p, Bounty b) {
        if (b.kill()) {
            if (progress(s, p, b) < b.count()) return false;
            tag(s).remove(key(p, b));
        } else {
            Item item = BuiltInRegistries.ITEM.get(ResourceLocation.parse(b.target()));
            if (item == Items.AIR || Boards.count(p, item) < b.count()) return false;
            Boards.take(p, item, b.count());
        }
        Economy.giveCoins(p, b.reward());
        Reputation.add(data, p, def, 2);
        data.setDirty();
        p.sendSystemMessage(Component.translatable("msg.dragonfall_kingdoms.bounty_paid", name(b), Economy.coinsText(b.reward()), def.name()));
        DragonfallKingdoms.LOG.info("[Dragonfall] kingdoms: {} finished bounty {} for {} ({} spurs)", p.getGameProfile().getName(), b.key(), def.id(), b.reward());
        return true;
    }

    /** A kill by a player counts for every matching hunt they hold, in any town. */
    public static void onKill(ServerPlayer p, LivingEntity dead) {
        String id = EntityType.getKey(dead.getType()).toString();
        KingdomsData data = KingdomsData.get(p.server);
        boolean any = false;
        for (KingdomDef def : KingdomDefs.all()) {
            KingdomsData.State s = data.state(def.id());
            if (!s.shop.contains("bounty")) continue;
            CompoundTag t = tag(s);
            for (Bounty b : ALL) {
                if (!b.kill() || !b.target().equals(id)) continue;
                String k = key(p, b);
                if (!t.contains(k)) continue;
                int n = t.getInt(k);
                if (n >= b.count()) continue;
                t.putInt(k, n + 1);
                any = true;
                if (n + 1 == b.count()) {
                    p.displayClientMessage(Component.translatable("msg.dragonfall_kingdoms.bounty_done", name(b), def.name()), true);
                }
            }
        }
        if (any) data.setDirty();
    }

    public static Component name(Bounty b) {
        return Component.translatable("bounty.dragonfall_kingdoms." + b.key());
    }

    public static ItemStack icon(Bounty b) {
        Item it = BuiltInRegistries.ITEM.get(ResourceLocation.parse(b.icon()));
        return new ItemStack(it == Items.AIR ? Items.PAPER : it);
    }

    static List<Bounty> visible(ServerPlayer p) {
        List<Bounty> out = new ArrayList<>();
        for (Bounty b : ALL) if (open(p, b)) out.add(b);
        return out;
    }

    private Bounties() {}
}
