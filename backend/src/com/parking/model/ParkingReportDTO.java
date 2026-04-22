package com.parking.model;

/**
 * Data Transfer Object for completed parking log reports.
 *
 * Combines fields from parking_sessions and payments into a single
 * flat object for the admin dashboard view. Avoids exposing raw
 * join results or requiring the view to correlate multiple models.
 *
 * Extensibility: add licensePlate, vehicleName, slotZone, paymentMethod
 * as future phases introduce those concepts.
 */
public class ParkingReportDTO {

    private int sessionId;
    private int paymentId;
    private int vehicleId;
    private int slotId;
    private long entryTime;      // epoch ms
    private long exitTime;       // epoch ms
    private long durationMinutes;
    private double amountPaid;

    public ParkingReportDTO() {}

    public ParkingReportDTO(int sessionId, int paymentId, int vehicleId, int slotId,
                            long entryTime, long exitTime, long durationMinutes, double amountPaid) {
        this.sessionId       = sessionId;
        this.paymentId       = paymentId;
        this.vehicleId       = vehicleId;
        this.slotId          = slotId;
        this.entryTime       = entryTime;
        this.exitTime        = exitTime;
        this.durationMinutes = durationMinutes;
        this.amountPaid      = amountPaid;
    }

    // --- Getters & Setters ---

    public int getSessionId()                  { return sessionId; }
    public void setSessionId(int sessionId)    { this.sessionId = sessionId; }

    public int getPaymentId()                  { return paymentId; }
    public void setPaymentId(int paymentId)    { this.paymentId = paymentId; }

    public int getVehicleId()                  { return vehicleId; }
    public void setVehicleId(int vehicleId)    { this.vehicleId = vehicleId; }

    public int getSlotId()                     { return slotId; }
    public void setSlotId(int slotId)          { this.slotId = slotId; }

    public long getEntryTime()                 { return entryTime; }
    public void setEntryTime(long entryTime)   { this.entryTime = entryTime; }

    public long getExitTime()                  { return exitTime; }
    public void setExitTime(long exitTime)     { this.exitTime = exitTime; }

    public long getDurationMinutes()                       { return durationMinutes; }
    public void setDurationMinutes(long durationMinutes)   { this.durationMinutes = durationMinutes; }

    public double getAmountPaid()                  { return amountPaid; }
    public void setAmountPaid(double amountPaid)   { this.amountPaid = amountPaid; }

    @Override
    public String toString() {
        return "ParkingReportDTO{vehicleId=" + vehicleId
                + ", slotId=" + slotId
                + ", entryTime=" + entryTime
                + ", exitTime=" + exitTime
                + ", durationMinutes=" + durationMinutes
                + ", amountPaid=" + amountPaid + "}";
    }
}
