-- =============================================================
-- Smart Parking System — Phase 3 Schema Additions
-- Run AFTER phase1_schema.sql (users table must already exist)
-- Target: MySQL 8.0+
-- =============================================================

USE parking_system;

-- -------------------------------------------------------------
-- Phase 2 dependency: vehicles table
-- (Create if Phase 2 hasn't been run yet)
-- -------------------------------------------------------------
CREATE TABLE IF NOT EXISTS vehicles (
    vehicle_id    INT          NOT NULL AUTO_INCREMENT,
    user_id       INT          NOT NULL,
    license_plate VARCHAR(20)  NOT NULL,
    vehicle_name  VARCHAR(50),
    vehicle_type  VARCHAR(20)  NOT NULL,

    CONSTRAINT pk_vehicles          PRIMARY KEY (vehicle_id),
    CONSTRAINT uq_vehicles_plate    UNIQUE      (license_plate),
    CONSTRAINT chk_vehicles_type    CHECK       (vehicle_type IN ('BIKE', 'CAR', 'TRUCK')),
    CONSTRAINT fk_vehicles_user     FOREIGN KEY (user_id) REFERENCES users(user_id)
);

-- -------------------------------------------------------------
-- Phase 3: parking_slots
-- -------------------------------------------------------------
DROP TABLE IF EXISTS parking_sessions;   -- drop child first
DROP TABLE IF EXISTS parking_slots;

CREATE TABLE parking_slots (
    slot_id      INT         NOT NULL AUTO_INCREMENT,
    vehicle_type VARCHAR(20) NOT NULL,
    is_occupied  BOOLEAN     NOT NULL DEFAULT FALSE,

    CONSTRAINT pk_parking_slots       PRIMARY KEY (slot_id),
    CONSTRAINT chk_slots_vehicle_type CHECK       (vehicle_type IN ('BIKE', 'CAR', 'TRUCK'))
);

-- -------------------------------------------------------------
-- Phase 3: parking_sessions
-- -------------------------------------------------------------
CREATE TABLE parking_sessions (
    session_id INT    NOT NULL AUTO_INCREMENT,
    vehicle_id INT    NOT NULL,
    slot_id    INT    NOT NULL,
    entry_time BIGINT NOT NULL,            -- epoch ms
    exit_time  BIGINT DEFAULT NULL,        -- NULL = session still active

    CONSTRAINT pk_parking_sessions       PRIMARY KEY (session_id),
    CONSTRAINT fk_ps_vehicle             FOREIGN KEY (vehicle_id) REFERENCES vehicles(vehicle_id),
    CONSTRAINT fk_ps_slot                FOREIGN KEY (slot_id)    REFERENCES parking_slots(slot_id)
);

-- Index to speed up the frequent "find active session for vehicle" query
CREATE INDEX idx_ps_vehicle_exit ON parking_sessions (vehicle_id, exit_time);

-- =============================================================
-- Sample Data
-- =============================================================

-- Sample vehicles (depends on john_doe=1, admin=2 from Phase 1)
INSERT IGNORE INTO vehicles (user_id, license_plate, vehicle_name, vehicle_type) VALUES
(1, 'KA-01-AB-1234', 'Honda Activa',     'BIKE'),
(1, 'KA-01-CD-5678', 'Maruti Swift',     'CAR'),
(1, 'KA-01-EF-9012', 'Tata Ace Mini',    'TRUCK'),
(2, 'KA-02-GH-3456', 'Royal Enfield',    'BIKE');

-- Parking slots: 3 BIKE, 4 CAR, 2 TRUCK
INSERT INTO parking_slots (vehicle_type, is_occupied) VALUES
('BIKE',  FALSE),
('BIKE',  FALSE),
('BIKE',  FALSE),
('CAR',   FALSE),
('CAR',   FALSE),
('CAR',   FALSE),
('CAR',   FALSE),
('TRUCK', FALSE),
('TRUCK', FALSE);
