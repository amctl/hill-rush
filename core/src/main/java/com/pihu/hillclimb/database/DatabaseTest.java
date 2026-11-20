
package com.pihu.hillclimb.database;

import java.sql.Connection;
import java.sql.SQLException;

public class DatabaseTest {

    public static void main(String[] args) {

        try (Connection con = DatabaseManager.getConnection()) {

            if (con != null && !con.isClosed()) {
                System.out.println("Database Connected Successfully!");
            }

        } catch (SQLException e) {
            System.out.println("Database Connection Failed!");
            e.printStackTrace();
        }
    }
}
