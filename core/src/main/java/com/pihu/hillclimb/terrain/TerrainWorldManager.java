
package com.pihu.hillclimb.terrain;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;

public class TerrainWorldManager {

    private final TerrainConfig config;
    private final TerrainChunkGenerator chunkGenerator;

    private TerrainChunk pendingChunk;

    private final TerrainWorld terrainWorld;

    private final Array<TerrainChunk> chunks;
    private final Array<Terrain> terrains;

    public TerrainWorldManager(
            TerrainConfig config,
            TerrainChunkGenerator chunkGenerator,
            Array<TerrainChunk> initialChunks,
            Array<Terrain> initialTerrains,
            TerrainWorld terrainWorld) {

        if (config == null || chunkGenerator == null
                || initialChunks == null || initialTerrains == null
                || terrainWorld == null) {
            throw new IllegalArgumentException(
                    "TerrainWorldManager arguments cannot be null");
        }

        if (initialChunks.size == 0
                || initialChunks.size != initialTerrains.size) {
            throw new IllegalArgumentException(
                    "Chunks and terrains must have matching non-zero sizes");
        }

        this.config = config;
        this.chunkGenerator = chunkGenerator;
        this.terrainWorld = terrainWorld;

        this.chunks = new Array<>();
        this.terrains = new Array<>();

        this.chunks.addAll(initialChunks);
        this.terrains.addAll(initialTerrains);

        // Generate the first pending chunk.
        this.pendingChunk = chunkGenerator.generateNextChunk(
                this.chunks.peek());
    }

    public void updateTerrain(float cameraX, float viewportWidth) {

        if (!Float.isFinite(cameraX)
                || !Float.isFinite(viewportWidth)
                || viewportWidth <= 0) {
            throw new IllegalArgumentException(
                    "Camera position and viewport width must be valid");
        }

        float cameraRightEdge = cameraX + (viewportWidth / 2f);

        float lookAheadDistance = config.getChunkWidth();

        float requiredEndX = cameraRightEdge + lookAheadDistance;

        while (terrainWorld.getEndX() < requiredEndX) {
            generateNextTerrain();
        }
    }

    private void generateNextTerrain() {

        // 1. Last completed chunk.
        TerrainChunk previousChunk = chunks.peek();

        // 2. Chunk waiting to be smoothed.
        TerrainChunk currentChunk = pendingChunk;

        // 3. Generate one chunk ahead.
        TerrainChunk nextChunk = chunkGenerator.generateNextChunk(currentChunk);

        // 4. Previous neighbour for Catmull-Rom smoothing.
        Vector2 previousNeighbour = previousChunk.getControlPoint(
                previousChunk.getControlPointCount() - 2);

        // 5. Next neighbour for Catmull-Rom smoothing.
        Vector2 nextNeighbour = nextChunk.getControlPoint(1);

        // 6. Create smoothed terrain.
        Terrain newTerrain = new Terrain(
                currentChunk,
                previousNeighbour,
                nextNeighbour,
                config);

        // 7. Append terrain to the existing world.
        terrainWorld.appendTerrain(newTerrain);

        // 8. Store completed chunk and terrain.
        chunks.add(currentChunk);
        terrains.add(newTerrain);

        // 9. Keep the lookahead chunk for the next generation.
        pendingChunk = nextChunk;
    }

    public TerrainWorld getTerrainWorld() {
        return terrainWorld;
    }

    public int getGeneratedChunkCount() {
        return chunks.size;
    }
}
