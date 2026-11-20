package com.pihu.hillclimb.collectibles;

import com.badlogic.gdx.utils.Array;
import com.pihu.hillclimb.terrain.TerrainWorld;

import java.util.Random;

public class CoinGenerator {

    private static final float COIN_RADIUS = 15f;
    private static final float BASE_CLEARANCE = 36f;
    private static final float MIN_FORMATION_GAP = 100f;
    private static final float MAX_FORMATION_GAP = 170f;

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
        float currentX = startX + 20f + random.nextFloat() * 25f;

        while (currentX < endX - 50f) {
            float slope = Math.abs(terrainWorld.getSlopeAt(currentX));
            int formationType = random.nextInt(5);
            float nextX = currentX;

            if (slope > 0.35f) {
                nextX = generateHillTrail(terrainWorld, coins, currentX, endX);
            } else {
                switch (formationType) {
                    case 0:
                        nextX = generateStraightTrail(terrainWorld, coins, currentX, endX);
                        break;
                    case 1:
                        nextX = generateGentleArc(terrainWorld, coins, currentX, endX);
                        break;
                    case 2:
                        nextX = generateHillTrail(terrainWorld, coins, currentX, endX);
                        break;
                    case 3:
                        nextX = generateCrestReward(terrainWorld, coins, currentX, endX);
                        break;
                    case 4:
                        nextX = generateBonusCluster(terrainWorld, coins, currentX, endX);
                        break;
                    default:
                        nextX = generateGentleArc(terrainWorld, coins, currentX, endX);
                        break;
                }
            }

            if (nextX <= currentX) {
                break;
            }

            currentX = nextX + MIN_FORMATION_GAP
                    + random.nextFloat() * (MAX_FORMATION_GAP - MIN_FORMATION_GAP);
        }

        return coins;
    }

    private float generateStraightTrail(
            TerrainWorld terrainWorld,
            Array<Coin> coins,
            float startX,
            float maxEndX) {

        int count = 3 + random.nextInt(3);
        float spacing = 34f;
        float totalWidth = (count - 1) * spacing;

        if (startX + totalWidth >= maxEndX) {
            return startX;
        }

        for (int i = 0; i < count; i++) {
            float x = startX + i * spacing;
            float terrainY = terrainWorld.getHeightAt(x);
            int value = CoinDenomination.getRandomValue(random);
            coins.add(new Coin(x, terrainY + BASE_CLEARANCE, COIN_RADIUS, value));
        }

        return startX + totalWidth;
    }

    private float generateGentleArc(
            TerrainWorld terrainWorld,
            Array<Coin> coins,
            float startX,
            float maxEndX) {

        int count = 5 + random.nextInt(2);
        float spacing = 34f;
        float totalWidth = (count - 1) * spacing;

        if (startX + totalWidth >= maxEndX) {
            return startX;
        }

        float maxArcHeight = 35f + random.nextFloat() * 25f;

        for (int i = 0; i < count; i++) {
            float x = startX + i * spacing;
            float t = (float) i / (count - 1);
            float arcOffset = 4f * t * (1f - t) * maxArcHeight;
            float terrainY = terrainWorld.getHeightAt(x);
            float y = terrainY + BASE_CLEARANCE + arcOffset;

            int value = (i == count / 2)
                    ? CoinDenomination.getRandomBonusValue(random)
                    : CoinDenomination.getRandomValue(random);

            coins.add(new Coin(x, y, COIN_RADIUS, value));
        }

        return startX + totalWidth;
    }

    private float generateHillTrail(
            TerrainWorld terrainWorld,
            Array<Coin> coins,
            float startX,
            float maxEndX) {

        int count = 4 + random.nextInt(3);
        float spacing = 32f;
        float totalWidth = (count - 1) * spacing;

        if (startX + totalWidth >= maxEndX) {
            return startX;
        }

        for (int i = 0; i < count; i++) {
            float x = startX + i * spacing;
            float terrainY = terrainWorld.getHeightAt(x);
            float y = terrainY + BASE_CLEARANCE + 4f;
            int value = CoinDenomination.getRandomValue(random);
            coins.add(new Coin(x, y, COIN_RADIUS, value));
        }

        return startX + totalWidth;
    }

    private float generateCrestReward(
            TerrainWorld terrainWorld,
            Array<Coin> coins,
            float startX,
            float maxEndX) {

        int count = 3 + random.nextInt(2);
        float spacing = 36f;
        float totalWidth = (count - 1) * spacing;

        if (startX + totalWidth >= maxEndX) {
            return startX;
        }

        float crestElevation = 45f + random.nextFloat() * 25f;

        for (int i = 0; i < count; i++) {
            float x = startX + i * spacing;
            float t = (float) i / (count - 1);
            float arc = 4f * t * (1f - t) * 18f;
            float terrainY = terrainWorld.getHeightAt(x);
            float y = terrainY + BASE_CLEARANCE + crestElevation + arc;

            int value = CoinDenomination.getRandomBonusValue(random);
            coins.add(new Coin(x, y, COIN_RADIUS, value));
        }

        return startX + totalWidth;
    }

    private float generateBonusCluster(
            TerrainWorld terrainWorld,
            Array<Coin> coins,
            float startX,
            float maxEndX) {

        float spacing = 32f;
        if (startX + spacing * 2f >= maxEndX) {
            return startX;
        }

        float midX = startX + spacing;
        float terrainY = terrainWorld.getHeightAt(midX);
        float baseY = terrainY + BASE_CLEARANCE;

        coins.add(new Coin(midX, baseY, COIN_RADIUS, CoinDenomination.getRandomValue(random)));
        coins.add(new Coin(startX, baseY + spacing, COIN_RADIUS, CoinDenomination.getRandomValue(random)));
        coins.add(new Coin(startX + spacing * 2f, baseY + spacing, COIN_RADIUS, CoinDenomination.getRandomValue(random)));
        coins.add(new Coin(midX, baseY + spacing * 2f, COIN_RADIUS, CoinDenomination.getRandomBonusValue(random)));

        return startX + spacing * 2f;
    }
}
