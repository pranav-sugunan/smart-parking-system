package com.parking.controller;

import com.parking.model.ParkingReportDTO;
import com.parking.model.ParkingSession;
import com.parking.model.ParkingSlot;
import com.parking.model.Payment;
import com.parking.service.AdminService;

import java.util.Collections;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Pure Java controller for admin dashboard operations.
 *
 * No HTTP or servlet dependencies — receives parsed parameters and
 * returns structured result strings. The servlet layer handles
 * HTTP translation and redirect logic.
 *
 * Result conventions:
 *   Lists are returned directly on success.
 *   Empty lists indicate "no data" (not an error).
 *   Exceptions are caught and logged; empty list returned to avoid
 *   exposing internal details to the view.
 */
public class AdminController {

    private static final Logger LOGGER = Logger.getLogger(AdminController.class.getName());

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    public List<ParkingSlot> handleViewSlots() {
        try {
            return adminService.getAllSlots();
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error fetching parking slots", e);
            return Collections.emptyList();
        }
    }

    public List<ParkingSession> handleViewActiveSessions() {
        try {
            return adminService.getActiveSessions();
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error fetching active sessions", e);
            return Collections.emptyList();
        }
    }

    public List<ParkingReportDTO> handleViewReports() {
        try {
            return adminService.getParkingHistory();
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error fetching parking history", e);
            return Collections.emptyList();
        }
    }

    public List<Payment> handleViewPayments() {
        try {
            return adminService.getAllPayments();
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error fetching payments", e);
            return Collections.emptyList();
        }
    }

    public String handleDeleteLog(int sessionId) {
        try {
            adminService.deleteSessionAndPayment(sessionId);
            return "success:Parking log deleted.";
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error deleting parking log", e);
            return "error:Failed to delete parking log.";
        }
    }

    public String handleDeletePayment(int paymentId) {
        try {
            adminService.deletePayment(paymentId);
            return "success:Payment deleted.";
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error deleting payment", e);
            return "error:Failed to delete payment.";
        }
    }

    public String handleEditPayment(int paymentId, double amount) {
        try {
            adminService.updatePaymentAmount(paymentId, amount);
            return "success:Payment updated.";
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error updating payment", e);
            return "error:Failed to update payment.";
        }
    }

    public String handleEditLog(int sessionId, double amount) {
        try {
            adminService.updateReportAmount(sessionId, amount);
            return "success:Parking log updated.";
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error updating parking log", e);
            return "error:Failed to update parking log.";
        }
    }

    public String handleDeleteAllLogs() {
        try {
            adminService.deleteAllLogs();
            return "success:All parking logs deleted.";
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error deleting all parking logs", e);
            return "error:Failed to delete all parking logs.";
        }
    }

    public String handleDeleteAllPayments() {
        try {
            adminService.deleteAllPayments();
            return "success:All payment records deleted.";
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error deleting all payments", e);
            return "error:Failed to delete all payment records.";
        }
    }
}
