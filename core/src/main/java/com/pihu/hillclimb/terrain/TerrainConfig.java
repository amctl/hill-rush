
package com.pihu.hillclimb.terrain;

public class TerrainConfig {

    private final int subdivisionsPerSegment;
    private final float chunkWidth;
    private final long seed;

    // Terrain generation parameters
    private final int controlPointsPerChunk;
    private final float maxHeightChange;
    private final float maxHeightOffset;

    public TerrainConfig(
            int subdivisionsPerSegment,
            float chunkWidth,
            long seed,
            int controlPointsPerChunk,
            float maxHeightChange,
            float maxHeightOffset) {

        if (subdivisionsPerSegment < 1) {
            throw new IllegalArgumentException(
                    "Subdivisions must be at least 1");
        }

        if (!Float.isFinite(chunkWidth) || chunkWidth <= 0) {
            throw new IllegalArgumentException(
                    "Chunk width must be positive and finite");
        }

        if (controlPointsPerChunk < 2) {
            throw new IllegalArgumentException(
                    "At least 2 control points are required");
        }

        if (!Float.isFinite(maxHeightChange)
                || maxHeightChange <= 0) {
            throw new IllegalArgumentException(
                    "Maximum height change must be positive and finite");
        }

        if (!Float.isFinite(maxHeightOffset)
                || maxHeightOffset <= 0) {
            throw new IllegalArgumentException(
                    "Maximum height offset must be positive and finite");
        }

        this.subdivisionsPerSegment = subdivisionsPerSegment;
        this.chunkWidth = chunkWidth;
        this.seed = seed;
        this.controlPointsPerChunk = controlPointsPerChunk;
        this.maxHeightChange = maxHeightChange;
        this.maxHeightOffset = maxHeightOffset;
    }

    public int getSubdivisionsPerSegment() {
        return subdivisionsPerSegment;
    }

    public float getChunkWidth() {
        return chunkWidth;
    }

    public long getSeed() {
        return seed;
    }

    public int getControlPointsPerChunk() {
        return controlPointsPerChunk;
    }

    public float getMaxHeightChange() {
        return maxHeightChange;
    }

    public float getMaxHeightOffset() {
        return maxHeightOffset;
    }
}
