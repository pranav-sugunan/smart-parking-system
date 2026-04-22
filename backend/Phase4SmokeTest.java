import com.parking.model.*;
import com.parking.service.billing.*;
import com.parking.service.*;
import com.parking.service.impl.*;
import com.parking.dao.*;
import com.parking.dao.impl.*;
import com.parking.controller.*;
import com.parking.exception.*;
import com.parking.observer.*;

/**
 * Offline smoke-test for Phase 4 (Billing & Exit).
 * Uses stub DAOs — no database required.
 */
public class Phase4SmokeTest {

    static int pass = 0, fail = 0;

    static void check(String name, boolean ok) {
        if (ok) { pass++; System.out.println("  PASS  " + name); }
        else    { fail++; System.out.println("  FAIL  " + name); }
    }

    /* -------- stub DAOs -------- */

    static class StubParkingDAO implements ParkingDAO {
        ParkingSession active;   // set externally
        boolean slotFreed = false;
        boolean sessionUpdated = false;

        public ParkingSlot findAvailableSlotByType(VehicleType t) { return null; }
        public void updateSlotStatus(int slotId, boolean occupied) { slotFreed = !occupied; }
        public void createParkingSession(ParkingSession s) {}
        public ParkingSession getActiveSessionByVehicleId(int vehicleId) { return active; }
        public void updateParkingSession(ParkingSession s) { sessionUpdated = true; }
    }

    static class StubPaymentDAO implements PaymentDAO {
        Payment saved = null;
        Payment existing = null;  // set to simulate duplicate

        public void savePayment(Payment p) { p.setPaymentId(100); saved = p; }
        public Payment getPaymentBySessionId(int sessionId) { return existing; }
    }

    static class StubVehicleDAO implements VehicleDAO {
        public Vehicle findById(int id) {
            Vehicle v = new Vehicle();
            v.setVehicleId(id);
            v.setUserId(1);
            v.setLicensePlate("KA-01-1234");
            v.setVehicleName("TestCar");
            v.setVehicleType(VehicleType.CAR);
            return v;
        }
        public java.util.List<Vehicle> findByUserId(int userId) { return java.util.Collections.emptyList(); }
    }

    public static void main(String[] args) throws Exception {
        System.out.println("===== Phase 4 Smoke Test =====\n");

        // --- Test 1: BasicRateStrategy calculation ---
        BillingStrategy strategy = new BasicRateStrategy();
        double charge5 = strategy.calculateCharge(5);  // 20 + 2*5 = 30
        check("BasicRateStrategy 5 min => 30.0", Math.abs(charge5 - 30.0) < 0.01);

        double charge0 = strategy.calculateCharge(0);  // 20 + 0 = 20
        check("BasicRateStrategy 0 min => 20.0 (base only)", Math.abs(charge0 - 20.0) < 0.01);

        double charge60 = strategy.calculateCharge(60); // 20 + 120 = 140
        check("BasicRateStrategy 60 min => 140.0", Math.abs(charge60 - 140.0) < 0.01);

        // --- Test 2: Successful exit flow ---
        StubParkingDAO parkDAO = new StubParkingDAO();
        StubPaymentDAO payDAO = new StubPaymentDAO();
        ParkingEventNotifier notifier = new ParkingEventNotifier();

        // Track observer calls
        final boolean[] observerCalled = {false};
        notifier.registerObserver(event -> observerCalled[0] = true);

        long now = System.currentTimeMillis();
        ParkingSession session = new ParkingSession();
        session.setSessionId(10);
        session.setVehicleId(1);
        session.setSlotId(5);
        session.setEntryTime(now - 300_000); // 5 minutes ago
        session.setExitTime(null);
        parkDAO.active = session;

        PaymentServiceImpl svc = new PaymentServiceImpl(parkDAO, payDAO, new StubVehicleDAO(), strategy, notifier);
        Payment result = svc.processExit(1);

        check("Exit returns Payment object", result != null);
        check("Payment amount for ~5 min",   result != null && result.getAmount() >= 28.0);
        check("Slot freed after exit",        parkDAO.slotFreed);
        check("Session updated after exit",   parkDAO.sessionUpdated);
        check("Observer notified on exit",    observerCalled[0]);
        check("Payment saved via DAO",        payDAO.saved != null);

        // --- Test 3: No active session ---
        StubParkingDAO emptyDAO = new StubParkingDAO(); // active is null
        PaymentServiceImpl svc2 = new PaymentServiceImpl(emptyDAO, new StubPaymentDAO(), new StubVehicleDAO(), strategy, notifier);
        boolean gotNoSession = false;
        try { svc2.processExit(99); }
        catch (NoActiveSessionException e) { gotNoSession = true; }
        check("No active session throws NoActiveSessionException", gotNoSession);

        // --- Test 4: Duplicate payment prevention ---
        StubParkingDAO parkDAO3 = new StubParkingDAO();
        parkDAO3.active = session;
        StubPaymentDAO payDAO3 = new StubPaymentDAO();
        payDAO3.existing = new Payment(); // simulate existing payment
        PaymentServiceImpl svc3 = new PaymentServiceImpl(parkDAO3, payDAO3, new StubVehicleDAO(), strategy, notifier);
        boolean gotDuplicate = false;
        try { svc3.processExit(1); }
        catch (PaymentAlreadyProcessedException e) { gotDuplicate = true; }
        check("Duplicate payment throws PaymentAlreadyProcessedException", gotDuplicate);

        // --- Test 5: PaymentController integration ---
        // Reset stubs
        StubParkingDAO parkDAO4 = new StubParkingDAO();
        parkDAO4.active = session;
        StubPaymentDAO payDAO4 = new StubPaymentDAO();
        PaymentServiceImpl svc4 = new PaymentServiceImpl(parkDAO4, payDAO4, new StubVehicleDAO(), strategy, new ParkingEventNotifier());
        PaymentController ctrl = new PaymentController(svc4);
        String out = ctrl.handleExitVehicle(1);
        check("Controller returns success prefix", out != null && out.startsWith("success:"));
        check("Controller result has amount",      out != null && out.contains("amount="));

        System.out.println("\n===== Results: " + pass + " passed, " + fail + " failed =====");
        System.exit(fail > 0 ? 1 : 0);
    }
}
