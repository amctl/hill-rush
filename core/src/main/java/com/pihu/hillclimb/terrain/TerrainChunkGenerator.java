
package com.pihu.hillclimb.terrain;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;

public class TerrainChunkGenerator {

    private final TerrainGenerator generator;
    private final TerrainConfig config;

    public TerrainChunkGenerator(TerrainConfig config) {

        if (config == null) {
            throw new IllegalArgumentException(
                    "TerrainConfig cannot be null");
        }

        this.config = config;
        this.generator = new TerrainGenerator(config);
    }

    public TerrainChunk generateFirstChunk(float startY) {

        Array<Vector2> points = generator.generateControlPoints(0f, startY);

        return new TerrainChunk(0, points);
    }

    public TerrainChunk generateNextChunk(
            TerrainChunk previousChunk) {

        if (previousChunk == null) {
            throw new IllegalArgumentException(
                    "Previous chunk cannot be null");
        }

        // Get the last two points of the previous chunk
        Vector2 previousPoint = previousChunk.getControlPoint(
                previousChunk.getControlPointCount() - 2);

        Vector2 lastPoint = previousChunk.getEndPoint();

        // Calculate the slope of the previous chunk
        float deltaX = lastPoint.x - previousPoint.x;
        float deltaY = lastPoint.y - previousPoint.y;

        float previousSlope = deltaY / deltaX;

        // Generate the next chunk
        Array<Vector2> points = generator.generateControlPoints(
                lastPoint.x,
                lastPoint.y);

        // Calculate spacing between control points
        float spacing = config.getChunkWidth()
                / (config.getControlPointsPerChunk() - 1);

        // Preserve the previous slope at the connection
        Vector2 firstNewPoint = points.get(1);

        firstNewPoint.y = lastPoint.y + previousSlope * spacing;

        return new TerrainChunk(
                previousChunk.getChunkIndex() + 1,
                points);
    }

}
