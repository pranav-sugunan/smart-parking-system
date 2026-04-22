package com.parking.controller;

import com.parking.dao.impl.ParkingDAOImpl;
import com.parking.dao.impl.VehicleDAOImpl;
import com.parking.observer.ConsoleSlotStatusObserver;
import com.parking.observer.ParkingEventNotifier;
import com.parking.service.impl.ParkingServiceImpl;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.logging.Logger;

/**
 * HTTP entry point for parking start and end requests.
 *
 * Mapped to /parking — action parameter determines the operation.
 *
 * Expected POST parameters:
 *   action    = "start" | "end"
 *   vehicleId = integer ID of the target vehicle
 *
 * Lifecycle:
 *   init()   → wires dependencies (DAO → Service → Controller → Observer)
 *   doPost() → parses params → delegates to ParkingController → redirects
 */
public class ParkingServlet extends HttpServlet {

    private static final Logger LOGGER = Logger.getLogger(ParkingServlet.class.getName());

    private ParkingController parkingController;

    @Override
    public void init() {
        ParkingEventNotifier notifier = new ParkingEventNotifier();
        notifier.registerObserver(new ConsoleSlotStatusObserver());

        parkingController = new ParkingController(
                new ParkingServiceImpl(
                        new VehicleDAOImpl(),
                        new ParkingDAOImpl(),
                        notifier
                )
        );
        LOGGER.info("ParkingServlet initialised.");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String action    = request.getParameter("action");
        String vehicleIdParam = request.getParameter("vehicleId");

        // --- Input validation ---
        if (action == null || vehicleIdParam == null) {
            redirectWithError(request, response, "Missing required parameters.");
            return;
        }

        int vehicleId;
        try {
            vehicleId = Integer.parseInt(vehicleIdParam.trim());
        } catch (NumberFormatException e) {
            redirectWithError(request, response, "Invalid vehicle ID.");
            return;
        }

        // --- Dispatch ---
        String result;
        if ("start".equals(action)) {
            result = parkingController.handleStartParking(vehicleId);
        } else if ("end".equals(action)) {
            result = parkingController.handleEndParking(vehicleId);
        } else {
            redirectWithError(request, response, "Unknown action: " + action);
            return;
        }

        // --- Translate result to HTTP response ---
        if (result.startsWith("success:")) {
            String payload = URLEncoder.encode(
                    result.substring("success:".length()), StandardCharsets.UTF_8.name());
            response.sendRedirect(
                    request.getContextPath() + "/user-dashboard.html?info=" + payload);

        } else if ("system-error".equals(result)) {
            redirectWithError(request, response,
                    "An unexpected error occurred. Please try again.");

        } else {
            String message = result.substring("error:".length());
            redirectWithError(request, response, message);
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.sendRedirect(request.getContextPath() + "/user-dashboard.html");
    }

    // --- Private helpers ---

    private void redirectWithError(HttpServletRequest request, HttpServletResponse response,
                                   String message) throws IOException {
        String encoded = URLEncoder.encode(message, StandardCharsets.UTF_8.name());
        response.sendRedirect(
                request.getContextPath() + "/user-dashboard.html?error=" + encoded);
    }
}
