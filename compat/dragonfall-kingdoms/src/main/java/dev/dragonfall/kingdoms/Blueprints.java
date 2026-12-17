package dev.dragonfall.kingdoms;

import com.ldtteam.structurize.blueprints.v1.Blueprint;
import com.ldtteam.structurize.blueprints.v1.BlueprintUtil;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.neoforged.fml.ModList;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Reads the blueprints that ship inside the MineColonies jar (blueprints/minecolonies/<style>/<path>.blueprint). */
public final class Blueprints {
    private static final int CACHE = 6;
    private static final Map<String, Blueprint> cache = new LinkedHashMap<>(16, 0.75F, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Blueprint> e) {
            return size() > CACHE;
        }
    };
    /** sizes are kept forever: they are tiny and needed for every layout. */
    private static final Map<String, int[]> sizes = new LinkedHashMap<>();

    /** "walls/gate/gate4@90": the piece is pasted turned a quarter clockwise (kingdoms.28). */
    public static boolean rotated(String path) {
        return (turns(path) & 1) == 1;
    }

    /** Quarter turns clockwise from an "@90" / "@180" / "@270" suffix (kingdoms.32: towers face the town). */
    public static int turns(String path) {
        int at = path.lastIndexOf('@');
        if (at < 0) return 0;
        try {
            return (Integer.parseInt(path.substring(at + 1)) / 90) & 3;
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    /** The path without its turn suffix. */
    public static String base(String path) {
        int at = path.lastIndexOf('@');
        return at < 0 ? path : path.substring(0, at);
    }

    /** The unrotated blueprint; the caller turns it when {@link #rotated} says so. */
    public static synchronized Blueprint load(String style, String path, HolderLookup.Provider registries) {
        if (path.startsWith("-")) return null; // a retired piece (kingdoms.30)
        path = base(path);
        int colon = path.indexOf(':');
        if (colon > 0) { style = path.substring(0, colon); path = path.substring(colon + 1); } // "medievaloak:decorations/misc/citysquare"
        String key = style + "/" + path;
        Blueprint bp = cache.get(key);
        if (bp != null) return bp;
        try {
            var mod = ModList.get().getModFileById("minecolonies");
            if (mod == null) {
                DragonfallKingdoms.LOG.error("[Dragonfall] kingdoms: MineColonies is not loaded, cannot read blueprint {}", key);
                return null;
            }
            Path file = mod.getFile().findResource("blueprints", "minecolonies", style, path + ".blueprint");
            if (!Files.exists(file)) {
                DragonfallKingdoms.LOG.error("[Dragonfall] missing blueprint minecolonies/{}", key);
                return null;
            }
            CompoundTag tag;
            try (InputStream in = Files.newInputStream(file)) {
                tag = NbtIo.readCompressed(in, NbtAccounter.unlimitedHeap());
            }
            bp = BlueprintUtil.readBlueprintFromNBT(tag, registries);
            if (bp == null) {
                DragonfallKingdoms.LOG.error("[Dragonfall] kingdoms: blueprint {} could not be parsed", key);
                return null;
            }
            cache.put(key, bp);
            sizes.put(key, new int[] {bp.getSizeX(), bp.getSizeY(), bp.getSizeZ()});
            return bp;
        } catch (Exception e) {
            DragonfallKingdoms.LOG.error("[Dragonfall] kingdoms: reading blueprint {} failed: {}", key, e.toString());
            return null;
        }
    }

    /** {sizeX, sizeY, sizeZ} or null when the blueprint is missing. */
    public static synchronized int[] size(String style, String path, HolderLookup.Provider registries) {
        if (path.startsWith("-")) return null;
        if (path.indexOf('@') >= 0) {
            int[] s = size(style, base(path), registries);
            return s == null || !rotated(path) ? s : new int[] {s[2], s[1], s[0]};
        }
        int colon = path.indexOf(':');
        if (colon > 0) { style = path.substring(0, colon); path = path.substring(colon + 1); }
        String key = style + "/" + path;
        int[] s = sizes.get(key);
        if (s != null) return s;
        return load(style, path, registries) == null ? null : sizes.get(key);
    }

    private Blueprints() {}
}
