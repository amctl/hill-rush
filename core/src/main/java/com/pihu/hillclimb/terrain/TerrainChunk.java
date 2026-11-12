
package com.pihu.hillclimb.terrain;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;

public class TerrainChunk {

    private final int chunkIndex;

    private final Array<Vector2> controlPoints;

    public TerrainChunk(
            int chunkIndex,
            Array<Vector2> controlPoints) {

        if (chunkIndex < 0) {
            throw new IllegalArgumentException(
                    "Chunk index cannot be negative");
        }

        if (controlPoints == null || controlPoints.size < 2) {
            throw new IllegalArgumentException(
                    "A chunk requires at least 2 control points");
        }

        this.chunkIndex = chunkIndex;

        // Create our own copy of the supplied points
        this.controlPoints = new Array<>();

        for (int i = 0; i < controlPoints.size; i++) {

            Vector2 point = controlPoints.get(i);

            if (point == null
                    || !Float.isFinite(point.x)
                    || !Float.isFinite(point.y)) {
                throw new IllegalArgumentException(
                        "Control points must have finite coordinates");
            }

            if (i > 0 &&
                    point.x <= controlPoints.get(i - 1).x) {
                throw new IllegalArgumentException(
                        "Control point X coordinates must increase");
            }

            this.controlPoints.add(new Vector2(point));
        }
    }

    public int getChunkIndex() {
        return chunkIndex;
    }

    public int getControlPointCount() {
        return controlPoints.size;
    }

    public Vector2 getControlPoint(int index) {
        return new Vector2(controlPoints.get(index));
    }

    public Vector2 getStartPoint() {
        return getControlPoint(0);
    }

    public Vector2 getEndPoint() {
        return getControlPoint(controlPoints.size - 1);
    }

    public float getStartX() {
        return controlPoints.first().x;
    }

    public float getEndX() {
        return controlPoints.peek().x;
    }

    public float getWidth() {
        return getEndX() - getStartX();
    }
}
