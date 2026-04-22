package com.parking.controller;

import com.parking.dao.impl.AdminDAOImpl;
import com.parking.model.ParkingReportDTO;
import com.parking.model.ParkingSession;
import com.parking.model.ParkingSlot;
import com.parking.model.Payment;
import com.parking.service.impl.AdminServiceImpl;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.logging.Logger;

/**
 * HTTP entry point for admin dashboard API.
 *
 * Mapped to /admin — serves JSON-like data via query parameter {@code view}.
 *
 * Endpoints:
 *   GET /admin?view=slots           → all parking slots
 *   GET /admin?view=active          → active parking sessions
 *   GET /admin?view=reports         → completed parking logs with payments
 *   GET /admin?view=payments        → all payment records
 *   GET /admin?view=all             → everything (default for dashboard load)
 *   GET /admin                      → redirects to admin-dashboard.html
 *
 * Response format: HTML table fragments injected via JavaScript fetch,
 * or full JSON for future API consumers.
 */
public class AdminServlet extends HttpServlet {

    private static final Logger LOGGER = Logger.getLogger(AdminServlet.class.getName());

    private AdminController adminController;

    @Override
    public void init() {
        adminController = new AdminController(
                new AdminServiceImpl(new AdminDAOImpl())
        );
        LOGGER.info("AdminServlet initialised.");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String view = request.getParameter("view");

        // No view param → redirect to dashboard page
        if (view == null || view.isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/admin-dashboard.html");
            return;
        }

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();

        switch (view) {
            case "slots":
                out.print(slotsToJson(adminController.handleViewSlots()));
                break;
            case "active":
                out.print(sessionsToJson(adminController.handleViewActiveSessions()));
                break;
            case "reports":
                out.print(reportsToJson(adminController.handleViewReports()));
                break;
            case "payments":
                out.print(paymentsToJson(adminController.handleViewPayments()));
                break;
            case "all":
                out.print(allToJson(
                        adminController.handleViewSlots(),
                        adminController.handleViewActiveSessions(),
                        adminController.handleViewReports(),
                        adminController.handleViewPayments()
                ));
                break;
            default:
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.print("{\"error\":\"Unknown view: " + escapeJson(view) + "\"}");
        }
        out.flush();
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");
        if (action == null) {
            redirectAdmin(response, null, "Missing action.");
            return;
        }

        String result;

        switch (action) {
            case "deleteLog": {
                int sessionId = parseIntParam(request, "sessionId");
                if (sessionId < 0) { redirectAdmin(response, null, "Invalid session ID."); return; }
                result = adminController.handleDeleteLog(sessionId);
                break;
            }
            case "deletePayment": {
                int paymentId = parseIntParam(request, "paymentId");
                if (paymentId < 0) { redirectAdmin(response, null, "Invalid payment ID."); return; }
                result = adminController.handleDeletePayment(paymentId);
                break;
            }
            case "editLog": {
                int sessionId = parseIntParam(request, "sessionId");
                double amount = parseDoubleParam(request, "amount");
                if (sessionId < 0 || amount < 0) { redirectAdmin(response, null, "Invalid parameters."); return; }
                result = adminController.handleEditLog(sessionId, amount);
                break;
            }
            case "editPayment": {
                int paymentId = parseIntParam(request, "paymentId");
                double amount = parseDoubleParam(request, "amount");
                if (paymentId < 0 || amount < 0) { redirectAdmin(response, null, "Invalid parameters."); return; }
                result = adminController.handleEditPayment(paymentId, amount);
                break;
            }
            case "deleteAllLogs": {
                result = adminController.handleDeleteAllLogs();
                break;
            }
            case "deleteAllPayments": {
                result = adminController.handleDeleteAllPayments();
                break;
            }
            default:
                redirectAdmin(response, null, "Unknown action.");
                return;
        }

        if (result.startsWith("success:")) {
            redirectAdmin(response, result.substring(8), null);
        } else {
            redirectAdmin(response, null, result.substring(6));
        }
    }

    private void redirectAdmin(HttpServletResponse response, String info, String error) throws IOException {
        String url = "/admin-dashboard.html";
        if (info != null) {
            url += "?info=" + URLEncoder.encode(info, StandardCharsets.UTF_8.name());
        } else if (error != null) {
            url += "?error=" + URLEncoder.encode(error, StandardCharsets.UTF_8.name());
        }
        response.sendRedirect(url);
    }

    private int parseIntParam(HttpServletRequest req, String name) {
        try { return Integer.parseInt(req.getParameter(name).trim()); }
        catch (Exception e) { return -1; }
    }

    private double parseDoubleParam(HttpServletRequest req, String name) {
        try { return Double.parseDouble(req.getParameter(name).trim()); }
        catch (Exception e) { return -1; }
    }

    // --- JSON serialisation helpers ---

    private String slotsToJson(List<ParkingSlot> slots) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < slots.size(); i++) {
            ParkingSlot s = slots.get(i);
            if (i > 0) sb.append(",");
            sb.append("{\"slotId\":").append(s.getSlotId())
              .append(",\"vehicleType\":\"").append(s.getVehicleType()).append("\"")
              .append(",\"isOccupied\":").append(s.isOccupied())
              .append("}");
        }
        return sb.append("]").toString();
    }

    private String sessionsToJson(List<ParkingSession> sessions) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < sessions.size(); i++) {
            ParkingSession s = sessions.get(i);
            if (i > 0) sb.append(",");
            sb.append("{\"sessionId\":").append(s.getSessionId())
              .append(",\"vehicleId\":").append(s.getVehicleId())
              .append(",\"slotId\":").append(s.getSlotId())
              .append(",\"entryTime\":").append(s.getEntryTime())
              .append(",\"entryTimeFormatted\":\"").append(formatTime(s.getEntryTime())).append("\"")
              .append("}");
        }
        return sb.append("]").toString();
    }

    private String reportsToJson(List<ParkingReportDTO> reports) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < reports.size(); i++) {
            ParkingReportDTO r = reports.get(i);
            if (i > 0) sb.append(",");
            sb.append("{\"sessionId\":").append(r.getSessionId())
              .append(",\"paymentId\":").append(r.getPaymentId())
              .append(",\"vehicleId\":").append(r.getVehicleId())
              .append(",\"slotId\":").append(r.getSlotId())
              .append(",\"entryTime\":").append(r.getEntryTime())
              .append(",\"exitTime\":").append(r.getExitTime())
              .append(",\"entryTimeFormatted\":\"").append(formatTime(r.getEntryTime())).append("\"")
              .append(",\"exitTimeFormatted\":\"").append(formatTime(r.getExitTime())).append("\"")
              .append(",\"durationMinutes\":").append(r.getDurationMinutes())
              .append(",\"amountPaid\":").append(String.format("%.2f", r.getAmountPaid()))
              .append("}");
        }
        return sb.append("]").toString();
    }

    private String paymentsToJson(List<Payment> payments) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < payments.size(); i++) {
            Payment p = payments.get(i);
            if (i > 0) sb.append(",");
            sb.append("{\"paymentId\":").append(p.getPaymentId())
              .append(",\"sessionId\":").append(p.getSessionId())
              .append(",\"slotId\":").append(p.getSlotId())
              .append(",\"licensePlate\":\"").append(escapeJson(p.getLicensePlate())).append("\"")
              .append(",\"amount\":").append(String.format("%.2f", p.getAmount()))
              .append(",\"durationMinutes\":").append(p.getDurationMinutes())
              .append(",\"entryTime\":").append(p.getEntryTime())
              .append(",\"exitTime\":").append(p.getExitTime())
              .append(",\"entryTimeFormatted\":\"").append(formatTime(p.getEntryTime())).append("\"")
              .append(",\"exitTimeFormatted\":\"").append(formatTime(p.getExitTime())).append("\"")
              .append("}");
        }
        return sb.append("]").toString();
    }

    private String allToJson(List<ParkingSlot> slots,
                             List<ParkingSession> sessions,
                             List<ParkingReportDTO> reports,
                             List<Payment> payments) {
        return "{\"slots\":" + slotsToJson(slots)
                + ",\"activeSessions\":" + sessionsToJson(sessions)
                + ",\"reports\":" + reportsToJson(reports)
                + ",\"payments\":" + paymentsToJson(payments) + "}";
    }

    private String formatTime(long epochMs) {
        if (epochMs <= 0) return "\u2014";
        return new SimpleDateFormat("yyyy-MM-dd HH:mm").format(new Date(epochMs));
    }

    private String escapeJson(String input) {
        if (input == null) return "";
        return input.replace("\\", "\\\\")
                    .replace("\"", "\\\"")
                    .replace("\n", "\\n")
                    .replace("\r", "\\r");
    }
}
