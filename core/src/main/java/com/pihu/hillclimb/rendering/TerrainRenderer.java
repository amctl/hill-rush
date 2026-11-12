
package com.pihu.hillclimb.rendering;

import com.pihu.hillclimb.terrain.TerrainWorld;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;

public class TerrainRenderer {

    private final TerrainWorld world;
    private final ShapeRenderer shapeRenderer;
    private final OrthographicCamera camera;

    public TerrainRenderer(
            TerrainWorld world,
            ShapeRenderer shapeRenderer,
            OrthographicCamera camera) {

        if (world == null || shapeRenderer == null || camera == null) {
            throw new IllegalArgumentException(
                    "World, ShapeRenderer and camera are required");
        }

        this.world = world;
        this.shapeRenderer = shapeRenderer;
        this.camera = camera;
    }

    public void render() {
        shapeRenderer.setProjectionMatrix(camera.combined);
        // Draw the filled ground
        shapeRenderer.setProjectionMatrix(camera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(Color.BROWN);

        for (int i = 0; i < world.getPointCount() - 1; i++) {

            Vector2 current = world.getPoint(i);
            Vector2 next = world.getPoint(i + 1);

            shapeRenderer.triangle(
                    current.x, current.y,
                    next.x, next.y,
                    next.x, 0);

            shapeRenderer.triangle(
                    current.x, current.y,
                    next.x, 0,
                    current.x, 0);
        }

        shapeRenderer.end();

        // Draw the green terrain outline
        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        shapeRenderer.setColor(Color.GREEN);

        for (int i = 0; i < world.getPointCount() - 1; i++) {

            Vector2 current = world.getPoint(i);
            Vector2 next = world.getPoint(i + 1);

            shapeRenderer.line(
                    current.x, current.y,
                    next.x, next.y);
        }

        shapeRenderer.end();
    }

    public void renderDebugPoints() {

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setProjectionMatrix(camera.combined);
        shapeRenderer.setColor(Color.YELLOW);

        for (int i = 0; i < world.getPointCount(); i++) {

            Vector2 point = world.getPoint(i);

            shapeRenderer.circle(
                    point.x,
                    point.y,
                    3f);
        }

        shapeRenderer.end();
    }

    public void renderChunkBoundaries(float... boundaryXs) {
        shapeRenderer.setProjectionMatrix(camera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        // Draw a large marker at each boundary
        for (int i = 0; i < boundaryXs.length; i++) {

            if (i == 0) {
                shapeRenderer.setColor(Color.CYAN);
            } else {
                shapeRenderer.setColor(Color.RED);
            }

            float x = boundaryXs[i];

            // Large visible circle at the top
            shapeRenderer.circle(
                    x,
                    com.badlogic.gdx.Gdx.graphics.getHeight() - 30,
                    12f);
        }

        shapeRenderer.end();

        // Draw vertical boundary lines
        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);

        for (int i = 0; i < boundaryXs.length; i++) {

            shapeRenderer.setColor(
                    i == 0 ? Color.CYAN : Color.RED);

            float x = boundaryXs[i];

            shapeRenderer.line(
                    x, 0,
                    x, com.badlogic.gdx.Gdx.graphics.getHeight());
        }

        shapeRenderer.end();
    }

}
