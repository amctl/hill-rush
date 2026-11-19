
package com.pihu.hillclimb.terrain;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;

public class TerrainWorldTest {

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

                TerrainChunk chunk0 = generator.generateFirstChunk(150f);
                TerrainChunk chunk1 = generator.generateNextChunk(chunk0);
                TerrainChunk chunk2 = generator.generateNextChunk(chunk1);
                System.out.println("Chunk 0 pattern: " + chunk0.getPattern());
                System.out.println("Chunk 1 pattern: " + chunk1.getPattern());
                System.out.println("Chunk 2 pattern: " + chunk2.getPattern());
                Array<Vector2> allControlPoints = new Array<>();

                TerrainChunk[] chunks = { chunk0, chunk1, chunk2 };

                for (int c = 0; c < chunks.length; c++) {

                        TerrainChunk chunk = chunks[c];

                        for (int i = 0; i < chunk.getControlPointCount(); i++) {

                                if (c > 0 && i == 0) {
                                        continue;
                                }

                                allControlPoints.add(chunk.getControlPoint(i));
                        }
                }

                float maximumControlPointCurvature = 0f;

                for (int i = 1; i < allControlPoints.size - 1; i++) {

                        Vector2 p0 = allControlPoints.get(i - 1);
                        Vector2 p1 = allControlPoints.get(i);
                        Vector2 p2 = allControlPoints.get(i + 1);

                        float slope1 = (p1.y - p0.y) / (p1.x - p0.x);
                        float slope2 = (p2.y - p1.y) / (p2.x - p1.x);

                        float spacing = (p2.x - p0.x) / 2f;

                        float curvature = Math.abs(slope2 - slope1) / spacing;

                        maximumControlPointCurvature = Math.max(maximumControlPointCurvature, curvature);
                }

                System.out.println(
                                "Maximum control-point curvature: "
                                                + maximumControlPointCurvature);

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
                                chunk0,
                                previousNeighbour0,
                                chunk1.getControlPoint(1),
                                config);

                Terrain terrain1 = new Terrain(
                                chunk1,
                                chunk0.getControlPoint(3),
                                chunk2.getControlPoint(1),
                                config);

                Terrain terrain2 = new Terrain(
                                chunk2,
                                chunk1.getControlPoint(3),
                                nextNeighbour2,
                                config);

                Array<Terrain> terrains = new Array<>();

                terrains.add(terrain0);
                terrains.add(terrain1);
                terrains.add(terrain2);

                TerrainWorld world = new TerrainWorld(terrains, config);
                Array<TerrainChunk> initialChunks = new Array<>();

                initialChunks.add(chunk0);
                initialChunks.add(chunk1);
                initialChunks.add(chunk2);

                TerrainWorldManager manager = new TerrainWorldManager(
                                config,
                                generator,
                                initialChunks,
                                terrains,
                                world);

                long appendStart = System.nanoTime();

                manager.updateTerrain(601f, 800f);

                long appendEnd = System.nanoTime();

                double appendTimeMs = (appendEnd - appendStart) / 1_000_000.0;

                System.out.println("Generated chunks after append: "
                                + manager.getGeneratedChunkCount());

                System.out.println("World points after append: "
                                + world.getPointCount());

                System.out.println("Single update-and-append time: "
                                + appendTimeMs + " ms");
                float maximumCurvature = 0f;
                int maximumCurvatureIndex = -1;

                for (int i = 1; i < world.getPointCount() - 1; i++) {

                        Vector2 p0 = world.getPoint(i - 1);
                        Vector2 p1 = world.getPoint(i);
                        Vector2 p2 = world.getPoint(i + 1);

                        float dx1 = p1.x - p0.x;
                        float dx2 = p2.x - p1.x;

                        float slope1 = (p1.y - p0.y) / dx1;
                        float slope2 = (p2.y - p1.y) / dx2;

                        float spacing = (dx1 + dx2) / 2f;

                        float curvature = Math.abs(slope2 - slope1) / spacing;

                        if (curvature > maximumCurvature) {
                                maximumCurvature = curvature;
                                maximumCurvatureIndex = i;
                        }
                }

                System.out.println(
                                "Maximum sampled curvature: " + maximumCurvature);

                System.out.println(
                                "Configured curvature: " + config.getMaxCurvature());
                float curvatureTolerance = config.getMaxCurvature() * 0.001f;

                float allowedCurvature = config.getMaxCurvature() + curvatureTolerance;

                System.out.println("Curvature tolerance: " + curvatureTolerance);

                System.out.println("Curvature excess: "
                                + Math.max(0f, maximumCurvature - config.getMaxCurvature()));

                System.out.println("Curvature within tolerance: "
                                + (maximumCurvature <= allowedCurvature));

                System.out.println(
                                "Worst curvature index: " + maximumCurvatureIndex);

                if (maximumCurvatureIndex > 0) {

                        System.out.println(
                                        "Previous: "
                                                        + world.getPoint(maximumCurvatureIndex - 1));

                        System.out.println(
                                        "Current: "
                                                        + world.getPoint(maximumCurvatureIndex));

                        System.out.println(
                                        "Next: "
                                                        + world.getPoint(maximumCurvatureIndex + 1));
                }

                float maximumSlope = 0f;
                float maximumAngle = 0f;

                for (int i = 0; i < world.getPointCount() - 1; i++) {

                        Vector2 p1 = world.getPoint(i);
                        Vector2 p2 = world.getPoint(i + 1);

                        float dx = p2.x - p1.x;
                        float dy = p2.y - p1.y;

                        float slope = Math.abs(dy / dx);

                        float angle = (float) Math.toDegrees(
                                        Math.atan(slope));

                        maximumSlope = Math.max(maximumSlope, slope);
                        maximumAngle = Math.max(maximumAngle, angle);
                }

                System.out.println("Maximum smoothed slope: " + maximumSlope);
                System.out.println("Maximum smoothed angle: " + maximumAngle);

                System.out.println(
                                "Configured maximum angle: "
                                                + config.getMaxSlopeAngle());

                System.out.println("Chunk count: " + terrains.size);
                System.out.println("World point count: " + world.getPointCount());
                System.out.println("World starts at: " + world.getStartX());
                System.out.println("World ends at: " + world.getEndX());

                System.out.println("First point: " + world.getPoint(0));

                System.out.println(
                                "Last point: "
                                                + world.getPoint(world.getPointCount() - 1));
        }
}
