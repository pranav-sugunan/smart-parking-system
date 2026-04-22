package com.parking.service.impl;

import com.parking.dao.ParkingDAO;
import com.parking.dao.VehicleDAO;
import com.parking.exception.ActiveSessionExistsException;
import com.parking.exception.NoActiveSessionException;
import com.parking.exception.NoAvailableSlotException;
import com.parking.model.ParkingSession;
import com.parking.model.ParkingSlot;
import com.parking.model.Vehicle;
import com.parking.observer.ParkingEventNotifier;
import com.parking.observer.SlotStatusEvent;
import com.parking.service.ParkingService;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Core implementation of {@link ParkingService}.
 *
 * This is the most critical class in Phase 3. It owns all parking business rules.
 * It coordinates the VehicleDAO, ParkingDAO, and the observer event notifier.
 *
 * All dependencies are injected via constructor (Dependency Inversion Principle).
 * No static coupling — fully unit testable with stub DAOs.
 *
 * NOTE (Phase 4):
 *   updateSlotStatus + createParkingSession ideally run inside one DB transaction.
 *   Introduce a UnitOfWork or Connection-scoped transaction wrapper in Phase 4.
 */
public class ParkingServiceImpl implements ParkingService {

    private static final Logger LOGGER = Logger.getLogger(ParkingServiceImpl.class.getName());

    private final VehicleDAO vehicleDAO;
    private final ParkingDAO parkingDAO;
    private final ParkingEventNotifier eventNotifier;

    public ParkingServiceImpl(VehicleDAO vehicleDAO,
                               ParkingDAO parkingDAO,
                               ParkingEventNotifier eventNotifier) {
        this.vehicleDAO    = vehicleDAO;
        this.parkingDAO    = parkingDAO;
        this.eventNotifier = eventNotifier;
    }

    // =========================================================================
    // startParking
    // =========================================================================

    @Override
    public ParkingSession startParking(int vehicleId)
            throws ActiveSessionExistsException, NoAvailableSlotException, Exception {

        // 1. Validate that the vehicle exists
        Vehicle vehicle = vehicleDAO.findById(vehicleId);
        if (vehicle == null) {
            throw new IllegalArgumentException("Vehicle not found: " + vehicleId);
        }

        // 2. Enforce one-session-per-vehicle rule
        ParkingSession existing = parkingDAO.getActiveSessionByVehicleId(vehicleId);
        if (existing != null) {
            throw new ActiveSessionExistsException(vehicleId);
        }

        // 3. Find a free slot matching the vehicle's type
        ParkingSlot slot = parkingDAO.findAvailableSlotByType(vehicle.getVehicleType());
        if (slot == null) {
            throw new NoAvailableSlotException(vehicle.getVehicleType().name());
        }

        // 4. Mark the slot as occupied
        parkingDAO.updateSlotStatus(slot.getSlotId(), true);

        // 5. Publish slot-occupied event to all observers
        eventNotifier.notify(
                new SlotStatusEvent(slot.getSlotId(), slot.getVehicleType(), true));

        // 6. Create and persist the parking session
        ParkingSession session = new ParkingSession(
                0,                           // sessionId — set by DB after insert
                vehicleId,
                slot.getSlotId(),
                System.currentTimeMillis(),  // entryTime
                null                         // exitTime — not set yet
        );
        parkingDAO.createParkingSession(session);

        LOGGER.info(() -> "Parking started: vehicle=" + vehicleId
                + " → slot=" + slot.getSlotId()
                + " (sessionId=" + session.getSessionId() + ")");

        return session;
    }

    // =========================================================================
    // endParking
    // =========================================================================

    @Override
    public void endParking(int vehicleId)
            throws NoActiveSessionException, Exception {

        // 1. Retrieve the active session
        ParkingSession session = parkingDAO.getActiveSessionByVehicleId(vehicleId);
        if (session == null) {
            throw new NoActiveSessionException(vehicleId);
        }

        // 2. Record exit time (Phase 4 will calculate billing from this value)
        session.setExitTime(System.currentTimeMillis());

        // 3. Persist the closed session
        parkingDAO.updateParkingSession(session);

        // 4. Free the slot
        parkingDAO.updateSlotStatus(session.getSlotId(), false);

        // 5. Publish slot-freed event
        //    We need the vehicle type for the event — fetch it once more.
        try {
            Vehicle vehicle = vehicleDAO.findById(vehicleId);
            if (vehicle != null) {
                eventNotifier.notify(
                        new SlotStatusEvent(session.getSlotId(), vehicle.getVehicleType(), false));
            }
        } catch (Exception e) {
            // Non-critical: observer notification failure must not roll back session close
            LOGGER.log(Level.WARNING,
                    "Could not publish slot-freed event for sessionId=" + session.getSessionId(), e);
        }

        LOGGER.info(() -> "Parking ended: vehicle=" + vehicleId
                + ", sessionId=" + session.getSessionId()
                + ", duration=" + session.durationMillis() + "ms");
    }
}
