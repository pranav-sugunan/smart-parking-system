package com.parking.model;

/**
 * Classifies vehicles for slot-matching purposes.
 *
 * The enum value is persisted as a VARCHAR in the database.
 * Adding a new type here automatically extends slot allocation
 * (as long as corresponding slots exist in parking_slots).
 */
public enum VehicleType {
    BIKE,
    CAR,
    TRUCK
}
