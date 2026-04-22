package com.parking.exception;

/**
 * Thrown when a payment/exit is requested for a session that has already been billed.
 *
 * Prevents double-billing — a critical financial safety guard.
 */
public class PaymentAlreadyProcessedException extends Exception {

    public PaymentAlreadyProcessedException(int sessionId) {
        super("Payment has already been processed for session " + sessionId + ".");
    }

    public PaymentAlreadyProcessedException(String message, Throwable cause) {
        super(message, cause);
    }
}
