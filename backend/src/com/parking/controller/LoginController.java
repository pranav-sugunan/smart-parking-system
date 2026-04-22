package com.parking.controller;

import com.parking.model.Role;
import com.parking.model.User;
import com.parking.service.AuthService;

import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Handles the login flow and determines post-login navigation based on user role.
 *
 * This is a plain Java class — it has no HTTP or servlet dependencies.
 * It can be called from a servlet, a CLI runner, or a test without modification.
 *
 * Return value convention:
 *   "redirect:<page>"  — login succeeded; caller should navigate to the given page
 *   "error:<message>"  — login failed; caller should display the message to the user
 */
public class LoginController {

    private static final Logger LOGGER = Logger.getLogger(LoginController.class.getName());

    private static final String REDIRECT_USER  = "user-dashboard.html";
    private static final String REDIRECT_ADMIN = "admin-dashboard.html";
    private static final String ERROR_INVALID  = "Invalid username or password.";
    private static final String ERROR_SYSTEM   = "An unexpected error occurred. Please try again.";

    private final AuthService authService;

    public LoginController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * Processes a login request.
     *
     * @param username the submitted username
     * @param password the submitted password
     * @return a result string prefixed with "redirect:" or "error:"
     */
    public String handleLogin(String username, String password) {
        try {
            User user = authService.login(username, password);

            if (user == null) {
                return "error:" + ERROR_INVALID;
            }

            return "redirect:" + resolveRedirect(user.getRole());

        } catch (IllegalArgumentException e) {
            // Input validation failure — safe to surface to the user
            return "error:" + e.getMessage();
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Unexpected error during login handling", e);
            return "error:" + ERROR_SYSTEM;
        }
    }

    // --- Private helpers ---

    private String resolveRedirect(Role role) {
        return role == Role.ADMIN ? REDIRECT_ADMIN : REDIRECT_USER;
    }
}
