-- =============================================================
-- Smart Parking System — Phase 1 Database Schema
-- =============================================================
-- Target:  MySQL 8.0+
-- Encoding: UTF-8
-- =============================================================

CREATE DATABASE IF NOT EXISTS parking_system
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE parking_system;

-- -------------------------------------------------------------
-- Table: users
-- -------------------------------------------------------------
DROP TABLE IF EXISTS users;

CREATE TABLE users (
    user_id  INT          NOT NULL AUTO_INCREMENT,
    username VARCHAR(50)  NOT NULL,
    password VARCHAR(100) NOT NULL,           -- stored as SHA-256 hex hash
    role     VARCHAR(10)  NOT NULL DEFAULT 'USER',

    CONSTRAINT pk_users        PRIMARY KEY (user_id),
    CONSTRAINT uq_users_uname  UNIQUE      (username),
    CONSTRAINT chk_users_role  CHECK       (role IN ('USER', 'ADMIN'))
);

-- =============================================================
-- Sample Data
-- =============================================================
-- Passwords are SHA-256 hashed. To generate the correct hashes,
-- compile and run:
--   java com.parking.util.PasswordHashGenerator
--
-- Then replace the placeholder values below with the output.
--
-- Default credentials for development:
--   john_doe / user123
--   admin    / admin123
-- =============================================================

INSERT INTO users (username, password, role) VALUES
-- john_doe / user123
('john_doe', 'e606e38b0d8c19b24cf0ee3808183162ea7cd63ff7912dbb22b5e803286b4446',  'USER'),
-- admin / admin123
('admin',    '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'ADMIN');
