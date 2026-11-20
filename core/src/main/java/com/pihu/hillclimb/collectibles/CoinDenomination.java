package com.pihu.hillclimb.collectibles;

import java.util.Random;

public enum CoinDenomination {
    ONE(1, 0.45f),
    FIVE(5, 0.25f),
    TEN(10, 0.15f),
    TWENTY_FIVE(25, 0.09f),
    HUNDRED(100, 0.05f),
    FIVE_HUNDRED(500, 0.01f);

    private final int value;
    private final float weight;

    CoinDenomination(int value, float weight) {
        this.value = value;
        this.weight = weight;
    }

    public int getValue() {
        return value;
    }

    public float getWeight() {
        return weight;
    }

    /**
     * Selects a standard random denomination weighted toward lower values.
     */
    public static int getRandomValue(Random random) {
        float roll = random.nextFloat();
        float cumulative = 0f;

        for (CoinDenomination denomination : values()) {
            cumulative += denomination.weight;
            if (roll <= cumulative) {
                return denomination.value;
            }
        }

        return ONE.value;
    }

    /**
     * Selects a bonus / crest denomination with higher probability for valuable coins.
     */
    public static int getRandomBonusValue(Random random) {
        float roll = random.nextFloat();

        if (roll < 0.40f) {
            return TEN.value;
        } else if (roll < 0.70f) {
            return TWENTY_FIVE.value;
        } else if (roll < 0.92f) {
            return HUNDRED.value;
        } else {
            return FIVE_HUNDRED.value;
        }
    }
}
