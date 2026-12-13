package com.pihu.hillclimb.collectibles;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.Array;
import com.pihu.hillclimb.terrain.TerrainWorld;

public class FuelManager {

    public static final float MAX_FUEL = 100f;
    private static final float CAN_RADIUS = 18f;
    private static final float GROUND_OFFSET = 22f;
    private static final float INITIAL_FIRST_CAN_OFFSET = 1150f;
    private static final float SPAWN_INTERVAL = 1500f;
    private float currentSpawnInterval = SPAWN_INTERVAL;
    private final Array<FuelCan> fuelCans = new Array<>();
    private float currentFuel = MAX_FUEL;
    private float nextSpawnX;

    public FuelManager(float startX) {
        this.nextSpawnX = startX + INITIAL_FIRST_CAN_OFFSET;
    }

    public void update(float deltaTime, boolean isAccelerating) {
        update(deltaTime, isAccelerating, 1.0f);
    }

    public void update(float deltaTime, boolean isAccelerating, float drainMultiplier) {
        // Base idle drain + extra drain when holding gas
        float drainRate = (isAccelerating ? 5.2f : 1.8f) * Math.max(0.1f, drainMultiplier);
        currentFuel = Math.max(0f, currentFuel - drainRate * deltaTime);
    }

    public void spawnAheadIfNeeded(TerrainWorld terrainWorld, float targetEndX) {
        while (nextSpawnX <= targetEndX) {
            float terrainY = terrainWorld.getHeightAt(nextSpawnX);
            fuelCans.add(new FuelCan(nextSpawnX, terrainY + GROUND_OFFSET, CAN_RADIUS));
            nextSpawnX += currentSpawnInterval;
            // Each subsequent fuel can spawns 180px (~7m) farther away, up to 3600px
            currentSpawnInterval = Math.min(2600f, currentSpawnInterval + 125f);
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
        currentSpawnInterval = SPAWN_INTERVAL;
        nextSpawnX = startX + INITIAL_FIRST_CAN_OFFSET;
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