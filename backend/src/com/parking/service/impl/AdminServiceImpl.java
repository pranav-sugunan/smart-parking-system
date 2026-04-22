package com.parking.service.impl;

import com.parking.dao.AdminDAO;
import com.parking.model.ParkingReportDTO;
import com.parking.model.ParkingSession;
import com.parking.model.ParkingSlot;
import com.parking.model.Payment;
import com.parking.service.AdminService;

import java.util.List;
import java.util.logging.Logger;

/**
 * Implementation of {@link AdminService}.
 *
 * Delegates to {@link AdminDAO} for data retrieval and provides a clean
 * boundary between the controller and persistence layers.
 *
 * Currently the service methods are pass-through — this is intentional:
 * as analytics and formatting needs grow (peak-hour stats, revenue
 * aggregation, CSV export), the logic lives here without touching
 * the DAO or controller.
 */
public class AdminServiceImpl implements AdminService {

    private static final Logger LOGGER = Logger.getLogger(AdminServiceImpl.class.getName());

    private final AdminDAO adminDAO;

    public AdminServiceImpl(AdminDAO adminDAO) {
        this.adminDAO = adminDAO;
    }

    @Override
    public List<ParkingSlot> getAllSlots() throws Exception {
        List<ParkingSlot> slots = adminDAO.getAllSlots();
        LOGGER.info(() -> "Fetched " + slots.size() + " parking slot(s)");
        return slots;
    }

    @Override
    public List<ParkingSession> getActiveSessions() throws Exception {
        List<ParkingSession> sessions = adminDAO.getActiveSessions();
        LOGGER.info(() -> "Fetched " + sessions.size() + " active session(s)");
        return sessions;
    }

    @Override
    public List<ParkingReportDTO> getParkingHistory() throws Exception {
        List<ParkingReportDTO> reports = adminDAO.getParkingHistory();
        LOGGER.info(() -> "Fetched " + reports.size() + " parking history record(s)");
        return reports;
    }

    @Override
    public List<Payment> getAllPayments() throws Exception {
        List<Payment> payments = adminDAO.getAllPayments();
        LOGGER.info(() -> "Fetched " + payments.size() + " payment record(s)");
        return payments;
    }

    @Override
    public void deleteSessionAndPayment(int sessionId) throws Exception {
        adminDAO.deleteSessionAndPayment(sessionId);
        LOGGER.info(() -> "Deleted parking log for session id=" + sessionId);
    }

    @Override
    public void deletePayment(int paymentId) throws Exception {
        adminDAO.deletePayment(paymentId);
        LOGGER.info(() -> "Deleted payment id=" + paymentId);
    }

    @Override
    public void updatePaymentAmount(int paymentId, double amount) throws Exception {
        adminDAO.updatePaymentAmount(paymentId, amount);
        LOGGER.info(() -> "Updated payment id=" + paymentId + " amount=" + amount);
    }

    @Override
    public void updateReportAmount(int sessionId, double amount) throws Exception {
        adminDAO.updateReportAmount(sessionId, amount);
        LOGGER.info(() -> "Updated report amount for session id=" + sessionId);
    }

    @Override
    public void deleteAllLogs() throws Exception {
        adminDAO.deleteAllLogs();
        LOGGER.info("Deleted all parking logs");
    }

    @Override
    public void deleteAllPayments() throws Exception {
        adminDAO.deleteAllPayments();
        LOGGER.info("Deleted all payment records");
    }
}
