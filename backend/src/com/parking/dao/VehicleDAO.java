package com.parking.dao;

import com.parking.model.Vehicle;
import java.util.List;

/**
 * DAO interface for Vehicle persistence operations.
 *
 * Phase 3 requires only findById and findByUserId.
 * Additional CRUD methods will be added in Phase 2 (vehicle registration).
 */
public interface VehicleDAO {

    /**
     * Fetches a vehicle by its primary key.
     *
     * @param vehicleId the vehicle's ID
     * @return the {@link Vehicle} if found, {@code null} otherwise
     * @throws Exception on database error
     */
    Vehicle findById(int vehicleId) throws Exception;

    /**
     * Returns all vehicles registered to a given user.
     *
     * @param userId the owner's user ID
     * @return list of vehicles (empty list if none registered)
     * @throws Exception on database error
     */
    List<Vehicle> findByUserId(int userId) throws Exception;

    /**
     * Persists a new vehicle (INSERT).
     * The DB-generated vehicle_id is written back into the {@code vehicle} object.
     *
     * @param vehicle the vehicle to save
     * @throws Exception on database error
     */
    void addVehicle(Vehicle vehicle) throws Exception;

    /**
     * Updates an existing vehicle's name, license plate, and type.
     *
     * @param vehicle the vehicle with updated fields
     * @throws Exception on database error
     */
    void updateVehicle(Vehicle vehicle) throws Exception;

    /**
     * Deletes a vehicle by its primary key.
     *
     * @param vehicleId the vehicle's ID
     * @throws Exception on database error
     */
    void deleteVehicle(int vehicleId) throws Exception;
}
