package com.parking.service;

import com.parking.exception.NoActiveSessionException;
import com.parking.exception.PaymentAlreadyProcessedException;
import com.parking.model.Payment;

/**
 * Service interface for billing and parking exit operations.
 *
 * Coordinates session closure, billing, payment persistence, and slot release.
 */
public interface PaymentService {

    /**
     * Processes the full exit flow for a parked vehicle:
     * <ol>
     *   <li>Fetches the active session</li>
     *   <li>Captures exit time</li>
     *   <li>Computes duration and charge via the billing strategy</li>
     *   <li>Persists the Payment record</li>
     *   <li>Closes the session (sets exitTime)</li>
     *   <li>Frees the parking slot</li>
     * </ol>
     *
     * @param vehicleId the vehicle leaving the facility
     * @return the generated {@link Payment} with all billing details
     * @throws NoActiveSessionException          if the vehicle has no active session
     * @throws PaymentAlreadyProcessedException  if the session was already billed
     * @throws Exception                         on unexpected errors
     */
    Payment processExit(int vehicleId)
            throws NoActiveSessionException, PaymentAlreadyProcessedException, Exception;
}
