import com.parking.controller.AdminController;
import com.parking.dao.AdminDAO;
import com.parking.model.*;
import com.parking.service.AdminService;
import com.parking.service.impl.AdminServiceImpl;

import java.util.*;

/**
 * Offline smoke-test for Phase 5 (Admin Dashboard, Monitoring & Reports).
 * Uses stub DAO — no database required.
 */
public class Phase5SmokeTest {

    static int pass = 0, fail = 0;

    static void check(String name, boolean ok) {
        if (ok) { pass++; System.out.println("  PASS  " + name); }
        else    { fail++; System.out.println("  FAIL  " + name); }
    }

    /* -------- Stub DAO -------- */

    static class StubAdminDAO implements AdminDAO {
        boolean returnEmpty = false;

        @Override
        public List<ParkingSlot> getAllSlots() {
            if (returnEmpty) return Collections.emptyList();
            return Arrays.asList(
                    new ParkingSlot(1, VehicleType.BIKE, false),
                    new ParkingSlot(2, VehicleType.CAR, true),
                    new ParkingSlot(3, VehicleType.CAR, false),
                    new ParkingSlot(4, VehicleType.TRUCK, true)
            );
        }

        @Override
        public List<ParkingSession> getActiveSessions() {
            if (returnEmpty) return Collections.emptyList();
            return Arrays.asList(
                    new ParkingSession(10, 1, 2, System.currentTimeMillis() - 600000, null),
                    new ParkingSession(11, 3, 4, System.currentTimeMillis() - 300000, null)
            );
        }

        @Override
        public List<ParkingReportDTO> getParkingHistory() {
            if (returnEmpty) return Collections.emptyList();
            long now = System.currentTimeMillis();
            return Arrays.asList(
                    new ParkingReportDTO(1, 2, now - 3600000, now - 1800000, 30, 80.0),
                    new ParkingReportDTO(2, 3, now - 7200000, now - 3600000, 60, 140.0)
            );
        }

        @Override
        public List<Payment> getAllPayments() {
            if (returnEmpty) return Collections.emptyList();
            long now = System.currentTimeMillis();
            return Arrays.asList(
                    new Payment(100, 10, 80.0, 30, now - 3600000, now - 1800000),
                    new Payment(101, 11, 140.0, 60, now - 7200000, now - 3600000)
            );
        }
    }

    /* -------- Failing DAO -------- */

    static class FailingAdminDAO implements AdminDAO {
        public List<ParkingSlot> getAllSlots() throws Exception { throw new Exception("DB down"); }
        public List<ParkingSession> getActiveSessions() throws Exception { throw new Exception("DB down"); }
        public List<ParkingReportDTO> getParkingHistory() throws Exception { throw new Exception("DB down"); }
        public List<Payment> getAllPayments() throws Exception { throw new Exception("DB down"); }
    }

    public static void main(String[] args) {
        System.out.println("===== Phase 5 Smoke Test =====\n");

        // --- Test 1: Service layer with data ---
        StubAdminDAO dao = new StubAdminDAO();
        AdminServiceImpl service = new AdminServiceImpl(dao);
        AdminController controller = new AdminController(service);

        List<ParkingSlot> slots = controller.handleViewSlots();
        check("handleViewSlots returns 4 slots", slots.size() == 4);

        List<ParkingSession> active = controller.handleViewActiveSessions();
        check("handleViewActiveSessions returns 2 sessions", active.size() == 2);
        check("Active sessions have null exitTime", active.get(0).getExitTime() == null);

        List<ParkingReportDTO> reports = controller.handleViewReports();
        check("handleViewReports returns 2 records", reports.size() == 2);
        check("Report DTO has correct duration", reports.get(0).getDurationMinutes() == 30);
        check("Report DTO has correct amount", Math.abs(reports.get(0).getAmountPaid() - 80.0) < 0.01);

        List<Payment> payments = controller.handleViewPayments();
        check("handleViewPayments returns 2 payments", payments.size() == 2);
        check("Payment has correct sessionId", payments.get(0).getSessionId() == 10);

        // --- Test 2: Empty results ---
        dao.returnEmpty = true;
        check("Empty slots list returns size 0", controller.handleViewSlots().isEmpty());
        check("Empty sessions list returns size 0", controller.handleViewActiveSessions().isEmpty());
        check("Empty reports list returns size 0", controller.handleViewReports().isEmpty());
        check("Empty payments list returns size 0", controller.handleViewPayments().isEmpty());

        // --- Test 3: Controller handles DAO errors gracefully ---
        AdminController failCtrl = new AdminController(
                new AdminServiceImpl(new FailingAdminDAO()));
        check("Slots error returns empty list (no crash)", failCtrl.handleViewSlots().isEmpty());
        check("Sessions error returns empty list (no crash)", failCtrl.handleViewActiveSessions().isEmpty());
        check("Reports error returns empty list (no crash)", failCtrl.handleViewReports().isEmpty());
        check("Payments error returns empty list (no crash)", failCtrl.handleViewPayments().isEmpty());

        // --- Test 4: DTO field validation ---
        ParkingReportDTO dto = new ParkingReportDTO();
        dto.setVehicleId(5);
        dto.setSlotId(3);
        dto.setEntryTime(1000L);
        dto.setExitTime(2000L);
        dto.setDurationMinutes(17);
        dto.setAmountPaid(54.0);
        check("DTO getters match setters",
                dto.getVehicleId() == 5
                && dto.getSlotId() == 3
                && dto.getEntryTime() == 1000L
                && dto.getExitTime() == 2000L
                && dto.getDurationMinutes() == 17
                && Math.abs(dto.getAmountPaid() - 54.0) < 0.01);

        System.out.println("\n===== Results: " + pass + " passed, " + fail + " failed =====");
        System.exit(fail > 0 ? 1 : 0);
    }
}
