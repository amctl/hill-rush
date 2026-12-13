// Gameplay loop with vehicle customization, improved driver-down detection, impact shake, and game-over overlay
package com.pihu.hillclimb.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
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
import com.pihu.hillclimb.car.VehicleCustomization;
import com.pihu.hillclimb.car.VehicleStorage;
import com.pihu.hillclimb.collectibles.Coin;
import com.pihu.hillclimb.collectibles.CoinGenerator;
import com.pihu.hillclimb.collectibles.CoinManager;
import com.pihu.hillclimb.collectibles.FuelManager;
import com.pihu.hillclimb.database.PlayerProgressData;
import com.pihu.hillclimb.physics.GamePhysics;
import com.pihu.hillclimb.rendering.BackgroundRenderer;
import com.pihu.hillclimb.rendering.CarRenderer;
import com.pihu.hillclimb.rendering.CoinRenderer;
import com.pihu.hillclimb.rendering.DashboardHudRenderer;
import com.pihu.hillclimb.rendering.FuelAndHudRenderer;
import com.pihu.hillclimb.rendering.FuelAndHudRenderer.GameOverAction;
import com.pihu.hillclimb.rendering.FuelAndHudRenderer.GameOverReason;
import com.pihu.hillclimb.rendering.ObstacleRenderer;
import com.pihu.hillclimb.rendering.ParticleManager;
import com.pihu.hillclimb.rendering.TerrainRenderer;
import com.pihu.hillclimb.stage.EarthStage;
import com.pihu.hillclimb.stage.StageTheme;
import com.pihu.hillclimb.terrain.ObstacleManager;
import com.pihu.hillclimb.terrain.Terrain;
import com.pihu.hillclimb.terrain.TerrainChunk;
import com.pihu.hillclimb.terrain.TerrainChunkGenerator;
import com.pihu.hillclimb.terrain.TerrainConfig;
import com.pihu.hillclimb.terrain.TerrainWorld;
import com.pihu.hillclimb.terrain.TerrainWorldManager;

import java.util.Iterator;

public class GamePlayScreen extends ScreenAdapter {
    private static final int MAX_DUST_PARTICLES = 60;
    private static final Color BACKFLIP_COLOR = new Color(1f, 0.835f, 0.31f, 1f);
    private static final Color AIR_TIME_COLOR = new Color(0.50f, 0.87f, 0.92f, 1f);
    private static final Color[] EARTH_DUST_COLORS = {
            new Color(0.553f, 0.431f, 0.388f, 1f),
            new Color(0.631f, 0.533f, 0.498f, 1f)
    };
    private static final Color[] MOON_DUST_COLORS = {
            new Color(0.690f, 0.745f, 0.773f, 1f),
            new Color(0.812f, 0.847f, 0.863f, 1f)
    };

    private final HillClimbGame game;
    private final PlayerProgressData.Progress playerProfile;
    private final VehicleCustomization vehicleCustomization;
    private final StageTheme stage;

    private SpriteBatch batch;
    private BitmapFont font;
    private ShapeRenderer shapeRenderer;

    private GameOverReason gameOverReason = GameOverReason.NONE;
    private float crashTimer = 0f;
    private float gameOverElapsed = 0f;

    private DashboardHudRenderer dashboardHudRenderer;
    private FuelManager fuelManager;
    private FuelAndHudRenderer fuelAndHudRenderer;
    private float startCarX;
    private int distanceMeters = 0;
    private int bestDistanceMeters = 0;
    private int startingBestDistanceMeters = 0;
    private boolean newBestAchieved = false;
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
    private BackgroundRenderer backgroundRenderer;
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
    private final Array<StuntPopup> stuntPopups = new Array<>();
    private final LandingDust[] landingDust = createLandingDustPool();
    private ParticleManager particleManager;
    private static final float CAR_COLLECT_RADIUS = 38f;
    private final Vector2 rearWheelPos = new Vector2();
    private final Vector2 frontWheelPos = new Vector2();
    private final Vector2 driverHeadPos = new Vector2();
    private final GlyphLayout stuntLayout = new GlyphLayout();
    private final Matrix4 stuntHudMatrix = new Matrix4();
    private Viewport viewport;
    private boolean wasAirborne;
    private float airTime;
    private float cumulativeAirRotation;
    private int pendingBackflips;
    private int pendingFrontflips;
    private float shakeTimer;
    private float shakeDuration;
    private float shakeAmplitude;
    private float baseCameraX;
    private float baseCameraY;

    public GamePlayScreen(HillClimbGame game, PlayerProgressData.Progress playerProfile) {
        this(game, playerProfile, VehicleStorage.loadForProfile(playerProfile));
    }

    public GamePlayScreen(
            HillClimbGame game,
            PlayerProgressData.Progress playerProfile,
            VehicleCustomization vehicleCustomization) {
        this(game, playerProfile, vehicleCustomization, new EarthStage());
    }

    public GamePlayScreen(
            HillClimbGame game,
            PlayerProgressData.Progress playerProfile,
            VehicleCustomization vehicleCustomization,
            StageTheme stage) {
        this.game = game;
        this.playerProfile = playerProfile != null ? playerProfile : PlayerProgressData.createGuestProfile();
        this.vehicleCustomization = vehicleCustomization != null
                ? vehicleCustomization.copy()
                : VehicleStorage.loadForProfile(this.playerProfile);
        this.stage = stage != null ? stage : new EarthStage();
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
        this.startingBestDistanceMeters = this.bestDistanceMeters;

        gameCamera = new GameCamera(GameConfig.VIRTUAL_WIDTH, GameConfig.VIRTUAL_HEIGHT);
        viewport = new FitViewport(GameConfig.VIRTUAL_WIDTH, GameConfig.VIRTUAL_HEIGHT, gameCamera.getCamera());
        physics = new GamePhysics(stage.getGravity());
        gameCamera.update(400f, 225f);

        TerrainConfig config = stage.createTerrainConfig(12345L);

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

        terrainRenderer = new TerrainRenderer(
                terrainWorld, shapeRenderer, gameCamera.getCamera(), stage.getPalette());
        backgroundRenderer = stage.createBackground(shapeRenderer, gameCamera.getCamera());

        physics.syncTerrain(terrainWorld);
        createLeftWorldBoundary();
        terrainFixtureChunkCount = terrainWorldManager.getGeneratedChunkCount();
        car = new Car(100f, terrainWorld, physics.getWorld(), vehicleCustomization, stage.getGravity());
        carRenderer = new CarRenderer(shapeRenderer, gameCamera.getCamera());

        Vector2 startCarPos = car.getPosition();
        gameCamera.update(startCarPos.x + 120f, startCarPos.y + GameCamera.VERTICAL_OFFSET);
        rememberCameraBase();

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
        obstacleManager = new ObstacleManager(
                physics.getWorld(),
                startCarX,
                vehicleCustomization.getTuningSetup());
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
        if (Gdx.input.isKeyJustPressed(Input.Keys.F11)) {
            if (Gdx.graphics.isFullscreen()) {
                Gdx.graphics.setWindowedMode((int) GameConfig.VIRTUAL_WIDTH, (int) GameConfig.VIRTUAL_HEIGHT);
            } else {
                Gdx.graphics.setFullscreenMode(Gdx.graphics.getDisplayMode());
            }
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            goToProfiles();
            return;
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.G)) {
            goToGarage();
            return;
        }

        float stuntDelta = Math.min(deltaTime, 0.05f);
        boolean restartPressed = Gdx.input.isKeyJustPressed(Input.Keys.R);
        boolean isGameOver = gameOverReason != GameOverReason.NONE;
        if (!isGameOver) {
            dashboardHudRenderer.updateInput(viewport);
        }

        boolean rawGas = !isGameOver && (Gdx.input.isKeyPressed(Input.Keys.RIGHT)
                || Gdx.input.isKeyPressed(Input.Keys.D)
                || dashboardHudRenderer.isGasPressed());
        boolean rawBrake = !isGameOver && (Gdx.input.isKeyPressed(Input.Keys.LEFT)
                || Gdx.input.isKeyPressed(Input.Keys.A)
                || dashboardHudRenderer.isBrakePressed());

        if (!isGameOver) {
            if (car.isDriverHeadHit()) {
                triggerDriverDown();
            } else if (car.isFlippedAndCrashed()) {
                crashTimer += deltaTime;
                if (crashTimer >= 0.30f) {
                    triggerDriverDown();
                }
            } else {
                crashTimer = 0f;
            }

            if (gameOverReason == GameOverReason.NONE && fuelManager.isOutOfFuel()) {
                gameOverReason = GameOverReason.OUT_OF_FUEL;
                gameOverElapsed = 0f;
                saveProgressIfNeeded();
            }
        } else {
            gameOverElapsed += deltaTime;
        }

        isGameOver = gameOverReason != GameOverReason.NONE;
        if (isGameOver) {
            car.applyGameOverDrag();
            car.update(false, false);
        } else {
            car.update(rawGas, rawBrake);
        }

        float downwardImpactSpeed = Math.max(0f, -car.getVerticalSpeed());
        physics.step(deltaTime);
        car.clampAngularVelocity();
        boolean isAirborne = !car.isAnyWheelGrounded();
        boolean isDriverDown = gameOverReason == GameOverReason.DRIVER_DOWN || car.isDriverHeadHit();
        isGameOver = gameOverReason != GameOverReason.NONE;
        if (restartPressed || isDriverDown || isGameOver) {
            clearStuntTracking();
            if (isDriverDown || isGameOver) {
                clearLandingPopups();
                shakeTimer = 0f;
            }
        } else {
            updateStuntTracking(stuntDelta, isAirborne, downwardImpactSpeed);
        }
        updateStuntPopups(stuntDelta, restartPressed || isDriverDown || isGameOver);

        if (Gdx.input.isKeyJustPressed(Input.Keys.F3)) {
            showDebugPoints = !showDebugPoints;
        }

        ScreenUtils.clear(GameConfig.COLOR_BG_DARK.r, GameConfig.COLOR_BG_DARK.g, GameConfig.COLOR_BG_DARK.b, 1f);
        if (viewport != null) {
            viewport.apply();
        }

        Vector2 carPos = car.getPosition();
        updateCamera(carPos, deltaTime, stuntDelta, isGameOver || isDriverDown);

        // Draw scenic sky contained within game camera
        shapeRenderer.setProjectionMatrix(gameCamera.getCamera().combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(stage.getPalette().sky);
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

        if (!isGameOver) {
            collectedCoinsThisFrame.clear();
            coinManager.collectCoins(carPos.x, carPos.y, CAR_COLLECT_RADIUS, collectedCoinsThisFrame);
            int coinsEarned = 0;
            for (Coin coin : collectedCoinsThisFrame) {
                coinsEarned += coin.getValue();
                coinRenderer.addCollectionEffect(coin.getX(), coin.getY(), coin.getValue());
                particleManager.spawnCoinBurst(coin.getX(), coin.getY());
            }
            addCoins(coinsEarned);

            fuelManager.update(deltaTime, rawGas, car.getFuelDrainMultiplier());
            fuelManager.checkCollection(carPos.x, carPos.y, CAR_COLLECT_RADIUS, null);

            distanceMeters = Math.max(0, (int) ((carPos.x - startCarX) / PIXELS_PER_METER));
            if (distanceMeters > bestDistanceMeters) {
                bestDistanceMeters = distanceMeters;
                progressChanged = true;
            }
            if (distanceMeters > startingBestDistanceMeters && startingBestDistanceMeters >= 0) {
                newBestAchieved = distanceMeters > startingBestDistanceMeters;
            }
        }

        fuelManager.spawnAheadIfNeeded(terrainWorld, terrainWorld.getEndX() - 40f);
        fuelManager.cullBehind(cameraLeftEdge - 300f);
        obstacleManager.update(terrainWorld, terrainWorld.getEndX() - 40f, cameraLeftEdge - 300f);

        if (restartPressed) {
            resetRun();
        }

        backgroundRenderer.render();
        obstacleRenderer.render(obstacleManager);
        terrainRenderer.render();
        coinRenderer.render(coinManager, deltaTime);
        fuelAndHudRenderer.renderFuelCans(fuelManager);
        car.getRearWheelPosition(rearWheelPos);
        float tireBottomY = rearWheelPos.y - car.getWheelRadiusPixels();
        boolean isKickingDirt = !isGameOver && rawGas && car.isRearWheelGrounded();
        particleManager.updateTireDirt(rearWheelPos.x, tireBottomY, isKickingDirt);
        batch.setProjectionMatrix(gameCamera.getCamera().combined);
        batch.begin();
        particleManager.updateAndRender(batch, deltaTime);
        batch.end();
        carRenderer.render(car, gameOverReason == GameOverReason.DRIVER_DOWN, gameOverElapsed);
        renderLandingDust(stuntDelta);

        if (showDebugPoints) {
            terrainRenderer.renderDebugPoints();
            terrainRenderer.renderChunkBoundaries(500f, 1000f);
        }

        coinRenderer.renderHUD(totalCoins);
        fuelAndHudRenderer.renderHUD(fuelManager, distanceMeters, bestDistanceMeters,
                gameOverReason == GameOverReason.DRIVER_DOWN);
        dashboardHudRenderer.render(car, fuelManager, distanceMeters, rawGas, rawBrake);
        renderStuntPopups();

        if (gameOverReason != GameOverReason.NONE) {
            GameOverAction action = fuelAndHudRenderer.renderGameOverOverlay(
                    viewport,
                    gameOverReason,
                    gameOverElapsed,
                    distanceMeters,
                    bestDistanceMeters,
                    coinsEarnedThisSession,
                    newBestAchieved);
            if (action == GameOverAction.RESTART) {
                resetRun();
            } else if (action == GameOverAction.GARAGE) {
                goToGarage();
            } else if (action == GameOverAction.PROFILES) {
                goToProfiles();
            }
        }
    }

    private void updateStuntTracking(float dt, boolean isAirborne, float downwardImpactSpeed) {
        if (isAirborne) {
            wasAirborne = true;
            airTime += dt;
            cumulativeAirRotation += car.getAngularVelocity() * dt * MathUtils.radDeg;

            while (cumulativeAirRotation >= 330f) {
                pendingBackflips++;
                cumulativeAirRotation -= 330f;
            }
            while (cumulativeAirRotation <= -330f) {
                pendingFrontflips++;
                cumulativeAirRotation += 330f;
            }
            return;
        }

        if (!wasAirborne) {
            return;
        }

        if (airTime >= 0.35f) {
            spawnLandingDust(downwardImpactSpeed);
        }
        if (airTime >= 0.45f && downwardImpactSpeed >= 3f) {
            startLandingShake(downwardImpactSpeed);
        }

        if (gameOverReason == GameOverReason.NONE
                && !car.isDriverHeadHit()
                && Math.abs(car.getNormalizedAngleDegrees()) <= 75f) {
            awardStunts();
        }
        clearStuntTracking();
    }

    private void awardStunts() {
        int coins = 0;
        int slot = 0;

        if (pendingBackflips > 0) {
            int reward = pendingBackflips * 1000;
            String label = pendingBackflips == 1
                    ? "BACKFLIP +1000"
                    : pendingBackflips + "x BACKFLIP +" + reward;
            stuntPopups.add(new StuntPopup(label, BACKFLIP_COLOR, slot++));
            coins += reward;
        }

        if (pendingFrontflips > 0) {
            int reward = pendingFrontflips * 1000;
            String label = pendingFrontflips == 1
                    ? "FRONTFLIP +1000"
                    : pendingFrontflips + "x FRONTFLIP +" + reward;
            stuntPopups.add(new StuntPopup(label, BACKFLIP_COLOR, slot++));
            coins += reward;
        }

        int airTimeReward = airTime >= 3.5f ? 1000 : airTime >= 2f ? 500 : airTime >= 1.2f ? 250 : 0;
        if (airTimeReward > 0) {
            stuntPopups.add(new StuntPopup("AIR TIME +" + airTimeReward, AIR_TIME_COLOR, slot));
            coins += airTimeReward;
        }

        addCoins(coins);
    }

    private void addCoins(int coins) {
        if (coins <= 0) {
            return;
        }
        coinsEarnedThisSession += coins;
        totalCoins += coins;
        progressChanged = true;
    }

    private void updateStuntPopups(float dt, boolean clear) {
        if (clear) {
            stuntPopups.clear();
            return;
        }
        Iterator<StuntPopup> iterator = stuntPopups.iterator();
        while (iterator.hasNext()) {
            StuntPopup popup = iterator.next();
            popup.timer += dt;
            if (popup.timer >= popup.duration) {
                iterator.remove();
            }
        }
    }

    private void renderStuntPopups() {
        if (stuntPopups.size == 0) {
            return;
        }

        stuntHudMatrix.setToOrtho2D(0f, 0f, GameConfig.VIRTUAL_WIDTH, GameConfig.VIRTUAL_HEIGHT);
        batch.setProjectionMatrix(stuntHudMatrix);
        batch.begin();
        float oldScaleX = font.getData().scaleX;
        float oldScaleY = font.getData().scaleY;
        float fontFactor = 15f / Math.max(12f, font.getCapHeight());
        font.getData().setScale(0.9f * fontFactor);

        for (int i = 0; i < stuntPopups.size; i++) {
            StuntPopup popup = stuntPopups.get(i);
            float alpha = popup.timer > popup.duration - 0.4f
                    ? MathUtils.clamp((popup.duration - popup.timer) / 0.4f, 0f, 1f)
                    : 1f;
            float y = 360f - 34f * popup.slotIndex + 35f * popup.timer / popup.duration;
            stuntLayout.setText(font, popup.text);
            float x = (GameConfig.VIRTUAL_WIDTH - stuntLayout.width) * 0.5f;
            font.setColor(0f, 0f, 0f, 0.7f * alpha);
            font.draw(batch, stuntLayout, x + 2f, y - 2f);
            font.setColor(popup.color.r, popup.color.g, popup.color.b, alpha);
            font.draw(batch, stuntLayout, x, y);
        }

        font.getData().setScale(oldScaleX, oldScaleY);
        font.setColor(Color.WHITE);
        batch.end();
    }

    private void spawnLandingDust(float downwardImpactSpeed) {
        boolean frontGrounded = car.isFrontWheelGrounded();
        boolean rearGrounded = car.isRearWheelGrounded();
        if (!frontGrounded && !rearGrounded) {
            return;
        }

        int count = 8 + Math.round(MathUtils.clamp(downwardImpactSpeed / 12f, 0f, 1f) * 6f);
        car.getFrontWheelPosition(frontWheelPos);
        car.getRearWheelPosition(rearWheelPos);
        int frontCount = frontGrounded && rearGrounded ? count / 2 : frontGrounded ? count : 0;
        int rearCount = rearGrounded ? count - frontCount : 0;

        for (int i = 0; i < frontCount; i++) {
            spawnDustParticle(frontWheelPos.x, terrainWorld.getHeightAt(frontWheelPos.x), downwardImpactSpeed);
        }
        for (int i = 0; i < rearCount; i++) {
            spawnDustParticle(rearWheelPos.x, terrainWorld.getHeightAt(rearWheelPos.x), downwardImpactSpeed);
        }
    }

    private void spawnDustParticle(float x, float y, float downwardImpactSpeed) {
        LandingDust particle = findDustSlot();
        boolean moon = "MOON".equalsIgnoreCase(stage.getId());
        Color[] colors = moon ? MOON_DUST_COLORS : EARTH_DUST_COLORS;

        particle.active = true;
        particle.x = x;
        particle.y = y;
        particle.age = 0f;
        particle.lifetime = MathUtils.random(0.4f, 0.65f);
        particle.radius = MathUtils.random(2f, 4f);
        particle.velocityX = MathUtils.randomSign() * MathUtils.random(12f, 24f + downwardImpactSpeed * 2f);
        particle.velocityY = 18f + Math.min(downwardImpactSpeed, 12f) * 2f;
        particle.color.set(colors[MathUtils.random(colors.length - 1)]);
    }

    private LandingDust findDustSlot() {
        LandingDust oldest = landingDust[0];
        for (LandingDust particle : landingDust) {
            if (!particle.active) {
                return particle;
            }
            if (particle.age > oldest.age) {
                oldest = particle;
            }
        }
        return oldest;
    }

    private void renderLandingDust(float dt) {
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapeRenderer.setProjectionMatrix(gameCamera.getCamera().combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        for (LandingDust particle : landingDust) {
            if (!particle.active) {
                continue;
            }
            particle.age += dt;
            if (particle.age >= particle.lifetime) {
                particle.active = false;
                continue;
            }

            particle.x += particle.velocityX * dt;
            particle.y += particle.velocityY * dt;
            particle.velocityX *= Math.max(0f, 1f - 1.8f * dt);
            particle.velocityY -= 18f * dt;
            float alpha = 1f - particle.age / particle.lifetime;
            shapeRenderer.setColor(
                    particle.color.r, particle.color.g, particle.color.b, alpha);
            shapeRenderer.circle(particle.x, particle.y, particle.radius * (0.65f + alpha * 0.35f), 8);
        }

        shapeRenderer.end();
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        Gdx.gl.glDisable(GL20.GL_BLEND);
    }

    private void startLandingShake(float downwardImpactSpeed) {
        shakeDuration = 0.18f;
        float impactScale = MathUtils.clamp((downwardImpactSpeed - 3f) / 7f, 0f, 1f);
        shakeAmplitude = gameCamera.getCamera().viewportHeight
                * gameCamera.getCamera().zoom
                * MathUtils.lerp(0.005f, 0.012f, impactScale);
        shakeTimer = shakeDuration;
    }

    private void updateCamera(Vector2 carPosition, float deltaTime, float stuntDelta, boolean gameOver) {
        gameCamera.getCamera().position.set(baseCameraX, baseCameraY, 0f);
        gameCamera.follow(carPosition, deltaTime);
        baseCameraX = gameCamera.getCamera().position.x;
        baseCameraY = gameCamera.getCamera().position.y;

        if (gameOver) {
            shakeTimer = 0f;
        } else if (shakeTimer > 0f && shakeDuration > 0f) {
            float strength = shakeTimer / shakeDuration;
            float offset = shakeAmplitude * strength;
            gameCamera.getCamera().position.set(
                    baseCameraX + MathUtils.random(-offset, offset),
                    baseCameraY + MathUtils.random(-offset, offset),
                    0f);
            shakeTimer = Math.max(0f, shakeTimer - stuntDelta);
        }
        gameCamera.getCamera().update();
    }

    private void rememberCameraBase() {
        baseCameraX = gameCamera.getCamera().position.x;
        baseCameraY = gameCamera.getCamera().position.y;
    }

    private void clearStuntTracking() {
        wasAirborne = false;
        airTime = 0f;
        cumulativeAirRotation = 0f;
        pendingBackflips = 0;
        pendingFrontflips = 0;
    }

    private void clearLandingPopups() {
        stuntPopups.clear();
    }

    private void clearStuntEffects() {
        clearStuntTracking();
        clearLandingPopups();
        for (LandingDust particle : landingDust) {
            particle.active = false;
        }
        shakeTimer = 0f;
        shakeDuration = 0f;
        shakeAmplitude = 0f;
    }

    private static LandingDust[] createLandingDustPool() {
        LandingDust[] particles = new LandingDust[MAX_DUST_PARTICLES];
        for (int i = 0; i < particles.length; i++) {
            particles[i] = new LandingDust();
        }
        return particles;
    }

    private void triggerDriverDown() {
        if (gameOverReason != GameOverReason.NONE) {
            return;
        }
        gameOverReason = GameOverReason.DRIVER_DOWN;
        gameOverElapsed = 0f;
        clearStuntEffects();
        car.getDriverHeadWorldPosition(driverHeadPos);
        particleManager.spawnCoinBurst(driverHeadPos.x, driverHeadPos.y);
        saveProgressIfNeeded();
    }

    private void resetRun() {
        saveProgressIfNeeded();
        clearStuntEffects();
        startingBestDistanceMeters = bestDistanceMeters;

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

        gameOverReason = GameOverReason.NONE;
        crashTimer = 0f;
        gameOverElapsed = 0f;
        distanceMeters = 0;
        newBestAchieved = false;
        progressSaveAttempted = false;
        progressChanged = false;
        coinsEarnedThisSession = 0;

        Vector2 resetPos = car.getPosition();
        gameCamera.update(resetPos.x + 120f, resetPos.y + GameCamera.VERTICAL_OFFSET);
        rememberCameraBase();
    }

    private void goToGarage() {
        saveProgressIfNeeded();
        clearStuntEffects();
        PlayerProgressData.Progress updated = new PlayerProgressData.Progress(
                playerProfile.playerId(),
                playerProfile.username(),
                totalCoins,
                bestDistanceMeters,
                playerProfile.isGuest());
        game.setVehicleSelectScreen(updated, vehicleCustomization);
    }

    private void goToProfiles() {
        saveProgressIfNeeded();
        clearStuntEffects();
        game.setProfileScreen();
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
        clearStuntEffects();
    }

    @Override
    public void dispose() {
        saveProgressIfNeeded();
        clearStuntEffects();
        if (particleManager != null) {
            particleManager.dispose();
        }
        if (physics != null) {
            physics.dispose();
        }
    }

    private static final class LandingDust {
        private final Color color = new Color(Color.WHITE);
        private boolean active;
        private float x;
        private float y;
        private float age;
        private float lifetime;
        private float radius;
        private float velocityX;
        private float velocityY;
    }
}
