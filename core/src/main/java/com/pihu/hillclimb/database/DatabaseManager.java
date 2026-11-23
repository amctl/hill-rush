//$env:MYSQL_PASSWORD="your_actual_mysql_password" for each terminal due to security purposes 

package com.pihu.hillclimb.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseManager {

    private static final String URL =
            "jdbc:mysql://localhost:3306/hillclimb";

    private static final String USERNAME = "root";

    private static final String PASSWORD =
        System.getenv("MYSQL_PASSWORD");

    public static Connection getConnection() throws SQLException {

        return DriverManager.getConnection(
                URL,
                USERNAME,
                PASSWORD
        );
    }
}
