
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
        private static final float MAX_ESCALATION_DISTANCE = 15000f;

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
                for (int i = 0; i < pointCount; i++) {

                        float x = startX + i * spacing;

                        if (i > 0) {
                                float progress = Math.max(0f, Math.min(1f, x / MAX_ESCALATION_DISTANCE));

                                float heightScale = 0.55f + progress * 0.80f; // 0.55x -> 1.35x
                                float slopeScale = 0.65f + progress * 0.50f; // 0.65x -> 1.15x
                                float curvatureScale = 1.0f + progress * 1.20f; // 1.00x -> 2.20x
                                float offsetScale = 0.80f + progress * 0.85f; // 0.80x -> 1.65x

                                float effectiveMaxHeightChange = config.getMaxHeightChange() * heightScale;
                                float effectiveSlopeAngle = Math.min(52f, config.getMaxSlopeAngle() * slopeScale);
                                float maxSlope = (float) Math.tan(Math.toRadians(effectiveSlopeAngle));
                                float maxHeightDifference = spacing * maxSlope;
                                float maxCurvatureDifference = config.getMaxCurvature() * curvatureScale * spacing
                                                * spacing;

                                float effectiveHeightOffset = config.getMaxHeightOffset() * offsetScale;
                                float minimumHeight = baselineHeight - effectiveHeightOffset;
                                float maximumHeight = baselineHeight + effectiveHeightOffset;
                                float variation = (random.nextFloat() * 2f - 1f)
                                                * effectiveMaxHeightChange
                                                * pattern.getVariationMultiplier();
                                float trend = pattern.getHeightTrend() * effectiveMaxHeightChange;
                                float restoringPull = RESTORING_STRENGTH * (1f - progress * 0.35f);
                                float restoringForce = (baselineHeight - currentY)
                                                * RESTORING_STRENGTH;

                                float heightChange = variation + trend + restoringForce;

                                heightChange = Math.max(-maxHeightDifference,
                                                Math.min(maxHeightDifference, heightChange));
                                heightChange = Math.max(-effectiveMaxHeightChange,
                                                Math.min(effectiveMaxHeightChange, heightChange));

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
