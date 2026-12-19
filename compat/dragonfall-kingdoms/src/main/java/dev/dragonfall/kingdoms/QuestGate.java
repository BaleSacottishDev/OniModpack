package dev.dragonfall.kingdoms;

import net.minecraft.server.level.ServerPlayer;

import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HashMap;
import java.util.Map;

/**
 * Whether a player's FTB Quests team has finished a quest of the pack's quest book, by the quest key that
 * tools/gen_quests.py uses (its id is sha1("quest/" + key), first 16 hex digits with the top bit cleared). Read through reflection so the
 * add-on still runs without FTB Quests; then, or when the quest is not in the book, nothing is locked.
 */
public final class QuestGate {
    private static boolean failed;
    private static Map<String, Object> quests;
    private static Object fileSeen;

    public static boolean done(ServerPlayer p, String key) {
        if (failed || key == null || key.isEmpty()) return true;
        try {
            Class<?> api = Class.forName("dev.ftb.mods.ftbquests.api.FTBQuestsAPI");
            Object inst = api.getMethod("api").invoke(null);
            Object file = inst.getClass().getMethod("getQuestFile", boolean.class).invoke(inst, false);
            if (file == null) return true;
            if (quests == null || fileSeen != file) {
                Map<String, Object> m = new HashMap<>();
                Method forAll = file.getClass().getMethod("forAllQuests", java.util.function.Consumer.class);
                forAll.invoke(file, (java.util.function.Consumer<Object>) q -> {
                    try {
                        m.put(String.valueOf(q.getClass().getMethod("getCodeString").invoke(q)), q);
                    } catch (Exception ignored) {
                    }
                });
                quests = m;
                fileSeen = file;
            }
            Object quest = quests.get(code(key));
            if (quest == null) return true;
            Object team = null;
            for (Method mt : file.getClass().getMethods()) {
                if (mt.getName().equals("getOrCreateTeamData") && mt.getParameterCount() == 1 && mt.getParameterTypes()[0].isAssignableFrom(p.getClass())) {
                    team = mt.invoke(file, p);
                    break;
                }
            }
            if (team == null) return true;
            for (Method mt : team.getClass().getMethods()) {
                if (mt.getName().equals("isCompleted") && mt.getParameterCount() == 1 && mt.getParameterTypes()[0].isInstance(quest)) {
                    return (Boolean) mt.invoke(team, quest);
                }
            }
            return true;
        } catch (ClassNotFoundException e) {
            failed = true;
            return true;
        } catch (Exception e) {
            failed = true;
            DragonfallKingdoms.LOG.warn("[Dragonfall] kingdoms: quest check failed, Act-locked goods are unlocked: {}", e.toString());
            return true;
        }
    }

    static String code(String key) {
        try {
            byte[] h = MessageDigest.getInstance("SHA-1").digest(("quest/" + key).getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            h[0] &= 0x7F; // FTB Quests parses ids as signed longs, so gen_quests.py clears the top bit (quest 0.18.1+)
            for (int i = 0; i < 8; i++) sb.append(String.format("%02X", h[i]));
            return sb.toString();
        } catch (Exception e) {
            return key;
        }
    }

    private QuestGate() {}
}
