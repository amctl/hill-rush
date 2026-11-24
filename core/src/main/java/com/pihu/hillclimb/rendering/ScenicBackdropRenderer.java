// Teman starting here: Reusable scenic backdrop renderer with dark letterbox clearing and sky viewport containment
package com.pihu.hillclimb.rendering;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.pihu.hillclimb.GameConfig;
import com.pihu.hillclimb.car.Car;
import com.pihu.hillclimb.physics.GamePhysics;
import com.pihu.hillclimb.terrain.Terrain;
import com.pihu.hillclimb.terrain.TerrainChunk;
import com.pihu.hillclimb.terrain.TerrainChunkGenerator;
import com.pihu.hillclimb.terrain.TerrainConfig;
import com.pihu.hillclimb.terrain.TerrainWorld;

public class ScenicBackdropRenderer {

    private final ShapeRenderer shapeRenderer;
    private final OrthographicCamera sceneCamera;
    private final GamePhysics physics;
    private final Car car;
    private final EnvironmentRenderer environmentRenderer;
    private final TerrainRenderer terrainRenderer;
    private final CarRenderer carRenderer;

    public ScenicBackdropRenderer(ShapeRenderer shapeRenderer) {
        this.shapeRenderer = shapeRenderer;
        this.sceneCamera = new OrthographicCamera(GameConfig.VIRTUAL_WIDTH, GameConfig.VIRTUAL_HEIGHT);

        TerrainConfig config = new TerrainConfig(20, 500f, 12345L, 5, 68f, 220f, 42f, 0.0022f);
        TerrainChunkGenerator chunkGen = new TerrainChunkGenerator(config);
        TerrainChunk chunk0 = chunkGen.generateFirstChunk(150f);
        TerrainChunk chunk1 = chunkGen.generateNextChunk(chunk0);
        TerrainChunk chunk2 = chunkGen.generateNextChunk(chunk1);

        Vector2 first = chunk0.getControlPoint(0);
        Vector2 second = chunk0.getControlPoint(1);
        Vector2 prevNeighbour0 = new Vector2(first.x - (second.x - first.x), first.y - (second.y - first.y));

        Vector2 last = chunk2.getEndPoint();
        Vector2 beforeLast = chunk2.getControlPoint(chunk2.getControlPointCount() - 2);
        Vector2 nextNeighbour2 = new Vector2(last.x + (last.x - beforeLast.x), last.y + (last.y - beforeLast.y));

        Terrain t0 = new Terrain(chunk0, prevNeighbour0, chunk1.getControlPoint(1), config);
        Terrain t1 = new Terrain(chunk1, chunk0.getControlPoint(chunk0.getControlPointCount() - 2), chunk2.getControlPoint(1), config);
        Terrain t2 = new Terrain(chunk2, chunk1.getControlPoint(chunk1.getControlPointCount() - 2), nextNeighbour2, config);

        Array<Terrain> terrains = new Array<>();
        terrains.add(t0);
        terrains.add(t1);
        terrains.add(t2);

        TerrainWorld world = new TerrainWorld(terrains, config);
        this.physics = new GamePhysics();
        this.physics.syncTerrain(world);

        this.car = new Car(130f, world, physics.getWorld());
        sceneCamera.position.set(car.getPosition().x + 100f, car.getPosition().y + 110f, 0);
        sceneCamera.update();

        this.environmentRenderer = new EnvironmentRenderer(shapeRenderer, sceneCamera);
        this.terrainRenderer = new TerrainRenderer(world, shapeRenderer, sceneCamera);
        this.carRenderer = new CarRenderer(shapeRenderer, sceneCamera);
    }

    /**
     * Renders the peaceful hills and vehicle without any HUD, overlaid with a translucent veil.
     */
    public void render(Viewport viewport) {
        // 1. Clear full window with dark UI background so letterbox margins on 16:10 never show blue bars
        ScreenUtils.clear(GameConfig.COLOR_BG_DARK.r, GameConfig.COLOR_BG_DARK.g, GameConfig.COLOR_BG_DARK.b, 1.0f);

        if (viewport != null) {
            viewport.apply();
        }

        // 2. Draw scenic sky color contained within the viewport
        shapeRenderer.setProjectionMatrix(viewport.getCamera().combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(0.42f, 0.72f, 0.94f, 1.0f);
        shapeRenderer.rect(0, 0, GameConfig.VIRTUAL_WIDTH, GameConfig.VIRTUAL_HEIGHT);
        shapeRenderer.end();

        // 3. Render scenic world layers (environment, terrain, vehicle)
        environmentRenderer.render();
        terrainRenderer.render();
        carRenderer.render(car);

        // 4. Render dark translucent veil over the scenic backdrop
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapeRenderer.setProjectionMatrix(viewport.getCamera().combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(GameConfig.COLOR_BG_DARK.r, GameConfig.COLOR_BG_DARK.g, GameConfig.COLOR_BG_DARK.b, 0.75f);
        shapeRenderer.rect(0, 0, GameConfig.VIRTUAL_WIDTH, GameConfig.VIRTUAL_HEIGHT);
        shapeRenderer.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);
    }

    public void dispose() {
        if (physics != null) {
            physics.dispose();
        }
    }
}
