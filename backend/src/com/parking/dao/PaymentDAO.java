package com.parking.dao;

import com.parking.model.Payment;

/**
 * DAO interface for Payment persistence operations.
 *
 * Strictly data-access — no billing logic, no session management.
 *
 * Extensibility:
 *   - findByUserId(int userId) for payment history pages
 *   - findAll() for admin reporting
 */
public interface PaymentDAO {

    /**
     * Persists a new payment record (INSERT).
     * The DB-generated payment_id is written back into the {@code payment} object.
     *
     * @param payment the payment to save
     * @throws Exception on database error
     */
    void savePayment(Payment payment) throws Exception;

    /**
     * Retrieves the payment associated with a parking session, if one exists.
     *
     * @param sessionId the session to look up
     * @return the {@link Payment} if found, {@code null} otherwise
     * @throws Exception on database error
     */
    Payment getPaymentBySessionId(int sessionId) throws Exception;
}
