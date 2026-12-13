package com.pihu.hillclimb.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.BodyDef;
import com.badlogic.gdx.physics.box2d.PolygonShape;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.pihu.hillclimb.GameCamera;
import com.pihu.hillclimb.HillClimbGame;
import com.pihu.hillclimb.car.Car;
import com.pihu.hillclimb.collectibles.Coin;
import com.pihu.hillclimb.collectibles.CoinGenerator;
import com.pihu.hillclimb.collectibles.CoinManager;
import com.pihu.hillclimb.collectibles.FuelManager;
import com.pihu.hillclimb.data.RunRecord;
import com.pihu.hillclimb.physics.GamePhysics;
import com.pihu.hillclimb.rendering.BackgroundRenderer;
import com.pihu.hillclimb.rendering.CarRenderer;
import com.pihu.hillclimb.rendering.CoinRenderer;
import com.pihu.hillclimb.rendering.DashboardHudRenderer;
import com.pihu.hillclimb.rendering.FuelAndHudRenderer;
import com.pihu.hillclimb.rendering.ObstacleRenderer;
import com.pihu.hillclimb.rendering.ParticleManager;
import com.pihu.hillclimb.rendering.TerrainRenderer;
import com.pihu.hillclimb.stage.StageTheme;
import com.pihu.hillclimb.stage.TerrainPalette;
import com.pihu.hillclimb.terrain.ObstacleManager;
import com.pihu.hillclimb.terrain.Terrain;
import com.pihu.hillclimb.terrain.TerrainChunk;
import com.pihu.hillclimb.terrain.TerrainChunkGenerator;
import com.pihu.hillclimb.terrain.TerrainConfig;
import com.pihu.hillclimb.terrain.TerrainWorld;
import com.pihu.hillclimb.terrain.TerrainWorldManager;

public class PlayScreen extends ScreenAdapter {
    private static final float VIEW_WIDTH = 800f;
    private static final float VIEW_HEIGHT = 450f;
    private static final float COLLECT_RADIUS = 38f;

    private final HillClimbGame game;
    private final StageTheme stage;
    private final Viewport worldViewport;
    private final OrthographicCamera hudCamera;
    private final Viewport hudViewport;
    private final GameCamera gameCamera;

    private final GamePhysics physics;
    private final TerrainWorld terrainWorld;
    private final TerrainWorldManager terrainManager;
    private final Car car;
    private final CoinGenerator coinGenerator;
    private final CoinManager coinManager;
    private final FuelManager fuelManager;
    private final ObstacleManager obstacleManager;
    private final ParticleManager particleManager;

    private final BackgroundRenderer backgroundRenderer;
    private final TerrainRenderer terrainRenderer;
    private final ObstacleRenderer obstacleRenderer;
    private final CoinRenderer coinRenderer;
    private final FuelAndHudRenderer fuelAndHudRenderer;
    private final CarRenderer carRenderer;
    private final DashboardHudRenderer dashboardHudRenderer;

    private final Rectangle stagesButton = new Rectangle(340f, 406f, 120f, 32f);
    private final Rectangle restartButton = new Rectangle(240f, 185f, 145f, 44f);
    private final Rectangle menuButton = new Rectangle(415f, 185f, 145f, 44f);
    private final Vector3 touchPos = new Vector3();
    private final GlyphLayout layout = new GlyphLayout();

    private final Array<Coin> collectedCoins = new Array<>();
    private final Vector2 rearWheelPos = new Vector2();

    private int chunkCount;
    private float lastCoinX;
    private float startCarX;
    private int distanceMeters = 0;
    private int bestDistanceMeters;
    private int runCoins = 0;
    private boolean driverCrashed = false;
    private boolean runSaved = false;
    private float crashTimer = 0f;
    private boolean showDebugPoints = false;
    private boolean disposed = false;

    public PlayScreen(HillClimbGame game, StageTheme stage) {
        this.game = game;
        this.stage = stage;
        this.bestDistanceMeters = game.getRunService().getBestDistance(stage.getId());

        this.gameCamera = new GameCamera(VIEW_WIDTH, VIEW_HEIGHT);
        this.worldViewport = new ExtendViewport(VIEW_WIDTH, VIEW_HEIGHT, gameCamera.getCamera());
        this.hudCamera = new OrthographicCamera();
        this.hudViewport = new FitViewport(VIEW_WIDTH, VIEW_HEIGHT, hudCamera);
        this.hudCamera.position.set(VIEW_WIDTH * 0.5f, VIEW_HEIGHT * 0.5f, 0f);

        this.physics = new GamePhysics(stage.getGravity());

        TerrainConfig config = stage.createTerrainConfig(12345L);
        TerrainChunkGenerator generator = new TerrainChunkGenerator(config);
        TerrainChunk chunk0 = generator.generateFirstChunk(150f);
        TerrainChunk chunk1 = generator.generateNextChunk(chunk0);
        TerrainChunk chunk2 = generator.generateNextChunk(chunk1);

        Vector2 first = chunk0.getControlPoint(0);
        Vector2 second = chunk0.getControlPoint(1);
        Vector2 prev0 = new Vector2(first.x - (second.x - first.x), first.y - (second.y - first.y));

        Vector2 last = chunk2.getEndPoint();
        Vector2 beforeLast = chunk2.getControlPoint(chunk2.getControlPointCount() - 2);
        Vector2 next2 = new Vector2(last.x + (last.x - beforeLast.x), last.y + (last.y - beforeLast.y));

        Array<Terrain> terrains = new Array<>();
        terrains.add(new Terrain(chunk0, prev0, chunk1.getControlPoint(1), config));
        terrains.add(new Terrain(chunk1, chunk0.getControlPoint(chunk0.getControlPointCount() - 2),
                chunk2.getControlPoint(1), config));
        terrains.add(new Terrain(chunk2, chunk1.getControlPoint(chunk1.getControlPointCount() - 2),
                next2, config));

        this.terrainWorld = new TerrainWorld(terrains, config);
        Array<TerrainChunk> initialChunks = new Array<>();
        initialChunks.add(chunk0);
        initialChunks.add(chunk1);
        initialChunks.add(chunk2);

        this.terrainManager = new TerrainWorldManager(config, generator, initialChunks, terrains, terrainWorld);
        this.chunkCount = terrainManager.getGeneratedChunkCount();

        this.physics.syncTerrain(terrainWorld);
        createLeftBoundary();

        this.car = new Car(100f, terrainWorld, physics.getWorld(),
                stage.getTireFriction(), stage.getAirDamping(),
                stage.getAirTorque(), stage.isAllWheelDrive());
        Vector2 startPos = car.getPosition();
        this.startCarX = startPos.x;
        this.gameCamera.update(startPos.x + 120f, startPos.y + 100f);

        ShapeRenderer sr = game.getShapeRenderer();
        SpriteBatch batch = game.getBatch();
        BitmapFont font = game.getFont();

        this.backgroundRenderer = stage.createBackground(sr, gameCamera.getCamera());
        this.terrainRenderer = new TerrainRenderer(terrainWorld, sr, gameCamera.getCamera(), stage.getPalette());
        this.obstacleManager = new ObstacleManager(physics.getWorld(), startCarX);
        this.obstacleRenderer = new ObstacleRenderer(sr, gameCamera.getCamera());

        this.coinGenerator = new CoinGenerator(98765L);
        this.coinManager = new CoinManager();
        float coinStart = Math.max(terrainWorld.getStartX() + 180f, startPos.x + 80f);
        float coinEnd = terrainWorld.getEndX() - 40f;
        this.coinManager.addCoins(coinGenerator.generate(terrainWorld, coinStart, coinEnd));
        this.lastCoinX = coinEnd;
        this.coinRenderer = new CoinRenderer(sr, gameCamera.getCamera(), batch, font);

        this.fuelManager = new FuelManager(startCarX);
        this.fuelManager.spawnAheadIfNeeded(terrainWorld, terrainWorld.getEndX() - 40f);
        this.fuelAndHudRenderer = new FuelAndHudRenderer(sr, gameCamera.getCamera(), batch, font);

        this.carRenderer = new CarRenderer(sr, gameCamera.getCamera());
        this.dashboardHudRenderer = new DashboardHudRenderer(sr, batch, font);
        this.particleManager = new ParticleManager();
    }

    private void createLeftBoundary() {
        float scale = GamePhysics.PIXELS_PER_METER;
        BodyDef wallDef = new BodyDef();
        wallDef.type = BodyDef.BodyType.StaticBody;
        wallDef.position.set(20f / scale, 300f / scale);
        Body wall = physics.getWorld().createBody(wallDef);

        PolygonShape shape = new PolygonShape();
        shape.setAsBox(10f / scale, 1200f / scale);
        wall.createFixture(shape, 0f);
        shape.dispose();
    }

    @Override
    public void render(float delta) {
        float dt = Math.min(delta, 0.05f);

        dashboardHudRenderer.updateInput();
        boolean rawGas = Gdx.input.isKeyPressed(Input.Keys.RIGHT)
                || Gdx.input.isKeyPressed(Input.Keys.D)
                || dashboardHudRenderer.isGasPressed();
        boolean rawBrake = Gdx.input.isKeyPressed(Input.Keys.LEFT)
                || Gdx.input.isKeyPressed(Input.Keys.A)
                || dashboardHudRenderer.isBrakePressed();

        if (car.isFlippedAndCrashed()) {
            crashTimer += dt;
            if (crashTimer >= 0.35f) {
                driverCrashed = true;
            }
        } else {
            crashTimer = 0f;
        }

        boolean gameOver = fuelManager.isOutOfFuel() || driverCrashed;
        if (gameOver && !runSaved) {
            runSaved = true;
            game.getRunService().saveAsync(
                    new RunRecord(stage.getId(), distanceMeters, runCoins, System.currentTimeMillis()));
        }

        boolean gas = !gameOver && rawGas;
        boolean brake = !gameOver && rawBrake;
        car.update(gas, brake);
        physics.step(dt);

        if (Gdx.input.isKeyJustPressed(Input.Keys.F3)) {
            showDebugPoints = !showDebugPoints;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.R)) {
            resetRun();
            return;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            game.setScreen(new StageSelectScreen(game));
            return;
        }
        if (handleHudTouch(gameOver)) {
            return;
        }

        TerrainPalette palette = stage.getPalette();
        ScreenUtils.clear(palette.sky.r, palette.sky.g, palette.sky.b, 1f);

        worldViewport.apply();
        Vector2 carPos = car.getPosition();
        float airHeight = Math.max(0f, carPos.y - terrainWorld.getHeightAt(carPos.x));
        float targetZoom = 1f + Math.min(0.40f, airHeight / 420f);
        gameCamera.getCamera().zoom += (targetZoom - gameCamera.getCamera().zoom) * 3f * dt;
        gameCamera.follow(carPos, dt);
        terrainManager.updateTerrain(gameCamera.getCamera().position.x, gameCamera.getCamera().viewportWidth);
        if (chunkCount != terrainManager.getGeneratedChunkCount()) {
            physics.syncTerrain(terrainWorld);
            chunkCount = terrainManager.getGeneratedChunkCount();
        }

        float safeStart = Math.max(lastCoinX, terrainWorld.getStartX() + 20f);
        float availEnd = terrainWorld.getEndX() - 40f;
        if (availEnd > safeStart + 80f) {
            coinManager.addCoins(coinGenerator.generate(terrainWorld, safeStart, availEnd));
            lastCoinX = availEnd;
        }

        float leftEdge = gameCamera.getCamera().position.x
                - (gameCamera.getCamera().viewportWidth * gameCamera.getCamera().zoom * 0.5f);
        collectedCoins.clear();
        coinManager.collectCoins(carPos.x, carPos.y, COLLECT_RADIUS, collectedCoins);
        for (Coin coin : collectedCoins) {
            runCoins += coin.getValue();
            coinRenderer.addCollectionEffect(coin.getX(), coin.getY(), coin.getValue());
            particleManager.spawnCoinBurst(coin.getX(), coin.getY());
        }

        if (!driverCrashed) {
            fuelManager.update(dt, gas);
        }
        fuelManager.spawnAheadIfNeeded(terrainWorld, terrainWorld.getEndX() - 40f);
        fuelManager.cullBehind(leftEdge - 300f);
        fuelManager.checkCollection(carPos.x, carPos.y, COLLECT_RADIUS, null);
        obstacleManager.update(terrainWorld, terrainWorld.getEndX() - 40f, leftEdge - 300f);

        distanceMeters = Math.max(0, (int) ((carPos.x - startCarX) / GamePhysics.PIXELS_PER_METER));
        if (distanceMeters > bestDistanceMeters) {
            bestDistanceMeters = distanceMeters;
        }

        backgroundRenderer.render();
        obstacleRenderer.render(obstacleManager);
        terrainRenderer.render();
        coinRenderer.render(coinManager, dt);
        fuelAndHudRenderer.renderFuelCans(fuelManager);

        car.getRearWheelPosition(rearWheelPos);
        float tireBottomY = rearWheelPos.y - car.getWheelRadiusPixels();
        particleManager.updateTireDirt(rearWheelPos.x, tireBottomY, gas && car.isRearWheelGrounded());

        SpriteBatch batch = game.getBatch();
        batch.setProjectionMatrix(gameCamera.getCamera().combined);
        batch.begin();
        particleManager.updateAndRender(batch, dt);
        batch.end();
        carRenderer.render(car);

        if (showDebugPoints) {
            terrainRenderer.renderDebugPoints();
        }

        hudViewport.apply();
        hudCamera.update();
        coinRenderer.renderHUD(runCoins);
        fuelAndHudRenderer.renderHUD(fuelManager, distanceMeters, bestDistanceMeters);
        dashboardHudRenderer.render(car, fuelManager, distanceMeters, rawGas, rawBrake);
        renderTopAndGameOverUi(gameOver);
    }

    private boolean handleHudTouch(boolean gameOver) {
        if (!Gdx.input.justTouched()) {
            return false;
        }
        touchPos.set(Gdx.input.getX(), Gdx.input.getY(), 0f);
        hudViewport.unproject(touchPos);

        if (stagesButton.contains(touchPos.x, touchPos.y)) {
            game.setScreen(new StageSelectScreen(game));
            return true;
        }
        if (gameOver) {
            if (restartButton.contains(touchPos.x, touchPos.y)) {
                resetRun();
                return true;
            } else if (menuButton.contains(touchPos.x, touchPos.y)) {
                game.setScreen(new StageSelectScreen(game));
                return true;
            }
        }
        return false;
    }

    private void renderTopAndGameOverUi(boolean gameOver) {
        ShapeRenderer sr = game.getShapeRenderer();
        SpriteBatch batch = game.getBatch();
        BitmapFont font = game.getFont();

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        sr.setProjectionMatrix(hudCamera.combined);
        sr.begin(ShapeRenderer.ShapeType.Filled);

        float r = stagesButton.height * 0.5f;
        sr.setColor(0.32f, 0.38f, 0.48f, 0.9f);
        sr.circle(stagesButton.x + r, stagesButton.y + r, r + 1.5f, 20);
        sr.circle(stagesButton.x + stagesButton.width - r, stagesButton.y + r, r + 1.5f, 20);
        sr.rect(stagesButton.x + r, stagesButton.y - 1.5f, stagesButton.width - stagesButton.height,
                stagesButton.height + 3f);

        sr.setColor(0.08f, 0.11f, 0.18f, 0.88f);
        sr.circle(stagesButton.x + r, stagesButton.y + r, r, 20);
        sr.circle(stagesButton.x + stagesButton.width - r, stagesButton.y + r, r, 20);
        sr.rect(stagesButton.x + r, stagesButton.y, stagesButton.width - stagesButton.height, stagesButton.height);

        if (gameOver) {
            sr.setColor(0.06f, 0.08f, 0.14f, 0.85f);
            sr.rect(190f, 165f, 420f, 165f);
            sr.setColor(0.18f, 0.62f, 0.34f, 1f);
            sr.rect(restartButton.x, restartButton.y, restartButton.width, restartButton.height);
            sr.setColor(0.22f, 0.48f, 0.86f, 1f);
            sr.rect(menuButton.x, menuButton.y, menuButton.width, menuButton.height);
        }
        sr.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);

        batch.setProjectionMatrix(hudCamera.combined);
        batch.begin();
        font.getData().setScale(0.95f);
        font.setColor(Color.WHITE);
        drawCentered(batch, font, "STAGES", stagesButton.x + stagesButton.width * 0.5f,
                stagesButton.y + stagesButton.height * 0.5f);

        if (gameOver) {
            font.getData().setScale(1.6f);
            font.setColor(driverCrashed ? Color.SCARLET : new Color(1f, 0.42f, 0.25f, 1f));
            drawCentered(batch, font, driverCrashed ? "DRIVER DOWN!" : "OUT OF FUEL!", VIEW_WIDTH * 0.5f, 298f);

            font.getData().setScale(1.05f);
            font.setColor(Color.WHITE);
            drawCentered(batch, font, "DISTANCE: " + distanceMeters + " m   |   COINS: " + runCoins,
                    VIEW_WIDTH * 0.5f, 258f);

            font.getData().setScale(1.1f);
            drawCentered(batch, font, "RESTART", restartButton.x + restartButton.width * 0.5f,
                    restartButton.y + restartButton.height * 0.5f);
            drawCentered(batch, font, "STAGES", menuButton.x + menuButton.width * 0.5f,
                    menuButton.y + menuButton.height * 0.5f);
        }
        font.getData().setScale(1f);
        font.setColor(Color.WHITE);
        batch.end();
    }

    private void drawCentered(SpriteBatch batch, BitmapFont font, String text, float cx, float cy) {
        layout.setText(font, text);
        font.draw(batch, layout, cx - layout.width * 0.5f, cy + layout.height * 0.5f);
    }

    private void resetRun() {
        if (terrainWorld.getStartX() > startCarX) {
            game.setScreen(new PlayScreen(game, stage));
            return;
        }

        car.reset(startCarX, terrainWorld);
        fuelManager.reset(startCarX);
        obstacleManager.reset(startCarX);

        coinManager.clear();
        float resetStart = Math.max(terrainWorld.getStartX() + 180f, startCarX + 80f);
        float resetEnd = terrainWorld.getEndX() - 40f;
        if (resetEnd > resetStart + 40f) {
            coinManager.addCoins(coinGenerator.generate(terrainWorld, resetStart, resetEnd));
        }
        lastCoinX = resetEnd;

        driverCrashed = false;
        runSaved = false;
        crashTimer = 0f;
        distanceMeters = 0;
        runCoins = 0;
        gameCamera.getCamera().zoom = 1f;
        Vector2 resetPos = car.getPosition();
        gameCamera.update(resetPos.x + 120f, resetPos.y + 100f);
    }

    @Override
    public void resize(int width, int height) {
        worldViewport.update(width, height, false);
        hudViewport.update(width, height, true);
        dashboardHudRenderer.resize(width, height);
    }

    @Override
    public void dispose() {
        if (disposed) {
            return;
        }
        disposed = true;
        particleManager.dispose();
        physics.dispose();
    }

    @Override
    public void hide() {
        dispose();
    }
}