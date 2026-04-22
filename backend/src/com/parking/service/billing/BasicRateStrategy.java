package com.parking.service.billing;

/**
 * Default billing strategy: flat base price + per-minute rate.
 *
 * Formula:
 *   totalAmount = BASE_PRICE + (RATE_PER_MINUTE * durationMinutes)
 *
 * The minimum charge is always at least BASE_PRICE (even for 0-minute stays).
 *
 * All pricing constants are centralised here — no magic numbers elsewhere.
 * To change rates, modify these constants (or load them from DB/config in a future phase).
 */
public class BasicRateStrategy implements BillingStrategy {

    /** Fixed entry charge applied to every session. */
    private static final double BASE_PRICE = 20.0;

    /** Additional charge per minute of parking. */
    private static final double RATE_PER_MINUTE = 2.0;

    @Override
    public double calculateCharge(long durationMinutes) {
        if (durationMinutes < 0) {
            throw new IllegalArgumentException("Duration cannot be negative: " + durationMinutes);
        }
        return BASE_PRICE + (RATE_PER_MINUTE * durationMinutes);
    }

    // --- Accessors for display / logging purposes ---

    public static double getBasePrice()      { return BASE_PRICE; }
    public static double getRatePerMinute()  { return RATE_PER_MINUTE; }
}
