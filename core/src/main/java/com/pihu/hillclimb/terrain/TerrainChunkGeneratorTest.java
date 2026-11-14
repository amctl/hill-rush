
package com.pihu.hillclimb.terrain;

import com.badlogic.gdx.math.Vector2;

public class TerrainChunkGeneratorTest {

        public static void main(String[] args) {

                TerrainConfig config = new TerrainConfig(
                                20,
                                500f,
                                12345L,
                                5,
                                35f,
                                100f,
                                25f,
                                0.001f);

                TerrainChunkGenerator generator = new TerrainChunkGenerator(config);

                TerrainChunk first = generator.generateFirstChunk(150f);

                TerrainChunk second = generator.generateNextChunk(first);

                TerrainChunk third = generator.generateNextChunk(second);
                Vector2 p0 = first.getControlPoint(
                                first.getControlPointCount() - 2);

                Vector2 p1 = first.getEndPoint();

                Vector2 p2 = second.getControlPoint(1);

                float slopeBefore = (p1.y - p0.y) / (p1.x - p0.x);

                float slopeAfter = (p2.y - p1.y) / (p2.x - p1.x);

                System.out.println("Previous slope: " + slopeBefore);
                System.out.println("Next slope: " + slopeAfter);

                System.out.println("Chunk 0 ends at: "
                                + first.getEndPoint());

                System.out.println("Chunk 1 starts at: "
                                + second.getStartPoint());

                System.out.println("Chunk 1 ends at: "
                                + second.getEndPoint());

                System.out.println("Chunk 2 starts at: "
                                + third.getStartPoint());

                System.out.println("Join 0 -> 1: "
                                + first.getEndPoint().epsilonEquals(
                                                second.getStartPoint(), 0.0001f));

                System.out.println("Join 1 -> 2: "
                                + second.getEndPoint().epsilonEquals(
                                                third.getStartPoint(), 0.0001f));
        }
}
