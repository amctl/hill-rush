package com.pihu.hillclimb.rendering;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;
import com.pihu.hillclimb.car.Car;

/** Draws the car using simple shapes. */
public class CarRenderer {

    private final ShapeRenderer shapeRenderer;
    private final OrthographicCamera camera;

    public CarRenderer(ShapeRenderer shapeRenderer, OrthographicCamera camera) {
        if (shapeRenderer == null || camera == null) {
            throw new IllegalArgumentException("ShapeRenderer and camera are required");
        }

        this.shapeRenderer = shapeRenderer;
        this.camera = camera;
    }

    public void render(Car car) {
        Vector2 position = car.getPosition();
        Vector2 frontWheel = car.getFrontWheelPosition();
        Vector2 rearWheel = car.getRearWheelPosition();
        float bodyWidth = 64f;
        float bodyHeight = 24f;
        float wheelRadius = 14f;

        shapeRenderer.setProjectionMatrix(camera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        shapeRenderer.setColor(Color.DARK_GRAY);
        shapeRenderer.circle(frontWheel.x, frontWheel.y, wheelRadius);
        shapeRenderer.circle(rearWheel.x, rearWheel.y, wheelRadius);

        shapeRenderer.setColor(Color.RED);
        shapeRenderer.rect(
                position.x - bodyWidth / 2f,
                position.y - bodyHeight / 2f,
                bodyWidth / 2f,
                bodyHeight / 2f,
                bodyWidth,
                bodyHeight,
                1f,
                1f,
                car.getAngle());

        shapeRenderer.end();
    }
}
