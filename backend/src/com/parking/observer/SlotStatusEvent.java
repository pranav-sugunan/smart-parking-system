package com.parking.observer;

import com.parking.model.VehicleType;

/**
 * Immutable value object carrying the details of a slot status change.
 *
 * Passed to every registered {@link SlotStatusObserver} when a slot is
 * occupied or freed.
 */
public final class SlotStatusEvent {

    private final int slotId;
    private final VehicleType vehicleType;
    private final boolean nowOccupied;
    private final long timestamp;

    public SlotStatusEvent(int slotId, VehicleType vehicleType, boolean nowOccupied) {
        this.slotId       = slotId;
        this.vehicleType  = vehicleType;
        this.nowOccupied  = nowOccupied;
        this.timestamp    = System.currentTimeMillis();
    }

    public int getSlotId()                { return slotId; }
    public VehicleType getVehicleType()   { return vehicleType; }
    public boolean isNowOccupied()        { return nowOccupied; }
    public long getTimestamp()            { return timestamp; }

    @Override
    public String toString() {
        return "SlotStatusEvent{slotId=" + slotId
                + ", vehicleType=" + vehicleType
                + ", nowOccupied=" + nowOccupied
                + ", timestamp=" + timestamp + "}";
    }
}
