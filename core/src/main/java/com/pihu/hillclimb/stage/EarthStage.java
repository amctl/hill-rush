package com.pihu.hillclimb.stage;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.pihu.hillclimb.rendering.BackgroundRenderer;
import com.pihu.hillclimb.rendering.EnvironmentRenderer;
import com.pihu.hillclimb.terrain.TerrainConfig;

public class EarthStage implements StageTheme {
    private static final TerrainPalette PALETTE = new TerrainPalette(
            new Color(0.42f, 0.72f, 0.94f, 1f),
            new Color(0.35f, 0.62f, 0.25f, 1f),
            new Color(0.35f, 0.22f, 0.12f, 1f),
            new Color(0.65f, 0.90f, 0.36f, 1f));

    @Override
    public String getId() {
        return "EARTH";
    }

    @Override
    public String getName() {
        return "EARTH HILLS";
    }

    @Override
    public String getDescription() {
        return "Gravity -9.8 | Green trails & rolling hills";
    }

    @Override
    public float getGravity() {
        return -9.8f;
    }

    @Override
    public float getTireFriction() {
        return 1.6f;
    }

    @Override
    public float getAirDamping() {
        return 0.04f;
    }

    @Override
    public TerrainPalette getPalette() {
        return PALETTE;
    }

    @Override
    public TerrainConfig createTerrainConfig(long seed) {
        return new TerrainConfig(20, 500f, seed, 5, 68f, 220f, 42f, 0.0022f);
    }

    @Override
    public float getAirTorque() {
        return 14f;
    }

    @Override
    public boolean isAllWheelDrive() {
        return false;
    }

    @Override
    public BackgroundRenderer createBackground(ShapeRenderer shapeRenderer, OrthographicCamera camera) {
        return new EnvironmentRenderer(shapeRenderer, camera);
    }
}