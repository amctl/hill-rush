
package com.pihu.hillclimb;

import com.pihu.hillclimb.terrain.Terrain;
import com.pihu.hillclimb.rendering.TerrainRenderer;
import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.ScreenUtils;

public class HillClimbGame extends ApplicationAdapter {

    private Terrain terrain;
    private TerrainRenderer terrainRenderer;
    private SpriteBatch batch;
    private Texture image;
    private ShapeRenderer shapeRenderer;

    @Override
    public void create() {

        batch = new SpriteBatch();
        image = new Texture("libgdx.png");
        shapeRenderer = new ShapeRenderer();

        // Initialize terrain
        terrain = new Terrain();
        Gdx.app.log("Terrain", "Original points: " + terrain.getPointCount());
        Gdx.app.log("Terrain", "Smooth points: " + terrain.getSmoothPointCount());

        Gdx.app.log("Terrain", "Height at 250: " + terrain.getTerrainHeight(250));
        Gdx.app.log("Terrain", "Slope at 250: " + terrain.getTerrainSlope(250));
        Gdx.app.log("Terrain", "Angle at 250: " + terrain.getTerrainAngle(250));
        // Initialize terrain renderer
        terrainRenderer = new TerrainRenderer(terrain, shapeRenderer);

        // Test terrain height calculations
        Gdx.app.log("Terrain", "Height at 150: " + terrain.getTerrainHeight(150));
        Gdx.app.log("Terrain", "Height at 250: " + terrain.getTerrainHeight(250));
        Gdx.app.log("Terrain", "Height at 350: " + terrain.getTerrainHeight(350));
        Gdx.app.log("Terrain", "Height at 450: " + terrain.getTerrainHeight(450));
        Gdx.app.log("Terrain",
                "Original points: " + terrain.getPointCount());

        Gdx.app.log("Terrain",
                "Smooth points: " + terrain.getSmoothPointCount());
    }

    @Override
    public void render() {

        ScreenUtils.clear(0.15f, 0.15f, 0.2f, 1f);

        // Draw terrain
        terrainRenderer.render();
    }

    @Override
    public void dispose() {

        batch.dispose();
        image.dispose();
        shapeRenderer.dispose();
    }
}
