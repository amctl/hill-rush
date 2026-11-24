// Teman starting here: Centered driver down banner, driver crash progress saving, F11 fullscreen toggle, and dark letterboxing
package com.pihu.hillclimb.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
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
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.pihu.hillclimb.GameCamera;
import com.pihu.hillclimb.GameConfig;
import com.pihu.hillclimb.HillClimbGame;
import com.pihu.hillclimb.car.Car;
import com.pihu.hillclimb.collectibles.Coin;
import com.pihu.hillclimb.collectibles.CoinGenerator;
import com.pihu.hillclimb.collectibles.CoinManager;
import com.pihu.hillclimb.collectibles.FuelManager;
import com.pihu.hillclimb.database.PlayerProgressData;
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
import com.pihu.hillclimb.util.ScreenshotHelper;

public class GamePlayScreen extends ScreenAdapter {

    private final HillClimbGame game;
    private final PlayerProgressData.Progress playerProfile;

    private SpriteBatch batch;
    private BitmapFont font;
    private ShapeRenderer shapeRenderer;

    private boolean driverCrashed = false;
    private float crashTimer = 0f;
    private final Matrix4 screenProjection = new Matrix4();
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
    private static final float CAR_COLLECT_RADIUS = 38f;
    private final Vector2 rearWheelPos = new Vector2();
    private boolean autoScreenshotTaken = false;
    private float gameplayTime = 0f;
    private Viewport viewport;

    public GamePlayScreen(HillClimbGame game, PlayerProgressData.Progress playerProfile) {
        this.game = game;
        this.playerProfile = playerProfile;
    }

    @Override
    public void resize(int width, int height) {
        if (viewport != null) {
            viewport.update(width, height, true);
        }
    }

    @Override
    public void show() {
        this.batch = game.getBatch();
        this.font = game.getFont();
        this.shapeRenderer = game.getShapeRenderer();

        this.totalCoins = playerProfile.totalCoins();
        this.bestDistanceMeters = playerProfile.bestDistanceMeters();

        gameCamera = new GameCamera(GameConfig.VIRTUAL_WIDTH, GameConfig.VIRTUAL_HEIGHT);
        viewport = new FitViewport(GameConfig.VIRTUAL_WIDTH, GameConfig.VIRTUAL_HEIGHT, gameCamera.getCamera());
        physics = new GamePhysics();
        gameCamera.update(400f, 225f);

        // Configure terrain
        TerrainConfig config = new TerrainConfig(
                20, 500f, 12345L, 5, 68f, 220f, 42f, 0.0022f);

        TerrainChunkGenerator chunkGenerator = new TerrainChunkGenerator(config);
        TerrainChunk chunk0 = chunkGenerator.generateFirstChunk(150f);
        TerrainChunk chunk1 = chunkGenerator.generateNextChunk(chunk0);
        TerrainChunk chunk2 = chunkGenerator.generateNextChunk(chunk1);

        Vector2 first = chunk0.getControlPoint(0);
        Vector2 second = chunk0.getControlPoint(1);
        Vector2 previousNeighbour0 = new Vector2(
                first.x - (second.x - first.x),
                first.y - (second.y - first.y));

        Vector2 last = chunk2.getEndPoint();
        Vector2 beforeLast = chunk2.getControlPoint(chunk2.getControlPointCount() - 2);
        Vector2 nextNeighbour2 = new Vector2(
                last.x + (last.x - beforeLast.x),
                last.y + (last.y - beforeLast.y));

        Terrain terrain0 = new Terrain(chunk0, previousNeighbour0, chunk1.getControlPoint(1), config);
        Terrain terrain1 = new Terrain(chunk1, chunk0.getControlPoint(chunk0.getControlPointCount() - 2),
                chunk2.getControlPoint(1), config);
        Terrain terrain2 = new Terrain(chunk2, chunk1.getControlPoint(chunk1.getControlPointCount() - 2),
                nextNeighbour2, config);

        terrains = new Array<>();
        terrains.add(terrain0);
        terrains.add(terrain1);
        terrains.add(terrain2);

        terrainWorld = new TerrainWorld(terrains, config);
        Array<TerrainChunk> initialChunks = new Array<>();
        initialChunks.add(chunk0);
        initialChunks.add(chunk1);
        initialChunks.add(chunk2);

        particleManager = new ParticleManager();
        terrainWorldManager = new TerrainWorldManager(
                config, chunkGenerator, initialChunks, terrains, terrainWorld);

        terrainRenderer = new TerrainRenderer(terrainWorld, shapeRenderer, gameCamera.getCamera());
        environmentRenderer = new EnvironmentRenderer(shapeRenderer, gameCamera.getCamera());

        physics.syncTerrain(terrainWorld);
        createLeftWorldBoundary();
        terrainFixtureChunkCount = terrainWorldManager.getGeneratedChunkCount();
        car = new Car(100f, terrainWorld, physics.getWorld());
        carRenderer = new CarRenderer(shapeRenderer, gameCamera.getCamera());

        Vector2 startCarPos = car.getPosition();
        gameCamera.update(startCarPos.x + 120f, startCarPos.y - 15f);

        coinGenerator = new CoinGenerator(98765L);
        coinManager = new CoinManager();

        float initialStartX = Math.max(terrainWorld.getStartX() + 180f, startCarPos.x + 80f);
        float initialEndX = terrainWorld.getEndX() - 40f;
        Array<Coin> initialCoins = coinGenerator.generate(terrainWorld, initialStartX, initialEndX);
        coinManager.addCoins(initialCoins);
        lastGeneratedCoinX = initialEndX;

        coinRenderer = new CoinRenderer(shapeRenderer, gameCamera.getCamera(), batch, font);

        startCarX = startCarPos.x;
        fuelManager = new FuelManager(startCarX);
        fuelManager.spawnAheadIfNeeded(terrainWorld, terrainWorld.getEndX() - 40f);
        obstacleManager = new ObstacleManager(physics.getWorld(), startCarX);
        obstacleRenderer = new ObstacleRenderer(shapeRenderer, gameCamera.getCamera());
        fuelAndHudRenderer = new FuelAndHudRenderer(shapeRenderer, gameCamera.getCamera(), batch, font);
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
    public void render(float deltaTime) {
        gameplayTime += deltaTime;

        // F11 fullscreen toggle
        if (Gdx.input.isKeyJustPressed(Input.Keys.F11)) {
            if (Gdx.graphics.isFullscreen()) {
                Gdx.graphics.setWindowedMode((int) GameConfig.VIRTUAL_WIDTH, (int) GameConfig.VIRTUAL_HEIGHT);
            } else {
                Gdx.graphics.setFullscreenMode(Gdx.graphics.getDisplayMode());
            }
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.F12)) {
            ScreenshotHelper.capture("/home/Teman/.gemini/antigravity-cli/brain/664796c4-47e0-40d0-acd0-61ac278ad8c3/gameplay_screen.png");
        }

        // Automated screenshot capture mode
        if (Boolean.getBoolean("captureScreenshots")) {
            if (gameplayTime >= 0.35f && !autoScreenshotTaken) {
                autoScreenshotTaken = true;
                ScreenshotHelper.capture("/home/Teman/.gemini/antigravity-cli/brain/664796c4-47e0-40d0-acd0-61ac278ad8c3/gameplay_screen.png");
                Gdx.app.exit();
                return;
            }
        } else if (!autoScreenshotTaken && gameplayTime > 0.5f) {
            autoScreenshotTaken = true;
            ScreenshotHelper.capture("/home/Teman/.gemini/antigravity-cli/brain/664796c4-47e0-40d0-acd0-61ac278ad8c3/gameplay_screen.png");
        }

        // Press ESC to return to profile screen
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            saveProgressIfNeeded();
            game.setProfileScreen();
            return;
        }

        dashboardHudRenderer.updateInput();

        boolean rawGas = Gdx.input.isKeyPressed(Input.Keys.RIGHT)
                || Gdx.input.isKeyPressed(Input.Keys.D)
                || dashboardHudRenderer.isGasPressed();
        boolean rawBrake = Gdx.input.isKeyPressed(Input.Keys.LEFT)
                || Gdx.input.isKeyPressed(Input.Keys.A)
                || dashboardHudRenderer.isBrakePressed();

        if (car.isFlippedAndCrashed()) {
            crashTimer += deltaTime;
            if (crashTimer >= 0.35f) {
                if (!driverCrashed) {
                    driverCrashed = true;
                    saveProgressIfNeeded();
                }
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

        // 1. Clear letterbox margins with dark background (no bright blue bars on 16:10)
        ScreenUtils.clear(GameConfig.COLOR_BG_DARK.r, GameConfig.COLOR_BG_DARK.g, GameConfig.COLOR_BG_DARK.b, 1f);

        if (viewport != null) {
            viewport.apply();
        }

        Vector2 carPos = car.getPosition();
        gameCamera.follow(carPos, deltaTime);

        // 2. Draw scenic sky color contained within the game camera
        shapeRenderer.setProjectionMatrix(gameCamera.getCamera().combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(0.42f, 0.72f, 0.94f, 1f);
        float camW = gameCamera.getCamera().viewportWidth * gameCamera.getCamera().zoom + 80f;
        float camH = gameCamera.getCamera().viewportHeight * gameCamera.getCamera().zoom + 80f;
        shapeRenderer.rect(
                gameCamera.getCamera().position.x - camW * 0.5f,
                gameCamera.getCamera().position.y - camH * 0.5f,
                camW, camH);
        shapeRenderer.end();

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
            Array<Coin> newCoins = coinGenerator.generate(terrainWorld, safeStartX, availableEndX);
            coinManager.addCoins(newCoins);
            lastGeneratedCoinX = availableEndX;
        }

        float cameraLeftEdge = gameCamera.getCamera().position.x
                - (gameCamera.getCamera().viewportWidth * gameCamera.getCamera().zoom * 0.5f);
        coinManager.cullCoinsBehind(cameraLeftEdge - 300f);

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

        if (Gdx.input.isKeyJustPressed(Input.Keys.R)) {
            car.reset(startCarX, terrainWorld);
            fuelManager.reset(startCarX);
            obstacleManager.reset(startCarX);

            coinManager.clear();
            float resetCoinStartX = Math.max(terrainWorld.getStartX() + 180f, startCarX + 80f);
            float resetCoinEndX = terrainWorld.getEndX() - 40f;
            if (resetCoinEndX > resetCoinStartX + 40f) {
                coinManager.addCoins(coinGenerator.generate(terrainWorld, resetCoinStartX, resetCoinEndX));
            }
            lastGeneratedCoinX = resetCoinEndX;

            driverCrashed = false;
            crashTimer = 0f;
            distanceMeters = 0;
            progressSaveAttempted = false;
            progressChanged = false;
            coinsEarnedThisSession = 0;
            Vector2 resetPos = car.getPosition();
            gameCamera.update(resetPos.x + 120f, resetPos.y - 15f);
        }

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

        if (showDebugPoints) {
            terrainRenderer.renderDebugPoints();
            terrainRenderer.renderChunkBoundaries(500f, 1000f);
        }

        coinRenderer.renderHUD(totalCoins);
        fuelAndHudRenderer.renderHUD(fuelManager, distanceMeters, bestDistanceMeters, driverCrashed);
        dashboardHudRenderer.render(car, fuelManager, distanceMeters, rawGas, rawBrake);
    }

    private void saveProgressIfNeeded() {
        if (progressChanged && !progressSaveAttempted && !playerProfile.isGuest()) {
            progressSaveAttempted = true;
            try {
                game.getPlayerProgressData().saveProgress(
                        playerProfile.playerId(),
                        coinsEarnedThisSession,
                        bestDistanceMeters);
            } catch (Exception e) {
                System.err.println("Could not save player progress: " + e.getMessage());
            }
        }
    }

    @Override
    public void hide() {
        saveProgressIfNeeded();
    }

    @Override
    public void dispose() {
        saveProgressIfNeeded();
        if (particleManager != null) {
            particleManager.dispose();
        }
        if (physics != null) {
            physics.dispose();
        }
    }
}
