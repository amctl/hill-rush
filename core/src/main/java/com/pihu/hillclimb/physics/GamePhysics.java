package com.pihu.hillclimb.physics;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.BodyDef;
import com.badlogic.gdx.physics.box2d.Box2D;
import com.badlogic.gdx.physics.box2d.ChainShape;
import com.badlogic.gdx.physics.box2d.FixtureDef;
import com.badlogic.gdx.physics.box2d.World;
import com.pihu.hillclimb.terrain.TerrainWorld;

/**
 * Box2D simulation and the static collision surface for the generated track.
 */
public final class GamePhysics {
    public static final float PIXELS_PER_METER = 30f;
    private static final float TIME_STEP = 1f / 60f;

    private final World world;
    private Body terrainBody;
    private float timeRemainder;

    public GamePhysics() {
        Box2D.init();
        world = new World(new Vector2(0f, -9.8f), true);
        world.setContinuousPhysics(true);
    }

    public GamePhysics(float gravity) {
        Box2D.init();
        world = new World(new Vector2(0f, gravity), true);
        world.setContinuousPhysics(true);
    }

    public World getWorld() {
        return world;
    }

    /** Recreates the track fixture after TerrainWorld appends or adjusts points. */
    public void syncTerrain(TerrainWorld terrain) {
        if (terrain == null || terrain.getPointCount() < 2) {
            throw new IllegalArgumentException("Terrain must have at least two points");
        }
        if (world.isLocked()) {
            throw new IllegalStateException("Cannot replace terrain while Box2D is stepping");
        }

        if (terrainBody != null) {
            world.destroyBody(terrainBody);
        }

        int count = terrain.getPointCount();
        float[] vertices = new float[count * 2];
        // ChainShape collides on its right-hand side. Reverse the rising-X
        // terrain order so the front face points up, toward the vehicle.
        for (int i = 0; i < count; i++) {
            int pointIndex = count - 1 - i;
            vertices[i * 2] = terrain.getPointX(pointIndex) / PIXELS_PER_METER;
            vertices[i * 2 + 1] = terrain.getPointY(pointIndex) / PIXELS_PER_METER;
        }

        BodyDef bodyDef = new BodyDef();
        bodyDef.type = BodyDef.BodyType.StaticBody;
        terrainBody = world.createBody(bodyDef);

        ChainShape track = new ChainShape();
        track.createChain(vertices);
        FixtureDef fixtureDef = new FixtureDef();
        fixtureDef.shape = track;
        fixtureDef.friction = 0.9f;
        fixtureDef.restitution = 0f;
        terrainBody.createFixture(fixtureDef);
        track.dispose();
    }

    public void step(float deltaTime) {
        if (!Float.isFinite(deltaTime) || deltaTime < 0f) {
            throw new IllegalArgumentException("Delta time must be finite and non-negative");
        }

        timeRemainder += Math.min(deltaTime, 0.1f);
        while (timeRemainder >= TIME_STEP) {
            world.step(TIME_STEP, 8, 3);
            timeRemainder -= TIME_STEP;
        }
    }

    public void dispose() {
        world.dispose();
    }
}