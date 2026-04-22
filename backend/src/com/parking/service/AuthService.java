package com.parking.service;

import com.parking.model.User;

/**
 * Service interface for authentication operations.
 *
 * Abstracts business logic away from both the DAO layer (persistence)
 * and the controller layer (HTTP / navigation).
 * Concrete implementations can be swapped without touching callers.
 */
public interface AuthService {

    /**
     * Authenticates a user with the given credentials.
     *
     * @param username the submitted username
     * @param password the raw (plain-text) password
     * @return the authenticated {@link User}, or {@code null} if credentials are invalid
     * @throws IllegalArgumentException if username or password is blank/null
     * @throws Exception                if an unexpected error occurs (e.g. database failure)
     */
    User login(String username, String password) throws Exception;
}
