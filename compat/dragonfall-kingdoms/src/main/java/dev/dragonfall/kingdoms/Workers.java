package dev.dragonfall.kingdoms;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * One low-priority thread of the add-on's own for slow structure checks (site search, town upgrades). Minecraft's
 * background executor also generates chunks; long checks there held up the chunks the player was waiting for
 * (kingdoms.25 client test: 4-43 s behind while kingdoms were being placed).
 */
public final class Workers {
    public static final ExecutorService PLANNER = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "Dragonfall-Kingdoms-Planner");
        t.setDaemon(true);
        t.setPriority(Thread.MIN_PRIORITY);
        return t;
    });

    /**
     * On the planner thread: rests twice as long as the work since t0 took, so a check uses at most a third of a
     * core and the server, the client and chunk generation keep theirs (2-core machines). No-op elsewhere.
     */
    public static void rest(long t0) {
        if (!Thread.currentThread().getName().startsWith("Dragonfall-Kingdoms-Planner")) return;
        long ms = Math.min(1000, 2 * (System.nanoTime() - t0) / 1_000_000);
        if (ms <= 0) return;
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private Workers() {}
}
