package com.pihu.hillclimb.terrain;

import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.World;

/** A static physical rock/boulder obstacle embedded in the terrain. */
public final class Obstacle {
    private final float x; // Center X in pixels
    private final float y; // Center Y in pixels
    private final float radius; // Radius in pixels
    private final Body body; // Box2D static collider

    public Obstacle(float x, float y, float radius, Body body) {
        this.x = x;
        this.y = y;
        this.radius = radius;
        this.body = body;
    }

    public float getX() {
        return x;
    }

    public float getY() {
        return y;
    }

    public float getRadius() {
        return radius;
    }

    public void dispose(World world) {
        if (body != null && world != null) {
            world.destroyBody(body);
        }
    }
}