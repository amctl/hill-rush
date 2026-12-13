package com.pihu.hillclimb.car;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.BodyDef;
import com.badlogic.gdx.physics.box2d.CircleShape;
import com.badlogic.gdx.physics.box2d.Contact;
import com.badlogic.gdx.physics.box2d.Fixture;
import com.badlogic.gdx.physics.box2d.FixtureDef;
import com.badlogic.gdx.physics.box2d.PolygonShape;
import com.badlogic.gdx.physics.box2d.World;
import com.badlogic.gdx.physics.box2d.joints.WheelJoint;
import com.badlogic.gdx.physics.box2d.joints.WheelJointDef;
import com.pihu.hillclimb.physics.GamePhysics;
import com.pihu.hillclimb.terrain.TerrainWorld;

/**
 * A Box2D vehicle chassis with cabin roof collider, driver head sensor,
 * and two spring-mounted wheels driven according to VehicleCustomization.
 */
public final class Car {
    private static final String HEAD_SENSOR_TAG = "driver_head";

    private float currentRpmRatio = 0.12f;
    private final VehicleCustomization customization;
    private final VehicleType vehicleType;
    private final Body chassis;
    private final Body frontWheel;
    private final Body rearWheel;
    private final WheelJoint frontSuspension;
    private final WheelJoint rearSuspension;
    private final Fixture headSensorFixture;
    private final World world;
    private final Vector2 tmpLocal = new Vector2();

    public Car(float startX, TerrainWorld terrain, World world) {
        this(startX, terrain, world, new VehicleCustomization(VehicleType.TRAIL_JEEP));
    }

    public Car(float startX, TerrainWorld terrain, World world, VehicleCustomization customization) {
        if (!Float.isFinite(startX) || terrain == null || world == null) {
            throw new IllegalArgumentException("Start position, terrain, and Box2D world are required");
        }
        this.world = world;
        this.customization = customization == null
                ? new VehicleCustomization(VehicleType.TRAIL_JEEP)
                : customization.copy();
        this.vehicleType = this.customization.getVehicleType();

        float scale = GamePhysics.PIXELS_PER_METER;
        float startXInMeters = startX / scale;
        float groundY = terrain.getHeightAt(startX) / scale;
        float wheelY = groundY + vehicleType.wheelRadiusMeters;
        float chassisY = wheelY + vehicleType.chassisHeightAboveAxleMeters;

        BodyDef chassisDef = new BodyDef();
        chassisDef.type = BodyDef.BodyType.DynamicBody;
        chassisDef.position.set(startXInMeters, chassisY);
        chassisDef.angularDamping = 0.35f;
        chassisDef.linearDamping = 0.04f;
        chassisDef.bullet = true;
        chassis = world.createBody(chassisDef);

        // 1. Lower main chassis body
        PolygonShape chassisShape = new PolygonShape();
        chassisShape.setAsBox(vehicleType.chassisHalfWidthMeters, vehicleType.chassisHalfHeightMeters);
        FixtureDef chassisFixture = new FixtureDef();
        chassisFixture.shape = chassisShape;
        chassisFixture.density = vehicleType.chassisDensity;
        chassisFixture.friction = 0.35f;
        chassis.createFixture(chassisFixture);
        chassisShape.dispose();

        // 2. Cabin / rollcage roof collider so inverted vehicles don't clip into terrain
        PolygonShape cabinShape = new PolygonShape();
        tmpLocal.set(vehicleType.cabinOffsetXMeters, vehicleType.cabinOffsetYMeters);
        cabinShape.setAsBox(
                vehicleType.cabinHalfWidthMeters,
                vehicleType.cabinHalfHeightMeters,
                tmpLocal,
                0f);
        FixtureDef cabinFixture = new FixtureDef();
        cabinFixture.shape = cabinShape;
        cabinFixture.density = 0.30f;
        cabinFixture.friction = 0.45f;
        chassis.createFixture(cabinFixture);
        cabinShape.dispose();

        // 3. Driver head impact sensor positioned at the helmet
        CircleShape headShape = new CircleShape();
        headShape.setRadius(vehicleType.driverHeadRadiusMeters);
        headShape.setPosition(new Vector2(
                vehicleType.driverHeadOffsetXMeters,
                vehicleType.driverHeadOffsetYMeters));
        FixtureDef headFixtureDef = new FixtureDef();
        headFixtureDef.shape = headShape;
        headFixtureDef.isSensor = true;
        headFixtureDef.density = 0f;
        headSensorFixture = chassis.createFixture(headFixtureDef);
        headSensorFixture.setUserData(HEAD_SENSOR_TAG);
        headShape.dispose();

        rearWheel = createWheel(world, startXInMeters - vehicleType.wheelOffsetXMeters, wheelY);
        frontWheel = createWheel(world, startXInMeters + vehicleType.wheelOffsetXMeters, wheelY);
        rearSuspension = attachWheel(world, rearWheel, this.customization.getEffectiveRearTorque());
        frontSuspension = attachWheel(world, frontWheel, this.customization.getEffectiveFrontTorque());
    }

    private Body createWheel(World world, float x, float y) {
        BodyDef wheelDef = new BodyDef();
        wheelDef.type = BodyDef.BodyType.DynamicBody;
        wheelDef.position.set(x, y);
        wheelDef.angularDamping = 0.08f;
        Body wheel = world.createBody(wheelDef);

        CircleShape shape = new CircleShape();
        shape.setRadius(vehicleType.wheelRadiusMeters);
        FixtureDef fixture = new FixtureDef();
        fixture.shape = shape;
        fixture.density = vehicleType.wheelDensity;
        fixture.friction = customization.getEffectiveWheelFriction();
        fixture.restitution = vehicleType.wheelRestitution;
        wheel.createFixture(fixture);
        shape.dispose();
        return wheel;
    }

    private WheelJoint attachWheel(World world, Body wheel, float motorTorque) {
        WheelJointDef jointDef = new WheelJointDef();
        jointDef.initialize(chassis, wheel, wheel.getPosition(), new Vector2(0f, -1f));
        jointDef.frequencyHz = customization.getEffectiveSuspensionFreqHz();
        jointDef.dampingRatio = vehicleType.suspensionDampingRatio;
        jointDef.enableMotor = false;
        jointDef.maxMotorTorque = motorTorque;
        return (WheelJoint) world.createJoint(jointDef);
    }

    public void update(boolean accelerating, boolean braking) {
        boolean powered = accelerating || braking;
        float targetSpeed = accelerating
                ? customization.getEffectiveForwardMotorSpeed()
                : customization.getEffectiveReverseMotorSpeed();

        rearSuspension.enableMotor(powered);
        rearSuspension.setMaxMotorTorque(customization.getEffectiveRearTorque());
        rearSuspension.setMotorSpeed(targetSpeed);

        frontSuspension.enableMotor(powered);
        frontSuspension.setMaxMotorTorque(customization.getEffectiveFrontTorque());
        frontSuspension.setMotorSpeed(targetSpeed);

        // Mid-air pitch control when both wheels leave the ground
        if (!isAnyWheelGrounded()) {
            float pitchTorque = customization.getEffectiveAirPitchTorque();
            if (accelerating) {
                chassis.applyTorque(pitchTorque, true); // Pitch nose up (backflip)
            } else if (braking) {
                chassis.applyTorque(-pitchTorque, true); // Pitch nose down (frontflip)
            }
        }

        updateRpm(accelerating, braking);
    }

    /** Gently slows rolling wheels after a crash or out-of-fuel event. */
    public void applyGameOverDrag() {
        rearSuspension.enableMotor(false);
        frontSuspension.enableMotor(false);
    }

    public boolean isAnyWheelGrounded() {
        return isWheelGrounded(rearWheel) || isWheelGrounded(frontWheel);
    }

    public boolean isRearWheelGrounded() {
        return isWheelGrounded(rearWheel);
    }

    private boolean isWheelGrounded(Body targetWheel) {
        for (Contact contact : world.getContactList()) {
            if (!contact.isTouching()) {
                continue;
            }
            Fixture fa = contact.getFixtureA();
            Fixture fb = contact.getFixtureB();
            if (fa.isSensor() || fb.isSensor()) {
                continue;
            }
            if (fa.getBody() == targetWheel || fb.getBody() == targetWheel) {
                Body other = fa.getBody() == targetWheel ? fb.getBody() : fa.getBody();
                if (other != chassis) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Returns true immediately if the driver's helmet/head sensor strikes terrain or an obstacle
     * while the vehicle is significantly tilted or upside down.
     */
    public boolean isDriverHeadHit() {
        if (Math.abs(getNormalizedAngleDegrees()) < 50f) {
            return false;
        }
        for (Contact contact : world.getContactList()) {
            if (!contact.isTouching()) {
                continue;
            }
            Fixture fa = contact.getFixtureA();
            Fixture fb = contact.getFixtureB();
            if (fa == headSensorFixture && !fb.isSensor() && isWorldBody(fb.getBody())) {
                return true;
            }
            if (fb == headSensorFixture && !fa.isSensor() && isWorldBody(fa.getBody())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Returns true if the vehicle is overturned (>= 92 deg) and its body/roof is touching terrain or rocks.
     */
    public boolean isFlippedAndCrashed() {
        if (Math.abs(getNormalizedAngleDegrees()) < 92f) {
            return false;
        }
        for (Contact contact : world.getContactList()) {
            if (!contact.isTouching()) {
                continue;
            }
            Fixture fa = contact.getFixtureA();
            Fixture fb = contact.getFixtureB();
            if (fa.isSensor() || fb.isSensor()) {
                continue;
            }
            if (fa.getBody() == chassis && isWorldBody(fb.getBody())) {
                return true;
            }
            if (fb.getBody() == chassis && isWorldBody(fa.getBody())) {
                return true;
            }
        }
        return false;
    }

    private boolean isWorldBody(Body body) {
        return body != chassis && body != rearWheel && body != frontWheel;
    }

    public float getNormalizedAngleDegrees() {
        float angle = getAngle() % 360f;
        if (angle > 180f) {
            angle -= 360f;
        }
        if (angle < -180f) {
            angle += 360f;
        }
        return angle;
    }

    public void reset(float startX, TerrainWorld terrain) {
        if (!Float.isFinite(startX) || terrain == null) {
            throw new IllegalArgumentException("Valid startX and terrain are required");
        }
        float scale = GamePhysics.PIXELS_PER_METER;
        float startXInMeters = startX / scale;
        float groundY = terrain.getHeightAt(startX) / scale;
        float wheelY = groundY + vehicleType.wheelRadiusMeters;
        float chassisY = wheelY + vehicleType.chassisHeightAboveAxleMeters;

        chassis.setTransform(startXInMeters, chassisY, 0f);
        chassis.setLinearVelocity(0f, 0f);
        chassis.setAngularVelocity(0f);
        chassis.setAwake(true);

        rearWheel.setTransform(startXInMeters - vehicleType.wheelOffsetXMeters, wheelY, 0f);
        rearWheel.setLinearVelocity(0f, 0f);
        rearWheel.setAngularVelocity(0f);
        rearWheel.setAwake(true);

        frontWheel.setTransform(startXInMeters + vehicleType.wheelOffsetXMeters, wheelY, 0f);
        frontWheel.setLinearVelocity(0f, 0f);
        frontWheel.setAngularVelocity(0f);
        frontWheel.setAwake(true);

        currentRpmRatio = 0.12f;
    }

    private void updateRpm(boolean accelerating, boolean braking) {
        float wheelAngularSpeed = Math.abs(rearWheel.getAngularVelocity());
        float maxWheelSpeed = Math.abs(customization.getEffectiveForwardMotorSpeed());
        float wheelRatio = Math.min(1f, wheelAngularSpeed / Math.max(1f, maxWheelSpeed));
        float targetRpm;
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

    public VehicleType getVehicleType() {
        return vehicleType;
    }

    public VehicleCustomization getCustomization() {
        return customization;
    }

    public float getFuelDrainMultiplier() {
        return vehicleType.fuelDrainMultiplier;
    }

    public void getDriverHeadWorldPosition(Vector2 out) {
        tmpLocal.set(vehicleType.driverHeadOffsetXMeters, vehicleType.driverHeadOffsetYMeters);
        Vector2 worldPt = chassis.getWorldPoint(tmpLocal);
        out.set(worldPt).scl(GamePhysics.PIXELS_PER_METER);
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
        return vehicleType.wheelRadiusMeters * GamePhysics.PIXELS_PER_METER;
    }
}
