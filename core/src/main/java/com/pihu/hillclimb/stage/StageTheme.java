package com.pihu.hillclimb.stage;

import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.pihu.hillclimb.rendering.BackgroundRenderer;
import com.pihu.hillclimb.terrain.TerrainConfig;

public interface StageTheme {
    String getId();

    String getName();

    String getDescription();

    float getGravity();

    float getTireFriction();

    float getAirDamping();

    float getAirTorque();

    boolean isAllWheelDrive();

    TerrainPalette getPalette();

    TerrainConfig createTerrainConfig(long seed);

    BackgroundRenderer createBackground(ShapeRenderer shapeRenderer, OrthographicCamera camera);
}