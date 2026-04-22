package com.parking.model;

/**
 * Represents an active or completed parking session.
 *
 * Times are stored as epoch milliseconds (System.currentTimeMillis()).
 * exitTime is null while the vehicle is actively parked.
 *
 * Extensibility note for Phase 4 (Billing):
 *   - Add chargeAmount (BigDecimal) here
 *   - Add paymentStatus (enum)
 *   - Duration calculation: (exitTime - entryTime) drives billing rate logic
 */
public class ParkingSession {

    private int sessionId;
    private int vehicleId;
    private int slotId;
    private long entryTime;  // epoch ms — never null
    private Long exitTime;   // epoch ms — null while actively parked

    public ParkingSession() {}

    public ParkingSession(int sessionId, int vehicleId, int slotId,
                          long entryTime, Long exitTime) {
        this.sessionId = sessionId;
        this.vehicleId = vehicleId;
        this.slotId    = slotId;
        this.entryTime = entryTime;
        this.exitTime  = exitTime;
    }

    // --- Getters & Setters ---

    public int getSessionId()                { return sessionId; }
    public void setSessionId(int sessionId)  { this.sessionId = sessionId; }

    public int getVehicleId()                { return vehicleId; }
    public void setVehicleId(int vehicleId)  { this.vehicleId = vehicleId; }

    public int getSlotId()               { return slotId; }
    public void setSlotId(int slotId)    { this.slotId = slotId; }

    public long getEntryTime()                { return entryTime; }
    public void setEntryTime(long entryTime)  { this.entryTime = entryTime; }

    public Long getExitTime()              { return exitTime; }
    public void setExitTime(Long exitTime) { this.exitTime = exitTime; }

    /** Convenience: returns true while the vehicle is actively parked. */
    public boolean isActive() {
        return exitTime == null;
    }

    /**
     * Duration in milliseconds.
     * Returns -1 if the session is still active (no exitTime yet).
     * Used by Phase 4 billing to calculate cost.
     */
    public long durationMillis() {
        return isActive() ? -1L : (exitTime - entryTime);
    }

    @Override
    public String toString() {
        return "ParkingSession{sessionId=" + sessionId
                + ", vehicleId=" + vehicleId
                + ", slotId=" + slotId
                + ", entryTime=" + entryTime
                + ", exitTime=" + exitTime + "}";
    }
}
