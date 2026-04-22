package com.parking.dao;

import com.parking.model.ParkingSession;
import com.parking.model.ParkingSlot;
import com.parking.model.VehicleType;

/**
 * DAO interface for parking slot and session persistence operations.
 *
 * Strictly data-access only — all business rules (double-booking prevention,
 * type matching) live in the service layer.
 *
 * Extensibility for Phase 4:
 *   updateParkingSession() is included now so billing data (exitTime) can
 *   be persisted without changing this interface later.
 */
public interface ParkingDAO {

    /**
     * Finds the first unoccupied slot matching the requested vehicle type.
     *
     * @param type the required vehicle type
     * @return an available {@link ParkingSlot}, or {@code null} if none exist
     * @throws Exception on database error
     */
    ParkingSlot findAvailableSlotByType(VehicleType type) throws Exception;

    /**
     * Flips the is_occupied flag on a slot.
     *
     * @param slotId     the target slot's ID
     * @param isOccupied the new occupancy state
     * @throws Exception on database error
     */
    void updateSlotStatus(int slotId, boolean isOccupied) throws Exception;

    /**
     * Persists a new parking session (INSERT).
     * The generated session_id is written back into the {@code session} object.
     *
     * @param session the session to persist
     * @throws Exception on database error
     */
    void createParkingSession(ParkingSession session) throws Exception;

    /**
     * Retrieves the active (exit_time IS NULL) session for a vehicle, if any.
     *
     * @param vehicleId the vehicle to query
     * @return the active {@link ParkingSession}, or {@code null} if none
     * @throws Exception on database error
     */
    ParkingSession getActiveSessionByVehicleId(int vehicleId) throws Exception;

    /**
     * Updates an existing parking session (used to set exitTime when parking ends).
     * Will also accommodate billing fields (Phase 4) without interface changes.
     *
     * @param session the session with updated fields
     * @throws Exception on database error
     */
    void updateParkingSession(ParkingSession session) throws Exception;
}
