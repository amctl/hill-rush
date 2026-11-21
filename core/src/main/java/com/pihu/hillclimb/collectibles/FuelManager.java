package com.pihu.hillclimb.collectibles;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.Array;
import com.pihu.hillclimb.terrain.TerrainWorld;

public class FuelManager {

    public static final float MAX_FUEL = 100f;
    private static final float CAN_RADIUS = 18f;
    private static final float GROUND_OFFSET = 22f;
    private static final float SPAWN_INTERVAL = 950f;

    private final Array<FuelCan> fuelCans = new Array<>();
    private float currentFuel = MAX_FUEL;
    private float nextSpawnX;

    public FuelManager(float startX) {
        this.nextSpawnX = startX + 750f;
    }

    public void update(float deltaTime, boolean isAccelerating) {
        // Base idle drain + extra drain when holding gas
        float drainRate = isAccelerating ? 6.5f : 2.2f;
        currentFuel = Math.max(0f, currentFuel - drainRate * deltaTime);
    }

    public void spawnAheadIfNeeded(TerrainWorld terrainWorld, float targetEndX) {
        while (nextSpawnX <= targetEndX) {
            float terrainY = terrainWorld.getHeightAt(nextSpawnX);
            fuelCans.add(new FuelCan(nextSpawnX, terrainY + GROUND_OFFSET, CAN_RADIUS));
            nextSpawnX += SPAWN_INTERVAL;
        }
    }

    public boolean checkCollection(float collectorX, float collectorY, float collectorRadius,
            Array<FuelCan> outCollected) {
        boolean collectedAny = false;
        for (int i = fuelCans.size - 1; i >= 0; i--) {
            FuelCan can = fuelCans.get(i);
            float dx = collectorX - can.getX();
            float dy = collectorY - can.getY();
            float combinedRadius = collectorRadius + can.getRadius();

            if (dx * dx + dy * dy <= combinedRadius * combinedRadius) {
                if (can.collect()) {
                    currentFuel = MAX_FUEL;
                    collectedAny = true;
                    if (outCollected != null) {
                        outCollected.add(can);
                    }
                }
                fuelCans.removeIndex(i);
            }
        }
        return collectedAny;
    }

    public void cullBehind(float minX) {
        for (int i = fuelCans.size - 1; i >= 0; i--) {
            if (fuelCans.get(i).getX() < minX) {
                fuelCans.removeIndex(i);
            }
        }
    }

    public void reset(float startX) {
        fuelCans.clear();
        currentFuel = MAX_FUEL;
        nextSpawnX = startX + 750f;
    }

    public Array<FuelCan> getFuelCans() {
        return fuelCans;
    }

    public float getCurrentFuel() {
        return currentFuel;
    }

    public float getFuelPercentage() {
        return MathUtils.clamp(currentFuel / MAX_FUEL, 0f, 1f);
    }

    public boolean isOutOfFuel() {
        return currentFuel <= 0f;
    }
}