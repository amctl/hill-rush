package com.pihu.hillclimb.car;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.MathUtils;

/**
 * Stores the active vehicle choice, visual color palette selections, and tuning setup.
 */
public final class VehicleCustomization {

    public static final Color[] PAINT_PALETTE = {
            new Color(0.91f, 0.25f, 0.10f, 1f), // Crimson Trail
            new Color(0.95f, 0.49f, 0.12f, 1f), // Sunset Orange
            new Color(0.16f, 0.52f, 0.94f, 1f), // Cobalt Blue
            new Color(0.15f, 0.72f, 0.36f, 1f), // Emerald Green
            new Color(0.95f, 0.78f, 0.14f, 1f), // Solar Yellow
            new Color(0.56f, 0.26f, 0.86f, 1f), // Violet Nitro
            new Color(0.24f, 0.28f, 0.34f, 1f), // Stealth Slate
            new Color(0.88f, 0.91f, 0.94f, 1f)  // Pearl White
    };

    public static final String[] PAINT_NAMES = {
            "Crimson", "Sunset", "Cobalt", "Emerald", "Solar", "Violet", "Stealth", "Pearl"
    };

    public static final Color[] TRIM_PALETTE = {
            new Color(0.98f, 0.73f, 0.24f, 1f), // Amber Gold
            new Color(0.22f, 0.86f, 0.96f, 1f), // Electric Cyan
            new Color(0.95f, 0.96f, 0.98f, 1f), // Crisp White
            new Color(0.52f, 0.94f, 0.24f, 1f), // Neon Lime
            new Color(0.96f, 0.26f, 0.26f, 1f), // Racing Red
            new Color(0.14f, 0.16f, 0.20f, 1f)  // Matte Black
    };

    public static final Color[] RIM_PALETTE = {
            new Color(0.76f, 0.82f, 0.78f, 1f), // Brushed Alloy
            new Color(0.96f, 0.74f, 0.20f, 1f), // Gold Beadlock
            new Color(0.22f, 0.25f, 0.29f, 1f), // Matte Carbon
            new Color(0.32f, 0.88f, 0.96f, 1f), // Cyan Chrome
            new Color(0.90f, 0.24f, 0.20f, 1f)  // Crimson Rim
    };

    public static final Color[] HELMET_PALETTE = {
            new Color(0.90f, 0.22f, 0.18f, 1f), // Racing Red
            new Color(0.98f, 0.74f, 0.20f, 1f), // Amber Gold
            new Color(0.20f, 0.56f, 0.96f, 1f), // Cobalt Blue
            new Color(0.94f, 0.96f, 0.98f, 1f), // Arctic White
            new Color(0.42f, 0.92f, 0.24f, 1f), // Neon Lime
            new Color(0.18f, 0.20f, 0.24f, 1f)  // Carbon Black
    };

    private VehicleType vehicleType;
    private int paintIndex;
    private int trimIndex;
    private int rimIndex;
    private int helmetIndex;
    private TuningSetup tuningSetup;

    public VehicleCustomization() {
        this(VehicleType.TRAIL_JEEP);
    }

    public VehicleCustomization(VehicleType type) {
        applyDefaultsFor(type == null ? VehicleType.TRAIL_JEEP : type);
    }

    public VehicleCustomization(
            VehicleType vehicleType,
            int paintIndex,
            int trimIndex,
            int rimIndex,
            int helmetIndex,
            TuningSetup tuningSetup) {
        this.vehicleType = vehicleType == null ? VehicleType.TRAIL_JEEP : vehicleType;
        this.paintIndex = wrapIndex(paintIndex, PAINT_PALETTE.length);
        this.trimIndex = wrapIndex(trimIndex, TRIM_PALETTE.length);
        this.rimIndex = wrapIndex(rimIndex, RIM_PALETTE.length);
        this.helmetIndex = wrapIndex(helmetIndex, HELMET_PALETTE.length);
        this.tuningSetup = tuningSetup == null ? TuningSetup.BALANCED : tuningSetup;
    }

    public VehicleCustomization copy() {
        return new VehicleCustomization(vehicleType, paintIndex, trimIndex, rimIndex, helmetIndex, tuningSetup);
    }

    public void applyDefaultsFor(VehicleType type) {
        this.vehicleType = type == null ? VehicleType.TRAIL_JEEP : type;
        this.paintIndex = wrapIndex(this.vehicleType.defaultPaintIndex, PAINT_PALETTE.length);
        this.trimIndex = wrapIndex(this.vehicleType.defaultTrimIndex, TRIM_PALETTE.length);
        this.rimIndex = wrapIndex(this.vehicleType.defaultRimIndex, RIM_PALETTE.length);
        this.helmetIndex = wrapIndex(this.vehicleType.defaultHelmetIndex, HELMET_PALETTE.length);
        this.tuningSetup = TuningSetup.BALANCED;
    }

    public VehicleType getVehicleType() {
        return vehicleType;
    }

    public void setVehicleType(VehicleType vehicleType) {
        if (vehicleType != null) {
            this.vehicleType = vehicleType;
        }
    }

    public int getPaintIndex() {
        return paintIndex;
    }

    public void setPaintIndex(int paintIndex) {
        this.paintIndex = wrapIndex(paintIndex, PAINT_PALETTE.length);
    }

    public int getTrimIndex() {
        return trimIndex;
    }

    public void setTrimIndex(int trimIndex) {
        this.trimIndex = wrapIndex(trimIndex, TRIM_PALETTE.length);
    }

    public int getRimIndex() {
        return rimIndex;
    }

    public void setRimIndex(int rimIndex) {
        this.rimIndex = wrapIndex(rimIndex, RIM_PALETTE.length);
    }

    public int getHelmetIndex() {
        return helmetIndex;
    }

    public void setHelmetIndex(int helmetIndex) {
        this.helmetIndex = wrapIndex(helmetIndex, HELMET_PALETTE.length);
    }

    public TuningSetup getTuningSetup() {
        return tuningSetup;
    }

    public void setTuningSetup(TuningSetup tuningSetup) {
        if (tuningSetup != null) {
            this.tuningSetup = tuningSetup;
        }
    }

    public Color getBodyColor() {
        return PAINT_PALETTE[paintIndex];
    }

    public Color getBodyLightColor(Color out) {
        Color base = getBodyColor();
        return out.set(
                MathUtils.clamp(base.r + (1f - base.r) * 0.28f, 0f, 1f),
                MathUtils.clamp(base.g + (1f - base.g) * 0.28f, 0f, 1f),
                MathUtils.clamp(base.b + (1f - base.b) * 0.28f, 0f, 1f),
                1f);
    }

    public Color getBodyShadeColor(Color out) {
        Color base = getBodyColor();
        return out.set(
                MathUtils.clamp(base.r * 0.68f, 0f, 1f),
                MathUtils.clamp(base.g * 0.68f, 0f, 1f),
                MathUtils.clamp(base.b * 0.68f, 0f, 1f),
                1f);
    }

    public Color getTrimColor() {
        return TRIM_PALETTE[trimIndex];
    }

    public Color getRimColor() {
        return RIM_PALETTE[rimIndex];
    }

    public Color getHelmetColor() {
        return HELMET_PALETTE[helmetIndex];
    }

    // Effective physics parameters combining VehicleType + TuningSetup
    public float getEffectiveRearTorque() {
        return vehicleType.rearTorque * tuningSetup.torqueMultiplier;
    }

    public float getEffectiveFrontTorque() {
        return vehicleType.frontTorque * tuningSetup.torqueMultiplier;
    }

    public float getEffectiveForwardMotorSpeed() {
        return vehicleType.forwardMotorSpeed * tuningSetup.speedMultiplier;
    }

    public float getEffectiveReverseMotorSpeed() {
        return vehicleType.reverseMotorSpeed * tuningSetup.speedMultiplier;
    }

    public float getEffectiveAirPitchTorque() {
        return vehicleType.airPitchTorque * tuningSetup.airPitchMultiplier;
    }

    public float getEffectiveWheelFriction() {
        return vehicleType.wheelFriction * tuningSetup.gripMultiplier;
    }

    public float getEffectiveSuspensionFreqHz() {
        return vehicleType.suspensionFreqHz * tuningSetup.suspensionFreqMultiplier;
    }

    // Normalized [0..1] UI stat ratings
    public float getSpeedRating() {
        float linearSpeed = Math.abs(getEffectiveForwardMotorSpeed()) * vehicleType.wheelRadiusMeters;
        return MathUtils.clamp((linearSpeed - 7.0f) / 8.0f, 0.15f, 1.0f);
    }

    public float getTorqueRating() {
        float totalTorque = getEffectiveRearTorque() + getEffectiveFrontTorque();
        return MathUtils.clamp((totalTorque - 16f) / 48f, 0.15f, 1.0f);
    }

    public float getGripRating() {
        return MathUtils.clamp((getEffectiveWheelFriction() - 1.3f) / 1.3f, 0.15f, 1.0f);
    }

    public float getStuntRating() {
        float agility = getEffectiveAirPitchTorque() / Math.max(1f, vehicleType.chassisDensity);
        return MathUtils.clamp((agility - 4.0f) / 15.0f, 0.15f, 1.0f);
    }

    private static int wrapIndex(int index, int length) {
        int mod = index % length;
        return mod < 0 ? mod + length : mod;
    }
}
