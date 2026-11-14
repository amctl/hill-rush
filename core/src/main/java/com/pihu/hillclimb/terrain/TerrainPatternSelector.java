
package com.pihu.hillclimb.terrain;

import java.util.Random;

public class TerrainPatternSelector {

    private final Random random;

    public TerrainPatternSelector(long seed) {
        random = new Random(seed ^ 0x5DEECE66DL);
    }

    public TerrainPattern select(float distance) {

        if (!Float.isFinite(distance) || distance < 0f) {
            throw new IllegalArgumentException(
                    "Distance must be finite and non-negative");
        }

        int flat;
        int rolling;
        int climb;
        int descent;
        int bumpy;
        int mountain;

        if (distance < 2000f) {

            flat = 30;
            rolling = 45;
            climb = 0;
            descent = 0;
            bumpy = 25;
            mountain = 0;

        } else if (distance < 5000f) {

            flat = 15;
            rolling = 35;
            climb = 15;
            descent = 15;
            bumpy = 20;
            mountain = 0;

        } else {

            flat = 10;
            rolling = 20;
            climb = 15;
            descent = 15;
            bumpy = 20;
            mountain = 20;
        }

        int totalWeight = flat + rolling + climb + descent + bumpy + mountain;

        int selection = random.nextInt(totalWeight);

        if ((selection -= flat) < 0) {
            return TerrainPattern.FLAT;
        }

        if ((selection -= rolling) < 0) {
            return TerrainPattern.ROLLING_HILLS;
        }

        if ((selection -= climb) < 0) {
            return TerrainPattern.STEEP_CLIMB;
        }

        if ((selection -= descent) < 0) {
            return TerrainPattern.STEEP_DESCENT;
        }

        if ((selection -= bumpy) < 0) {
            return TerrainPattern.BUMPY;
        }

        return TerrainPattern.MOUNTAIN;
    }
}
