package com.pihu.hillclimb.car;

/**
 * Selectable performance tuning presets that modify Box2D vehicle behavior.
 */
public enum TuningSetup {
    BALANCED("BALANCED", "Stock factory tune", 1.00f, 1.00f, 1.00f, 1.00f, 1.00f, 13f, 26f),
    CLIMBER("CLIMBER", "+25% Torque, +18% Tire Grip", 1.25f, 0.94f, 1.18f, 0.92f, 0.95f, 18f, 34f),
    SPEEDSTER("SPEEDSTER", "+18% Top Speed, Stiffer Springs", 1.05f, 1.18f, 0.96f, 1.18f, 1.00f, 10f, 22f),
    STUNT_PRO("STUNT PRO", "+35% Air Flip Spin, Plush Travel", 1.08f, 1.06f, 1.02f, 0.90f, 1.35f, 22f, 40f);

    public final String displayName;
    public final String description;
    public final float torqueMultiplier;
    public final float speedMultiplier;
    public final float gripMultiplier;
    public final float suspensionFreqMultiplier;
    public final float airPitchMultiplier;
    public final float minRockRadiusPixels;
    public final float maxRockRadiusPixels;

    TuningSetup(
            String displayName,
            String description,
            float torqueMultiplier,
            float speedMultiplier,
            float gripMultiplier,
            float suspensionFreqMultiplier,
            float airPitchMultiplier,
            float minRockRadiusPixels,
            float maxRockRadiusPixels) {
        this.displayName = displayName;
        this.description = description;
        this.torqueMultiplier = torqueMultiplier;
        this.speedMultiplier = speedMultiplier;
        this.gripMultiplier = gripMultiplier;
        this.suspensionFreqMultiplier = suspensionFreqMultiplier;
        this.airPitchMultiplier = airPitchMultiplier;
        this.minRockRadiusPixels = minRockRadiusPixels;
        this.maxRockRadiusPixels = maxRockRadiusPixels;
    }

    public static TuningSetup fromName(String name) {
        if (name != null) {
            for (TuningSetup setup : values()) {
                if (setup.name().equalsIgnoreCase(name.trim())) {
                    return setup;
                }
            }
        }
        return BALANCED;
    }
}
