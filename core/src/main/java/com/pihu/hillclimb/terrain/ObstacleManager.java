package com.pihu.hillclimb.terrain;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.BodyDef;
import com.badlogic.gdx.physics.box2d.CircleShape;
import com.badlogic.gdx.physics.box2d.FixtureDef;
import com.badlogic.gdx.physics.box2d.World;
import com.badlogic.gdx.utils.Array;
import com.pihu.hillclimb.car.TuningSetup;
import com.pihu.hillclimb.physics.GamePhysics;

/** Spawns, manages, and cleans up physical rock obstacles along the terrain. */
public final class ObstacleManager {
    private final Array<Obstacle> obstacles = new Array<>();
    private final World world;
    private float nextSpawnX;
    private final TuningSetup tuningSetup;

    public ObstacleManager(World world, float startX) {
        this(world, startX, TuningSetup.BALANCED);
    }

    public ObstacleManager(World world, float startX, TuningSetup tuningSetup) {
        this.world = world;
        this.tuningSetup = tuningSetup == null ? TuningSetup.BALANCED : tuningSetup;
        // Give the player a 650px safe runway at the start
        this.nextSpawnX = startX + 1100f;
    }

    public void update(TerrainWorld terrain, float targetEndX, float cullBeforeX) {
        // 1. Spawn new rocks ahead of the camera
        while (nextSpawnX < targetEndX) {
            float radius = MathUtils.random(
                    tuningSetup.minRockRadiusPixels,
                    tuningSetup.maxRockRadiusPixels);
            float groundY = terrain.getHeightAt(nextSpawnX);
            // Center the rock at ground level
            float rockY = groundY;

            Body body = createRockBody(nextSpawnX, rockY, radius);
            obstacles.add(new Obstacle(nextSpawnX, rockY, radius, body));

            // Spacing tightens slightly as player drives further (harder later!)
            float difficultyFactor = Math.max(0.65f, 1.0f - (nextSpawnX / 40000f));
            nextSpawnX += MathUtils.random(880f, 1620f) * difficultyFactor;
        }

        // 2. Destroy old rocks far behind the camera to free Box2D bodies
        for (int i = obstacles.size - 1; i >= 0; i--) {
            Obstacle obs = obstacles.get(i);
            if (obs.getX() + obs.getRadius() < cullBeforeX) {
                obs.dispose(world);
                obstacles.removeIndex(i);
            }
        }
    }

    private Body createRockBody(float pixelX, float pixelY, float pixelRadius) {
        float scale = GamePhysics.PIXELS_PER_METER;

        BodyDef def = new BodyDef();
        def.type = BodyDef.BodyType.StaticBody;
        def.position.set(pixelX / scale, pixelY / scale);
        Body body = world.createBody(def);

        CircleShape shape = new CircleShape();
        shape.setRadius(pixelRadius / scale);

        FixtureDef fixture = new FixtureDef();
        fixture.shape = shape;
        fixture.friction = 1.75f; // Grippy enough to climb slowly, rough enough to jolt
        fixture.restitution = 0.10f; // Slight bounce when hit at high speed
        body.createFixture(fixture);
        shape.dispose();

        return body;
    }

    public Array<Obstacle> getObstacles() {
        return obstacles;
    }

    public void reset(float startX) {
        for (Obstacle obs : obstacles) {
            obs.dispose(world);
        }
        obstacles.clear();
        nextSpawnX = startX + 1100f;
    }
}
