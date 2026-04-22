package com.parking.observer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.logging.Logger;

/**
 * Central publisher for slot status events.
 *
 * Observers register once during application startup (in the Servlet init phase).
 * The service layer calls {@link #notify(SlotStatusEvent)} after every slot change.
 *
 * Thread-safety note: observer list modifications are synchronised; notification
 * iteration uses a snapshot to avoid ConcurrentModificationException.
 *
 * Extensibility: additional observers (e.g., WebSocket push, analytics sink)
 * can be added without touching service or DAO code.
 */
public final class ParkingEventNotifier {

    private static final Logger LOGGER = Logger.getLogger(ParkingEventNotifier.class.getName());

    private final List<SlotStatusObserver> observers = new ArrayList<>();

    /** Registers an observer to receive future slot status events. */
    public synchronized void registerObserver(SlotStatusObserver observer) {
        if (observer != null && !observers.contains(observer)) {
            observers.add(observer);
            LOGGER.info(() -> "Observer registered: " + observer.getClass().getSimpleName());
        }
    }

    /** Removes a previously registered observer. */
    public synchronized void removeObserver(SlotStatusObserver observer) {
        observers.remove(observer);
    }

    /**
     * Publishes a slot status event to all registered observers.
     * Continues notifying remaining observers even if one throws.
     *
     * @param event the event to broadcast
     */
    public void notify(SlotStatusEvent event) {
        List<SlotStatusObserver> snapshot;
        synchronized (this) {
            snapshot = Collections.unmodifiableList(new ArrayList<>(observers));
        }
        for (SlotStatusObserver observer : snapshot) {
            try {
                observer.onSlotStatusChanged(event);
            } catch (Exception e) {
                LOGGER.warning(() -> "Observer " + observer.getClass().getSimpleName()
                        + " threw an exception during notification: " + e.getMessage());
            }
        }
    }
}
