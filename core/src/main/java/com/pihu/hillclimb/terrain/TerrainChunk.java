
package com.pihu.hillclimb.terrain;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;

public class TerrainChunk {

    private final int chunkIndex;
    private final Array<Vector2> controlPoints;
    private final TerrainPattern pattern;

    public TerrainChunk(
            int chunkIndex,
            Array<Vector2> controlPoints) {

        this(chunkIndex, controlPoints, TerrainPattern.ROLLING_HILLS);
    }

    public TerrainChunk(
            int chunkIndex,
            Array<Vector2> controlPoints,
            TerrainPattern pattern) {

        if (chunkIndex < 0) {
            throw new IllegalArgumentException(
                    "Chunk index cannot be negative");
        }

        if (controlPoints == null || controlPoints.size < 2) {
            throw new IllegalArgumentException(
                    "A chunk must contain at least two control points");
        }

        if (pattern == null) {
            throw new IllegalArgumentException(
                    "Terrain pattern cannot be null");
        }

        this.chunkIndex = chunkIndex;
        this.pattern = pattern;
        this.controlPoints = new Array<>();

        float previousX = Float.NEGATIVE_INFINITY;

        for (Vector2 point : controlPoints) {

            if (point == null
                    || !Float.isFinite(point.x)
                    || !Float.isFinite(point.y)
                    || point.x <= previousX) {
                throw new IllegalArgumentException(
                        "Control points must be finite and have increasing X coordinates");
            }

            this.controlPoints.add(new Vector2(point));
            previousX = point.x;
        }
    }

    public int getChunkIndex() {
        return chunkIndex;
    }

    public TerrainPattern getPattern() {
        return pattern;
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
