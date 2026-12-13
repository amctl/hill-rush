package com.pihu.hillclimb.car;

/**
 * Defines the available vehicles and their Box2D + rendering specifications.
 */
public enum VehicleType {
    TRAIL_JEEP(
            "trail_jeep",
            "TRAIL JEEP",
            "Balanced off-road 4x4 with reliable grip and suspension.",
            0.44f, 14.0f, 0.72f,
            1.05f, 0.30f, 0.70f,
            0.48f, 0.24f, -0.14f, 0.50f,
            -0.18f, 0.58f, 0.20f,
            18f, 5f, -24f, 14f, 14f,
            3.5f, 0.72f,
            1.9f, 1.6f, 1.8f, 0.30f, 1.0f,
            0, 0, 0, 1
    ),
    DUNE_BUGGY(
            "dune_buggy",
            "DUNE BUGGY",
            "Lightweight stunt frame with blistering speed and quick flips.",
            0.40f, 13.0f, 0.84f,
            1.08f, 0.22f, 0.60f,
            0.44f, 0.25f, -0.10f, 0.44f,
            -0.12f, 0.54f, 0.21f,
            21f, 4f, -31f, 17f, 19f,
            4.2f, 0.62f,
            1.35f, 1.45f, 1.75f, 0.28f, 0.88f,
            2, 3, 2, 3
    ),
    MONSTER_TRUCK(
            "monster_truck",
            "MONSTER TRUCK",
            "Lifted 4WD rock crusher with giant tires and massive torque.",
            0.60f, 19.0f, 0.84f,
            1.12f, 0.34f, 0.88f,
            0.46f, 0.26f, 0.04f, 0.58f,
            0.02f, 0.68f, 0.20f,
            28f, 22f, -17.5f, 12f, 13.5f,
            3.0f, 0.78f,
            2.15f, 1.75f, 2.15f, 0.24f, 1.18f,
            5, 0, 1, 0
    );

    public final String id;
    public final String displayName;
    public final String tagline;

    public final float wheelRadiusMeters;
    public final float wheelVisualRadiusPx;
    public final float wheelOffsetXMeters;

    public final float chassisHalfWidthMeters;
    public final float chassisHalfHeightMeters;
    public final float chassisHeightAboveAxleMeters;

    public final float cabinHalfWidthMeters;
    public final float cabinHalfHeightMeters;
    public final float cabinOffsetXMeters;
    public final float cabinOffsetYMeters;

    public final float driverHeadOffsetXMeters;
    public final float driverHeadOffsetYMeters;
    public final float driverHeadRadiusMeters;

    public final float rearTorque;
    public final float frontTorque;
    public final float forwardMotorSpeed;
    public final float reverseMotorSpeed;
    public final float airPitchTorque;

    public final float suspensionFreqHz;
    public final float suspensionDampingRatio;

    public final float chassisDensity;
    public final float wheelDensity;
    public final float wheelFriction;
    public final float wheelRestitution;
    public final float fuelDrainMultiplier;

    public final int defaultPaintIndex;
    public final int defaultTrimIndex;
    public final int defaultRimIndex;
    public final int defaultHelmetIndex;

    VehicleType(
            String id,
            String displayName,
            String tagline,
            float wheelRadiusMeters,
            float wheelVisualRadiusPx,
            float wheelOffsetXMeters,
            float chassisHalfWidthMeters,
            float chassisHalfHeightMeters,
            float chassisHeightAboveAxleMeters,
            float cabinHalfWidthMeters,
            float cabinHalfHeightMeters,
            float cabinOffsetXMeters,
            float cabinOffsetYMeters,
            float driverHeadOffsetXMeters,
            float driverHeadOffsetYMeters,
            float driverHeadRadiusMeters,
            float rearTorque,
            float frontTorque,
            float forwardMotorSpeed,
            float reverseMotorSpeed,
            float airPitchTorque,
            float suspensionFreqHz,
            float suspensionDampingRatio,
            float chassisDensity,
            float wheelDensity,
            float wheelFriction,
            float wheelRestitution,
            float fuelDrainMultiplier,
            int defaultPaintIndex,
            int defaultTrimIndex,
            int defaultRimIndex,
            int defaultHelmetIndex) {
        this.id = id;
        this.displayName = displayName;
        this.tagline = tagline;
        this.wheelRadiusMeters = wheelRadiusMeters;
        this.wheelVisualRadiusPx = wheelVisualRadiusPx;
        this.wheelOffsetXMeters = wheelOffsetXMeters;
        this.chassisHalfWidthMeters = chassisHalfWidthMeters;
        this.chassisHalfHeightMeters = chassisHalfHeightMeters;
        this.chassisHeightAboveAxleMeters = chassisHeightAboveAxleMeters;
        this.cabinHalfWidthMeters = cabinHalfWidthMeters;
        this.cabinHalfHeightMeters = cabinHalfHeightMeters;
        this.cabinOffsetXMeters = cabinOffsetXMeters;
        this.cabinOffsetYMeters = cabinOffsetYMeters;
        this.driverHeadOffsetXMeters = driverHeadOffsetXMeters;
        this.driverHeadOffsetYMeters = driverHeadOffsetYMeters;
        this.driverHeadRadiusMeters = driverHeadRadiusMeters;
        this.rearTorque = rearTorque;
        this.frontTorque = frontTorque;
        this.forwardMotorSpeed = forwardMotorSpeed;
        this.reverseMotorSpeed = reverseMotorSpeed;
        this.airPitchTorque = airPitchTorque;
        this.suspensionFreqHz = suspensionFreqHz;
        this.suspensionDampingRatio = suspensionDampingRatio;
        this.chassisDensity = chassisDensity;
        this.wheelDensity = wheelDensity;
        this.wheelFriction = wheelFriction;
        this.wheelRestitution = wheelRestitution;
        this.fuelDrainMultiplier = fuelDrainMultiplier;
        this.defaultPaintIndex = defaultPaintIndex;
        this.defaultTrimIndex = defaultTrimIndex;
        this.defaultRimIndex = defaultRimIndex;
        this.defaultHelmetIndex = defaultHelmetIndex;
    }

    public static VehicleType fromId(String id) {
        if (id != null) {
            for (VehicleType type : values()) {
                if (type.id.equalsIgnoreCase(id.trim())) {
                    return type;
                }
            }
        }
        return TRAIL_JEEP;
    }
}
