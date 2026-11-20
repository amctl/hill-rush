package com.pihu.hillclimb.car;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.BodyDef;
import com.badlogic.gdx.physics.box2d.CircleShape;
import com.badlogic.gdx.physics.box2d.FixtureDef;
import com.badlogic.gdx.physics.box2d.PolygonShape;
import com.badlogic.gdx.physics.box2d.World;
import com.badlogic.gdx.physics.box2d.joints.WheelJoint;
import com.badlogic.gdx.physics.box2d.joints.WheelJointDef;
import com.pihu.hillclimb.physics.GamePhysics;
import com.pihu.hillclimb.terrain.TerrainWorld;

/** A Box2D chassis with two spring-mounted wheels and rear-wheel drive. */
public final class Car {
    private static final float WHEEL_RADIUS = 0.44f;
    private static final float WHEEL_OFFSET_X = 0.72f;
    private static final float CHASSIS_HALF_WIDTH = 1.05f;
    private static final float MOTOR_TORQUE = 18f;
    // Box2D defines positive wheel rotation opposite the ground's forward
    // rolling direction for this body ordering.
    private static final float FORWARD_MOTOR_SPEED = -24f;
    private static final float REVERSE_MOTOR_SPEED = 14f;

    private final Body chassis;
    private final Body frontWheel;
    private final Body rearWheel;
    private final WheelJoint frontSuspension;
    private final WheelJoint rearSuspension;

    public Car(float startX, TerrainWorld terrain, World world) {
        if (!Float.isFinite(startX) || terrain == null || world == null) {
            throw new IllegalArgumentException("Start position, terrain, and Box2D world are required");
        }

        float scale = GamePhysics.PIXELS_PER_METER;
        float startXInMeters = startX / scale;
        float groundY = terrain.getHeightAt(startX) / scale;
        float wheelY = groundY + WHEEL_RADIUS;
        float chassisY = groundY + 1.14f;

        BodyDef chassisDef = new BodyDef();
        chassisDef.type = BodyDef.BodyType.DynamicBody;
        chassisDef.position.set(startXInMeters, chassisY);
        chassisDef.angularDamping = 0.35f;
        chassisDef.linearDamping = 0.04f;
        chassisDef.bullet = true;
        chassis = world.createBody(chassisDef);

        PolygonShape chassisShape = new PolygonShape();
        chassisShape.setAsBox(CHASSIS_HALF_WIDTH, 0.34f);
        FixtureDef chassisFixture = new FixtureDef();
        chassisFixture.shape = chassisShape;
        chassisFixture.density = 1.2f;
        chassisFixture.friction = 0.35f;
        chassis.createFixture(chassisFixture);
        chassisShape.dispose();

        rearWheel = createWheel(world, startXInMeters - WHEEL_OFFSET_X, wheelY);
        frontWheel = createWheel(world, startXInMeters + WHEEL_OFFSET_X, wheelY);
        rearSuspension = attachWheel(world, rearWheel);
        frontSuspension = attachWheel(world, frontWheel);
    }

    private Body createWheel(World world, float x, float y) {
        BodyDef wheelDef = new BodyDef();
        wheelDef.type = BodyDef.BodyType.DynamicBody;
        wheelDef.position.set(x, y);
        wheelDef.angularDamping = 0.08f;
        Body wheel = world.createBody(wheelDef);

        CircleShape shape = new CircleShape();
        shape.setRadius(WHEEL_RADIUS);
        FixtureDef fixture = new FixtureDef();
        fixture.shape = shape;
        fixture.density = 1.5f;
        fixture.friction = 1.6f;
        fixture.restitution = 0f;
        wheel.createFixture(fixture);
        shape.dispose();
        return wheel;
    }

    private WheelJoint attachWheel(World world, Body wheel) {
        WheelJointDef jointDef = new WheelJointDef();
        // Anchor at the wheel axle. This keeps the wheel centered on its
        // suspension instead of attaching the joint to the tire's rim.
        jointDef.initialize(chassis, wheel, wheel.getPosition(), new Vector2(0f, -1f));
        jointDef.frequencyHz = 3.5f;
        jointDef.dampingRatio = 0.72f;
        jointDef.enableMotor = false;
        jointDef.maxMotorTorque = MOTOR_TORQUE;
        return (WheelJoint) world.createJoint(jointDef);
    }

    /** Right accelerates; left applies reverse/braking torque. */
    public void update(boolean accelerating, boolean braking) {
        boolean powered = accelerating || braking;
        rearSuspension.enableMotor(powered);
        rearSuspension.setMaxMotorTorque(MOTOR_TORQUE);
        rearSuspension.setMotorSpeed(accelerating ? FORWARD_MOTOR_SPEED : REVERSE_MOTOR_SPEED);
        frontSuspension.enableMotor(false);
    }

    public Vector2 getPosition() {
        Vector2 position = new Vector2();
        getPosition(position);
        return position;
    }

    public void getPosition(Vector2 out) {
        out.set(chassis.getPosition()).scl(GamePhysics.PIXELS_PER_METER);
    }

    public Vector2 getFrontWheelPosition() {
        Vector2 position = new Vector2();
        getFrontWheelPosition(position);
        return position;
    }

    public void getFrontWheelPosition(Vector2 out) {
        out.set(frontWheel.getPosition()).scl(GamePhysics.PIXELS_PER_METER);
    }

    public Vector2 getRearWheelPosition() {
        Vector2 position = new Vector2();
        getRearWheelPosition(position);
        return position;
    }

    public void getRearWheelPosition(Vector2 out) {
        out.set(rearWheel.getPosition()).scl(GamePhysics.PIXELS_PER_METER);
    }

    public float getFrontWheelAngle() {
        return (float) Math.toDegrees(frontWheel.getAngle());
    }

    public float getRearWheelAngle() {
        return (float) Math.toDegrees(rearWheel.getAngle());
    }

    /** Angle in degrees, matching ShapeRenderer's rotation argument. */
    public float getAngle() {
        return (float) Math.toDegrees(chassis.getAngle());
    }

    public float getSpeed() {
        return chassis.getLinearVelocity().x * GamePhysics.PIXELS_PER_METER;
    }
}
