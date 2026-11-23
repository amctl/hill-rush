package com.pihu.hillclimb.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public final class PlayerProgressData {

    public Progress loadOrCreate(String username) throws SQLException {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Username cannot be blank");
        }

        try (Connection connection = DatabaseManager.getConnection()) {
            try (PreparedStatement insert = connection.prepareStatement(
                    "INSERT IGNORE INTO players (username) VALUES (?)")) {
                insert.setString(1, username);
                insert.executeUpdate();
            }

            try (PreparedStatement select = connection.prepareStatement(
                    "SELECT player_id, highest_distance, total_coins "
                            + "FROM players WHERE username = ?")) {
                select.setString(1, username);

                try (ResultSet result = select.executeQuery()) {
                    if (!result.next()) {
                        throw new SQLException(
                                "Could not load progress for player " + username);
                    }

                    int bestDistance = (int) Math.max(
                            0,
                            result.getDouble("highest_distance"));

                    return new Progress(
                            result.getInt("player_id"),
                            result.getInt("total_coins"),
                            bestDistance);
                }
            }
        }
    }
    public void saveProgress(int playerId, int coinsEarned, int bestDistanceMeters)
            throws SQLException {
        if (playerId <= 0 || coinsEarned < 0 || bestDistanceMeters < 0) {
            throw new IllegalArgumentException("Player progress values must be valid");
        }

        try (Connection connection = DatabaseManager.getConnection();
                PreparedStatement update = connection.prepareStatement(
                        "UPDATE players "
                                + "SET total_coins = COALESCE(total_coins, 0) + ?, "
                                + "highest_distance = GREATEST("
                                + "COALESCE(highest_distance, 0), ?) "
                                + "WHERE player_id = ?")) {
            update.setInt(1, coinsEarned);
            update.setInt(2, bestDistanceMeters);
            update.setInt(3, playerId);

            if (update.executeUpdate() != 1) {
                throw new SQLException(
                        "Could not save progress for player ID " + playerId);
            }
        }
    }
    
    public record Progress(
            int playerId,
            int totalCoins,
            int bestDistanceMeters) {
    }
}