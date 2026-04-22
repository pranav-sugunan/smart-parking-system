package com.parking.observer;

import java.time.Instant;
import java.util.logging.Logger;

/**
 * A simple concrete observer that logs slot status changes to the application log.
 *
 * This is the default Phase 3 observer. In later phases it can be joined by:
 *   - A database audit-log observer
 *   - A WebSocket broadcast observer for real-time UI updates
 *   - An analytics/metrics observer
 */
public class ConsoleSlotStatusObserver implements SlotStatusObserver {

    private static final Logger LOGGER = Logger.getLogger(ConsoleSlotStatusObserver.class.getName());

    @Override
    public void onSlotStatusChanged(SlotStatusEvent event) {
        String status = event.isNowOccupied() ? "OCCUPIED" : "FREED";
        LOGGER.info(String.format(
                "[SlotEvent] Slot #%d (%s) is now %s at %s",
                event.getSlotId(),
                event.getVehicleType(),
                status,
                Instant.ofEpochMilli(event.getTimestamp())
        ));
    }
}
