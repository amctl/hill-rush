// Teman starting here: Central game configuration constants for easy customization
package com.pihu.hillclimb;

import com.badlogic.gdx.graphics.Color;

/**
 * Central game configuration and indie styling constants.
 * You can modify these values anytime to customize the look, feel, timings, and database settings.
 */
public final class GameConfig {

    private GameConfig() {}

    // ==========================================
    // 0. Virtual Resolution & Scaling
    // ==========================================
    public static final float VIRTUAL_WIDTH = 800f;
    public static final float VIRTUAL_HEIGHT = 450f;

    // ==========================================
    // 1. Startup Splash Screen Settings
    // ==========================================
    /** Displayed team or studio name on startup */
    public static final String TEAM_NAME = "TEAM PID-1";

    /** Subtitle under the team name */
    public static final String TEAM_SUBTITLE = "PRESENTS";

    /** Duration in seconds to fade from black to full opacity */
    public static final float SPLASH_FADE_IN_TIME = 1.2f;

    /** Duration in seconds to stay at full opacity */
    public static final float SPLASH_HOLD_TIME = 1.0f;

    /** Duration in seconds to fade back out to black */
    public static final float SPLASH_FADE_OUT_TIME = 1.0f;

    // ==========================================
    // 2. Main Menu Settings
    // ==========================================
    /** Game title displayed on the main menu */
    public static final String GAME_TITLE = "HILL RUSH";

    /** Frequency of the floating/bobbing title animation */
    public static final float TITLE_BOB_FREQUENCY = 2.2f;

    /** Height of the bobbing motion in pixels */
    public static final float TITLE_BOB_AMPLITUDE = 6.0f;

    // ==========================================
    // 3. Database & MariaDB Connection Settings
    // ==========================================
    public static final String DEFAULT_DB_HOST = "localhost";
    public static final int DEFAULT_DB_PORT = 3306;
    public static final String DEFAULT_DB_NAME = "hillclimb";
    public static final String DEFAULT_DB_USER = "root";

    // Fallback environment variable keys
    public static final String ENV_MARIADB_HOST = "MARIADB_HOST";
    public static final String ENV_MARIADB_PORT = "MARIADB_PORT";
    public static final String ENV_MARIADB_NAME = "MARIADB_DATABASE";
    public static final String ENV_MARIADB_USER = "MARIADB_USER";
    public static final String ENV_MARIADB_PASSWORD = "MARIADB_PASSWORD";
    public static final String ENV_MYSQL_PASSWORD = "MYSQL_PASSWORD";

    // ==========================================
    // 4. Indie Color Palette
    // ==========================================
    public static final Color COLOR_BG_DARK = new Color(0.08f, 0.10f, 0.14f, 1f);      // #141923 Deep slate
    public static final Color COLOR_CARD_BG = new Color(0.12f, 0.16f, 0.22f, 1f);      // #1F2937 Panel card
    public static final Color COLOR_CARD_BORDER = new Color(0.22f, 0.26f, 0.32f, 1f);  // #374151 Border
    public static final Color COLOR_ACCENT = new Color(0.96f, 0.65f, 0.14f, 1f);       // #F5A623 Amber gold
    public static final Color COLOR_ACCENT_HOVER = new Color(1.0f, 0.75f, 0.25f, 1f);  // Brighter amber
    public static final Color COLOR_TEXT_PRIMARY = new Color(0.94f, 0.95f, 0.96f, 1f);  // Crisp off-white
    public static final Color COLOR_TEXT_MUTED = new Color(0.50f, 0.55f, 0.62f, 1f);    // Slate grey
    public static final Color COLOR_DANGER = new Color(0.94f, 0.27f, 0.27f, 1f);        // Coral red
    public static final Color COLOR_DISABLED_OVERLAY = new Color(0.05f, 0.07f, 0.10f, 0.75f); // Translucent dim
}
