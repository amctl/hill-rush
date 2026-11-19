
package com.pihu.hillclimb.terrain;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;

public class TerrainChunkTest {

    public static void main(String[] args) {

        Array<Vector2> points = new Array<>();

        points.add(new Vector2(0, 150));
        points.add(new Vector2(125, 170));
        points.add(new Vector2(250, 185));
        points.add(new Vector2(375, 160));
        points.add(new Vector2(500, 150));

        TerrainChunk chunk = new TerrainChunk(0, points);

        System.out.println("Chunk index: "
                + chunk.getChunkIndex());

        System.out.println("Control points: "
                + chunk.getControlPointCount());

        System.out.println("Start X: "
                + chunk.getStartX());

        System.out.println("End X: "
                + chunk.getEndX());

        System.out.println("Chunk width: "
                + chunk.getWidth());

        System.out.println("Start point: "
                + chunk.getStartPoint());

        System.out.println("End point: "
                + chunk.getEndPoint());
    }
}
