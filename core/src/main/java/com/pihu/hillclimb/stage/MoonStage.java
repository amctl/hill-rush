package com.pihu.hillclimb.stage;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.pihu.hillclimb.rendering.BackgroundRenderer;
import com.pihu.hillclimb.rendering.MoonBackground;
import com.pihu.hillclimb.terrain.TerrainConfig;

public class MoonStage implements StageTheme {
    private static final TerrainPalette PALETTE = new TerrainPalette(
            new Color(0.03f, 0.04f, 0.10f, 1f),
            new Color(0.54f, 0.56f, 0.62f, 1f),
            new Color(0.24f, 0.25f, 0.30f, 1f),
            new Color(0.82f, 0.85f, 0.92f, 1f));

    @Override
    public String getId() {
        return "MOON";
    }

    @Override
    public String getName() {
        return "MOON CRATER";
    }

    @Override
    public String getDescription() {
        return "Low-G Moon | 4WD grip & huge air flips";
    }

    @Override
    public float getGravity() {
        return -3.1f;
    }

    @Override
    public float getTireFriction() {
        return 2.6f;
    }

    @Override
    public float getAirDamping() {
        return 0.01f;
    }

    @Override
    public float getAirTorque() {
        return 6.5f;
    }

    @Override
    public boolean isAllWheelDrive() {
        return true;
    }

    @Override
    public TerrainPalette getPalette() {
        return PALETTE;
    }

    @Override
    public TerrainConfig createTerrainConfig(long seed) {
        return new TerrainConfig(20, 500f, seed + 777L, 5, 76f, 240f, 44f, 0.0024f);
    }

    @Override
    public BackgroundRenderer createBackground(ShapeRenderer shapeRenderer, OrthographicCamera camera) {
        return new MoonBackground(shapeRenderer, camera);
    }
}