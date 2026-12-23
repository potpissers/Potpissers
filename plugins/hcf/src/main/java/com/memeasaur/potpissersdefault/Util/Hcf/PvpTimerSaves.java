package com.memeasaur.potpissersdefault.Util.Hcf;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.*;
import java.util.function.ObjIntConsumer;

// One writer thread, so saves reach the database in the order they were made.
// The latest value is kept in memory, so a rejoin never reads one that is still queued.
public class PvpTimerSaves {
    private final ObjIntConsumer<Integer> writer;
    private final Map<UUID, Integer> latest = new ConcurrentHashMap<>();
    private final ExecutorService executor = Executors.newSingleThreadExecutor(runnable -> {
        Thread thread = new Thread(runnable, "pvp-timer-saves");
        thread.setDaemon(true);
        return thread;
    });

    public PvpTimerSaves(ObjIntConsumer<Integer> writer) {
        this.writer = writer;
    }

    public void save(UUID uuid, int sqliteId, int timer) {
        latest.put(uuid, timer);
        executor.execute(() -> writer.accept(sqliteId, timer));
    }

    public int recall(UUID uuid, int databaseTimer) {
        return latest.getOrDefault(uuid, databaseTimer);
    }

    public void flush() {
        try {
            executor.submit(() -> {}).get(10, TimeUnit.SECONDS);
        } catch (InterruptedException | ExecutionException | TimeoutException e) {
            throw new RuntimeException("pvp timers were not all saved", e);
        }
    }
}
