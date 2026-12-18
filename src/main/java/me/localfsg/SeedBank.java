package me.localfsg;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

/** Pre-finds a seed in the background (low priority) so "Change Seed" can be instant. */
public final class SeedBank {
    private static final Map<String, Long> READY = new ConcurrentHashMap<>();
    private static final Map<String, AtomicBoolean> RUNNING = new ConcurrentHashMap<>();
    private static final ScheduledThreadPoolExecutor POOL = new ScheduledThreadPoolExecutor(1, r -> {
        Thread t = new Thread(r, "localfsg-bank");
        t.setDaemon(true);
        t.setPriority(Thread.MIN_PRIORITY);
        return t;
    });

    private SeedBank() {}

    private static String key(SeedType t, NetherMode m) { return t.name() + "/" + m.name(); }

    public static Long take(SeedType t, NetherMode m) { return READY.remove(key(t, m)); }

    public static synchronized void prefetch(SeedType t, NetherMode m, long delaySeconds) {
        String k = key(t, m);
        if (READY.containsKey(k) || RUNNING.containsKey(k)) return;
        AtomicBoolean cancel = new AtomicBoolean();
        RUNNING.put(k, cancel);
        POOL.schedule(() -> {
            try {
                Long s = SeedFinder.find(t, m, new AtomicInteger(), cancel);
                if (s != null) READY.put(k, s);
            } finally {
                RUNNING.remove(k);
            }
        }, delaySeconds, TimeUnit.SECONDS);
    }

    public static void cancelOthers(SeedType t, NetherMode m) {
        String keep = key(t, m);
        for (Map.Entry<String, AtomicBoolean> e : RUNNING.entrySet()) {
            if (!e.getKey().equals(keep)) e.getValue().set(true);
        }
    }
}
