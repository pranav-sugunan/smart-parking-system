package com.parking.service.impl;

import com.parking.dao.VehicleDAO;
import com.parking.model.Vehicle;
import com.parking.service.VehicleService;

import java.util.List;
import java.util.logging.Logger;

/**
 * Implementation of {@link VehicleService}.
 *
 * Validates inputs and delegates to {@link VehicleDAO}.
 */
public class VehicleServiceImpl implements VehicleService {

    private static final Logger LOGGER = Logger.getLogger(VehicleServiceImpl.class.getName());

    private final VehicleDAO vehicleDAO;

    public VehicleServiceImpl(VehicleDAO vehicleDAO) {
        this.vehicleDAO = vehicleDAO;
    }

    @Override
    public List<Vehicle> getVehiclesByUser(int userId) throws Exception {
        return vehicleDAO.findByUserId(userId);
    }

    @Override
    public void addVehicle(Vehicle vehicle) throws Exception {
        if (vehicle.getVehicleName() == null || vehicle.getVehicleName().trim().isEmpty()) {
            throw new IllegalArgumentException("Vehicle name cannot be empty.");
        }
        if (vehicle.getLicensePlate() == null || vehicle.getLicensePlate().trim().isEmpty()) {
            throw new IllegalArgumentException("License plate cannot be empty.");
        }
        if (vehicle.getVehicleType() == null) {
            throw new IllegalArgumentException("Vehicle type must be specified.");
        }
        vehicleDAO.addVehicle(vehicle);
        LOGGER.info(() -> "Vehicle added: " + vehicle);
    }

    @Override
    public void updateVehicle(Vehicle vehicle) throws Exception {
        if (vehicle.getVehicleName() == null || vehicle.getVehicleName().trim().isEmpty()) {
            throw new IllegalArgumentException("Vehicle name cannot be empty.");
        }
        if (vehicle.getLicensePlate() == null || vehicle.getLicensePlate().trim().isEmpty()) {
            throw new IllegalArgumentException("License plate cannot be empty.");
        }
        vehicleDAO.updateVehicle(vehicle);
        LOGGER.info(() -> "Vehicle updated: " + vehicle);
    }

    @Override
    public void deleteVehicle(int vehicleId) throws Exception {
        vehicleDAO.deleteVehicle(vehicleId);
        LOGGER.info(() -> "Vehicle deleted: id=" + vehicleId);
    }
}
