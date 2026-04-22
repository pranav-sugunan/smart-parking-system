package com.parking.exception;

/**
 * Thrown when no parking slot of the required vehicle type is available.
 *
 * The service layer catches this and converts it to a clean user-facing message.
 * Controllers must NEVER let this propagate to the UI raw.
 */
public class NoAvailableSlotException extends Exception {

    public NoAvailableSlotException(String vehicleType) {
        super("No available parking slot for vehicle type: " + vehicleType);
    }

    public NoAvailableSlotException(String message, Throwable cause) {
        super(message, cause);
    }
}
