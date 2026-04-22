package com.parking.service;

import com.parking.exception.ActiveSessionExistsException;
import com.parking.exception.NoActiveSessionException;
import com.parking.exception.NoAvailableSlotException;
import com.parking.model.ParkingSession;

/**
 * Service interface for parking session management.
 *
 * All business rules for slot allocation are defined here.
 * Concrete implementations can be swapped (e.g., nearest-slot strategy in a future phase)
 * without changing any controller or DAO code.
 */
public interface ParkingService {

    /**
     * Starts a parking session for the given vehicle.
     *
     * Business rules enforced:
     * <ol>
     *   <li>Vehicle must exist.</li>
     *   <li>Vehicle must not have an existing active session.</li>
     *   <li>An available slot matching the vehicle's type must exist.</li>
     *   <li>Slot is marked occupied atomically with session creation.</li>
     * </ol>
     *
     * @param vehicleId the vehicle requesting a slot
     * @return the newly created {@link ParkingSession}
     * @throws ActiveSessionExistsException if the vehicle is already parked
     * @throws NoAvailableSlotException     if no matching slot is free
     * @throws Exception                    on unexpected errors (DB, etc.)
     */
    ParkingSession startParking(int vehicleId)
            throws ActiveSessionExistsException, NoAvailableSlotException, Exception;

    /**
     * Ends the active parking session for the given vehicle.
     *
     * Sets exitTime, frees the slot, and persists the updated session.
     * Full billing calculation will be added in Phase 4.
     *
     * @param vehicleId the vehicle whose session should be ended
     * @throws NoActiveSessionException if the vehicle has no active session
     * @throws Exception                on unexpected errors
     */
    void endParking(int vehicleId)
            throws NoActiveSessionException, Exception;
}
