package com.parking.service;

import com.parking.model.ParkingReportDTO;
import com.parking.model.ParkingSession;
import com.parking.model.ParkingSlot;
import com.parking.model.Payment;

import java.util.List;

/**
 * Service interface for admin dashboard operations.
 *
 * Abstracts the DAO layer and provides formatted/aggregated data
 * for the admin views. The controller depends only on this interface
 * (Dependency Inversion Principle).
 *
 * Extensibility:
 *   - getSlotUsageStats() for analytics
 *   - getPeakHourReport(long from, long to) for time-range analysis
 *   - getRevenueByVehicleType() for financial breakdown
 */
public interface AdminService {

    List<ParkingSlot> getAllSlots() throws Exception;

    List<ParkingSession> getActiveSessions() throws Exception;

    List<ParkingReportDTO> getParkingHistory() throws Exception;

    List<Payment> getAllPayments() throws Exception;

    void deleteSessionAndPayment(int sessionId) throws Exception;

    void deletePayment(int paymentId) throws Exception;

    void updatePaymentAmount(int paymentId, double amount) throws Exception;

    void updateReportAmount(int sessionId, double amount) throws Exception;

    void deleteAllLogs() throws Exception;

    void deleteAllPayments() throws Exception;
}
