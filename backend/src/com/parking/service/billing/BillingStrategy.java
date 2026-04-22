package com.parking.service.billing;

/**
 * Strategy interface for computing parking charges.
 *
 * Follows the Strategy Pattern — the billing algorithm can be swapped
 * without modifying the PaymentService or any other layer.
 *
 * Future strategies might include:
 *   - PeakHourRateStrategy (higher rate during rush hours)
 *   - WeekendRateStrategy
 *   - SubscriptionDiscountStrategy
 *   - DynamicPricingStrategy (demand-based)
 *
 * Each strategy receives only the duration; pricing constants are owned
 * internally by the strategy implementation.
 */
public interface BillingStrategy {

    /**
     * Calculates the total parking charge.
     *
     * @param durationMinutes the rounded-up parking duration in minutes
     * @return the total charge (>= 0)
     */
    double calculateCharge(long durationMinutes);
}
