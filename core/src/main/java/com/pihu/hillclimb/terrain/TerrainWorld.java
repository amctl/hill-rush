
package com.pihu.hillclimb.terrain;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;

public class TerrainWorld {

    private final Array<Vector2> worldPoints;
    private final Array<TerrainPattern> segmentPatterns;
    private final float maxCurvature;

    public TerrainWorld(Array<Terrain> terrains, TerrainConfig config) {

        if (terrains == null || terrains.size == 0 || config == null) {
            throw new IllegalArgumentException(
                    "Terrains and config are required");
        }

        worldPoints = new Array<>();
        segmentPatterns = new Array<>();
        maxCurvature = config.getMaxCurvature();

        for (int i = 0; i < terrains.size; i++) {

            Terrain terrain = terrains.get(i);

            if (terrain == null || terrain.getSmoothPointCount() < 2) {
                throw new IllegalArgumentException(
                        "Every terrain must contain at least 2 smooth points");
            }

            int startIndex = 0;

            if (i > 0) {

                Vector2 previousEnd = worldPoints.peek();
                Vector2 currentStart = terrain.getSmoothPoint(0);

                if (!previousEnd.epsilonEquals(currentStart, 0.0001f)) {
                    throw new IllegalArgumentException(
                            "Terrain chunks do not connect at index " + i);
                }

                startIndex = 1;
            }

            for (int j = startIndex; j < terrain.getSmoothPointCount(); j++) {

                Vector2 point = terrain.getSmoothPoint(j);

                if (!worldPoints.isEmpty()
                        && point.x <= worldPoints.peek().x) {
                    throw new IllegalArgumentException(
                            "World point X coordinates must increase");
                }

                if (!worldPoints.isEmpty()) {
                    segmentPatterns.add(terrain.getPattern());
                }

                worldPoints.add(new Vector2(point));
            }
        }

        limitWorldCurvature();
    }

    private void limitWorldCurvature() {

        if (worldPoints.size < 3) {
            return;
        }

        for (int pass = 0; pass < 4096; pass++) {

            for (int i = 1; i < worldPoints.size - 1; i++) {
                limitPoint(i);
            }

            for (int i = worldPoints.size - 2; i > 0; i--) {
                limitPoint(i);
            }
        }
    }

    private void limitPoint(int index) {

        Vector2 previous = worldPoints.get(index - 1);
        Vector2 current = worldPoints.get(index);
        Vector2 next = worldPoints.get(index + 1);

        float dx1 = current.x - previous.x;
        float dx2 = next.x - current.x;

        if (dx1 <= 0f || dx2 <= 0f) {
            throw new IllegalStateException(
                    "World X coordinates must increase");
        }

        float slope1 = (current.y - previous.y) / dx1;
        float slope2 = (next.y - current.y) / dx2;

        float averageSpacing = (dx1 + dx2) * 0.5f;

        float curvature = Math.abs(slope2 - slope1) / averageSpacing;

        if (curvature <= maxCurvature) {
            return;
        }

        float targetDifference = Math.signum(slope2 - slope1)
                * maxCurvature * averageSpacing;

        float correctedY = (next.y / dx2 + previous.y / dx1 - targetDifference)
                / (1f / dx1 + 1f / dx2);

        current.y = correctedY;
    }

    public int getPointCount() {
        return worldPoints.size;
    }

    public Vector2 getPoint(int index) {
        return new Vector2(worldPoints.get(index));
    }

    public TerrainPattern getPatternForSegment(int index) {
        return segmentPatterns.get(index);
    }

    public TerrainPattern getPatternAt(float x) {

        for (int i = 0; i < worldPoints.size - 1; i++) {

            Vector2 current = worldPoints.get(i);
            Vector2 next = worldPoints.get(i + 1);

            if (x >= current.x && x <= next.x) {
                return segmentPatterns.get(i);
            }
        }

        if (x < worldPoints.first().x) {
            return segmentPatterns.first();
        }

        return segmentPatterns.peek();
    }

    public float getStartX() {
        return worldPoints.first().x;
    }

    public float getEndX() {
        return worldPoints.peek().x;
    }

    public void appendTerrain(Terrain terrain) {

        if (terrain == null || terrain.getSmoothPointCount() < 2) {
            throw new IllegalArgumentException(
                    "Valid terrain with at least 2 points is required");
        }

        Vector2 previousEnd = worldPoints.peek();
        Vector2 newStart = terrain.getSmoothPoint(0);

        if (!previousEnd.epsilonEquals(newStart, 0.0001f)) {
            throw new IllegalArgumentException(
                    "New terrain does not connect to the existing world");
        }

        Array<Vector2> newPoints = new Array<>();

        float previousX = previousEnd.x;

        for (int i = 1; i < terrain.getSmoothPointCount(); i++) {

            Vector2 point = terrain.getSmoothPoint(i);

            if (point.x <= previousX) {
                throw new IllegalArgumentException(
                        "New terrain X coordinates must increase");
            }

            newPoints.add(new Vector2(point));
            previousX = point.x;
        }

        for (Vector2 point : newPoints) {
            worldPoints.add(point);
            segmentPatterns.add(terrain.getPattern());
        }

        limitWorldCurvature();
    }

    public float getHeightAt(float x) {

        if (x <= worldPoints.first().x) {
            return worldPoints.first().y;
        }

        if (x >= worldPoints.peek().x) {
            return worldPoints.peek().y;
        }

        for (int i = 0; i < worldPoints.size - 1; i++) {

            Vector2 point1 = worldPoints.get(i);
            Vector2 point2 = worldPoints.get(i + 1);

            if (x >= point1.x && x <= point2.x) {

                float t = (x - point1.x) / (point2.x - point1.x);

                return point1.y + t * (point2.y - point1.y);
            }
        }

        throw new IllegalStateException(
                "Could not find terrain segment for x = " + x);
    }

    public float getSlopeAt(float x) {

        if (x <= worldPoints.first().x) {

            Vector2 first = worldPoints.get(0);
            Vector2 second = worldPoints.get(1);

            return (second.y - first.y) / (second.x - first.x);
        }

        if (x >= worldPoints.peek().x) {

            Vector2 last = worldPoints.peek();
            Vector2 previous = worldPoints.get(worldPoints.size - 2);

            return (last.y - previous.y) / (last.x - previous.x);
        }

        for (int i = 0; i < worldPoints.size - 1; i++) {

            Vector2 point1 = worldPoints.get(i);
            Vector2 point2 = worldPoints.get(i + 1);

            if (x >= point1.x && x <= point2.x) {
                return (point2.y - point1.y)
                        / (point2.x - point1.x);
            }
        }

        throw new IllegalStateException(
                "Could not find terrain slope for x = " + x);
    }

    public float getAngleAt(float x) {
        return (float) Math.toDegrees(Math.atan(getSlopeAt(x)));
    }
}
