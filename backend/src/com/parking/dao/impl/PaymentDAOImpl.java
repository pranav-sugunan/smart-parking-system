package com.parking.dao.impl;

import com.parking.dao.PaymentDAO;
import com.parking.model.Payment;
import com.parking.util.DBConnection;
import java.sql.*;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * JDBC implementation of {@link PaymentDAO}.
 *
 * All queries use PreparedStatements — no dynamic SQL.
 */
public class PaymentDAOImpl implements PaymentDAO {

    private static final Logger LOGGER = Logger.getLogger(PaymentDAOImpl.class.getName());

    private static final String INSERT_PAYMENT =
            "INSERT INTO payments (session_id, amount, duration_minutes, entry_time, exit_time) " +
            "VALUES (?, ?, ?, ?, ?)";

    private static final String FIND_BY_SESSION =
            "SELECT payment_id, session_id, amount, duration_minutes, entry_time, exit_time " +
            "FROM payments WHERE session_id = ?";

    @Override
    public void savePayment(Payment payment) throws Exception {
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     INSERT_PAYMENT, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, payment.getSessionId());
            ps.setDouble(2, payment.getAmount());
            ps.setLong(3, payment.getDurationMinutes());
            ps.setLong(4, payment.getEntryTime());
            ps.setLong(5, payment.getExitTime());

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    payment.setPaymentId(keys.getInt(1));
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE,
                    "DB error saving payment for sessionId=" + payment.getSessionId(), e);
            throw new Exception("Database error while saving payment.", e);
        }
    }

    @Override
    public Payment getPaymentBySessionId(int sessionId) throws Exception {
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(FIND_BY_SESSION)) {

            ps.setInt(1, sessionId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapToPayment(rs);
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE,
                    "DB error fetching payment for sessionId=" + sessionId, e);
            throw new Exception("Database error while retrieving payment.", e);
        }
        return null;
    }

    // --- Private helpers ---

    private Payment mapToPayment(ResultSet rs) throws SQLException {
        return new Payment(
                rs.getInt("payment_id"),
                rs.getInt("session_id"),
                rs.getDouble("amount"),
                rs.getLong("duration_minutes"),
                rs.getLong("entry_time"),
                rs.getLong("exit_time")
        );
    }
}
