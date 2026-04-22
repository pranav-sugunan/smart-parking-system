package com.parking.model;

/**
 * Represents a vehicle registered by a user in the Smart Parking System.
 *
 * Each user may register up to 3 vehicles (enforced in Phase 2 service layer).
 * VehicleType drives automatic slot assignment in Phase 3.
 */
public class Vehicle {

    private int vehicleId;
    private int userId;
    private String licensePlate;
    private String vehicleName;
    private VehicleType vehicleType;

    public Vehicle() {}

    public Vehicle(int vehicleId, int userId, String licensePlate,
                   String vehicleName, VehicleType vehicleType) {
        this.vehicleId    = vehicleId;
        this.userId       = userId;
        this.licensePlate = licensePlate;
        this.vehicleName  = vehicleName;
        this.vehicleType  = vehicleType;
    }

    // --- Getters & Setters ---

    public int getVehicleId()               { return vehicleId; }
    public void setVehicleId(int vehicleId) { this.vehicleId = vehicleId; }

    public int getUserId()               { return userId; }
    public void setUserId(int userId)    { this.userId = userId; }

    public String getLicensePlate()                    { return licensePlate; }
    public void setLicensePlate(String licensePlate)   { this.licensePlate = licensePlate; }

    public String getVehicleName()                 { return vehicleName; }
    public void setVehicleName(String vehicleName) { this.vehicleName = vehicleName; }

    public VehicleType getVehicleType()                  { return vehicleType; }
    public void setVehicleType(VehicleType vehicleType)  { this.vehicleType = vehicleType; }

    @Override
    public String toString() {
        return "Vehicle{vehicleId=" + vehicleId
                + ", licensePlate='" + licensePlate + "'"
                + ", vehicleName='" + vehicleName + "'"
                + ", vehicleType=" + vehicleType
                + ", userId=" + userId + "}";
    }
}
