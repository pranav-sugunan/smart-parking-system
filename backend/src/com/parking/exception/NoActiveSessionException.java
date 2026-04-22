package com.parking.exception;

/**
 * Thrown when an operation is requested on a vehicle that has no active session.
 *
 * Example: attempting to end parking when no session is open.
 */
public class NoActiveSessionException extends Exception {

    public NoActiveSessionException(int vehicleId) {
        super("Vehicle " + vehicleId + " does not have an active parking session.");
    }

    public NoActiveSessionException(String message, Throwable cause) {
        super(message, cause);
    }
}
