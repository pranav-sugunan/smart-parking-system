package com.parking.controller;

import com.parking.exception.ActiveSessionExistsException;
import com.parking.exception.NoActiveSessionException;
import com.parking.exception.NoAvailableSlotException;
import com.parking.model.ParkingSession;
import com.parking.service.ParkingService;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Handles parking start and end requests.
 *
 * This is a pure Java controller — no HTTP or servlet dependencies.
 * It translates ParkingService results/exceptions into structured result strings
 * consumed by the servlet (or any other caller).
 *
 * Result string conventions:
 *   "success:<payload>"  — operation succeeded
 *   "error:<message>"    — operation rejected (user-facing message)
 *   "system-error"       — unexpected failure (do not show details to user)
 */
public class ParkingController {

    private static final Logger LOGGER = Logger.getLogger(ParkingController.class.getName());

    private static final String SYSTEM_ERROR = "system-error";

    private final ParkingService parkingService;

    public ParkingController(ParkingService parkingService) {
        this.parkingService = parkingService;
    }

    /**
     * Processes a request to start parking for the given vehicle.
     *
     * @param vehicleId the ID of the vehicle to park
     * @return "success:slotId=<n>,sessionId=<m>"  on success
     *         "error:<reason>"                     on a business-rule rejection
     *         "system-error"                       on unexpected failure
     */
    public String handleStartParking(int vehicleId) {
        try {
            ParkingSession session = parkingService.startParking(vehicleId);
            return "success:slotId=" + session.getSlotId()
                    + ",sessionId=" + session.getSessionId();

        } catch (ActiveSessionExistsException | NoAvailableSlotException | IllegalArgumentException e) {
            return "error:" + e.getMessage();

        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Unexpected error starting parking for vehicleId=" + vehicleId, e);
            return SYSTEM_ERROR;
        }
    }

    /**
     * Processes a request to end parking for the given vehicle.
     *
     * @param vehicleId the ID of the vehicle leaving the facility
     * @return "success:parking ended"  on success
     *         "error:<reason>"         on a business-rule rejection
     *         "system-error"           on unexpected failure
     */
    public String handleEndParking(int vehicleId) {
        try {
            parkingService.endParking(vehicleId);
            return "success:Parking session ended successfully.";

        } catch (NoActiveSessionException | IllegalArgumentException e) {
            return "error:" + e.getMessage();

        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Unexpected error ending parking for vehicleId=" + vehicleId, e);
            return SYSTEM_ERROR;
        }
    }
}
