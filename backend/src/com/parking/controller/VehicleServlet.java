package com.parking.controller;

import com.parking.dao.ParkingDAO;
import com.parking.dao.impl.ParkingDAOImpl;
import com.parking.dao.impl.VehicleDAOImpl;
import com.parking.model.ParkingSession;
import com.parking.model.Vehicle;
import com.parking.service.impl.VehicleServiceImpl;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.logging.Logger;

/**
 * HTTP entry point for vehicle CRUD operations.
 *
 * Mapped to /vehicles.
 *   GET  /vehicles?userId=N          → JSON list of user's vehicles
 *   POST /vehicles  action=add       → add a new vehicle
 *   POST /vehicles  action=edit      → update an existing vehicle
 *   POST /vehicles  action=delete    → delete a vehicle
 */
public class VehicleServlet extends HttpServlet {

    private static final Logger LOGGER = Logger.getLogger(VehicleServlet.class.getName());

    private VehicleController vehicleController;
    private ParkingDAO parkingDAO;

    @Override
    public void init() {
        vehicleController = new VehicleController(
                new VehicleServiceImpl(new VehicleDAOImpl())
        );
        parkingDAO = new ParkingDAOImpl();
        LOGGER.info("VehicleServlet initialised.");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String userIdParam = request.getParameter("userId");
        if (userIdParam == null) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().print("{\"error\":\"Missing userId\"}");
            return;
        }

        int userId;
        try {
            userId = Integer.parseInt(userIdParam.trim());
        } catch (NumberFormatException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().print("{\"error\":\"Invalid userId\"}");
            return;
        }

        List<Vehicle> vehicles = vehicleController.handleListVehicles(userId);

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();
        out.print(vehiclesToJson(vehicles));
        out.flush();
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");
        if (action == null) {
            redirectWithError(response, "Missing action.");
            return;
        }

        String result;

        switch (action) {
            case "add": {
                String userIdParam = request.getParameter("userId");
                String vehicleName = request.getParameter("vehicleName");
                String licensePlate = request.getParameter("licensePlate");
                String vehicleType = request.getParameter("vehicleType");

                if (userIdParam == null || vehicleName == null || licensePlate == null || vehicleType == null) {
                    redirectWithError(response, "All fields are required.");
                    return;
                }

                int userId;
                try {
                    userId = Integer.parseInt(userIdParam.trim());
                } catch (NumberFormatException e) {
                    redirectWithError(response, "Invalid user ID.");
                    return;
                }

                result = vehicleController.handleAddVehicle(userId, vehicleName, licensePlate, vehicleType);
                break;
            }

            case "edit": {
                String vehicleIdParam = request.getParameter("vehicleId");
                String vehicleName = request.getParameter("vehicleName");
                String licensePlate = request.getParameter("licensePlate");
                String vehicleType = request.getParameter("vehicleType");

                if (vehicleIdParam == null || vehicleName == null || licensePlate == null || vehicleType == null) {
                    redirectWithError(response, "All fields are required.");
                    return;
                }

                int vehicleId;
                try {
                    vehicleId = Integer.parseInt(vehicleIdParam.trim());
                } catch (NumberFormatException e) {
                    redirectWithError(response, "Invalid vehicle ID.");
                    return;
                }

                result = vehicleController.handleEditVehicle(vehicleId, vehicleName, licensePlate, vehicleType);
                break;
            }

            case "delete": {
                String vehicleIdParam = request.getParameter("vehicleId");
                if (vehicleIdParam == null) {
                    redirectWithError(response, "Missing vehicle ID.");
                    return;
                }

                int vehicleId;
                try {
                    vehicleId = Integer.parseInt(vehicleIdParam.trim());
                } catch (NumberFormatException e) {
                    redirectWithError(response, "Invalid vehicle ID.");
                    return;
                }

                result = vehicleController.handleDeleteVehicle(vehicleId);
                break;
            }

            default:
                redirectWithError(response, "Unknown action: " + action);
                return;
        }

        if (result.startsWith("success:")) {
            String msg = result.substring("success:".length());
            String encoded = URLEncoder.encode(msg, StandardCharsets.UTF_8.name());
            response.sendRedirect(request.getContextPath() + "/user-dashboard.html?info=" + encoded);
        } else {
            String msg = result.substring("error:".length());
            redirectWithError(response, msg);
        }
    }

    private void redirectWithError(HttpServletResponse response, String message) throws IOException {
        String encoded = URLEncoder.encode(message, StandardCharsets.UTF_8.name());
        response.sendRedirect("/user-dashboard.html?error=" + encoded);
    }

    private String vehiclesToJson(List<Vehicle> vehicles) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < vehicles.size(); i++) {
            Vehicle v = vehicles.get(i);
            if (i > 0) sb.append(",");

            // Check for active parking session
            boolean parked = false;
            int slotId = 0;
            int sessionId = 0;
            long entryTime = 0;
            try {
                ParkingSession active = parkingDAO.getActiveSessionByVehicleId(v.getVehicleId());
                if (active != null) {
                    parked = true;
                    slotId = active.getSlotId();
                    sessionId = active.getSessionId();
                    entryTime = active.getEntryTime();
                }
            } catch (Exception e) {
                LOGGER.warning("Could not check parking status for vehicle " + v.getVehicleId());
            }

            sb.append("{\"vehicleId\":").append(v.getVehicleId())
              .append(",\"userId\":").append(v.getUserId())
              .append(",\"vehicleName\":\"").append(escapeJson(v.getVehicleName())).append("\"")
              .append(",\"licensePlate\":\"").append(escapeJson(v.getLicensePlate())).append("\"")
              .append(",\"vehicleType\":\"").append(v.getVehicleType().name()).append("\"")
              .append(",\"parked\":").append(parked)
              .append(",\"slotId\":").append(slotId)
              .append(",\"sessionId\":").append(sessionId)
              .append(",\"entryTime\":").append(entryTime)
              .append("}");
        }
        return sb.append("]").toString();
    }

    private String escapeJson(String input) {
        if (input == null) return "";
        return input.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
