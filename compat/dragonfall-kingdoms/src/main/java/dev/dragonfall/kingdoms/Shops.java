package dev.dragonfall.kingdoms;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * What each town NPC sells (PLAN-20261219-02). One file per role in data/<ns>/dragonfall_kingdoms_shops/<role>.json:
 * the town tier that unlocks the role, its skins, the buildings it stands near and its trades. A trade may need a
 * status or reputation, a finished quest (Act gate), be a daily rare roll (sold once per town per day, or per week),
 * pick one of several items for the day, or make its item from an inline loot entry (spell scrolls, gems).
 */
public final class Shops extends SimpleJsonResourceReloadListener {
    /** Reputation that counts as "friendly". */
    public static final int FRIENDLY = 25;

    public record ShopTrade(String key, KingdomDef.Trade base, List<ResourceLocation> variants, Status minStatus, int minRep,
                            String gate, double rare, boolean weekly, JsonObject loot, int level) {
        boolean isRare() { return rare > 0; }
    }

    public record RoleDef(TownRole role, int tier, List<String> skins, List<String> near, List<ShopTrade> trades, JsonObject extra) {}

    private static Map<TownRole, RoleDef> roles = Map.of();

    public Shops() {
        super(new com.google.gson.Gson(), "dragonfall_kingdoms_shops");
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> map, ResourceManager rm, ProfilerFiller profiler) {
        Map<TownRole, RoleDef> m = new HashMap<>();
        for (var e : map.entrySet()) {
            TownRole r = TownRole.byKey(e.getKey().getPath());
            if (r == null || r == TownRole.TOWNSFOLK) {
                DragonfallKingdoms.LOG.warn("[Dragonfall] kingdoms: shop file {} names no town role", e.getKey());
                continue;
            }
            try {
                m.put(r, parse(r, e.getValue().getAsJsonObject()));
            } catch (Exception ex) {
                DragonfallKingdoms.LOG.error("[Dragonfall] kingdoms: shop {} failed: {}", e.getKey(), ex.toString());
            }
        }
        roles = m;
        LOOT.clear();
        DragonfallKingdoms.LOG.info("[Dragonfall] loaded {} town NPC shops: {}", m.size(), m.keySet());
    }

    static RoleDef parse(TownRole r, JsonObject o) {
        List<String> skins = new ArrayList<>();
        for (JsonElement e : GsonHelper.getAsJsonArray(o, "skins", new JsonArray())) skins.add(e.getAsString());
        List<String> near = new ArrayList<>();
        for (JsonElement e : GsonHelper.getAsJsonArray(o, "near", new JsonArray())) near.add(e.getAsString());
        List<ShopTrade> trades = new ArrayList<>();
        int i = 0;
        for (JsonElement e : GsonHelper.getAsJsonArray(o, "trades", new JsonArray())) trades.add(trade(r.key + "/" + i++, e.getAsJsonObject()));
        return new RoleDef(r, GsonHelper.getAsInt(o, "tier", 1), skins, near, trades, o);
    }

    static ShopTrade trade(String key, JsonObject t) {
        List<ResourceLocation> variants = new ArrayList<>();
        if (t.has("items")) for (JsonElement v : t.getAsJsonArray("items")) variants.add(ResourceLocation.parse(v.getAsString()));
        String item = GsonHelper.getAsString(t, "item", variants.isEmpty() ? "minecraft:air" : variants.get(0).toString());
        KingdomDef.Trade base = new KingdomDef.Trade(ResourceLocation.parse(item), GsonHelper.getAsInt(t, "count", 1),
                GsonHelper.getAsInt(t, "price"), "buy".equals(GsonHelper.getAsString(t, "type", "buy")),
                GsonHelper.getAsString(t, "tag", "goods"), "");
        String min = GsonHelper.getAsString(t, "min", "");
        Status ms = Status.STRANGER;
        int mr = Integer.MIN_VALUE;
        switch (min) {
            case "friendly" -> mr = FRIENDLY;
            case "citizen" -> ms = Status.CITIZEN;
            case "noble" -> ms = Status.NOBLE;
            default -> {}
        }
        return new ShopTrade(key, base, variants, ms, mr, GsonHelper.getAsString(t, "gate", ""),
                GsonHelper.getAsDouble(t, "rare", 0), GsonHelper.getAsBoolean(t, "weekly", false),
                t.has("loot") ? t.getAsJsonObject("loot") : null, Math.max(1, Math.min(5, GsonHelper.getAsInt(t, "level", 1))));
    }

    public static RoleDef role(TownRole r) {
        return roles.get(r);
    }

    /** Whether this town has the role now: on in its kingdom file (or by default) and its tier reached. */
    public static boolean present(KingdomDef def, KingdomsData.State s, TownRole r) {
        RoleDef rd = roles.get(r);
        if (rd == null) return false;
        int tier = def.npcs().getOrDefault(r.key, rd.tier());
        return tier >= 0 && s.tier >= tier;
    }

    /** The role's own trades, then the kingdom's own lines that go to this role (by "npc", or food -> food merchant, rest -> smith). */
    public static List<ShopTrade> tradesFor(KingdomDef def, TownRole r) {
        List<ShopTrade> out = new ArrayList<>();
        RoleDef rd = roles.get(r);
        if (rd != null) out.addAll(rd.trades());
        int i = 0;
        for (KingdomDef.Trade t : def.trades()) {
            TownRole to = TownRole.byKey(t.npc());
            if (to == null) to = "food".equals(t.tag()) ? TownRole.FOOD : TownRole.SMITH;
            if (to == r) out.add(new ShopTrade(def.id() + "/" + i, t, List.of(), Status.STRANGER, Integer.MIN_VALUE, "", 0, false, null, 1));
            i++;
        }
        return out;
    }

    // ---------------------------------------------------------------- daily rolls

    /** Same numbers all day for one town, role line and day. */
    static long seed(KingdomDef def, long day, String key) {
        return (def.id() + "|" + day + "|" + key).hashCode() * 6364136223846793005L + day;
    }

    /** Whether a rare line is on offer today. */
    public static boolean rolled(KingdomDef def, KingdomsData.State s, ShopTrade t) {
        if (!t.isRare()) return true;
        java.util.Random r = new java.util.Random(seed(def, s.ecoDay, t.key()));
        return r.nextDouble() < t.rare();
    }

    static String soldKey(KingdomsData.State s, ShopTrade t) {
        return t.weekly() ? "w" + (s.ecoDay / 7) + "/" + t.key() : "d" + s.ecoDay + "/" + t.key();
    }

    public static boolean sold(KingdomsData.State s, ShopTrade t) {
        if (!t.isRare()) return false;
        return sold(s).contains(soldKey(s, t));
    }

    public static void markSold(KingdomsData.State s, ShopTrade t) {
        if (!t.isRare()) return;
        net.minecraft.nbt.CompoundTag sold = sold(s);
        sold.putBoolean(soldKey(s, t), true);
        // keep only this day's and this week's marks
        for (String k : new HashSet<>(sold.getAllKeys())) {
            if (!k.startsWith("d" + s.ecoDay + "/") && !k.startsWith("w" + (s.ecoDay / 7) + "/")) sold.remove(k);
        }
    }

    static net.minecraft.nbt.CompoundTag sold(KingdomsData.State s) {
        if (!s.shop.contains("sold")) s.shop.put("sold", new net.minecraft.nbt.CompoundTag());
        return s.shop.getCompound("sold");
    }

    /** Whether the player may see this line (status, reputation, Act gate). */
    public static boolean allowed(KingdomsData data, ServerPlayer p, KingdomDef def, Status st, ShopTrade t) {
        if (st.ordinal() < t.minStatus().ordinal()) return false;
        if (t.minRep() != Integer.MIN_VALUE && st.ordinal() < Status.CITIZEN.ordinal() && Reputation.get(data, p, def) < t.minRep()) return false;
        return t.gate().isEmpty() || QuestGate.done(p, t.gate());
    }

    /** The stack this line sells today, or null when the item (or its mod) is missing. */
    public static ItemStack stack(MinecraftServer server, ServerPlayer p, KingdomDef def, KingdomsData.State s, ShopTrade t) {
        ResourceLocation id = t.base().item();
        if (!t.variants().isEmpty()) {
            java.util.Random r = new java.util.Random(seed(def, s.ecoDay, t.key() + "#v"));
            id = t.variants().get(r.nextInt(t.variants().size()));
        }
        if (t.loot() != null) {
            ItemStack st = fromLoot(server, p, t, seed(def, s.ecoDay, t.key() + "#l"));
            if (st != null && !st.isEmpty()) return st;
            return null;
        }
        Item item = BuiltInRegistries.ITEM.getOptional(id).orElse(null);
        if (item == null || item == Items.AIR) {
            if (MISSING.add(id.toString())) DragonfallKingdoms.LOG.warn("[Dragonfall] missing item {} for town shop {}", id, t.key());
            return null;
        }
        return new ItemStack(item, t.base().count());
    }

    private static final Set<String> MISSING = new HashSet<>();
    private static final Map<String, LootTable> LOOT = new HashMap<>();

    /** One roll of an inline loot entry: {"type":"minecraft:item","name":...,"functions":[...]} or a mod's own entry type. */
    private static ItemStack fromLoot(MinecraftServer server, ServerPlayer p, ShopTrade t, long seed) {
        LootTable table = LOOT.computeIfAbsent(t.key(), k -> {
            JsonObject pool = new JsonObject();
            pool.addProperty("rolls", 1);
            JsonArray entries = new JsonArray();
            entries.add(t.loot());
            pool.add("entries", entries);
            JsonObject root = new JsonObject();
            JsonArray pools = new JsonArray();
            pools.add(pool);
            root.add("pools", pools);
            RegistryOps<JsonElement> ops = RegistryOps.create(JsonOps.INSTANCE, server.registryAccess());
            var res = LootTable.DIRECT_CODEC.parse(ops, root);
            if (res.error().isPresent()) {
                DragonfallKingdoms.LOG.warn("[Dragonfall] missing loot for town shop {}: {}", t.key(), res.error().get().message());
                return LootTable.EMPTY;
            }
            return res.result().orElse(LootTable.EMPTY);
        });
        if (table == LootTable.EMPTY) return null;
        ServerLevel level = p.serverLevel();
        LootParams params = new LootParams.Builder(level)
                .withParameter(LootContextParams.ORIGIN, p.position())
                .withOptionalParameter(LootContextParams.THIS_ENTITY, p)
                .create(LootContextParamSets.CHEST);
        try {
            var items = table.getRandomItems(params, seed);
            return items.isEmpty() ? null : items.get(0);
        } catch (Exception ex) {
            DragonfallKingdoms.LOG.warn("[Dragonfall] town shop {}: loot roll failed: {}", t.key(), ex.toString());
            return null;
        }
    }

    /** At server start: every item, mercenary and loot entry of the town shops and lord's jobs must exist (CI greps "[Dragonfall] missing"). */
    public static void check(MinecraftServer server) {
        int lines = 0;
        Set<ResourceLocation> seen = new HashSet<>();
        for (KingdomDef def : KingdomDefs.all()) {
            for (TownRole r : TownRole.values()) {
                if (r == TownRole.TOWNSFOLK) continue;
                for (ShopTrade t : tradesFor(def, r)) {
                    lines++;
                    List<ResourceLocation> ids = new ArrayList<>(t.variants());
                    if (ids.isEmpty() && t.loot() == null) ids.add(t.base().item());
                    for (ResourceLocation id : ids) {
                        if (!BuiltInRegistries.ITEM.containsKey(id) && seen.add(id)) DragonfallKingdoms.LOG.warn("[Dragonfall] missing item {} for town shop {} ({})", id, t.key(), def.id());
                    }
                }
            }
        }
        for (ShopTrade t : allLoot()) {
            JsonObject root = new JsonObject();
            JsonArray pools = new JsonArray();
            JsonObject pool = new JsonObject();
            pool.addProperty("rolls", 1);
            JsonArray entries = new JsonArray();
            entries.add(t.loot());
            pool.add("entries", entries);
            pools.add(pool);
            root.add("pools", pools);
            var res = LootTable.DIRECT_CODEC.parse(RegistryOps.create(JsonOps.INSTANCE, server.registryAccess()), root);
            if (res.error().isPresent()) DragonfallKingdoms.LOG.warn("[Dragonfall] missing loot for town shop {}: {}", t.key(), res.error().get().message());
        }
        for (NpcViews.Hire h : NpcViews.hires()) {
            if (!BuiltInRegistries.ENTITY_TYPE.containsKey(h.entity())) DragonfallKingdoms.LOG.warn("[Dragonfall] missing entity {} for the town captain", h.entity());
        }
        for (Bounties.Bounty b : Bounties.ALL) {
            if (!Bounties.exists(b)) DragonfallKingdoms.LOG.warn("[Dragonfall] missing {} {} for bounty {}", b.kill() ? "entity" : "item", b.target(), b.key());
        }
        DragonfallKingdoms.LOG.info("[Dragonfall] kingdoms: checked {} town shop lines, {} roles", lines, roles.size());
    }

    private static List<ShopTrade> allLoot() {
        List<ShopTrade> out = new ArrayList<>();
        for (RoleDef rd : roles.values()) for (ShopTrade t : rd.trades()) if (t.loot() != null) out.add(t);
        return out;
    }
}
