package dev.dragonfall.kingdoms;

import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

/** Grants this mod's advancements (impossible criteria, awarded from code); FTB Quests reads them. */
public final class Advancements {
    public static void grant(ServerPlayer p, String path) {
        try {
            AdvancementHolder a = p.server.getAdvancements().get(ResourceLocation.fromNamespaceAndPath(DragonfallKingdoms.MODID, path));
            if (a == null) return;
            AdvancementProgress pr = p.getAdvancements().getOrStartProgress(a);
            if (pr.isDone()) return;
            for (String c : pr.getRemainingCriteria()) p.getAdvancements().award(a, c);
        } catch (Exception ex) {
            DragonfallKingdoms.LOG.error("[Dragonfall] kingdoms: advancement {} failed: {}", path, ex.toString());
        }
    }

    private Advancements() {}
}
