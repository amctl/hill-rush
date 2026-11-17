package com.pihu.hillclimb.car;

import com.badlogic.gdx.math.Vector2;
import com.pihu.hillclimb.terrain.TerrainWorld;

/** A simple car that drives along the terrain. */
public class Car {

    private static final float ACCELERATION = 220f;
    private static final float BRAKE = 400f;
    private static final float FRICTION = 100f;
    private static final float MAX_SPEED = 350f;
    private static final float WHEEL_RADIUS = 14f;

    private final Vector2 position = new Vector2();
    private float speed;
    private float angle;

    public Car(float startX, TerrainWorld terrainWorld) {
        if (terrainWorld == null || !Float.isFinite(startX)) {
            throw new IllegalArgumentException("A valid start position and terrain are required");
        }

        position.set(startX, 0f);
        followTerrain(terrainWorld);
    }

    public void update(float deltaTime, boolean accelerating, boolean braking, TerrainWorld terrainWorld) {
        if (!Float.isFinite(deltaTime) || deltaTime < 0f || terrainWorld == null) {
            throw new IllegalArgumentException("A valid delta time and terrain are required");
        }

        if (accelerating) {
            speed += ACCELERATION * deltaTime;
        } else if (braking) {
            speed -= BRAKE * deltaTime;
        } else if (speed > 0f) {
            speed = Math.max(0f, speed - FRICTION * deltaTime);
        } else if (speed < 0f) {
            speed = Math.min(0f, speed + FRICTION * deltaTime);
        }

        speed = Math.max(-MAX_SPEED * 0.5f, Math.min(MAX_SPEED, speed));
        position.x += speed * deltaTime;
        position.x = Math.max(terrainWorld.getStartX(), position.x);

        followTerrain(terrainWorld);
    }

    private void followTerrain(TerrainWorld terrainWorld) {
        position.y = terrainWorld.getHeightAt(position.x) + WHEEL_RADIUS;
        angle = terrainWorld.getAngleAt(position.x);
    }

    public Vector2 getPosition() {
        return new Vector2(position);
    }

    public float getAngle() {
        return angle;
    }

    public float getSpeed() {
        return speed;
    }
}
