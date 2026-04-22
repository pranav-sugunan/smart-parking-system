package com.parking.model;

/**
 * Represents a completed billing transaction for a parking session.
 *
 * One-to-one relationship with ParkingSession — each session produces
 * at most one Payment record (enforced in the service layer).
 *
 * Extensibility for future phases:
 *   - Add paymentMethod (enum: CASH, UPI, CARD)
 *   - Add paymentStatus (enum: PENDING, COMPLETED, REFUNDED)
 *   - Add discountAmount, taxAmount for financial reporting
 */
public class Payment {

    private int paymentId;
    private int sessionId;
    private double amount;
    private long durationMinutes;
    private long entryTime;   // epoch ms — copied from session for receipt display
    private long exitTime;    // epoch ms

    public Payment() {}

    public Payment(int paymentId, int sessionId, double amount,
                   long durationMinutes, long entryTime, long exitTime) {
        this.paymentId       = paymentId;
        this.sessionId       = sessionId;
        this.amount          = amount;
        this.durationMinutes = durationMinutes;
        this.entryTime       = entryTime;
        this.exitTime        = exitTime;
    }

    // --- Getters & Setters ---

    public int getPaymentId()                  { return paymentId; }
    public void setPaymentId(int paymentId)    { this.paymentId = paymentId; }

    public int getSessionId()                  { return sessionId; }
    public void setSessionId(int sessionId)    { this.sessionId = sessionId; }

    public double getAmount()                  { return amount; }
    public void setAmount(double amount)       { this.amount = amount; }

    public long getDurationMinutes()                       { return durationMinutes; }
    public void setDurationMinutes(long durationMinutes)   { this.durationMinutes = durationMinutes; }

    public long getEntryTime()                 { return entryTime; }
    public void setEntryTime(long entryTime)   { this.entryTime = entryTime; }

    public long getExitTime()                  { return exitTime; }
    public void setExitTime(long exitTime)     { this.exitTime = exitTime; }

    // --- Additional fields for display (not always populated) ---

    private int slotId;
    private String licensePlate;

    public int getSlotId()                         { return slotId; }
    public void setSlotId(int slotId)              { this.slotId = slotId; }

    public String getLicensePlate()                     { return licensePlate; }
    public void setLicensePlate(String licensePlate)    { this.licensePlate = licensePlate; }

    @Override
    public String toString() {
        return "Payment{paymentId=" + paymentId
                + ", sessionId=" + sessionId
                + ", amount=" + amount
                + ", durationMinutes=" + durationMinutes
                + ", entryTime=" + entryTime
                + ", exitTime=" + exitTime + "}";
    }
}
