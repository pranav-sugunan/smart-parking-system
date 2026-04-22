package com.parking.exception;

/**
 * Thrown when a parking request is made for a vehicle that already has
 * an active (unresolved) parking session.
 *
 * Business rule: one vehicle → at most one active session at any time.
 */
public class ActiveSessionExistsException extends Exception {

    public ActiveSessionExistsException(int vehicleId) {
        super("Vehicle " + vehicleId + " already has an active parking session.");
    }

    public ActiveSessionExistsException(String message, Throwable cause) {
        super(message, cause);
    }
}
