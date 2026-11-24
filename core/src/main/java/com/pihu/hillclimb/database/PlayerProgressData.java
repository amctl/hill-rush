// Teman starting here: Added player profile queries, unique username validation, and guest profile support
package com.pihu.hillclimb.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public final class PlayerProgressData {

    /**
     * Representation of a player profile with high score and total coins.
     */
    public record Progress(
            int playerId,
            String username,
            int totalCoins,
            int bestDistanceMeters,
            boolean isGuest) {

        // Backward compatibility constructor for existing calls
        public Progress(int playerId, int totalCoins, int bestDistanceMeters) {
            this(playerId, "Player", totalCoins, bestDistanceMeters, false);
        }
    }

    /**
     * Creates an in-memory guest profile for offline or instant play.
     */
    public static Progress createGuestProfile() {
        return new Progress(-1, "Guest", 0, 0, true);
    }

    /**
     * Fetches all registered player profiles ordered by highest distance, then total coins.
     */
    public List<Progress> getAllProfiles() throws SQLException {
        List<Progress> profiles = new ArrayList<>();
        String sql = "SELECT player_id, username, total_coins, highest_distance "
                + "FROM players ORDER BY highest_distance DESC, total_coins DESC";

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                int id = rs.getInt("player_id");
                String name = rs.getString("username");
                int coins = rs.getInt("total_coins");
                int bestDist = (int) Math.max(0, rs.getDouble("highest_distance"));
                profiles.add(new Progress(id, name, coins, bestDist, false));
            }
        }
        return profiles;
    }

    /**
     * Checks if a username already exists (case-insensitive).
     */
    public boolean usernameExists(String username) throws SQLException {
        if (username == null || username.isBlank()) {
            return false;
        }
        String sql = "SELECT 1 FROM players WHERE LOWER(username) = LOWER(?) LIMIT 1";
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, username.trim());
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    /**
     * Creates a new unique player profile.
     * Throws an IllegalArgumentException if the name already exists or is blank.
     */
    public Progress createProfile(String username) throws SQLException {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Username cannot be blank");
        }
        String cleanName = username.trim();
        if (cleanName.length() > 25) {
            cleanName = cleanName.substring(0, 25);
        }

        if (usernameExists(cleanName)) {
            throw new IllegalArgumentException("Player name '" + cleanName + "' already exists!");
        }

        String insertSql = "INSERT INTO players (username, highest_distance, total_coins) VALUES (?, 0, 0)";
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement insert = connection.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
            insert.setString(1, cleanName);
            insert.executeUpdate();

            try (ResultSet generatedKeys = insert.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    int newId = generatedKeys.getInt(1);
                    return new Progress(newId, cleanName, 0, 0, false);
                } else {
                    // Fallback select
                    return loadOrCreate(cleanName);
                }
            }
        }
    }

    /**
     * Loads existing profile or creates one if it doesn't exist.
     */
    public Progress loadOrCreate(String username) throws SQLException {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Username cannot be blank");
        }
        String cleanName = username.trim();

        try (Connection connection = DatabaseManager.getConnection()) {
            DatabaseManager.ensureSchemaInitialized(connection);

            try (PreparedStatement insert = connection.prepareStatement(
                    "INSERT IGNORE INTO players (username) VALUES (?)")) {
                insert.setString(1, cleanName);
                insert.executeUpdate();
            }

            try (PreparedStatement select = connection.prepareStatement(
                    "SELECT player_id, username, highest_distance, total_coins FROM players WHERE username = ?")) {
                select.setString(1, cleanName);

                try (ResultSet result = select.executeQuery()) {
                    if (!result.next()) {
                        throw new SQLException("Could not load progress for player " + cleanName);
                    }

                    int bestDistance = (int) Math.max(0, result.getDouble("highest_distance"));
                    return new Progress(
                            result.getInt("player_id"),
                            result.getString("username"),
                            result.getInt("total_coins"),
                            bestDistance,
                            false);
                }
            }
        }
    }

    /**
     * Saves progress for a registered player. Guest profiles are skipped gracefully.
     */
    public void saveProgress(int playerId, int coinsEarned, int bestDistanceMeters) throws SQLException {
        if (playerId <= 0) {
            // Guest profile or invalid ID - skip saving to DB
            return;
        }
        if (coinsEarned < 0 || bestDistanceMeters < 0) {
            throw new IllegalArgumentException("Player progress values must be valid");
        }

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement update = connection.prepareStatement(
                     "UPDATE players "
                             + "SET total_coins = COALESCE(total_coins, 0) + ?, "
                             + "highest_distance = GREATEST(COALESCE(highest_distance, 0), ?) "
                             + "WHERE player_id = ?")) {
            update.setInt(1, coinsEarned);
            update.setInt(2, bestDistanceMeters);
            update.setInt(3, playerId);

            if (update.executeUpdate() != 1) {
                throw new SQLException("Could not save progress for player ID " + playerId);
            }
        }
    }
}
