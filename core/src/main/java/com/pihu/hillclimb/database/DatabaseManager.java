// $env:MYSQL_PASSWORD = "Password"
// Non-blocking database manager with editable credentials and instant offline socket probe
package com.pihu.hillclimb.database;

import com.pihu.hillclimb.GameConfig;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseManager {

    public static final String URL =
            "jdbc:mysql://127.0.0.1:3306/hillclimb?connectTimeout=2000&socketTimeout=3000";
    // For MariaDB, comment out the MySQL URL above and use this URL instead:
    // public static final String URL =
    //         "jdbc:mariadb://localhost:3306/hillclimb?connectTimeout=2000&socketTimeout=3000";

    public static final String USERNAME = "root";

    public static final String PASSWORD = System.getenv(GameConfig.ENV_MYSQL_PASSWORD);

    private static Boolean cachedConnectionState = null;
    private static long lastCheckTimestamp = 0L;
    private static final long CHECK_CACHE_DURATION_MS = 5000L; // 5-second recheck cache

    public static Connection getConnection() throws SQLException {
        if (PASSWORD == null || PASSWORD.isBlank()) {
            throw new SQLException(GameConfig.ENV_MYSQL_PASSWORD + " environment variable is not set");
        }
        return DriverManager.getConnection(URL, USERNAME, PASSWORD);
    }

    public static synchronized boolean isDatabaseConnected() {
        long now = System.currentTimeMillis();
        if (cachedConnectionState != null && (now - lastCheckTimestamp) < CHECK_CACHE_DURATION_MS) {
            return cachedConnectionState;
        }

        try (Socket s = new Socket()) {
            s.connect(new InetSocketAddress("127.0.0.1", 3306), 300);
        } catch (Exception ex) {
            cachedConnectionState = false;
            lastCheckTimestamp = now;
            return false;
        }

        try (Connection conn = getConnection()) {
            boolean valid = conn != null && conn.isValid(2);
            if (valid) {
                ensureSchemaInitialized(conn);
            }
            cachedConnectionState = valid;
            lastCheckTimestamp = now;
            return valid;
        } catch (Exception e) {
            cachedConnectionState = false;
            lastCheckTimestamp = now;
            return false;
        }
    }

    /**
     * Explicitly forces a fresh connection check.
     */
    public static synchronized boolean refreshConnectionCheck() {
        cachedConnectionState = null;
        lastCheckTimestamp = 0L;
        return isDatabaseConnected();
    }

    /**
     * Automatically ensures the required tables exist in the database.
     */
    public static void ensureSchemaInitialized(Connection conn) {
        String sql = "CREATE TABLE IF NOT EXISTS players ("
                + "player_id INT AUTO_INCREMENT PRIMARY KEY, "
                + "username VARCHAR(100) NOT NULL UNIQUE, "
                + "highest_distance DOUBLE DEFAULT 0, "
                + "total_coins INT DEFAULT 0, "
                + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP"
                + ")";
        try (Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(sql);
        } catch (SQLException e) {
            System.err.println("[DatabaseManager] Schema auto-creation note: " + e.getMessage());
        }
    }
}
