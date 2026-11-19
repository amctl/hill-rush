
package com.pihu.hillclimb;

import com.pihu.hillclimb.terrain.TerrainChunk;
import com.pihu.hillclimb.terrain.TerrainChunkGenerator;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.pihu.hillclimb.terrain.TerrainConfig;
import com.pihu.hillclimb.terrain.TerrainWorld;
import com.pihu.hillclimb.terrain.TerrainWorldManager;
import com.pihu.hillclimb.terrain.Terrain;
import com.pihu.hillclimb.car.Car;
import com.pihu.hillclimb.rendering.EnvironmentRenderer;
import com.pihu.hillclimb.rendering.CarRenderer;
import com.pihu.hillclimb.rendering.TerrainRenderer;
import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.ScreenUtils;
import com.pihu.hillclimb.physics.GamePhysics;

public class HillClimbGame extends ApplicationAdapter {

        private Array<Terrain> terrains;
        private TerrainRenderer terrainRenderer;
        private SpriteBatch batch;
        private Texture image;
        private ShapeRenderer shapeRenderer;
        private TerrainWorld terrainWorld;
        private boolean showDebugPoints = true;
        private GameCamera gameCamera;
        private TerrainWorldManager terrainWorldManager;
        private Car car;
        private CarRenderer carRenderer;
        private EnvironmentRenderer environmentRenderer;
        private GamePhysics physics;
        private int terrainFixtureChunkCount;

        @Override
        public void create() {

                batch = new SpriteBatch();
                image = new Texture("libgdx.png");
                shapeRenderer = new ShapeRenderer();
                gameCamera = new GameCamera(800f, 450f);
                physics = new GamePhysics();

                // Position the camera at the centre of our initial view.
                gameCamera.update(400f, 225f);
                // Configure terrain
                TerrainConfig config = new TerrainConfig(
                                20,
                                500f,
                                12345L,
                                5,
                                35f,
                                100f,
                                25f,
                                0.001f);

                // Generate three consecutive chunks
                TerrainChunkGenerator chunkGenerator = new TerrainChunkGenerator(config);

                TerrainChunk chunk0 = chunkGenerator.generateFirstChunk(150f);

                TerrainChunk chunk1 = chunkGenerator.generateNextChunk(chunk0);

                TerrainChunk chunk2 = chunkGenerator.generateNextChunk(chunk1);

                // Neighbour before Chunk 0
                Vector2 first = chunk0.getControlPoint(0);
                Vector2 second = chunk0.getControlPoint(1);

                Vector2 previousNeighbour0 = new Vector2(
                                first.x - (second.x - first.x),
                                first.y - (second.y - first.y));

                // Neighbour after Chunk 2
                Vector2 last = chunk2.getEndPoint();
                Vector2 beforeLast = chunk2.getControlPoint(
                                chunk2.getControlPointCount() - 2);

                Vector2 nextNeighbour2 = new Vector2(
                                last.x + (last.x - beforeLast.x),
                                last.y + (last.y - beforeLast.y));

                // Create smoothed terrain for each chunk
                Terrain terrain0 = new Terrain(
                                chunk0,
                                previousNeighbour0,
                                chunk1.getControlPoint(1),
                                config);

                Terrain terrain1 = new Terrain(
                                chunk1,
                                chunk0.getControlPoint(
                                                chunk0.getControlPointCount() - 2),
                                chunk2.getControlPoint(1),
                                config);

                Terrain terrain2 = new Terrain(
                                chunk2,
                                chunk1.getControlPoint(
                                                chunk1.getControlPointCount() - 2),
                                nextNeighbour2,
                                config);

                // Store all terrain sections
                terrains = new Array<>();
                terrains.add(terrain0);
                terrains.add(terrain1);
                terrains.add(terrain2);

                // Log terrain information
                Gdx.app.log("Terrain", "Generated chunks: " + terrains.size);

                for (int i = 0; i < terrains.size; i++) {

                        Terrain current = terrains.get(i);

                        Gdx.app.log("Terrain",
                                        "Chunk " + i
                                                        + " | Control points: " + current.getPointCount()
                                                        + " | Smooth points: " + current.getSmoothPointCount());
                }

                // Initialize renderer with all three chunks
                // Combine all smoothed chunks into one world
                terrainWorld = new TerrainWorld(terrains, config);
                Array<TerrainChunk> initialChunks = new Array<>();

                initialChunks.add(chunk0);
                initialChunks.add(chunk1);
                initialChunks.add(chunk2);

                terrainWorldManager = new TerrainWorldManager(
                                config,
                                chunkGenerator,
                                initialChunks,
                                terrains,
                                terrainWorld);
                Gdx.app.log("TerrainWorld",
                                "Height at X = 250: " + terrainWorld.getHeightAt(250f));

                Gdx.app.log("TerrainWorld",
                                "Height at X = 750: " + terrainWorld.getHeightAt(750f));

                Gdx.app.log("TerrainWorld",
                                "Height at X = 1250: " + terrainWorld.getHeightAt(1250f));
                Gdx.app.log("SLOPE TEST",
                                "Slope at X = 250: " + terrainWorld.getSlopeAt(250f));

                Gdx.app.log("SLOPE TEST",
                                "Slope at X = 750: " + terrainWorld.getSlopeAt(750f));

                Gdx.app.log("ANGLE TEST",
                                "Angle at X = 250: " + terrainWorld.getAngleAt(250f));

                Gdx.app.log("ANGLE TEST",
                                "Angle at X = 750: " + terrainWorld.getAngleAt(750f));
                // Display world information
                Gdx.app.log("TerrainWorld",
                                "Total world points: " + terrainWorld.getPointCount());

                Gdx.app.log("TerrainWorld",
                                "World start X: " + terrainWorld.getStartX());

                Gdx.app.log("TerrainWorld",
                                "World end X: " + terrainWorld.getEndX());

                // Initialize renderer using unified world
                terrainRenderer = new TerrainRenderer(
                                terrainWorld,
                                shapeRenderer,
                                gameCamera.getCamera());
                environmentRenderer = new EnvironmentRenderer(
                                shapeRenderer,
                                gameCamera.getCamera());
                physics.syncTerrain(terrainWorld);
                terrainFixtureChunkCount = terrainWorldManager.getGeneratedChunkCount();
                car = new Car(100f, terrainWorld, physics.getWorld());
                carRenderer = new CarRenderer(
                                shapeRenderer,
                                gameCamera.getCamera());

        }

        @Override
        public void render() {

                float deltaTime = Gdx.graphics.getDeltaTime();
                car.update(
                                Gdx.input.isKeyPressed(com.badlogic.gdx.Input.Keys.RIGHT),
                                Gdx.input.isKeyPressed(com.badlogic.gdx.Input.Keys.LEFT));
                physics.step(deltaTime);

                if (Gdx.input.isKeyJustPressed(com.badlogic.gdx.Input.Keys.D)) {
                        showDebugPoints = !showDebugPoints;
                }

                ScreenUtils.clear(0.42f, 0.72f, 0.94f, 1f);

                gameCamera.follow(car.getPosition(), deltaTime);

                terrainWorldManager.updateTerrain(
                                gameCamera.getCamera().position.x,
                                gameCamera.getCamera().viewportWidth);
                if (terrainFixtureChunkCount != terrainWorldManager.getGeneratedChunkCount()) {
                        physics.syncTerrain(terrainWorld);
                        terrainFixtureChunkCount = terrainWorldManager.getGeneratedChunkCount();
                }

                environmentRenderer.render();
                terrainRenderer.render();
                carRenderer.render(car);

                if (showDebugPoints) {
                        terrainRenderer.renderDebugPoints();
                        terrainRenderer.renderChunkBoundaries(500f, 1000f);
                }
        }

        @Override
        public void dispose() {

                batch.dispose();
                image.dispose();
                shapeRenderer.dispose();
                physics.dispose();
        }
}
