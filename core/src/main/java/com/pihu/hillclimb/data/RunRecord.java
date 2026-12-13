package com.pihu.hillclimb.data;

public class RunRecord implements Comparable<RunRecord> {
    private final String stageId;
    private final int distance;
    private final int coins;
    private final long timeMs;

    public RunRecord(String stageId, int distance, int coins, long timeMs) {
        if (stageId == null || stageId.trim().isEmpty()) {
            throw new IllegalArgumentException("Stage ID is required");
        }
        if (distance < 0 || coins < 0) {
            throw new IllegalArgumentException("Distance and coins cannot be negative");
        }
        this.stageId = stageId.trim();
        this.distance = distance;
        this.coins = coins;
        this.timeMs = timeMs;
    }

    public String getStageId() {
        return stageId;
    }

    public int getDistance() {
        return distance;
    }

    public int getCoins() {
        return coins;
    }

    public long getTimeMs() {
        return timeMs;
    }

    @Override
    public int compareTo(RunRecord other) {
        int distCmp = Integer.compare(other.distance, this.distance);
        if (distCmp != 0) {
            return distCmp;
        }
        int coinCmp = Integer.compare(other.coins, this.coins);
        if (coinCmp != 0) {
            return coinCmp;
        }
        return Long.compare(other.timeMs, this.timeMs);
    }
}