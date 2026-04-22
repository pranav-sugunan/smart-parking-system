package com.parking.dao.impl;

import com.parking.dao.AdminDAO;
import com.parking.model.ParkingReportDTO;
import com.parking.model.ParkingSession;
import com.parking.model.ParkingSlot;
import com.parking.model.Payment;
import com.parking.model.VehicleType;
import com.parking.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * JDBC implementation of {@link AdminDAO}.
 *
 * Read-only queries for the admin dashboard.
 * Each method uses its own connection (connection-per-request via DBConnection singleton).
 */
public class AdminDAOImpl implements AdminDAO {

    private static final Logger LOGGER = Logger.getLogger(AdminDAOImpl.class.getName());

    // --- SQL constants ---

    private static final String SELECT_ALL_SLOTS =
            "SELECT slot_id, vehicle_type, is_occupied FROM parking_slots";

    private static final String SELECT_ACTIVE_SESSIONS =
            "SELECT session_id, vehicle_id, slot_id, entry_time, exit_time "
                    + "FROM parking_sessions WHERE exit_time IS NULL";

    private static final String SELECT_PARKING_HISTORY =
            "SELECT ps.session_id, p.payment_id, ps.vehicle_id, ps.slot_id, ps.entry_time, ps.exit_time, "
                    + "p.duration_minutes, p.amount "
                    + "FROM parking_sessions ps "
                    + "JOIN payments p ON ps.session_id = p.session_id";

    private static final String DELETE_PAYMENT =
            "DELETE FROM payments WHERE payment_id = ?";

    private static final String DELETE_SESSION_PAYMENTS =
            "DELETE FROM payments WHERE session_id = ?";

    private static final String DELETE_SESSION =
            "DELETE FROM parking_sessions WHERE session_id = ?";

    private static final String UPDATE_PAYMENT_AMOUNT =
            "UPDATE payments SET amount = ? WHERE payment_id = ?";

    private static final String DELETE_ALL_PAYMENTS =
            "DELETE FROM payments";

    private static final String DELETE_ALL_COMPLETED_SESSIONS =
            "DELETE FROM parking_sessions WHERE exit_time IS NOT NULL";

    private static final String DELETE_PAYMENTS_FOR_COMPLETED =
            "DELETE FROM payments WHERE session_id IN (SELECT session_id FROM parking_sessions WHERE exit_time IS NOT NULL)";

    private static final String SELECT_ALL_PAYMENTS =
            "SELECT p.payment_id, p.session_id, p.amount, p.duration_minutes, "
                    + "p.entry_time, p.exit_time, ps.slot_id, v.license_plate "
                    + "FROM payments p "
                    + "JOIN parking_sessions ps ON p.session_id = ps.session_id "
                    + "JOIN vehicles v ON ps.vehicle_id = v.vehicle_id";

    // --- Interface methods ---

    @Override
    public List<ParkingSlot> getAllSlots() throws Exception {
        List<ParkingSlot> slots = new ArrayList<>();
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_ALL_SLOTS);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                slots.add(mapToSlot(rs));
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "DB error fetching all slots", e);
            throw new Exception("Database error while fetching parking slots.", e);
        }
        return slots;
    }

    @Override
    public List<ParkingSession> getActiveSessions() throws Exception {
        List<ParkingSession> sessions = new ArrayList<>();
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_ACTIVE_SESSIONS);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                sessions.add(mapToSession(rs));
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "DB error fetching active sessions", e);
            throw new Exception("Database error while fetching active sessions.", e);
        }
        return sessions;
    }

    @Override
    public List<ParkingReportDTO> getParkingHistory() throws Exception {
        List<ParkingReportDTO> reports = new ArrayList<>();
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_PARKING_HISTORY);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                reports.add(mapToReport(rs));
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "DB error fetching parking history", e);
            throw new Exception("Database error while fetching parking history.", e);
        }
        return reports;
    }

    @Override
    public List<Payment> getAllPayments() throws Exception {
        List<Payment> payments = new ArrayList<>();
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_ALL_PAYMENTS);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                payments.add(mapToPayment(rs));
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "DB error fetching all payments", e);
            throw new Exception("Database error while fetching payments.", e);
        }
        return payments;
    }

    // --- Private mapping helpers ---

    private ParkingSlot mapToSlot(ResultSet rs) throws SQLException {
        return new ParkingSlot(
                rs.getInt("slot_id"),
                VehicleType.valueOf(rs.getString("vehicle_type")),
                rs.getBoolean("is_occupied")
        );
    }

    private ParkingSession mapToSession(ResultSet rs) throws SQLException {
        ParkingSession session = new ParkingSession();
        session.setSessionId(rs.getInt("session_id"));
        session.setVehicleId(rs.getInt("vehicle_id"));
        session.setSlotId(rs.getInt("slot_id"));
        session.setEntryTime(rs.getLong("entry_time"));
        long exitTime = rs.getLong("exit_time");
        session.setExitTime(rs.wasNull() ? null : exitTime);
        return session;
    }

    private ParkingReportDTO mapToReport(ResultSet rs) throws SQLException {
        return new ParkingReportDTO(
                rs.getInt("session_id"),
                rs.getInt("payment_id"),
                rs.getInt("vehicle_id"),
                rs.getInt("slot_id"),
                rs.getLong("entry_time"),
                rs.getLong("exit_time"),
                rs.getLong("duration_minutes"),
                rs.getDouble("amount")
        );
    }

    private Payment mapToPayment(ResultSet rs) throws SQLException {
        Payment payment = new Payment(
                rs.getInt("payment_id"),
                rs.getInt("session_id"),
                rs.getDouble("amount"),
                rs.getLong("duration_minutes"),
                rs.getLong("entry_time"),
                rs.getLong("exit_time")
        );
        payment.setSlotId(rs.getInt("slot_id"));
        payment.setLicensePlate(rs.getString("license_plate"));
        return payment;
    }

    @Override
    public void deleteSessionAndPayment(int sessionId) throws Exception {
        try (Connection conn = DBConnection.getInstance().getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(DELETE_SESSION_PAYMENTS)) {
                    ps.setInt(1, sessionId);
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = conn.prepareStatement(DELETE_SESSION)) {
                    ps.setInt(1, sessionId);
                    ps.executeUpdate();
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "DB error deleting session id=" + sessionId, e);
            throw new Exception("Database error while deleting parking log.", e);
        }
    }

    @Override
    public void deletePayment(int paymentId) throws Exception {
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(DELETE_PAYMENT)) {
            ps.setInt(1, paymentId);
            ps.executeUpdate();
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "DB error deleting payment id=" + paymentId, e);
            throw new Exception("Database error while deleting payment.", e);
        }
    }

    @Override
    public void updatePaymentAmount(int paymentId, double amount) throws Exception {
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE_PAYMENT_AMOUNT)) {
            ps.setDouble(1, amount);
            ps.setInt(2, paymentId);
            ps.executeUpdate();
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "DB error updating payment id=" + paymentId, e);
            throw new Exception("Database error while updating payment.", e);
        }
    }

    @Override
    public void updateReportAmount(int sessionId, double amount) throws Exception {
        String sql = "UPDATE payments SET amount = ? WHERE session_id = ?";
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, amount);
            ps.setInt(2, sessionId);
            ps.executeUpdate();
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "DB error updating report for session id=" + sessionId, e);
            throw new Exception("Database error while updating parking log.", e);
        }
    }

    @Override
    public void deleteAllLogs() throws Exception {
        try (Connection conn = DBConnection.getInstance().getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(DELETE_PAYMENTS_FOR_COMPLETED)) {
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = conn.prepareStatement(DELETE_ALL_COMPLETED_SESSIONS)) {
                    ps.executeUpdate();
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "DB error deleting all parking logs", e);
            throw new Exception("Database error while deleting all parking logs.", e);
        }
    }

    @Override
    public void deleteAllPayments() throws Exception {
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(DELETE_ALL_PAYMENTS)) {
            ps.executeUpdate();
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "DB error deleting all payments", e);
            throw new Exception("Database error while deleting all payments.", e);
        }
    }
}
