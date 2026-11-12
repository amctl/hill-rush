
package com.pihu.hillclimb.terrain;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;

import java.util.Random;

public class TerrainGenerator {

    private final TerrainConfig config;
    private final Random random;

    // Fixed reference height for the entire world.
    private float baselineHeight;
    private boolean baselineInitialized = false;

    // Controls how strongly terrain returns towards baseline.
    private static final float RESTORING_STRENGTH = 0.12f;

    public TerrainGenerator(TerrainConfig config) {

        if (config == null) {
            throw new IllegalArgumentException(
                    "TerrainConfig cannot be null");
        }

        this.config = config;
        this.random = new Random(config.getSeed());
    }

    public Array<Vector2> generateControlPoints(
            float startX,
            float startY) {

        if (!Float.isFinite(startX)
                || !Float.isFinite(startY)) {
            throw new IllegalArgumentException(
                    "Starting coordinates must be finite");
        }

        // Establish the baseline only once.
        if (!baselineInitialized) {
            baselineHeight = startY;
            baselineInitialized = true;
        }

        Array<Vector2> points = new Array<>();

        int pointCount = config.getControlPointsPerChunk();

        float spacing = config.getChunkWidth() / (pointCount - 1);

        float currentY = startY;

        // Global height boundaries.
        float minimumHeight = baselineHeight - config.getMaxHeightOffset();

        float maximumHeight = baselineHeight + config.getMaxHeightOffset();

        for (int i = 0; i < pointCount; i++) {

            float x = startX + i * spacing;

            if (i > 0) {

                // Random terrain variation.
                float variation = (random.nextFloat() * 2f - 1f)
                        * config.getMaxHeightChange();

                // Pull terrain gently towards global baseline.
                float restoringForce = (baselineHeight - currentY)
                        * RESTORING_STRENGTH;

                currentY += variation + restoringForce;

                // Enforce global height boundaries.
                currentY = Math.max(
                        minimumHeight,
                        Math.min(maximumHeight, currentY));
            }

            points.add(new Vector2(x, currentY));
        }

        return points;
    }
}
