
package com.pihu.hillclimb.terrain;

import com.badlogic.gdx.math.Vector2;

public class TerrainChunkSmoothingTest {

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

                // Generate three consecutive chunks
                TerrainChunk chunk0 = generator.generateFirstChunk(150f);
                TerrainChunk chunk1 = generator.generateNextChunk(chunk0);
                TerrainChunk chunk2 = generator.generateNextChunk(chunk1);

                // Get the neighbour points needed for smoothing
                Vector2 firstPoint = chunk0.getStartPoint();
                Vector2 secondPoint = chunk0.getControlPoint(1);

                // An extrapolated point before chunk 0.
                // This is only needed to initialize its first curve segment.
                Vector2 previousNeighbour = new Vector2(
                                firstPoint.x - (secondPoint.x - firstPoint.x),
                                firstPoint.y - (secondPoint.y - firstPoint.y));

                Vector2 nextNeighbour0 = chunk1.getControlPoint(1);

                Vector2 previousNeighbour1 = chunk0.getControlPoint(
                                chunk0.getControlPointCount() - 2);

                Vector2 nextNeighbour1 = chunk2.getControlPoint(1);

                // Smooth both chunks with neighbouring information
                Terrain terrain0 = new Terrain(
                                chunk0,
                                previousNeighbour,
                                nextNeighbour0,
                                config);

                Terrain terrain1 = new Terrain(
                                chunk1,
                                previousNeighbour1,
                                nextNeighbour1,
                                config);

                // Get the boundary points
                Vector2 endOfChunk0 = terrain0.getSmoothPoint(
                                terrain0.getSmoothPointCount() - 1);

                Vector2 startOfChunk1 = terrain1.getSmoothPoint(0);

                System.out.println("Chunk 0 smooth endpoint: " + endOfChunk0);
                System.out.println("Chunk 1 smooth startpoint: " + startOfChunk1);

                boolean positionsMatch = endOfChunk0.epsilonEquals(startOfChunk1, 0.0001f);

                System.out.println("Smoothed boundary matches: " + positionsMatch);

                // Estimate the slopes immediately around the boundary
                Vector2 beforeBoundary = terrain0.getSmoothPoint(
                                terrain0.getSmoothPointCount() - 2);

                Vector2 afterBoundary = terrain1.getSmoothPoint(1);

                float slopeBefore = (endOfChunk0.y - beforeBoundary.y)
                                / (endOfChunk0.x - beforeBoundary.x);

                float slopeAfter = (afterBoundary.y - startOfChunk1.y)
                                / (afterBoundary.x - startOfChunk1.x);

                System.out.println("Smoothed slope before boundary: " + slopeBefore);
                System.out.println("Smoothed slope after boundary: " + slopeAfter);

                System.out.println("Slope difference: "
                                + Math.abs(slopeBefore - slopeAfter));

                // Create a smoother for mathematical tangent diagnostics
                TerrainSmoother smoother = new TerrainSmoother(
                                config.getSubdivisionsPerSegment());

                // Last Catmull-Rom segment of Chunk 0
                Vector2 a0 = chunk0.getControlPoint(
                                chunk0.getControlPointCount() - 3);

                Vector2 a1 = chunk0.getControlPoint(
                                chunk0.getControlPointCount() - 2);

                Vector2 a2 = chunk0.getEndPoint();

                Vector2 a3 = chunk1.getControlPoint(1);

                float exactSlopeBefore = smoother.calculateTangentSlope(
                                a0, a1, a2, a3, true);

                // First Catmull-Rom segment of Chunk 1
                Vector2 b0 = chunk0.getControlPoint(
                                chunk0.getControlPointCount() - 2);

                Vector2 b1 = chunk1.getStartPoint();

                Vector2 b2 = chunk1.getControlPoint(1);

                Vector2 b3 = chunk1.getControlPoint(2);

                float exactSlopeAfter = smoother.calculateTangentSlope(
                                b0, b1, b2, b3, false);

                System.out.println("Exact tangent before: " + exactSlopeBefore);
                System.out.println("Exact tangent after: " + exactSlopeAfter);

                System.out.println("Exact tangent difference: "
                                + Math.abs(exactSlopeBefore - exactSlopeAfter));

        }
}
