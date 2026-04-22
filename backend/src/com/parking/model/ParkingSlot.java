package com.parking.model;

/**
 * Represents a physical parking slot in the facility.
 *
 * Slots are typed — a BIKE slot cannot be assigned to a CAR (enforced in service).
 * isOccupied is kept in sync with ParkingSession state via the service layer.
 *
 * Extensibility note: a future Phase may add slotNumber, floor, zone, or GPS coordinates.
 */
public class ParkingSlot {

    private int slotId;
    private VehicleType vehicleType;
    private boolean isOccupied;

    public ParkingSlot() {}

    public ParkingSlot(int slotId, VehicleType vehicleType, boolean isOccupied) {
        this.slotId      = slotId;
        this.vehicleType = vehicleType;
        this.isOccupied  = isOccupied;
    }

    // --- Getters & Setters ---

    public int getSlotId()               { return slotId; }
    public void setSlotId(int slotId)    { this.slotId = slotId; }

    public VehicleType getVehicleType()                  { return vehicleType; }
    public void setVehicleType(VehicleType vehicleType)  { this.vehicleType = vehicleType; }

    public boolean isOccupied()                  { return isOccupied; }
    public void setOccupied(boolean isOccupied)  { this.isOccupied = isOccupied; }

    @Override
    public String toString() {
        return "ParkingSlot{slotId=" + slotId
                + ", vehicleType=" + vehicleType
                + ", isOccupied=" + isOccupied + "}";
    }
}
