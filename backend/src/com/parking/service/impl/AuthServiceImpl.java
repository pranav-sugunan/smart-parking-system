package com.parking.service.impl;

import com.parking.dao.UserDAO;
import com.parking.model.User;
import com.parking.service.AuthService;

import java.util.logging.Logger;

/**
 * Concrete implementation of {@link AuthService}.
 *
 * Responsibilities:
 * - Validate inputs before delegating to the DAO
 * - Log authentication events (successes and failures)
 * - Keep business rules separate from persistence and HTTP concerns
 *
 * Receives its UserDAO through constructor injection (Dependency Inversion Principle).
 */
public class AuthServiceImpl implements AuthService {

    private static final Logger LOGGER = Logger.getLogger(AuthServiceImpl.class.getName());

    private final UserDAO userDAO;

    public AuthServiceImpl(UserDAO userDAO) {
        this.userDAO = userDAO;
    }

    @Override
    public User login(String username, String password) throws Exception {
        validateField(username, "Username");
        validateField(password, "Password");

        User user = userDAO.findByUsernameAndPassword(username.trim(), password);

        if (user == null) {
            LOGGER.info(() -> "Failed login attempt for username: " + username);
        } else {
            LOGGER.info(() -> "Successful login for user: " + user);
        }

        return user;
    }

    // --- Private helpers ---

    private void validateField(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " cannot be empty.");
        }
    }
}
