
package com.pihu.hillclimb.terrain;

public enum TerrainPattern {

    FLAT(0f, 0.18f),
    ROLLING_HILLS(0f, 0.65f),
    STEEP_CLIMB(0.58f, 0.85f),
    STEEP_DESCENT(-0.55f, 0.85f),
    BUMPY(0f, 1.15f),
    MOUNTAIN(0.15f, 1.55f);

    private final float heightTrend;
    private final float variationMultiplier;

    TerrainPattern(float heightTrend, float variationMultiplier) {
        this.heightTrend = heightTrend;
        this.variationMultiplier = variationMultiplier;
    }

    public float getHeightTrend() {
        return heightTrend;
    }

    public float getVariationMultiplier() {
        return variationMultiplier;
    }
}
