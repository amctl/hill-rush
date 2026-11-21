package com.pihu.hillclimb.rendering;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.pihu.hillclimb.terrain.Obstacle;
import com.pihu.hillclimb.terrain.ObstacleManager;

/** Renders rock/boulder obstacles using ShapeRenderer. */
public final class ObstacleRenderer {
    private final ShapeRenderer shapeRenderer;
    private final OrthographicCamera camera;

    private static final Color ROCK_OUTLINE = new Color(0.20f, 0.22f, 0.25f, 1f);
    private static final Color ROCK_FILL = new Color(0.36f, 0.39f, 0.43f, 1f);
    private static final Color ROCK_HIGHLIGHT = new Color(0.52f, 0.56f, 0.60f, 1f);

    public ObstacleRenderer(ShapeRenderer shapeRenderer, OrthographicCamera camera) {
        this.shapeRenderer = shapeRenderer;
        this.camera = camera;
    }

    public void render(ObstacleManager manager) {
        shapeRenderer.setProjectionMatrix(camera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        for (Obstacle obs : manager.getObstacles()) {
            float x = obs.getX();
            float y = obs.getY();
            float r = obs.getRadius();

            // Outer dark border (7 segments gives a jagged rock look instead of a smooth
            // ball)
            shapeRenderer.setColor(ROCK_OUTLINE);
            shapeRenderer.circle(x, y, r, 7);

            // Inner rock body
            shapeRenderer.setColor(ROCK_FILL);
            shapeRenderer.circle(x, y, r * 0.84f, 7);

            // Top-left sun highlight
            shapeRenderer.setColor(ROCK_HIGHLIGHT);
            shapeRenderer.circle(x - r * 0.22f, y + r * 0.22f, r * 0.35f, 6);
        }

        shapeRenderer.end();
    }
}