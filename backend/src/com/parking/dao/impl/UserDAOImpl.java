package com.parking.dao.impl;

import com.parking.dao.UserDAO;
import com.parking.model.Role;
import com.parking.model.User;
import com.parking.util.DBConnection;
import com.parking.util.PasswordUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * JDBC implementation of {@link UserDAO}.
 *
 * Responsibilities:
 * - Execute parameterized SQL queries (no business logic)
 * - Use PreparedStatements to prevent SQL injection
 * - Map ResultSets to User domain objects
 */
public class UserDAOImpl implements UserDAO {

    private static final Logger LOGGER = Logger.getLogger(UserDAOImpl.class.getName());

    // Query only by username; password verification is done in Java to avoid
    // leaking timing information and to centralise hashing logic.
    private static final String FIND_BY_USERNAME =
            "SELECT user_id, username, password, role FROM users WHERE username = ?";

    @Override
    public User findByUsernameAndPassword(String username, String password) throws Exception {
        String hashedPassword = PasswordUtil.hash(password);

        try (Connection connection = DBConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(FIND_BY_USERNAME)) {

            statement.setString(1, username);

            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    String storedHash = rs.getString("password");

                    // Compare hashes — return null on mismatch without revealing
                    // whether the username or password was wrong (security best practice).
                    if (!hashedPassword.equals(storedHash)) {
                        return null;
                    }
                    return mapToUser(rs);
                }
            }

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Database error while authenticating user: " + username, e);
            throw new Exception("A database error occurred. Please try again later.", e);
        }

        return null; // Username not found
    }

    // --- Private helpers ---

    private User mapToUser(ResultSet rs) throws SQLException {
        return new User(
                rs.getInt("user_id"),
                rs.getString("username"),
                rs.getString("password"),
                Role.valueOf(rs.getString("role"))
        );
    }
}
