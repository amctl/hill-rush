
package com.pihu.hillclimb.terrain;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;

public class TerrainWorldTest {

    public static void main(String[] args) {

        TerrainConfig config = new TerrainConfig(
                20, 500f, 12345L, 5, 35f, 100f);

        TerrainChunkGenerator generator = new TerrainChunkGenerator(config);

        TerrainChunk chunk0 = generator.generateFirstChunk(150f);
        TerrainChunk chunk1 = generator.generateNextChunk(chunk0);
        TerrainChunk chunk2 = generator.generateNextChunk(chunk1);

        Vector2 first = chunk0.getControlPoint(0);
        Vector2 second = chunk0.getControlPoint(1);

        Vector2 previousNeighbour0 = new Vector2(
                first.x - (second.x - first.x),
                first.y - (second.y - first.y));

        Vector2 last = chunk2.getEndPoint();

        Vector2 beforeLast = chunk2.getControlPoint(
                chunk2.getControlPointCount() - 2);

        Vector2 nextNeighbour2 = new Vector2(
                last.x + (last.x - beforeLast.x),
                last.y + (last.y - beforeLast.y));

        Terrain terrain0 = new Terrain(
                chunk0, previousNeighbour0,
                chunk1.getControlPoint(1), config);

        Terrain terrain1 = new Terrain(
                chunk1,
                chunk0.getControlPoint(3),
                chunk2.getControlPoint(1), config);

        Terrain terrain2 = new Terrain(
                chunk2,
                chunk1.getControlPoint(3),
                nextNeighbour2, config);

        Array<Terrain> terrains = new Array<>();
        terrains.add(terrain0);
        terrains.add(terrain1);
        terrains.add(terrain2);

        TerrainWorld world = new TerrainWorld(terrains);

        System.out.println("Chunk count: " + terrains.size);
        System.out.println("World point count: " + world.getPointCount());
        System.out.println("World starts at: " + world.getStartX());
        System.out.println("World ends at: " + world.getEndX());
        System.out.println("First point: " + world.getPoint(0));
        System.out.println("Last point: "
                + world.getPoint(world.getPointCount() - 1));
    }
}
