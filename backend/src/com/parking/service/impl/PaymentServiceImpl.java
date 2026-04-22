package com.parking.service.impl;

import com.parking.dao.ParkingDAO;
import com.parking.dao.PaymentDAO;
import com.parking.dao.VehicleDAO;
import com.parking.exception.NoActiveSessionException;
import com.parking.exception.PaymentAlreadyProcessedException;
import com.parking.model.ParkingSession;
import com.parking.model.Payment;
import com.parking.model.Vehicle;
import com.parking.observer.ParkingEventNotifier;
import com.parking.observer.SlotStatusEvent;
import com.parking.service.PaymentService;
import com.parking.service.billing.BillingStrategy;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Core implementation of {@link PaymentService}.
 *
 * Orchestrates the full exit-and-billing flow:
 *   session lookup → duplicate guard → time computation → charge calculation
 *   → persist payment → close session → free slot → notify observers.
 *
 * Dependencies are injected via constructor (Dependency Inversion Principle).
 *
 * The billing calculation is delegated to a {@link BillingStrategy} — swap it
 * to change pricing without touching this class (Strategy Pattern).
 */
public class PaymentServiceImpl implements PaymentService {

    private static final Logger LOGGER = Logger.getLogger(PaymentServiceImpl.class.getName());

    private static final long MILLIS_PER_MINUTE = 60_000L;

    private final ParkingDAO parkingDAO;
    private final PaymentDAO paymentDAO;
    private final VehicleDAO vehicleDAO;
    private final BillingStrategy billingStrategy;
    private final ParkingEventNotifier eventNotifier;

    public PaymentServiceImpl(ParkingDAO parkingDAO,
                               PaymentDAO paymentDAO,
                               VehicleDAO vehicleDAO,
                               BillingStrategy billingStrategy,
                               ParkingEventNotifier eventNotifier) {
        this.parkingDAO       = parkingDAO;
        this.paymentDAO       = paymentDAO;
        this.vehicleDAO       = vehicleDAO;
        this.billingStrategy  = billingStrategy;
        this.eventNotifier    = eventNotifier;
    }

    @Override
    public Payment processExit(int vehicleId)
            throws NoActiveSessionException, PaymentAlreadyProcessedException, Exception {

        // 1. Fetch the active parking session
        ParkingSession session = parkingDAO.getActiveSessionByVehicleId(vehicleId);
        if (session == null) {
            throw new NoActiveSessionException(vehicleId);
        }

        // 2. Prevent double-billing
        Payment existing = paymentDAO.getPaymentBySessionId(session.getSessionId());
        if (existing != null) {
            throw new PaymentAlreadyProcessedException(session.getSessionId());
        }

        // 3. Capture exit time
        long exitTime = System.currentTimeMillis();

        // 4. Compute duration (ceiling to next full minute)
        long durationMillis  = exitTime - session.getEntryTime();
        long durationMinutes = (long) Math.ceil((double) durationMillis / MILLIS_PER_MINUTE);
        if (durationMinutes < 0) {
            // Safety: should never happen, but protect billing from negative values
            durationMinutes = 0;
        }

        // 5. Calculate charge via pluggable strategy
        double amount = billingStrategy.calculateCharge(durationMinutes);

        // 6. Create and persist the Payment record
        Payment payment = new Payment(
                0,                // paymentId — set by DB after insert
                session.getSessionId(),
                amount,
                durationMinutes,
                session.getEntryTime(),
                exitTime
        );
        paymentDAO.savePayment(payment);

        // 7. Close the session (set exitTime)
        session.setExitTime(exitTime);
        parkingDAO.updateParkingSession(session);

        // 8. Free the parking slot
        parkingDAO.updateSlotStatus(session.getSlotId(), false);

        // 9. Publish slot-freed event to observers
        notifySlotFreed(vehicleId, session.getSlotId());

        LOGGER.info(String.format(
                "Exit processed: vehicleId=%d, sessionId=%d, duration=%d min, amount=%.2f",
                vehicleId, session.getSessionId(), durationMinutes, amount));

        return payment;
    }

    // --- Private helpers ---

    private void notifySlotFreed(int vehicleId, int slotId) {
        try {
            Vehicle vehicle = vehicleDAO.findById(vehicleId);
            if (vehicle != null) {
                eventNotifier.notify(
                        new SlotStatusEvent(slotId, vehicle.getVehicleType(), false));
            }
        } catch (Exception e) {
            // Non-critical: observer failure must not roll back the billing transaction
            LOGGER.log(Level.WARNING,
                    "Could not publish slot-freed event for slotId=" + slotId, e);
        }
    }
}
