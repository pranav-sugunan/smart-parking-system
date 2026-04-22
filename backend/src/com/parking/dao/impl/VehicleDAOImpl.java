package com.parking.dao.impl;

import com.parking.dao.VehicleDAO;
import com.parking.model.Vehicle;
import com.parking.model.VehicleType;
import com.parking.util.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * JDBC implementation of {@link VehicleDAO}.
 * Reads from the {@code vehicles} table created in Phase 2.
 */
public class VehicleDAOImpl implements VehicleDAO {

    private static final Logger LOGGER = Logger.getLogger(VehicleDAOImpl.class.getName());

    private static final String FIND_BY_ID =
            "SELECT vehicle_id, user_id, license_plate, vehicle_name, vehicle_type " +
            "FROM vehicles WHERE vehicle_id = ?";

    private static final String FIND_BY_USER_ID =
            "SELECT vehicle_id, user_id, license_plate, vehicle_name, vehicle_type " +
            "FROM vehicles WHERE user_id = ?";

    private static final String INSERT_VEHICLE =
            "INSERT INTO vehicles (user_id, license_plate, vehicle_name, vehicle_type) VALUES (?, ?, ?, ?)";

    private static final String UPDATE_VEHICLE =
            "UPDATE vehicles SET license_plate = ?, vehicle_name = ?, vehicle_type = ? WHERE vehicle_id = ?";

    private static final String DELETE_VEHICLE =
            "DELETE FROM vehicles WHERE vehicle_id = ?";

    private static final String DELETE_PAYMENTS_FOR_VEHICLE =
            "DELETE p FROM payments p " +
            "JOIN parking_sessions s ON p.session_id = s.session_id " +
            "WHERE s.vehicle_id = ?";

    private static final String DELETE_SESSIONS_FOR_VEHICLE =
            "DELETE FROM parking_sessions WHERE vehicle_id = ?";

    private static final String FREE_SLOTS_FOR_VEHICLE =
            "UPDATE parking_slots SET is_occupied = FALSE " +
            "WHERE slot_id IN (SELECT slot_id FROM parking_sessions WHERE vehicle_id = ? AND exit_time IS NULL)";

    @Override
    public Vehicle findById(int vehicleId) throws Exception {
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(FIND_BY_ID)) {

            ps.setInt(1, vehicleId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapToVehicle(rs);
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "DB error fetching vehicle id=" + vehicleId, e);
            throw new Exception("Database error while retrieving vehicle.", e);
        }
        return null;
    }

    @Override
    public List<Vehicle> findByUserId(int userId) throws Exception {
        List<Vehicle> vehicles = new ArrayList<>();

        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(FIND_BY_USER_ID)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    vehicles.add(mapToVehicle(rs));
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "DB error fetching vehicles for user id=" + userId, e);
            throw new Exception("Database error while retrieving vehicles.", e);
        }
        return vehicles;
    }

    // --- Private helpers ---

    private Vehicle mapToVehicle(ResultSet rs) throws SQLException {
        return new Vehicle(
                rs.getInt("vehicle_id"),
                rs.getInt("user_id"),
                rs.getString("license_plate"),
                rs.getString("vehicle_name"),
                VehicleType.valueOf(rs.getString("vehicle_type"))
        );
    }

    @Override
    public void addVehicle(Vehicle vehicle) throws Exception {
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT_VEHICLE, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, vehicle.getUserId());
            ps.setString(2, vehicle.getLicensePlate());
            ps.setString(3, vehicle.getVehicleName());
            ps.setString(4, vehicle.getVehicleType().name());

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    vehicle.setVehicleId(keys.getInt(1));
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "DB error adding vehicle", e);
            throw new Exception("Database error while adding vehicle.", e);
        }
    }

    @Override
    public void updateVehicle(Vehicle vehicle) throws Exception {
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE_VEHICLE)) {

            ps.setString(1, vehicle.getLicensePlate());
            ps.setString(2, vehicle.getVehicleName());
            ps.setString(3, vehicle.getVehicleType().name());
            ps.setInt(4, vehicle.getVehicleId());

            ps.executeUpdate();
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "DB error updating vehicle id=" + vehicle.getVehicleId(), e);
            throw new Exception("Database error while updating vehicle.", e);
        }
    }

    @Override
    public void deleteVehicle(int vehicleId) throws Exception {
        Connection conn = null;
        try {
            conn = DBConnection.getInstance().getConnection();
            conn.setAutoCommit(false);

            // 1. Free any occupied parking slots for active sessions
            try (PreparedStatement ps = conn.prepareStatement(FREE_SLOTS_FOR_VEHICLE)) {
                ps.setInt(1, vehicleId);
                ps.executeUpdate();
            }

            // 2. Delete payments linked to this vehicle's sessions
            try (PreparedStatement ps = conn.prepareStatement(DELETE_PAYMENTS_FOR_VEHICLE)) {
                ps.setInt(1, vehicleId);
                ps.executeUpdate();
            }

            // 2. Delete parking sessions for this vehicle
            try (PreparedStatement ps = conn.prepareStatement(DELETE_SESSIONS_FOR_VEHICLE)) {
                ps.setInt(1, vehicleId);
                ps.executeUpdate();
            }

            // 3. Delete the vehicle itself
            try (PreparedStatement ps = conn.prepareStatement(DELETE_VEHICLE)) {
                ps.setInt(1, vehicleId);
                ps.executeUpdate();
            }

            conn.commit();
        } catch (SQLException e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ignored) {}
            }
            LOGGER.log(Level.SEVERE, "DB error deleting vehicle id=" + vehicleId, e);
            throw new Exception("Database error while deleting vehicle.", e);
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); conn.close(); } catch (SQLException ignored) {}
            }
        }
    }
}
