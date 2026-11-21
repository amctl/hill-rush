package com.pihu.hillclimb.collectibles;

import com.badlogic.gdx.utils.Array;

public class CoinManager {

    private final Array<Coin> coins;
    private final Array<Coin> tempCollected;

    public CoinManager() {
        this.coins = new Array<>();
        this.tempCollected = new Array<>();
    }

    public void addCoins(Array<Coin> newCoins) {

        if (newCoins == null) {
            throw new IllegalArgumentException("Coin array cannot be null");
        }

        for (Coin coin : newCoins) {
            if (coin == null) {
                throw new IllegalArgumentException(
                        "Coin array cannot contain null values");
            }
        }

        coins.addAll(newCoins);
    }

    /**
     * Collects all coins overlapping with the collector area, adding newly collected coins to outCollected.
     */
    public int collectCoins(
            float collectorX,
            float collectorY,
            float collectorRadius,
            Array<Coin> outCollected) {

        if (!Float.isFinite(collectorX)
                || !Float.isFinite(collectorY)
                || !Float.isFinite(collectorRadius)
                || collectorRadius < 0f) {
            throw new IllegalArgumentException(
                    "Invalid collector position or radius");
        }

        int collectedValue = 0;

        for (int i = coins.size - 1; i >= 0; i--) {
            Coin coin = coins.get(i);

            float dx = collectorX - coin.getX();
            float dy = collectorY - coin.getY();
            float combinedRadius = collectorRadius + coin.getRadius();
            float distanceSquared = dx * dx + dy * dy;

            if (distanceSquared <= combinedRadius * combinedRadius) {
                if (coin.collect()) {
                    collectedValue += coin.getValue();
                    if (outCollected != null) {
                        outCollected.add(coin);
                    }
                }
                coins.removeIndex(i);
            }
        }

        return collectedValue;
    }

    /**
     * Overload for backwards compatibility that collects coins and returns the total value.
     */
    public int collectCoins(
            float collectorX,
            float collectorY,
            float collectorRadius) {
        tempCollected.clear();
        return collectCoins(collectorX, collectorY, collectorRadius, tempCollected);
    }

    /**
     * Safely cleans up uncollected coins that have fallen far behind the camera.
     */
    public int cullCoinsBehind(float minX) {
        int culledCount = 0;

        for (int i = coins.size - 1; i >= 0; i--) {
            Coin coin = coins.get(i);
            if (coin.getX() < minX) {
                coins.removeIndex(i);
                culledCount++;
            }
        }

        return culledCount;
    }

    public Array<Coin> getCoins() {
        return coins;
    }

    public int getCoinCount() {
        return coins.size;
    }

    public void clear() {
        coins.clear();
    }
}
