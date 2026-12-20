package dev.dragonfall.kingdoms;

import com.google.gson.JsonElement;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Loads kingdom definitions from data/<ns>/dragonfall_kingdoms/*.json; a datapack can override or add kingdoms. */
public final class KingdomDefs extends SimpleJsonResourceReloadListener {
    private static Map<String, KingdomDef> defs = Map.of();

    public KingdomDefs() {
        super(new com.google.gson.Gson(), "dragonfall_kingdoms");
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> map, ResourceManager rm, ProfilerFiller profiler) {
        List<KingdomDef> list = new ArrayList<>();
        for (var e : map.entrySet()) {
            try {
                list.add(KingdomDef.parse(e.getKey().getPath(), e.getValue().getAsJsonObject()));
            } catch (Exception ex) {
                DragonfallKingdoms.LOG.error("[Dragonfall] kingdom definition {} failed: {}", e.getKey(), ex.toString());
            }
        }
        list.sort(Comparator.comparingInt(KingdomDef::order).thenComparing(KingdomDef::id));
        Map<String, KingdomDef> m = new LinkedHashMap<>();
        for (KingdomDef d : list) m.put(d.id(), d);
        defs = m;
        DragonfallKingdoms.LOG.info("[Dragonfall] loaded {} kingdom definitions: {}", m.size(), m.keySet());
    }

    public static Collection<KingdomDef> all() {
        return defs.values();
    }

    public static KingdomDef get(String id) {
        return defs.get(id);
    }
}
