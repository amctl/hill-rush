
package com.pihu.hillclimb;

import com.badlogic.gdx.graphics.OrthographicCamera;

public class GameCamera {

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

    public OrthographicCamera getCamera() {
        return camera;
    }
}
