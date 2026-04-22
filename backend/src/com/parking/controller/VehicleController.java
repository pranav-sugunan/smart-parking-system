package com.parking.controller;

import com.parking.model.Vehicle;
import com.parking.model.VehicleType;
import com.parking.service.VehicleService;

import java.util.Collections;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Pure Java controller for vehicle CRUD operations.
 * No servlet dependencies — the servlet handles HTTP translation.
 */
public class VehicleController {

    private static final Logger LOGGER = Logger.getLogger(VehicleController.class.getName());

    private final VehicleService vehicleService;

    public VehicleController(VehicleService vehicleService) {
        this.vehicleService = vehicleService;
    }

    public List<Vehicle> handleListVehicles(int userId) {
        try {
            return vehicleService.getVehiclesByUser(userId);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error listing vehicles for userId=" + userId, e);
            return Collections.emptyList();
        }
    }

    public String handleAddVehicle(int userId, String vehicleName,
                                   String licensePlate, String vehicleType) {
        try {
            VehicleType type = VehicleType.valueOf(vehicleType.toUpperCase().trim());
            Vehicle vehicle = new Vehicle();
            vehicle.setUserId(userId);
            vehicle.setVehicleName(vehicleName.trim());
            vehicle.setLicensePlate(licensePlate.trim().toUpperCase());
            vehicle.setVehicleType(type);

            vehicleService.addVehicle(vehicle);
            return "success:Vehicle added successfully.";

        } catch (IllegalArgumentException e) {
            return "error:" + e.getMessage();
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error adding vehicle", e);
            if (e.getMessage() != null && e.getMessage().contains("Duplicate")) {
                return "error:A vehicle with that license plate already exists.";
            }
            return "error:Failed to add vehicle. Please try again.";
        }
    }

    public String handleEditVehicle(int vehicleId, String vehicleName,
                                    String licensePlate, String vehicleType) {
        try {
            VehicleType type = VehicleType.valueOf(vehicleType.toUpperCase().trim());
            Vehicle vehicle = new Vehicle();
            vehicle.setVehicleId(vehicleId);
            vehicle.setVehicleName(vehicleName.trim());
            vehicle.setLicensePlate(licensePlate.trim().toUpperCase());
            vehicle.setVehicleType(type);

            vehicleService.updateVehicle(vehicle);
            return "success:Vehicle updated successfully.";

        } catch (IllegalArgumentException e) {
            return "error:" + e.getMessage();
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error editing vehicle id=" + vehicleId, e);
            return "error:Failed to update vehicle. Please try again.";
        }
    }

    public String handleDeleteVehicle(int vehicleId) {
        try {
            vehicleService.deleteVehicle(vehicleId);
            return "success:Vehicle deleted successfully.";
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error deleting vehicle id=" + vehicleId, e);
            return "error:Failed to delete vehicle. It may have active parking sessions.";
        }
    }
}
