package com.parking.controller;

import com.parking.exception.NoActiveSessionException;
import com.parking.exception.PaymentAlreadyProcessedException;
import com.parking.model.Payment;
import com.parking.service.PaymentService;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Handles vehicle exit and billing requests.
 *
 * Pure Java controller — no HTTP or servlet dependencies.
 * Translates PaymentService results/exceptions into structured result strings.
 *
 * Result string conventions:
 *   "success:<key=value,...>"  — exit processed, billing details attached
 *   "error:<message>"         — business rule rejection (safe to show)
 *   "system-error"            — unexpected failure (generic message to user)
 */
public class PaymentController {

    private static final Logger LOGGER = Logger.getLogger(PaymentController.class.getName());

    private static final String SYSTEM_ERROR = "system-error";

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    /**
     * Processes a vehicle exit, computes billing, and returns the result.
     *
     * @param vehicleId the vehicle exiting the facility
     * @return a structured result string with billing details or error
     */
    public String handleExitVehicle(int vehicleId) {
        try {
            Payment payment = paymentService.processExit(vehicleId);

            return String.format(
                    "success:paymentId=%d,sessionId=%d,duration=%d,amount=%.2f",
                    payment.getPaymentId(),
                    payment.getSessionId(),
                    payment.getDurationMinutes(),
                    payment.getAmount()
            );

        } catch (NoActiveSessionException e) {
            return "error:" + e.getMessage();

        } catch (PaymentAlreadyProcessedException e) {
            return "error:" + e.getMessage();

        } catch (Exception e) {
            LOGGER.log(Level.SEVERE,
                    "Unexpected error processing exit for vehicleId=" + vehicleId, e);
            return SYSTEM_ERROR;
        }
    }
}
