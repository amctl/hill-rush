package com.pihu.hillclimb.collectibles;

import com.badlogic.gdx.utils.Array;
import com.pihu.hillclimb.terrain.TerrainWorld;

import java.util.Random;

public class CoinGenerator {

    private static final float COIN_RADIUS = 15f;
    private static final float MIN_SPACING = 48f;
    private static final float MAX_SPACING = 128f;
    private static final float MIN_CLEARANCE = 20f;
    private static final float MAX_CLEARANCE = 44f;

    private final Random random;

    public CoinGenerator(long seed) {
        this.random = new Random(seed);
    }

    public Array<Coin> generate(
            TerrainWorld terrainWorld,
            float startX,
            float endX) {

        if (terrainWorld == null) {
            throw new IllegalArgumentException("TerrainWorld cannot be null");
        }

        if (!Float.isFinite(startX)
                || !Float.isFinite(endX)
                || startX >= endX) {
            throw new IllegalArgumentException("Invalid generation range");
        }

        float worldStartX = terrainWorld.getStartX() - 0.01f;
        float worldEndX = terrainWorld.getEndX() + 0.01f;

        if (startX < worldStartX || endX > worldEndX) {
            throw new IllegalArgumentException(
                    "Generation range must be inside the terrain world");
        }

        Array<Coin> coins = new Array<>();
        float currentX = startX + 25f + random.nextFloat() * 40f;

        while (currentX < endX - 25f) {
            float terrainY = terrainWorld.getHeightAt(currentX);

            // 20% chance for a higher-value bonus coin placed slightly higher
            boolean isBonus = random.nextFloat() < 0.20f;
            int value = isBonus
                    ? CoinDenomination.getRandomBonusValue(random)
                    : CoinDenomination.getRandomValue(random);

            float heightOffset = isBonus
                    ? (32f + random.nextFloat() * 14f)
                    : (MIN_CLEARANCE + random.nextFloat() * (MAX_CLEARANCE - MIN_CLEARANCE));

            coins.add(new Coin(currentX, terrainY + heightOffset, COIN_RADIUS, value));

            // Random gap between individual coins so there are no rigid clumps or long
            // empty pauses
            currentX += MIN_SPACING + random.nextFloat() * (MAX_SPACING - MIN_SPACING);
        }

        return coins;
    }
}