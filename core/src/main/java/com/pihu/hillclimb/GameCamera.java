
// Adjusted camera vertical offset so car path and terrain stay safely above dashboard dials at all times
package com.pihu.hillclimb;

import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;

public class GameCamera {

    /** Camera vertical offset above the car, placing terrain in the lower third above the HUD dials. */
    public static final float VERTICAL_OFFSET = 70f;

    private final OrthographicCamera camera;

    public GameCamera(float viewportWidth, float viewportHeight) {

        camera = new OrthographicCamera();

        camera.setToOrtho(
                false,
                viewportWidth,
                viewportHeight);
    }

    public void update(float targetX, float targetY) {

        camera.position.set(targetX, targetY, 0);

        camera.update();
    }

    public void move(float deltaX, float deltaY) {

        camera.position.add(deltaX, deltaY, 0);

        camera.update();
    }

    public void follow(Vector2 targetPosition, float deltaTime) {

        // Keep the target towards the left side of the screen.
        float horizontalOffset = camera.viewportWidth * 0.15f;

        // Position camera above the car so the terrain sits lower on screen while staying above the HUD dials
        float verticalOffset = VERTICAL_OFFSET;

        float targetCameraX = targetPosition.x + horizontalOffset;
        float targetCameraY = targetPosition.y + verticalOffset;

        // Camera smoothing.
        float smoothing = 4f;

        float alpha = 1f - (float) Math.exp(-smoothing * deltaTime);

        camera.position.x = MathUtils.lerp(
                camera.position.x,
                targetCameraX,
                alpha);

        camera.position.y = MathUtils.lerp(
                camera.position.y,
                targetCameraY,
                alpha);

        camera.update();
    }

    public OrthographicCamera getCamera() {
        return camera;
    }
}
