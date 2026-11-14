
package com.pihu.hillclimb.terrain;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;

import java.util.Random;

public class TerrainGenerator {

        private final TerrainConfig config;
        private final Random random;

        private float previousHeightChange = 0f;
        private float baselineHeight;
        private boolean baselineInitialized = false;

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

                return generateControlPoints(
                                startX,
                                startY,
                                TerrainPattern.ROLLING_HILLS);
        }

        public Array<Vector2> generateControlPoints(
                        float startX,
                        float startY,
                        TerrainPattern pattern) {

                if (!Float.isFinite(startX)
                                || !Float.isFinite(startY)
                                || pattern == null) {
                        throw new IllegalArgumentException(
                                        "Valid coordinates and terrain pattern are required");
                }

                if (!baselineInitialized) {
                        baselineHeight = startY;
                        baselineInitialized = true;
                }

                Array<Vector2> points = new Array<>();

                int pointCount = config.getControlPointsPerChunk();

                float spacing = config.getChunkWidth() / (pointCount - 1);

                float currentY = startY;

                float minimumHeight = baselineHeight - config.getMaxHeightOffset();

                float maximumHeight = baselineHeight + config.getMaxHeightOffset();

                float maxSlope = (float) Math.tan(
                                Math.toRadians(config.getMaxSlopeAngle()));

                float maxHeightDifference = spacing * maxSlope;

                float maxCurvatureDifference = config.getMaxCurvature() * spacing * spacing;

                for (int i = 0; i < pointCount; i++) {

                        float x = startX + i * spacing;

                        if (i > 0) {

                                float variation = (random.nextFloat() * 2f - 1f)
                                                * config.getMaxHeightChange()
                                                * pattern.getVariationMultiplier();

                                float trend = pattern.getHeightTrend()
                                                * config.getMaxHeightChange();

                                float restoringForce = (baselineHeight - currentY)
                                                * RESTORING_STRENGTH;

                                float heightChange = variation + trend + restoringForce;

                                heightChange = Math.max(
                                                -maxHeightDifference,
                                                Math.min(maxHeightDifference, heightChange));

                                heightChange = Math.max(
                                                -config.getMaxHeightChange(),
                                                Math.min(
                                                                config.getMaxHeightChange(),
                                                                heightChange));

                                float minimumAllowedChange = previousHeightChange - maxCurvatureDifference;

                                float maximumAllowedChange = previousHeightChange + maxCurvatureDifference;

                                heightChange = Math.max(
                                                minimumAllowedChange,
                                                Math.min(maximumAllowedChange, heightChange));

                                currentY += heightChange;

                                currentY = Math.max(
                                                minimumHeight,
                                                Math.min(maximumHeight, currentY));

                                previousHeightChange = heightChange;
                        }

                        points.add(new Vector2(x, currentY));
                }

                return points;
        }
}
