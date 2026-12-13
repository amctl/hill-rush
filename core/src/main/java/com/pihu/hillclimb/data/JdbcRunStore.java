package com.pihu.hillclimb.data;

import com.pihu.hillclimb.database.DatabaseManager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class JdbcRunStore implements Repository<RunRecord> {
    private static final String INSERT_SQL = "INSERT INTO run_records (stage_id, distance_m, coins, played_at_ms) VALUES (?, ?, ?, ?)";
    private static final String SELECT_SQL = "SELECT stage_id, distance_m, coins, played_at_ms FROM run_records ORDER BY distance_m DESC";
    private static final String DELETE_SQL = "DELETE FROM run_records";

    @Override
    public void save(RunRecord item) throws GameDataException {
        try (Connection con = DatabaseManager.getConnection();
                PreparedStatement ps = con.prepareStatement(INSERT_SQL)) {
            ps.setString(1, item.getStageId());
            ps.setInt(2, item.getDistance());
            ps.setInt(3, item.getCoins());
            ps.setLong(4, item.getTimeMs());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new GameDataException("JDBC save failed", e);
        }
    }

    @Override
    public List<RunRecord> findAll() throws GameDataException {
        List<RunRecord> list = new ArrayList<>();
        try (Connection con = DatabaseManager.getConnection();
                PreparedStatement ps = con.prepareStatement(SELECT_SQL);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new RunRecord(
                        rs.getString("stage_id"),
                        rs.getInt("distance_m"),
                        rs.getInt("coins"),
                        rs.getLong("played_at_ms")));
            }
        } catch (SQLException e) {
            throw new GameDataException("JDBC read failed", e);
        }
        return list;
    }

    @Override
    public void clear() throws GameDataException {
        try (Connection con = DatabaseManager.getConnection();
                PreparedStatement ps = con.prepareStatement(DELETE_SQL)) {
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new GameDataException("JDBC clear failed", e);
        }
    }
}