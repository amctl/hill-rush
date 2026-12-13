package com.pihu.hillclimb.data;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.TreeSet;
import java.util.stream.Collectors;

public class RunService implements Runnable {
    private final Repository<RunRecord> csvStore;
    private final Repository<RunRecord> jdbcStore;
    private final Queue<RunRecord> saveQueue = new LinkedList<>();
    private final List<RunRecord> allRuns = new ArrayList<>();
    private final Map<String, List<RunRecord>> runsByStage = new HashMap<>();
    private final Object lock = new Object();
    private final Thread worker;
    private volatile boolean running = true;

    public RunService(Repository<RunRecord> csvStore, Repository<RunRecord> jdbcStore) {
        this.csvStore = csvStore;
        this.jdbcStore = jdbcStore;
        loadInitial();
        this.worker = new Thread(this, "run-save-worker");
        this.worker.setDaemon(true);
        this.worker.start();
    }

    private void loadInitial() {
        try {
            List<RunRecord> loaded = csvStore.findAll();
            for (RunRecord r : loaded) {
                addToMemory(r);
            }
        } catch (GameDataException ignored) {
        }
    }

    private void addToMemory(RunRecord record) {
        synchronized (lock) {
            allRuns.add(record);
            runsByStage.computeIfAbsent(record.getStageId(), k -> new ArrayList<>()).add(record);
        }
    }

    public void saveAsync(RunRecord record) {
        if (record == null) {
            return;
        }
        addToMemory(record);
        synchronized (saveQueue) {
            saveQueue.add(record);
            saveQueue.notifyAll();
        }
    }

    public List<RunRecord> getTopRuns(String stageId, int limit) {
        synchronized (lock) {
            List<RunRecord> source = runsByStage.getOrDefault(stageId, allRuns);
            TreeSet<RunRecord> sorted = new TreeSet<>(source);
            return sorted.stream()
                    .limit(limit)
                    .collect(Collectors.toList());
        }
    }

    public int getBestDistance(String stageId) {
        synchronized (lock) {
            return runsByStage.getOrDefault(stageId, List.of())
                    .stream()
                    .mapToInt(RunRecord::getDistance)
                    .max()
                    .orElse(0);
        }
    }

    public int getTotalCoins() {
        synchronized (lock) {
            return allRuns.stream()
                    .mapToInt(RunRecord::getCoins)
                    .sum();
        }
    }

    @Override
    public void run() {
        while (running) {
            RunRecord next;
            synchronized (saveQueue) {
                while (saveQueue.isEmpty() && running) {
                    try {
                        saveQueue.wait();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        return;
                    }
                }
                next = saveQueue.poll();
            }
            if (next != null) {
                try {
                    csvStore.save(next);
                } catch (GameDataException ignored) {
                }
                if (jdbcStore != null) {
                    try {
                        jdbcStore.save(next);
                    } catch (GameDataException ignored) {
                    }
                }
            }
        }
    }

    public void shutdown() {
        running = false;
        worker.interrupt();
    }
}