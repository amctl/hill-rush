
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

        validatePoints(previousNeighbour, currentPoints, nextNeighbour);

        Array<Vector2> smoothPoints = new Array<>();

        for (int i = 0; i < currentPoints.size - 1; i++) {

            Vector2 p0 = (i == 0)
                    ? previousNeighbour
                    : currentPoints.get(i - 1);

            Vector2 p1 = currentPoints.get(i);
            Vector2 p2 = currentPoints.get(i + 1);

            Vector2 p3 = (i == currentPoints.size - 2)
                    ? nextNeighbour
                    : currentPoints.get(i + 2);

            for (int step = 0; step < subdivisions; step++) {

                float t = step / (float) subdivisions;

                smoothPoints.add(catmullRom(p0, p1, p2, p3, t));
            }
        }

        smoothPoints.add(new Vector2(currentPoints.peek()));

        return smoothPoints;
    }

    private void validatePoints(
            Vector2 previousNeighbour,
            Array<Vector2> currentPoints,
            Vector2 nextNeighbour) {

        if (!Float.isFinite(previousNeighbour.x)
                || !Float.isFinite(previousNeighbour.y)
                || !Float.isFinite(nextNeighbour.x)
                || !Float.isFinite(nextNeighbour.y)) {

            throw new IllegalArgumentException(
                    "Neighbour coordinates must be finite");
        }

        float previousX = previousNeighbour.x;

        for (Vector2 point : currentPoints) {

            if (point == null
                    || !Float.isFinite(point.x)
                    || !Float.isFinite(point.y)
                    || point.x <= previousX) {

                throw new IllegalArgumentException(
                        "Terrain points must be finite and have increasing X coordinates");
            }

            previousX = point.x;
        }

        if (nextNeighbour.x <= previousX) {
            throw new IllegalArgumentException(
                    "Next neighbour must have a greater X coordinate");
        }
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

    float calculateTangentSlope(
            Vector2 p0,
            Vector2 p1,
            Vector2 p2,
            Vector2 p3,
            boolean atEnd) {

        Vector2 tangent;

        if (p0 == null || p1 == null || p2 == null || p3 == null) {
            throw new IllegalArgumentException(
                    "Tangent points cannot be null");
        }

        if (atEnd) {
            tangent = new Vector2(p3).sub(p1).scl(0.5f);
        } else {
            tangent = new Vector2(p2).sub(p0).scl(0.5f);
        }

        if (!Float.isFinite(tangent.x)
                || !Float.isFinite(tangent.y)
                || Math.abs(tangent.x) < 0.000001f) {
            throw new IllegalStateException(
                    "Cannot calculate tangent slope");
        }

        return tangent.y / tangent.x;
    }

}
