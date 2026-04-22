package com.parking.dao;

import com.parking.model.ParkingReportDTO;
import com.parking.model.ParkingSession;
import com.parking.model.ParkingSlot;
import com.parking.model.Payment;

import java.util.List;

/**
 * DAO interface for admin read-only data access.
 *
 * All methods are query-only — no inserts, updates, or deletes.
 * Designed for the admin dashboard and reporting views.
 *
 * Extensibility:
 *   - getSlotsByType(VehicleType) for filtered views
 *   - getSessionsByDateRange(long from, long to) for date-filtered reports
 *   - getRevenueByVehicleType() for analytics
 */
public interface AdminDAO {

    /**
     * Retrieves every parking slot in the facility.
     *
     * @return list of all slots (occupied and available)
     * @throws Exception on database error
     */
    List<ParkingSlot> getAllSlots() throws Exception;

    /**
     * Retrieves all currently active (exit_time IS NULL) parking sessions.
     *
     * @return list of active sessions; empty list if none
     * @throws Exception on database error
     */
    List<ParkingSession> getActiveSessions() throws Exception;

    /**
     * Retrieves completed parking logs joined with their payment data.
     * Only returns sessions that have both an exit_time and a payment record.
     *
     * @return list of {@link ParkingReportDTO}; empty list if none
     * @throws Exception on database error
     */
    List<ParkingReportDTO> getParkingHistory() throws Exception;

    /**
     * Retrieves all payment records.
     *
     * @return list of all payments; empty list if none
     * @throws Exception on database error
     */
    List<Payment> getAllPayments() throws Exception;

    void deleteSessionAndPayment(int sessionId) throws Exception;

    void deletePayment(int paymentId) throws Exception;

    void updatePaymentAmount(int paymentId, double amount) throws Exception;

    void updateReportAmount(int sessionId, double amount) throws Exception;

    void deleteAllLogs() throws Exception;

    void deleteAllPayments() throws Exception;
}
