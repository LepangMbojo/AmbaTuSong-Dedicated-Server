
package com.ambatusong.server.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class AuthService {

    public static int authenticate(String username, String password) {

        String query = """
            SELECT id
            FROM users
            WHERE username = ? AND password = ?
        """;

        try (
            Connection connection = Database.getConnection();
            PreparedStatement statement = connection.prepareStatement(query)
        ) {

            statement.setString(1, username);
            statement.setString(2, password);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return result.getInt("id");
                }
            }

        } catch (SQLException e) {
            System.err.println("[AUTH] Database error: " + e.getMessage());
        }

        return -1;
    }
}
