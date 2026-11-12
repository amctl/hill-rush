
package com.pihu.hillclimb.terrain;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;

public class TerrainWorld {

    private final Array<Vector2> worldPoints;

    public TerrainWorld(Array<Terrain> terrains) {

        if (terrains == null || terrains.size == 0) {
            throw new IllegalArgumentException(
                    "TerrainWorld requires at least one terrain");
        }

        worldPoints = new Array<>();

        for (int i = 0; i < terrains.size; i++) {

            Terrain terrain = terrains.get(i);

            if (terrain == null || terrain.getSmoothPointCount() < 2) {
                throw new IllegalArgumentException(
                        "Every terrain must contain at least 2 smooth points");
            }

            int startIndex = 0;

            // Skip the first point if it duplicates
            // the previous chunk's ending point.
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

                worldPoints.add(new Vector2(point));
            }
        }
    }

    public int getPointCount() {
        return worldPoints.size;
    }

    public Vector2 getPoint(int index) {
        return new Vector2(worldPoints.get(index));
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

        // Find the current end of the world
        Vector2 previousEnd = worldPoints.peek();

        // Get the starting point of the new terrain
        Vector2 newStart = terrain.getSmoothPoint(0);

        // Verify that both chunks connect
        if (!previousEnd.epsilonEquals(newStart, 0.0001f)) {
            throw new IllegalArgumentException(
                    "New terrain does not connect to the existing world");
        }

        // Skip the duplicate starting point
        for (int i = 1; i < terrain.getSmoothPointCount(); i++) {

            Vector2 point = terrain.getSmoothPoint(i);

            if (point.x <= worldPoints.peek().x) {
                throw new IllegalArgumentException(
                        "New terrain X coordinates must increase");
            }

            worldPoints.add(new Vector2(point));
        }
    }

    public float getHeightAt(float x) {

        // Check whether X is within the terrain's range
        if (x <= worldPoints.first().x) {
            return worldPoints.first().y;
        }

        if (x >= worldPoints.peek().x) {
            return worldPoints.peek().y;
        }

        // Find the two neighbouring points
        for (int i = 0; i < worldPoints.size - 1; i++) {

            Vector2 point1 = worldPoints.get(i);
            Vector2 point2 = worldPoints.get(i + 1);

            // Check whether X lies between these points
            if (x >= point1.x && x <= point2.x) {

                // Calculate interpolation factor
                float t = (x - point1.x)
                        / (point2.x - point1.x);

                // Calculate height
                float height = point1.y
                        + t * (point2.y - point1.y);

                return height;
            }
        }

        throw new IllegalStateException(
                "Could not find terrain segment for x = " + x);
    }

    public float getSlopeAt(float x) {

        // Handle positions before the terrain begins
        if (x <= worldPoints.first().x) {
            Vector2 first = worldPoints.get(0);
            Vector2 second = worldPoints.get(1);

            return (second.y - first.y) / (second.x - first.x);
        }

        // Handle positions after the terrain ends
        if (x >= worldPoints.peek().x) {
            Vector2 last = worldPoints.peek();
            Vector2 previous = worldPoints.get(worldPoints.size - 2);

            return (last.y - previous.y) / (last.x - previous.x);
        }

        // Find the segment containing X
        for (int i = 0; i < worldPoints.size - 1; i++) {

            Vector2 point1 = worldPoints.get(i);
            Vector2 point2 = worldPoints.get(i + 1);

            if (x >= point1.x && x <= point2.x) {

                float deltaX = point2.x - point1.x;
                float deltaY = point2.y - point1.y;

                return deltaY / deltaX;
            }
        }

        throw new IllegalStateException(
                "Could not find terrain slope for x = " + x);
    }

    public float getAngleAt(float x) {

        float slope = getSlopeAt(x);

        return (float) Math.toDegrees(Math.atan(slope));
    }

}
