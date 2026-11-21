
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

        if (distance < 2500f) {

            flat = 20;
            rolling = 45;
            climb = 10;
            descent = 10;
            bumpy = 15;
            mountain = 0;

        } else if (distance < 7500f) {

            flat = 8;
            rolling = 27;
            climb = 20;
            descent = 20;
            bumpy = 15;
            mountain = 10;

        } else if (distance < 15000f) {
            // Stage 3 (300m - 600m): High-intensity hills & frequent mountain peaks
            flat = 4;
            rolling = 14;
            climb = 24;
            descent = 22;
            bumpy = 14;
            mountain = 22;

        } else {

            flat = 10;
            rolling = 20;
            climb = 25;
            descent = 22;
            bumpy = 13;
            mountain = 30;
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
