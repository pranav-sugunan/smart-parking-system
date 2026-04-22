package com.parking.dao;

import com.parking.model.User;

/**
 * DAO interface for User persistence operations.
 *
 * Follows the Dependency Inversion Principle — callers depend on this abstraction,
 * not on any concrete database implementation.
 *
 * Designed for extensibility: future methods (findById, save, update, delete,
 * findAll) can be added without breaking existing consumers.
 */
public interface UserDAO {

    /**
     * Looks up a user by username and verifies the provided password.
     *
     * @param username the user's login name
     * @param password the raw (plain-text) password to verify
     * @return the matching {@link User} if credentials are valid, {@code null} otherwise
     * @throws Exception if a database error occurs
     */
    User findByUsernameAndPassword(String username, String password) throws Exception;
}
