-- =============================================================
-- Smart Parking System — Phase 4 Schema Additions
-- Run AFTER phase3 schema (parking_sessions must exist)
-- Target: MySQL 8.0+
-- =============================================================

USE parking_system;

-- -------------------------------------------------------------
-- Phase 4: payments
-- One-to-one with parking_sessions (one payment per session)
-- -------------------------------------------------------------
DROP TABLE IF EXISTS payments;

CREATE TABLE payments (
    payment_id       INT    NOT NULL AUTO_INCREMENT,
    session_id       INT    NOT NULL,
    amount           DOUBLE NOT NULL,
    duration_minutes BIGINT NOT NULL,
    entry_time       BIGINT NOT NULL,
    exit_time        BIGINT NOT NULL,

    CONSTRAINT pk_payments          PRIMARY KEY (payment_id),
    CONSTRAINT uq_payments_session  UNIQUE      (session_id),   -- prevents double-billing at DB level
    CONSTRAINT fk_payments_session  FOREIGN KEY (session_id) REFERENCES parking_sessions(session_id)
);

-- Index for quick lookups by session
CREATE INDEX idx_payments_session ON payments (session_id);
