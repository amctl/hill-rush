package com.pihu.hillclimb;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.BodyDef;
import com.badlogic.gdx.physics.box2d.PolygonShape;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ScreenUtils;
import com.pihu.hillclimb.car.Car;
import com.pihu.hillclimb.collectibles.Coin;
import com.pihu.hillclimb.collectibles.CoinGenerator;
import com.pihu.hillclimb.collectibles.CoinManager;
import com.pihu.hillclimb.collectibles.FuelManager;
import com.pihu.hillclimb.physics.GamePhysics;
import com.pihu.hillclimb.rendering.CarRenderer;
import com.pihu.hillclimb.rendering.CoinRenderer;
import com.pihu.hillclimb.rendering.DashboardHudRenderer;
import com.pihu.hillclimb.rendering.EnvironmentRenderer;
import com.pihu.hillclimb.rendering.FuelAndHudRenderer;
import com.pihu.hillclimb.rendering.ObstacleRenderer;
import com.pihu.hillclimb.rendering.ParticleManager;
import com.pihu.hillclimb.rendering.TerrainRenderer;
import com.pihu.hillclimb.terrain.ObstacleManager;
import com.pihu.hillclimb.terrain.Terrain;
import com.pihu.hillclimb.terrain.TerrainChunk;
import com.pihu.hillclimb.terrain.TerrainChunkGenerator;
import com.pihu.hillclimb.terrain.TerrainConfig;
import com.pihu.hillclimb.terrain.TerrainWorld;
import com.pihu.hillclimb.terrain.TerrainWorldManager;
import com.badlogic.gdx.utils.GdxRuntimeException;
import com.pihu.hillclimb.database.PlayerProgressData;
import java.sql.SQLException;

public class HillClimbGame extends ApplicationAdapter {
        private static final String PLAYER_USERNAME = "Ayush";
        private final PlayerProgressData playerProgressData = new PlayerProgressData();
        private int playerId;
        private SpriteBatch batch;
        private BitmapFont font;
        private boolean driverCrashed = false;
        private float crashTimer = 0f;
        private final Matrix4 screenProjection = new Matrix4();
        private ShapeRenderer shapeRenderer;
        private DashboardHudRenderer dashboardHudRenderer;
        private FuelManager fuelManager;
        private FuelAndHudRenderer fuelAndHudRenderer;
        private float startCarX;
        private int distanceMeters = 0;
        private int bestDistanceMeters = 0;
        private static final float PIXELS_PER_METER = 25f;
        private ObstacleManager obstacleManager;
        private ObstacleRenderer obstacleRenderer;
        private Array<Terrain> terrains;
        private TerrainRenderer terrainRenderer;
        private TerrainWorld terrainWorld;
        private boolean showDebugPoints = false;
        private GameCamera gameCamera;
        private TerrainWorldManager terrainWorldManager;

        private Car car;
        private CarRenderer carRenderer;
        private EnvironmentRenderer environmentRenderer;
        private GamePhysics physics;
        private int terrainFixtureChunkCount;

        private CoinGenerator coinGenerator;
        private CoinManager coinManager;
        private CoinRenderer coinRenderer;

        private float lastGeneratedCoinX;
        private int totalCoins = 0;
        private int coinsEarnedThisSession = 0;
        private boolean progressChanged = false;
        private boolean progressSaveAttempted = false;
        private final Array<Coin> collectedCoinsThisFrame = new Array<>();
        private ParticleManager particleManager;
        // Pickup radius centered on the car's chassis
        private static final float CAR_COLLECT_RADIUS = 38f;
        private final Vector2 rearWheelPos = new Vector2();

        @Override
        public void create() {
                try {
                        PlayerProgressData.Progress progress =
                        playerProgressData.loadOrCreate(PLAYER_USERNAME);
                        playerId = progress.playerId();
                        totalCoins = progress.totalCoins();
                        bestDistanceMeters = progress.bestDistanceMeters();
                } catch (SQLException e) {
                        throw new GdxRuntimeException("Could not load player progress", e);
                }
                batch = new SpriteBatch();
                font = new BitmapFont();
                shapeRenderer = new ShapeRenderer();
                gameCamera = new GameCamera(800f, 450f);
                physics = new GamePhysics();

                gameCamera.update(400f, 225f);

                // Configure terrain
                TerrainConfig config = new TerrainConfig(
                                20,
                                500f,
                                12345L,
                                5,
                                68f,
                                220f,
                                42f,
                                0.0022f);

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
                Vector2 beforeLast = chunk2.getControlPoint(chunk2.getControlPointCount() - 2);
                Vector2 nextNeighbour2 = new Vector2(
                                last.x + (last.x - beforeLast.x),
                                last.y + (last.y - beforeLast.y));

                // Create smoothed terrain for each chunk
                Terrain terrain0 = new Terrain(chunk0, previousNeighbour0, chunk1.getControlPoint(1), config);
                Terrain terrain1 = new Terrain(chunk1, chunk0.getControlPoint(chunk0.getControlPointCount() - 2),
                                chunk2.getControlPoint(1), config);
                Terrain terrain2 = new Terrain(chunk2, chunk1.getControlPoint(chunk1.getControlPointCount() - 2),
                                nextNeighbour2, config);

                terrains = new Array<>();
                terrains.add(terrain0);
                terrains.add(terrain1);
                terrains.add(terrain2);

                // Combine all smoothed chunks into one world
                terrainWorld = new TerrainWorld(terrains, config);
                Array<TerrainChunk> initialChunks = new Array<>();
                initialChunks.add(chunk0);
                initialChunks.add(chunk1);
                initialChunks.add(chunk2);
                particleManager = new ParticleManager();
                terrainWorldManager = new TerrainWorldManager(
                                config,
                                chunkGenerator,
                                initialChunks,
                                terrains,
                                terrainWorld);

                // Initialize renderers
                terrainRenderer = new TerrainRenderer(
                                terrainWorld,
                                shapeRenderer,
                                gameCamera.getCamera());

                environmentRenderer = new EnvironmentRenderer(
                                shapeRenderer,
                                gameCamera.getCamera());

                // Initialize physics & car
                physics.syncTerrain(terrainWorld);
                createLeftWorldBoundary();
                terrainFixtureChunkCount = terrainWorldManager.getGeneratedChunkCount();
                car = new Car(100f, terrainWorld, physics.getWorld());
                carRenderer = new CarRenderer(
                                shapeRenderer,
                                gameCamera.getCamera());

                // Center camera on the car's starting position
                Vector2 startCarPos = car.getPosition();
                gameCamera.update(startCarPos.x + 120f, startCarPos.y + 100f);

                // Initialize coin generator, manager & renderer
                coinGenerator = new CoinGenerator(98765L);
                coinManager = new CoinManager();

                float initialStartX = Math.max(terrainWorld.getStartX() + 180f, startCarPos.x + 80f);
                float initialEndX = terrainWorld.getEndX() - 40f;

                Array<Coin> initialCoins = coinGenerator.generate(
                                terrainWorld,
                                initialStartX,
                                initialEndX);

                coinManager.addCoins(initialCoins);
                lastGeneratedCoinX = initialEndX;

                coinRenderer = new CoinRenderer(
                                shapeRenderer,
                                gameCamera.getCamera(),
                                batch,
                                font);

                // Initialize fuel & HUD
                startCarX = startCarPos.x;
                fuelManager = new FuelManager(startCarX);
                fuelManager.spawnAheadIfNeeded(terrainWorld, terrainWorld.getEndX() - 40f);
                obstacleManager = new ObstacleManager(physics.getWorld(), startCarX);
                obstacleRenderer = new ObstacleRenderer(shapeRenderer, gameCamera.getCamera());
                fuelAndHudRenderer = new FuelAndHudRenderer(
                                shapeRenderer,
                                gameCamera.getCamera(),
                                batch,
                                font);
                dashboardHudRenderer = new DashboardHudRenderer(shapeRenderer, batch, font);
        }

        private void createLeftWorldBoundary() {
                BodyDef wallDef = new BodyDef();
                wallDef.type = BodyDef.BodyType.StaticBody;
                wallDef.position.set(20f / PIXELS_PER_METER, 300f / PIXELS_PER_METER);
                Body leftWall = physics.getWorld().createBody(wallDef);

                PolygonShape wallShape = new PolygonShape();
                wallShape.setAsBox(10f / PIXELS_PER_METER, 1200f / PIXELS_PER_METER);
                leftWall.createFixture(wallShape, 0f);
                wallShape.dispose();
        }

        @Override
        public void render() {
                float deltaTime = Gdx.graphics.getDeltaTime();

                // 1. Update Car Controls & Physics Simulation (Keyboard + Touch Pedals)
                dashboardHudRenderer.updateInput();

                boolean rawGas = Gdx.input.isKeyPressed(Input.Keys.RIGHT)
                                || Gdx.input.isKeyPressed(Input.Keys.D)
                                || dashboardHudRenderer.isGasPressed();
                boolean rawBrake = Gdx.input.isKeyPressed(Input.Keys.LEFT)
                                || Gdx.input.isKeyPressed(Input.Keys.A)
                                || dashboardHudRenderer.isBrakePressed();

                // Roof-flip crash detection (0.35s grace period)
                if (car.isFlippedAndCrashed()) {
                        crashTimer += deltaTime;
                        if (crashTimer >= 0.35f) {
                                driverCrashed = true;
                        }
                } else {
                        crashTimer = 0f;
                }

                boolean isGameOver = fuelManager.isOutOfFuel() || driverCrashed;
                boolean gasPressed = !isGameOver && rawGas;
                boolean brakePressed = !isGameOver && rawBrake;
                car.update(gasPressed, brakePressed);
                physics.step(deltaTime);
                if (Gdx.input.isKeyJustPressed(Input.Keys.F3)) {
                        showDebugPoints = !showDebugPoints;
                }

                ScreenUtils.clear(0.42f, 0.72f, 0.94f, 1f);

                // 2. Smooth Camera Follow on Car
                Vector2 carPos = car.getPosition();
                gameCamera.follow(carPos, deltaTime);

                // 3. Dynamic Terrain Streaming & Physics Collision Sync
                terrainWorldManager.updateTerrain(
                                gameCamera.getCamera().position.x,
                                gameCamera.getCamera().viewportWidth);

                if (terrainFixtureChunkCount != terrainWorldManager.getGeneratedChunkCount()) {
                        physics.syncTerrain(terrainWorld);
                        terrainFixtureChunkCount = terrainWorldManager.getGeneratedChunkCount();
                }
                float safeStartX = Math.max(lastGeneratedCoinX, terrainWorld.getStartX() + 20f);
                float availableEndX = terrainWorld.getEndX() - 40f;
                if (availableEndX > safeStartX + 80f) {
                        Array<Coin> newCoins = coinGenerator.generate(
                                        terrainWorld,
                                        safeStartX,
                                        availableEndX);
                        coinManager.addCoins(newCoins);
                        lastGeneratedCoinX = availableEndX;
                }

                // 5. Cleanup Distant Coins Behind Camera
                float cameraLeftEdge = gameCamera.getCamera().position.x
                                - (gameCamera.getCamera().viewportWidth * gameCamera.getCamera().zoom * 0.5f);
                coinManager.cullCoinsBehind(cameraLeftEdge - 300f);

                // 6. Coin Collection Using Car's World Coordinates
                collectedCoinsThisFrame.clear();
                coinManager.collectCoins(carPos.x, carPos.y, CAR_COLLECT_RADIUS, collectedCoinsThisFrame);
                int coinsEarned = 0;
                for (Coin coin : collectedCoinsThisFrame) {
                        coinsEarned += coin.getValue();
                        coinRenderer.addCollectionEffect(coin.getX(), coin.getY(), coin.getValue());
                        particleManager.spawnCoinBurst(coin.getX(), coin.getY());
                }
                if (coinsEarned > 0) {
                        coinsEarnedThisSession += coinsEarned;
                        totalCoins += coinsEarned;
                        progressChanged = true;
                }

                // 6b. Update Fuel, Obstacles & Distance Tracking
                if (!driverCrashed) {
                        fuelManager.update(deltaTime, gasPressed);
                }
                fuelManager.spawnAheadIfNeeded(terrainWorld, terrainWorld.getEndX() - 40f);
                fuelManager.cullBehind(cameraLeftEdge - 300f);
                fuelManager.checkCollection(carPos.x, carPos.y, CAR_COLLECT_RADIUS, null);
                obstacleManager.update(terrainWorld, terrainWorld.getEndX() - 40f, cameraLeftEdge - 300f);

                distanceMeters = Math.max(0, (int) ((carPos.x - startCarX) / PIXELS_PER_METER));
                if (distanceMeters > bestDistanceMeters) {
                        bestDistanceMeters = distanceMeters;
                        progressChanged = true;
                }

                // Press R anytime to reset upright back at the start
                if (Gdx.input.isKeyJustPressed(Input.Keys.R)) {
                        car.reset(startCarX, terrainWorld);
                        fuelManager.reset(startCarX);
                        obstacleManager.reset(startCarX);

                        // Reset and respawn starting coins
                        coinManager.clear();
                        float resetCoinStartX = Math.max(terrainWorld.getStartX() + 180f, startCarX + 80f);
                        float resetCoinEndX = terrainWorld.getEndX() - 40f;
                        if (resetCoinEndX > resetCoinStartX + 40f) {
                                coinManager.addCoins(coinGenerator.generate(
                                                terrainWorld, resetCoinStartX, resetCoinEndX));
                        }
                        lastGeneratedCoinX = resetCoinEndX;

                        driverCrashed = false;
                        crashTimer = 0f;
                        distanceMeters = 0;
                        Vector2 resetPos = car.getPosition();
                        gameCamera.update(resetPos.x + 120f, resetPos.y + 100f);
                }

                // 7. Render World Layers in Order (Background -> Obstacles -> Terrain -> Coins
                // -> Fuel -> Car)
                environmentRenderer.render();
                obstacleRenderer.render(obstacleManager);
                terrainRenderer.render();
                coinRenderer.render(coinManager, deltaTime);
                fuelAndHudRenderer.renderFuelCans(fuelManager);
                car.getRearWheelPosition(rearWheelPos);
                float tireBottomY = rearWheelPos.y - car.getWheelRadiusPixels();
                boolean isKickingDirt = gasPressed && car.isRearWheelGrounded();
                particleManager.updateTireDirt(rearWheelPos.x, tireBottomY, isKickingDirt);
                batch.setProjectionMatrix(gameCamera.getCamera().combined);
                batch.begin();
                particleManager.updateAndRender(batch, deltaTime);
                batch.end();
                carRenderer.render(car);

                // 8. Optional Debug Overlay (Toggle with F3)
                if (showDebugPoints) {
                        terrainRenderer.renderDebugPoints();
                        terrainRenderer.renderChunkBoundaries(500f, 1000f);
                }

                // 9. In-Game HUD (Coins, Fuel Bar & Distance)
                coinRenderer.renderHUD(totalCoins);
                fuelAndHudRenderer.renderHUD(fuelManager, distanceMeters, bestDistanceMeters);
                dashboardHudRenderer.render(car, fuelManager, distanceMeters, rawGas, rawBrake);

                // 10. Crash Banner Overlay
                if (driverCrashed && !fuelManager.isOutOfFuel()) {
                        screenProjection.setToOrtho2D(0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
                        batch.setProjectionMatrix(screenProjection);
                        batch.begin();
                        font.setColor(Color.SCARLET);
                        font.getData().setScale(2.0f);
                        font.draw(batch, "DRIVER DOWN! Press R to Restart",
                                        Gdx.graphics.getWidth() * 0.5f - 195f,
                                        Gdx.graphics.getHeight() * 0.62f);
                        font.getData().setScale(1.0f);
                        font.setColor(Color.WHITE);
                        batch.end();
                }
        }

        @Override
        public void dispose() {
                if (particleManager != null) {
                        particleManager.dispose();
                }
                if (batch != null) {
                        batch.dispose();
                }
                shapeRenderer.dispose();
                font.dispose();
                physics.dispose();
                if (progressChanged && !progressSaveAttempted) {
                        progressSaveAttempted = true;
                        try {
                                playerProgressData.saveProgress(
                                        playerId,
                                        coinsEarnedThisSession,
                                        bestDistanceMeters);
                        } catch (SQLException e) {
                                throw new GdxRuntimeException("Could not save player progress", e);
                        }
                }
        }
}