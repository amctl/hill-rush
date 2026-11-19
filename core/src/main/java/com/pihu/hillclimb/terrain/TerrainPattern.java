
package com.pihu.hillclimb.terrain;

public enum TerrainPattern {

    FLAT(0f, 0.15f),
    ROLLING_HILLS(0f, 0.55f),
    STEEP_CLIMB(0.35f, 0.65f),
    STEEP_DESCENT(-0.35f, 0.65f),
    BUMPY(0f, 1f),
    MOUNTAIN(0f, 1.25f);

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
