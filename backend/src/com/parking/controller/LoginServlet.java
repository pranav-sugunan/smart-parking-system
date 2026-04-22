package com.parking.controller;

import com.parking.dao.impl.UserDAOImpl;
import com.parking.service.impl.AuthServiceImpl;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.logging.Logger;

/**
 * HTTP entry point for login requests.
 *
 * Responsibilities:
 * - Parse HTTP request parameters
 * - Delegate to LoginController (no business logic here)
 * - Translate the controller's result string into HTTP redirects or forwards
 *
 * Deployed at: /login
 * Requires: a Servlet container (e.g. Apache Tomcat 9+)
 */
public class LoginServlet extends HttpServlet {

    private static final Logger LOGGER = Logger.getLogger(LoginServlet.class.getName());

    // LoginController is stateless after init — safe to share across requests
    private LoginController loginController;

    @Override
    public void init() {
        // Manual dependency composition (no DI framework in Phase 1).
        // Replace with DI (e.g. CDI, Spring) in a later phase if needed.
        loginController = new LoginController(
                new AuthServiceImpl(new UserDAOImpl())
        );
        LOGGER.info("LoginServlet initialised.");
    }

    /** Handles the login form POST. */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String username = request.getParameter("username");
        String password = request.getParameter("password");

        String result = loginController.handleLogin(username, password);

        if (result.startsWith("redirect:")) {
            String page = result.substring("redirect:".length());
            response.sendRedirect(request.getContextPath() + "/" + page);

        } else {
            // Error — redirect back to login with error message as a URL parameter
            // (avoids POST/redirect issues and works with static HTML)
            String message = result.substring("error:".length());
            String encoded = URLEncoder.encode(message, StandardCharsets.UTF_8.name());
            response.sendRedirect(
                    request.getContextPath() + "/login.html?error=" + encoded
            );
        }
    }

    /** Redirect bare GET requests to the login page. */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.sendRedirect(request.getContextPath() + "/login.html");
    }
}
