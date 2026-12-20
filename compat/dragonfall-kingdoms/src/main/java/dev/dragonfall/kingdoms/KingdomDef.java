package dev.dragonfall.kingdoms;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** One kingdom, read from data/<ns>/dragonfall_kingdoms/<id>.json (see the files in this mod's resources). */
public record KingdomDef(
        String id,
        int order,
        String style,
        int minDistance, int maxDistance,
        List<String> biomes,
        int maxHeightDiff,
        int coreRadius, int territoryRadius, int bufferRadius,
        int maxTownsfolk, int maxSoldiers,
        long population, long army,
        boolean joinable,
        String soldierSource,
        List<ResourceLocation> soldierTypes,
        String skinSet,
        int color,
        int startRep,
        Map<String, Integer> originRep,
        Map<String, Integer> vampirismRep,
        List<String> buildings,
        List<Trade> trades,
        String factionName,
        Eco eco,
        Map<String, Integer> relations,
        Map<String, Integer> npcs) {

    /** A shop line. price is in Numismatics spurs; buy = the kingdom sells to the player; npc = the town role that sells it (empty: by tag). */
    public record Trade(ResourceLocation item, int count, int price, boolean buy, String tag, String npc) {}

    /**
     * Daily economy numbers (phase 2). Amounts are stock units per 100 people (food, materials) or spurs.
     * taxPer100: spurs the abstract population pays per 100 people per day; raidPer100: spurs per 100 soldiers (raiders).
     */
    public record Eco(int foodMake, int foodNeed, int materialMake, int materialNeed, long treasury,
                      int taxPer100, int upkeepPer100, int raidPer100) {
        static Eco parse(JsonObject o) {
            return new Eco(GsonHelper.getAsInt(o, "food_make", 10), GsonHelper.getAsInt(o, "food_need", 9),
                    GsonHelper.getAsInt(o, "material_make", 4), GsonHelper.getAsInt(o, "material_need", 4),
                    GsonHelper.getAsLong(o, "treasury", 2000), GsonHelper.getAsInt(o, "tax_per_100", 8),
                    GsonHelper.getAsInt(o, "upkeep_per_100", 12), GsonHelper.getAsInt(o, "raid_per_100", 0));
        }
    }

    public Component name() {
        return Component.translatable("kingdom.dragonfall_kingdoms." + id);
    }

    /** The illager horde (never joinable) raids everyone; it is the "native" soldier kingdom. */
    public boolean isHorde() {
        return !joinable() && !usesRecruits();
    }

    public boolean usesRecruits() {
        return "recruits".equals(soldierSource);
    }

    /** Recruits faction / scoreboard team id (<= 16 chars is safest for vanilla teams). */
    public String teamId() {
        String t = "dfk_" + id;
        return t.length() > 16 ? t.substring(0, 16) : t;
    }

    public static KingdomDef parse(String id, JsonObject o) {
        List<String> biomes = new ArrayList<>();
        for (JsonElement e : GsonHelper.getAsJsonArray(o, "biomes", new JsonArray())) biomes.add(e.getAsString());
        List<ResourceLocation> soldiers = new ArrayList<>();
        for (JsonElement e : GsonHelper.getAsJsonArray(o, "soldier_types", new JsonArray())) soldiers.add(ResourceLocation.parse(e.getAsString()));
        List<String> buildings = new ArrayList<>();
        for (JsonElement e : GsonHelper.getAsJsonArray(o, "buildings", new JsonArray())) buildings.add(e.getAsString());
        Map<String, Integer> origin = new LinkedHashMap<>();
        JsonObject or = GsonHelper.getAsJsonObject(o, "origin_reputation", new JsonObject());
        for (var e : or.entrySet()) origin.put(e.getKey(), e.getValue().getAsInt());
        Map<String, Integer> vamp = new LinkedHashMap<>();
        JsonObject vr = GsonHelper.getAsJsonObject(o, "vampirism_reputation", new JsonObject());
        for (var e : vr.entrySet()) vamp.put(e.getKey(), e.getValue().getAsInt());
        Map<String, Integer> rel = new LinkedHashMap<>();
        JsonObject rl = GsonHelper.getAsJsonObject(o, "relations", new JsonObject());
        for (var e : rl.entrySet()) rel.put(e.getKey(), e.getValue().getAsInt());
        // town NPC roles: role -> town tier that unlocks it, -1 = this kingdom has none (default: the role's shop file)
        Map<String, Integer> npcs = new LinkedHashMap<>();
        JsonObject nr = GsonHelper.getAsJsonObject(o, "npcs", new JsonObject());
        for (var e : nr.entrySet()) npcs.put(e.getKey(), e.getValue().getAsInt());
        List<Trade> trades = new ArrayList<>();
        for (JsonElement e : GsonHelper.getAsJsonArray(o, "trades", new JsonArray())) {
            JsonObject t = e.getAsJsonObject();
            trades.add(new Trade(ResourceLocation.parse(GsonHelper.getAsString(t, "item")), GsonHelper.getAsInt(t, "count", 1),
                    GsonHelper.getAsInt(t, "price"), "buy".equals(GsonHelper.getAsString(t, "type", "buy")),
                    GsonHelper.getAsString(t, "tag", "goods"), GsonHelper.getAsString(t, "npc", "")));
        }
        return new KingdomDef(id,
                GsonHelper.getAsInt(o, "order", 0),
                GsonHelper.getAsString(o, "style"),
                GsonHelper.getAsInt(o, "min_distance"), GsonHelper.getAsInt(o, "max_distance"),
                biomes,
                GsonHelper.getAsInt(o, "max_height_diff", 6),
                GsonHelper.getAsInt(o, "core_radius", 100), GsonHelper.getAsInt(o, "territory_radius", 250), GsonHelper.getAsInt(o, "buffer_radius", 200),
                GsonHelper.getAsInt(o, "max_townsfolk", 12), GsonHelper.getAsInt(o, "max_soldiers", 12),
                GsonHelper.getAsLong(o, "population", 500), GsonHelper.getAsLong(o, "army", 100),
                GsonHelper.getAsBoolean(o, "joinable", true),
                GsonHelper.getAsString(o, "soldier_source", "recruits"),
                soldiers,
                GsonHelper.getAsString(o, "skin_set", "medieval"),
                Integer.decode(GsonHelper.getAsString(o, "color", "0xFFFFFF")),
                GsonHelper.getAsInt(o, "start_reputation", 0),
                origin, vamp, buildings, trades,
                GsonHelper.getAsString(o, "faction_name", id),
                Eco.parse(GsonHelper.getAsJsonObject(o, "economy", new JsonObject())),
                rel, npcs);
    }
}
