package com.pihu.hillclimb.car;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.BodyDef;
import com.badlogic.gdx.physics.box2d.CircleShape;
import com.badlogic.gdx.physics.box2d.Contact;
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
    private static final float REAR_MOTOR_TORQUE = 18f;
    private static final float FRONT_MOTOR_TORQUE = 5f;
    // Box2D defines positive wheel rotation opposite the ground's forward
    // rolling direction for this body ordering.
    private static final float FORWARD_MOTOR_SPEED = -24f;
    private static final float REVERSE_MOTOR_SPEED = 14f;
    private static final float AIR_PITCH_TORQUE = 14f;

    private float currentRpmRatio = 0.12f; // Idle RPM at 12%
    private final Body chassis;
    private final Body frontWheel;
    private final Body rearWheel;
    private final WheelJoint frontSuspension;
    private final WheelJoint rearSuspension;
    private final World world;

    public Car(float startX, TerrainWorld terrain, World world) {
        if (!Float.isFinite(startX) || terrain == null || world == null) {
            throw new IllegalArgumentException("Start position, terrain, and Box2D world are required");
        }
        this.world = world;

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
        chassisFixture.density = 1.9f;
        chassisFixture.friction = 0.35f;
        chassis.createFixture(chassisFixture);
        chassisShape.dispose();

        rearWheel = createWheel(world, startXInMeters - WHEEL_OFFSET_X, wheelY);
        frontWheel = createWheel(world, startXInMeters + WHEEL_OFFSET_X, wheelY);
        rearSuspension = attachWheel(world, rearWheel, REAR_MOTOR_TORQUE);
        frontSuspension = attachWheel(world, frontWheel, FRONT_MOTOR_TORQUE);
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
        fixture.density = 1.6f;
        fixture.friction = 1.8f;
        fixture.restitution = 0.5f;
        wheel.createFixture(fixture);
        shape.dispose();
        return wheel;
    }

    private WheelJoint attachWheel(World world, Body wheel, float motorTorque) {
        WheelJointDef jointDef = new WheelJointDef();
        jointDef.initialize(chassis, wheel, wheel.getPosition(), new Vector2(0f, -1f));
        jointDef.frequencyHz = 3.5f;
        jointDef.dampingRatio = 0.72f;
        jointDef.enableMotor = false;
        jointDef.maxMotorTorque = motorTorque;
        return (WheelJoint) world.createJoint(jointDef);
    }

    public void update(boolean accelerating, boolean braking) {
        boolean powered = accelerating || braking;
        rearSuspension.enableMotor(powered);
        rearSuspension.setMaxMotorTorque(REAR_MOTOR_TORQUE);
        rearSuspension.setMotorSpeed(accelerating ? FORWARD_MOTOR_SPEED : REVERSE_MOTOR_SPEED);
        frontSuspension.enableMotor(powered);
        frontSuspension.setMaxMotorTorque(FRONT_MOTOR_TORQUE);
        frontSuspension.setMotorSpeed(accelerating ? FORWARD_MOTOR_SPEED : REVERSE_MOTOR_SPEED);

        // Mid-air pitch control when both wheels leave the ground
        if (!isAnyWheelGrounded()) {
            if (accelerating) {
                chassis.applyTorque(AIR_PITCH_TORQUE, true); // Pitch nose up (backflip)
            } else if (braking) {
                chassis.applyTorque(-AIR_PITCH_TORQUE, true); // Pitch nose down (frontflip)
            }
        }

        updateRpm(accelerating, braking);
    }

    public boolean isAnyWheelGrounded() {
        return isWheelGrounded(rearWheel) || isWheelGrounded(frontWheel);
    }

    public boolean isRearWheelGrounded() {
        return isWheelGrounded(rearWheel);
    }

    private boolean isWheelGrounded(Body targetWheel) {
        for (Contact contact : world.getContactList()) {
            if (contact.isTouching()
                    && (contact.getFixtureA().getBody() == targetWheel
                            || contact.getFixtureB().getBody() == targetWheel)) {
                Body other = contact.getFixtureA().getBody() == targetWheel
                        ? contact.getFixtureB().getBody()
                        : contact.getFixtureA().getBody();
                if (other != chassis) {
                    return true;
                }
            }
        }
        return false;
    }

    public boolean isFlippedAndCrashed() {
        float angle = getAngle() % 360f;
        if (angle > 180f) {
            angle -= 360f;
        }
        if (angle < -180f) {
            angle += 360f;
        }

        if (Math.abs(angle) < 105f) {
            return false;
        }

        for (Contact contact : world.getContactList()) {
            if (contact.isTouching()
                    && (contact.getFixtureA().getBody() == chassis
                            || contact.getFixtureB().getBody() == chassis)) {
                Body other = contact.getFixtureA().getBody() == chassis
                        ? contact.getFixtureB().getBody()
                        : contact.getFixtureA().getBody();
                if (other != rearWheel && other != frontWheel) {
                    return true;
                }
            }
        }
        return false;
    }

    public void reset(float startX, TerrainWorld terrain) {
        if (!Float.isFinite(startX) || terrain == null) {
            throw new IllegalArgumentException("Valid startX and terrain are required");
        }
        float scale = GamePhysics.PIXELS_PER_METER;
        float startXInMeters = startX / scale;
        float groundY = terrain.getHeightAt(startX) / scale;

        chassis.setTransform(startXInMeters, groundY + 1.14f, 0f);
        chassis.setLinearVelocity(0f, 0f);
        chassis.setAngularVelocity(0f);
        chassis.setAwake(true);

        rearWheel.setTransform(startXInMeters - WHEEL_OFFSET_X, groundY + WHEEL_RADIUS, 0f);
        rearWheel.setLinearVelocity(0f, 0f);
        rearWheel.setAngularVelocity(0f);
        rearWheel.setAwake(true);

        frontWheel.setTransform(startXInMeters + WHEEL_OFFSET_X, groundY + WHEEL_RADIUS, 0f);
        frontWheel.setLinearVelocity(0f, 0f);
        frontWheel.setAngularVelocity(0f);
        frontWheel.setAwake(true);

        currentRpmRatio = 0.12f;
    }

    private void updateRpm(boolean accelerating, boolean braking) {
        float wheelAngularSpeed = Math.abs(rearWheel.getAngularVelocity());
        float maxWheelSpeed = Math.abs(FORWARD_MOTOR_SPEED);
        float wheelRatio = Math.min(1f, wheelAngularSpeed / maxWheelSpeed);
        float targetRpm = 0.12f;
        if (accelerating) {
            targetRpm = Math.max(0.35f, wheelRatio);
        } else if (braking) {
            targetRpm = Math.max(0.25f, wheelRatio * 0.7f);
        } else {
            targetRpm = Math.max(0.12f, wheelRatio * 0.85f);
        }
        currentRpmRatio += (targetRpm - currentRpmRatio) * 0.15f;
    }

    public float getRpmRatio() {
        return currentRpmRatio;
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

    public float getWheelRadiusPixels() {
        return WHEEL_RADIUS * GamePhysics.PIXELS_PER_METER;
    }
}