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

    private Workers() {}
}
