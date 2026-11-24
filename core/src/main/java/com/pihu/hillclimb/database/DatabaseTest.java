// Teman starting here: Enhanced database connection test with product and player diagnostics
package com.pihu.hillclimb.database;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseTest {

    public static void main(String[] args) {
        System.out.println("=========================================");
        System.out.println("     Database Connection Diagnostic      ");
        System.out.println("=========================================");
        System.out.println("URL:  " + DatabaseManager.URL);
        System.out.println("User: " + DatabaseManager.USERNAME);

        try (Connection con = DatabaseManager.getConnection()) {
            if (con != null && !con.isClosed()) {
                System.out.println("\n[SUCCESS] Database Connected Successfully!");

                DatabaseMetaData meta = con.getMetaData();
                System.out.println("Database Product Name:    " + meta.getDatabaseProductName());
                System.out.println("Database Product Version: " + meta.getDatabaseProductVersion());
                System.out.println("Driver Name:              " + meta.getDriverName());
                System.out.println("Driver Version:           " + meta.getDriverVersion());

                // Initialize table if needed
                DatabaseManager.ensureSchemaInitialized(con);

                // Query existing player count
                try (Statement stmt = con.createStatement();
                     ResultSet rs = stmt.executeQuery("SELECT COUNT(*) AS total FROM players")) {
                    if (rs.next()) {
                        System.out.println("Registered Players in DB: " + rs.getInt("total"));
                    }
                }
                System.out.println("=========================================");
            }
        } catch (SQLException e) {
            System.err.println("\n[FAILURE] Database Connection Failed!");
            System.err.println("Error Code: " + e.getErrorCode());
            System.err.println("SQL State:  " + e.getSQLState());
            System.err.println("Message:    " + e.getMessage());
            System.err.println("\nTip: Check URL or credentials in DatabaseManager.java, or export MYSQL_PASSWORD");
            System.err.println("=========================================");
        }
    }
}
