package com.parking.controller;

import com.parking.dao.impl.ParkingDAOImpl;
import com.parking.dao.impl.PaymentDAOImpl;
import com.parking.dao.impl.VehicleDAOImpl;
import com.parking.observer.ConsoleSlotStatusObserver;
import com.parking.observer.ParkingEventNotifier;
import com.parking.service.billing.BasicRateStrategy;
import com.parking.service.impl.PaymentServiceImpl;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.logging.Logger;

/**
 * HTTP entry point for vehicle exit and billing.
 *
 * Mapped to /exit — accepts POST with vehicleId.
 * On success, redirects to user-dashboard with billing summary params.
 * On failure, redirects with an error param.
 */
public class PaymentServlet extends HttpServlet {

    private static final Logger LOGGER = Logger.getLogger(PaymentServlet.class.getName());

    private PaymentController paymentController;

    @Override
    public void init() {
        ParkingEventNotifier notifier = new ParkingEventNotifier();
        notifier.registerObserver(new ConsoleSlotStatusObserver());

        paymentController = new PaymentController(
                new PaymentServiceImpl(
                        new ParkingDAOImpl(),
                        new PaymentDAOImpl(),
                        new VehicleDAOImpl(),
                        new BasicRateStrategy(),
                        notifier
                )
        );
        LOGGER.info("PaymentServlet initialised.");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String vehicleIdParam = request.getParameter("vehicleId");

        if (vehicleIdParam == null) {
            redirectWithError(request, response, "Missing vehicle ID.");
            return;
        }

        int vehicleId;
        try {
            vehicleId = Integer.parseInt(vehicleIdParam.trim());
        } catch (NumberFormatException e) {
            redirectWithError(request, response, "Invalid vehicle ID.");
            return;
        }

        String result = paymentController.handleExitVehicle(vehicleId);

        if (result.startsWith("success:")) {
            // Parse billing details from the result and pass as query params
            String payload = result.substring("success:".length());
            String encoded = URLEncoder.encode(payload, StandardCharsets.UTF_8.name());
            response.sendRedirect(
                    request.getContextPath() + "/user-dashboard.html?bill=" + encoded);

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

    private void redirectWithError(HttpServletRequest request, HttpServletResponse response,
                                   String message) throws IOException {
        String encoded = URLEncoder.encode(message, StandardCharsets.UTF_8.name());
        response.sendRedirect(
                request.getContextPath() + "/user-dashboard.html?error=" + encoded);
    }
}
