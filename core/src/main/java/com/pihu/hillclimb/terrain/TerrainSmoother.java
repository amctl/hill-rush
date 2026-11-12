
package com.pihu.hillclimb.terrain;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;

public class TerrainSmoother {

    private final int subdivisions;

    public TerrainSmoother(int subdivisions) {

        if (subdivisions < 1) {
            throw new IllegalArgumentException(
                    "Subdivisions must be at least 1");
        }

        this.subdivisions = subdivisions;
    }

    public Array<Vector2> smooth(
            Vector2 previousNeighbour,
            Array<Vector2> currentPoints,
            Vector2 nextNeighbour) {

        if (previousNeighbour == null
                || nextNeighbour == null
                || currentPoints == null
                || currentPoints.size < 2) {

            throw new IllegalArgumentException(
                    "Valid neighbouring points and at least 2 current points are required");
        }

        Array<Vector2> smoothPoints = new Array<>();

        for (int i = 0; i < currentPoints.size - 1; i++) {

            Vector2 p0;
            Vector2 p1 = currentPoints.get(i);
            Vector2 p2 = currentPoints.get(i + 1);
            Vector2 p3;

            // Previous neighbour for the first segment
            if (i == 0) {
                p0 = previousNeighbour;
            } else {
                p0 = currentPoints.get(i - 1);
            }

            // Next neighbour for the last segment
            if (i == currentPoints.size - 2) {
                p3 = nextNeighbour;
            } else {
                p3 = currentPoints.get(i + 2);
            }

            for (int step = 0; step < subdivisions; step++) {

                float t = step / (float) subdivisions;

                Vector2 point = catmullRom(
                        p0, p1, p2, p3, t);

                smoothPoints.add(point);
            }
        }

        // Include the final endpoint
        smoothPoints.add(
                new Vector2(currentPoints.peek()));

        return smoothPoints;
    }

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
                + (2 * p0.x - 5 * p1.x
                        + 4 * p2.x - p3.x) * t2
                + (-p0.x + 3 * p1.x
                        - 3 * p2.x + p3.x) * t3);

        float y = 0.5f * (2 * p1.y
                + (-p0.y + p2.y) * t
                + (2 * p0.y - 5 * p1.y
                        + 4 * p2.y - p3.y) * t2
                + (-p0.y + 3 * p1.y
                        - 3 * p2.y + p3.y) * t3);

        return new Vector2(x, y);
    }

    float calculateTangentSlope(
            Vector2 p0,
            Vector2 p1,
            Vector2 p2,
            Vector2 p3,
            boolean atEnd) {

        Vector2 tangent;

        if (atEnd) {
            tangent = new Vector2(p3).sub(p1).scl(0.5f);
        } else {
            tangent = new Vector2(p2).sub(p0).scl(0.5f);
        }

        if (Math.abs(tangent.x) < 0.000001f) {
            throw new IllegalStateException(
                    "Cannot calculate tangent slope: vertical tangent");
        }

        return tangent.y / tangent.x;
    }
}
