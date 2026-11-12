
package com.pihu.hillclimb.terrain;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;

public class Terrain {

    // Original terrain control points
    private Array<Vector2> terrainPoints;

    // Generated smooth terrain points
    private Array<Vector2> smoothPoints;

    // Constructor
    public Terrain() {

        terrainPoints = new Array<>();

        terrainPoints.add(new Vector2(100, 100)); // P0
        terrainPoints.add(new Vector2(200, 180)); // P1
        terrainPoints.add(new Vector2(300, 250)); // P2
        terrainPoints.add(new Vector2(400, 170)); // P3
        terrainPoints.add(new Vector2(500, 120)); // P4

        // Initialize smooth points
        smoothPoints = new Array<>();

        // Generate smooth terrain
        generateSmoothPoints();
    }

    public Terrain(
            TerrainChunk chunk,
            Vector2 previousNeighbour,
            Vector2 nextNeighbour,
            TerrainConfig config) {

        if (chunk == null || config == null
                || previousNeighbour == null
                || nextNeighbour == null) {
            throw new IllegalArgumentException(
                    "Chunk, neighbours and config cannot be null");
        }

        terrainPoints = new Array<>();

        // Copy the current chunk's control points
        for (int i = 0; i < chunk.getControlPointCount(); i++) {
            terrainPoints.add(chunk.getControlPoint(i));
        }

        // Generate smooth points using neighbouring information
        TerrainSmoother smoother = new TerrainSmoother(
                config.getSubdivisionsPerSegment());

        smoothPoints = smoother.smooth(
                previousNeighbour,
                terrainPoints,
                nextNeighbour);
    }

    public Terrain(Array<Vector2> generatedPoints) {

        if (generatedPoints == null || generatedPoints.size < 2) {
            throw new IllegalArgumentException(
                    "Terrain requires at least 2 points");
        }

        terrainPoints = new Array<>();

        // Copy generated control points
        for (Vector2 point : generatedPoints) {
            terrainPoints.add(new Vector2(point));
        }

        // Initialize smooth points
        smoothPoints = new Array<>();

        // Generate smooth terrain
        generateSmoothPoints();
    }

    // Generate smooth points using Catmull-Rom
    private void generateSmoothPoints() {

        int subdivisions = 20;

        for (int i = 0; i < terrainPoints.size - 1; i++) {

            Vector2 p0 = terrainPoints.get(Math.max(0, i - 1));
            Vector2 p1 = terrainPoints.get(i);
            Vector2 p2 = terrainPoints.get(i + 1);
            Vector2 p3 = terrainPoints.get(
                    Math.min(terrainPoints.size - 1, i + 2));

            for (int step = 0; step < subdivisions; step++) {

                float t = step / (float) subdivisions;

                Vector2 point = catmullRom(p0, p1, p2, p3, t);

                smoothPoints.add(point);
            }
        }

        // Add final endpoint
        smoothPoints.add(new Vector2(terrainPoints.peek()));
    }

    // Catmull-Rom interpolation
    private Vector2 catmullRom(
            Vector2 p0,
            Vector2 p1,
            Vector2 p2,
            Vector2 p3,
            float t) {

        float t2 = t * t;
        float t3 = t2 * t;

        float x = 0.5f * (2 * p1.x
                + (-p0.x + p2.x) * t
                + (2 * p0.x - 5 * p1.x + 4 * p2.x - p3.x) * t2
                + (-p0.x + 3 * p1.x - 3 * p2.x + p3.x) * t3);

        float y = 0.5f * (2 * p1.y
                + (-p0.y + p2.y) * t
                + (2 * p0.y - 5 * p1.y + 4 * p2.y - p3.y) * t2
                + (-p0.y + 3 * p1.y - 3 * p2.y + p3.y) * t3);

        return new Vector2(x, y);
    }

    // Get original terrain point count
    public int getPointCount() {
        return terrainPoints.size;
    }

    // Get original terrain point
    public Vector2 getPoint(int index) {
        return terrainPoints.get(index);
    }

    // Get smooth terrain point count
    public int getSmoothPointCount() {
        return smoothPoints.size;
    }

    // Get smooth terrain point
    public Vector2 getSmoothPoint(int index) {
        return smoothPoints.get(index);
    }

    // Calculate terrain height using smooth points
    public float getTerrainHeight(float x) {

        if (smoothPoints.size < 2) {
            throw new IllegalStateException(
                    "Not enough terrain points");
        }

        if (x <= smoothPoints.first().x) {
            return smoothPoints.first().y;
        }

        if (x >= smoothPoints.peek().x) {
            return smoothPoints.peek().y;
        }

        for (int i = 0; i < smoothPoints.size - 1; i++) {

            Vector2 current = smoothPoints.get(i);
            Vector2 next = smoothPoints.get(i + 1);

            if (x >= current.x && x <= next.x) {

                float t = (x - current.x) / (next.x - current.x);

                return MathUtils.lerp(current.y, next.y, t);
            }
        }

        throw new IllegalStateException(
                "Could not find terrain segment for x = " + x);
    }

    // Calculate terrain slope
    public float getTerrainSlope(float x) {

        if (smoothPoints.size < 2) {
            throw new IllegalStateException(
                    "Not enough terrain points");
        }

        for (int i = 0; i < smoothPoints.size - 1; i++) {

            Vector2 current = smoothPoints.get(i);
            Vector2 next = smoothPoints.get(i + 1);

            if (x >= current.x && x <= next.x) {

                float deltaX = next.x - current.x;
                float deltaY = next.y - current.y;

                return deltaY / deltaX;
            }
        }

        // Use first or last segment outside terrain range
        Vector2 current;
        Vector2 next;

        if (x < smoothPoints.first().x) {

            current = smoothPoints.get(0);
            next = smoothPoints.get(1);

        } else {

            current = smoothPoints.get(smoothPoints.size - 2);
            next = smoothPoints.peek();
        }

        return (next.y - current.y) / (next.x - current.x);
    }

    // Calculate terrain angle in degrees
    public float getTerrainAngle(float x) {

        float slope = getTerrainSlope(x);

        return (float) Math.toDegrees(Math.atan(slope));
    }
}
