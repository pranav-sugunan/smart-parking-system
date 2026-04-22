package com.parking.dao.impl;

import com.parking.dao.ParkingDAO;
import com.parking.model.ParkingSession;
import com.parking.model.ParkingSlot;
import com.parking.model.VehicleType;
import com.parking.util.DBConnection;
import java.sql.*;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * JDBC implementation of {@link ParkingDAO}.
 *
 * All queries use PreparedStatements — no dynamic SQL concatenation.
 * ResultSet mapping is isolated in private helpers to keep query methods clean.
 */
public class ParkingDAOImpl implements ParkingDAO {

    private static final Logger LOGGER = Logger.getLogger(ParkingDAOImpl.class.getName());

    // --- SQL constants ---

    private static final String FIND_AVAILABLE_SLOT =
            "SELECT slot_id, vehicle_type, is_occupied " +
            "FROM parking_slots " +
            "WHERE vehicle_type = ? AND is_occupied = FALSE " +
            "LIMIT 1";

    private static final String UPDATE_SLOT_STATUS =
            "UPDATE parking_slots SET is_occupied = ? WHERE slot_id = ?";

    private static final String INSERT_SESSION =
            "INSERT INTO parking_sessions (vehicle_id, slot_id, entry_time, exit_time) " +
            "VALUES (?, ?, ?, ?)";

    private static final String FIND_ACTIVE_SESSION =
            "SELECT session_id, vehicle_id, slot_id, entry_time, exit_time " +
            "FROM parking_sessions " +
            "WHERE vehicle_id = ? AND exit_time IS NULL " +
            "LIMIT 1";

    private static final String UPDATE_SESSION =
            "UPDATE parking_sessions SET exit_time = ? WHERE session_id = ?";

    // --- Interface implementations ---

    @Override
    public ParkingSlot findAvailableSlotByType(VehicleType type) throws Exception {
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(FIND_AVAILABLE_SLOT)) {

            ps.setString(1, type.name());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapToSlot(rs);
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "DB error finding available slot for type=" + type, e);
            throw new Exception("Database error while finding parking slot.", e);
        }
        return null;
    }

    @Override
    public void updateSlotStatus(int slotId, boolean isOccupied) throws Exception {
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE_SLOT_STATUS)) {

            ps.setBoolean(1, isOccupied);
            ps.setInt(2, slotId);

            int updated = ps.executeUpdate();
            if (updated == 0) {
                LOGGER.warning(() -> "updateSlotStatus: no row updated for slotId=" + slotId);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "DB error updating slot status for slotId=" + slotId, e);
            throw new Exception("Database error while updating slot status.", e);
        }
    }

    @Override
    public void createParkingSession(ParkingSession session) throws Exception {
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     INSERT_SESSION, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, session.getVehicleId());
            ps.setInt(2, session.getSlotId());
            ps.setLong(3, session.getEntryTime());

            if (session.getExitTime() != null) {
                ps.setLong(4, session.getExitTime());
            } else {
                ps.setNull(4, Types.BIGINT);
            }

            ps.executeUpdate();

            // Write the DB-generated ID back into the session object
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    session.setSessionId(keys.getInt(1));
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "DB error creating parking session for vehicleId="
                    + session.getVehicleId(), e);
            throw new Exception("Database error while creating parking session.", e);
        }
    }

    @Override
    public ParkingSession getActiveSessionByVehicleId(int vehicleId) throws Exception {
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(FIND_ACTIVE_SESSION)) {

            ps.setInt(1, vehicleId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapToSession(rs);
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "DB error fetching active session for vehicleId=" + vehicleId, e);
            throw new Exception("Database error while retrieving parking session.", e);
        }
        return null;
    }

    @Override
    public void updateParkingSession(ParkingSession session) throws Exception {
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE_SESSION)) {

            if (session.getExitTime() != null) {
                ps.setLong(1, session.getExitTime());
            } else {
                ps.setNull(1, Types.BIGINT);
            }
            ps.setInt(2, session.getSessionId());

            int updated = ps.executeUpdate();
            if (updated == 0) {
                LOGGER.warning(() -> "updateParkingSession: no row updated for sessionId="
                        + session.getSessionId());
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "DB error updating session id=" + session.getSessionId(), e);
            throw new Exception("Database error while updating parking session.", e);
        }
    }

    // --- Private helpers ---

    private ParkingSlot mapToSlot(ResultSet rs) throws SQLException {
        return new ParkingSlot(
                rs.getInt("slot_id"),
                VehicleType.valueOf(rs.getString("vehicle_type")),
                rs.getBoolean("is_occupied")
        );
    }

    private ParkingSession mapToSession(ResultSet rs) throws SQLException {
        long exitTimeRaw = rs.getLong("exit_time");
        Long exitTime = rs.wasNull() ? null : exitTimeRaw;

        return new ParkingSession(
                rs.getInt("session_id"),
                rs.getInt("vehicle_id"),
                rs.getInt("slot_id"),
                rs.getLong("entry_time"),
                exitTime
        );
    }
}
