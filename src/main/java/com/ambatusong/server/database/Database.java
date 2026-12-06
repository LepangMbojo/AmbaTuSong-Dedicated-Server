
package com.ambatusong.server.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Database {

    private static final String URL =
            "jdbc:mysql://localhost:3306/rhythm_db";

    private static final String USER =
            System.getenv("DB_USER");

    private static final String PASSWORD =
            System.getenv("DB_PASSWORD");

    public static Connection getConnection() throws SQLException {
        if (USER == null || PASSWORD == null) {
            throw new SQLException(
                    "DB_USER atau DB_PASSWORD belum diatur."
            );
        }

        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static void testConnection() {
        try (Connection connection = getConnection()) {
            System.out.println("[DATABASE] Connected to rhythm_db!");
        } catch (SQLException e) {
            System.err.println("[DATABASE] Connection failed!");
            e.printStackTrace();
        }
    }
}
