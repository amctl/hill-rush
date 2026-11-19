
package com.pihu.hillclimb.terrain;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;

public class Terrain {

    private final Array<Vector2> terrainPoints;
    private final Array<Vector2> smoothPoints;
    private final TerrainPattern pattern;

    public Terrain() {

        terrainPoints = new Array<>();
        smoothPoints = new Array<>();
        pattern = TerrainPattern.ROLLING_HILLS;

        terrainPoints.add(new Vector2(100, 100));
        terrainPoints.add(new Vector2(200, 180));
        terrainPoints.add(new Vector2(300, 250));
        terrainPoints.add(new Vector2(400, 170));
        terrainPoints.add(new Vector2(500, 120));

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
                    "Chunk, neighbours and config are required");
        }

        terrainPoints = new Array<>();
        smoothPoints = new Array<>();
        pattern = chunk.getPattern();

        for (int i = 0; i < chunk.getControlPointCount(); i++) {
            terrainPoints.add(chunk.getControlPoint(i));
        }

        TerrainSmoother smoother = new TerrainSmoother(
                config.getSubdivisionsPerSegment());

        Array<Vector2> generated = smoother.smooth(
                previousNeighbour,
                terrainPoints,
                nextNeighbour);

        for (Vector2 point : generated) {
            smoothPoints.add(new Vector2(point));
        }
    }

    public Terrain(Array<Vector2> generatedPoints) {
        this(generatedPoints, TerrainPattern.ROLLING_HILLS);
    }

    public Terrain(
            Array<Vector2> generatedPoints,
            TerrainPattern pattern) {

        if (generatedPoints == null || generatedPoints.size < 2
                || pattern == null) {
            throw new IllegalArgumentException(
                    "Valid points and pattern are required");
        }

        terrainPoints = new Array<>();
        smoothPoints = new Array<>();
        this.pattern = pattern;

        for (Vector2 point : generatedPoints) {
            if (point == null) {
                throw new IllegalArgumentException(
                        "Terrain points cannot contain null values");
            }

            terrainPoints.add(new Vector2(point));
        }

        generateSmoothPoints();
    }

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

                smoothPoints.add(catmullRom(p0, p1, p2, p3, t));
            }
        }

        smoothPoints.add(new Vector2(terrainPoints.peek()));
    }

    private Vector2 catmullRom(
            Vector2 p0,
            Vector2 p1,
            Vector2 p2,
            Vector2 p3,

            float t) {

        float t2 = t * t;
        float t3 = t2 * t;

        float x = 0.5f * (2f * p1.x
                + (-p0.x + p2.x) * t
                + (2f * p0.x - 5f * p1.x
                        + 4f * p2.x - p3.x) * t2
                + (-p0.x + 3f * p1.x
                        - 3f * p2.x + p3.x) * t3);

        float y = 0.5f * (2f * p1.y
                + (-p0.y + p2.y) * t
                + (2f * p0.y - 5f * p1.y
                        + 4f * p2.y - p3.y) * t2
                + (-p0.y + 3f * p1.y
                        - 3f * p2.y + p3.y) * t3);

        return new Vector2(x, y);
    }

    public TerrainPattern getPattern() {
        return pattern;
    }

    public int getPointCount() {
        return terrainPoints.size;
    }

    public Vector2 getPoint(int index) {
        return new Vector2(terrainPoints.get(index));
    }

    public int getSmoothPointCount() {
        return smoothPoints.size;
    }

    public Vector2 getSmoothPoint(int index) {
        return new Vector2(smoothPoints.get(index));
    }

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

    public float getTerrainSlope(float x) {

        if (smoothPoints.size < 2) {
            throw new IllegalStateException(
                    "Not enough terrain points");
        }

        for (int i = 0; i < smoothPoints.size - 1; i++) {

            Vector2 current = smoothPoints.get(i);
            Vector2 next = smoothPoints.get(i + 1);

            if (x >= current.x && x <= next.x) {
                return (next.y - current.y) / (next.x - current.x);
            }
        }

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

    public float getTerrainAngle(float x) {

        float slope = getTerrainSlope(x);

        return (float) Math.toDegrees(Math.atan(slope));
    }
}
