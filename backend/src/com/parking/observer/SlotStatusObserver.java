package com.parking.observer;

/**
 * Observer interface for slot status change events.
 *
 * Implement this interface to react to any slot being occupied or freed.
 * Multiple observers can be registered — e.g., a console logger, a UI notifier,
 * or (in a future phase) a real-time dashboard push service.
 *
 * Follows the Observer pattern (Publish/Subscribe).
 */
public interface SlotStatusObserver {

    /**
     * Called whenever a parking slot changes its occupancy status.
     *
     * @param event the event carrying slot details and the new status
     */
    void onSlotStatusChanged(SlotStatusEvent event);
}
