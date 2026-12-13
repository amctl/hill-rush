package com.pihu.hillclimb.car;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;
import com.pihu.hillclimb.database.PlayerProgressData;

/**
 * Persists the player's selected vehicle and customization in LibGDX Preferences.
 */
public final class VehicleStorage {
    private static final String PREFS_NAME = "hill_rush_garage";

    private VehicleStorage() {}

    public static VehicleCustomization loadForProfile(PlayerProgressData.Progress profile) {
        if (Gdx.app == null) {
            return new VehicleCustomization(VehicleType.TRAIL_JEEP);
        }
        String keyPrefix = profileKey(profile);
        Preferences prefs = Gdx.app.getPreferences(PREFS_NAME);
        String vehicleId = prefs.getString(keyPrefix + ".vehicle", VehicleType.TRAIL_JEEP.id);
        VehicleType type = VehicleType.fromId(vehicleId);

        int paint = prefs.getInteger(keyPrefix + ".paint", type.defaultPaintIndex);
        int trim = prefs.getInteger(keyPrefix + ".trim", type.defaultTrimIndex);
        int rim = prefs.getInteger(keyPrefix + ".rim", type.defaultRimIndex);
        int helmet = prefs.getInteger(keyPrefix + ".helmet", type.defaultHelmetIndex);
        TuningSetup tuning = TuningSetup.fromName(
                prefs.getString(keyPrefix + ".tuning", TuningSetup.BALANCED.name()));

        return new VehicleCustomization(type, paint, trim, rim, helmet, tuning);
    }

    public static void saveForProfile(PlayerProgressData.Progress profile, VehicleCustomization custom) {
        if (Gdx.app == null || custom == null) {
            return;
        }
        String keyPrefix = profileKey(profile);
        Preferences prefs = Gdx.app.getPreferences(PREFS_NAME);
        prefs.putString(keyPrefix + ".vehicle", custom.getVehicleType().id);
        prefs.putInteger(keyPrefix + ".paint", custom.getPaintIndex());
        prefs.putInteger(keyPrefix + ".trim", custom.getTrimIndex());
        prefs.putInteger(keyPrefix + ".rim", custom.getRimIndex());
        prefs.putInteger(keyPrefix + ".helmet", custom.getHelmetIndex());
        prefs.putString(keyPrefix + ".tuning", custom.getTuningSetup().name());
        prefs.flush();
    }

    private static String profileKey(PlayerProgressData.Progress profile) {
        if (profile == null || profile.isGuest()) {
            return "guest";
        }
        return "player_" + profile.playerId() + "_" + profile.username().replaceAll("[^a-zA-Z0-9_]", "_");
    }
}
