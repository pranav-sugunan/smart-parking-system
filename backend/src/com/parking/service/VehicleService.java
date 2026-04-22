package com.parking.service;

import com.parking.model.Vehicle;

import java.util.List;

/**
 * Service interface for vehicle registration operations.
 */
public interface VehicleService {

    List<Vehicle> getVehiclesByUser(int userId) throws Exception;

    void addVehicle(Vehicle vehicle) throws Exception;

    void updateVehicle(Vehicle vehicle) throws Exception;

    void deleteVehicle(int vehicleId) throws Exception;
}
