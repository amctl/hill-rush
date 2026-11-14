
package com.pihu.hillclimb.terrain;

public class TerrainConfigTest {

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

                System.out.println("Subdivisions: "
                                + config.getSubdivisionsPerSegment());

                System.out.println("Chunk Width: "
                                + config.getChunkWidth());

                System.out.println("Seed: "
                                + config.getSeed());

                System.out.println("Control Points: "
                                + config.getControlPointsPerChunk());

                System.out.println("Max Height Change: "
                                + config.getMaxHeightChange());

                System.out.println("Max Height Offset: "
                                + config.getMaxHeightOffset());
        }
}
