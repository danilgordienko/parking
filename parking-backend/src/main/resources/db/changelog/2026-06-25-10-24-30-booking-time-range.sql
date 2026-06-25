--liquibase formatted sql

--changeset danilgordienko:2026-06-25-10-24-30-booking-time-range

ALTER TABLE bookings
    ADD COLUMN start_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP;

ALTER TABLE bookings
    ADD COLUMN end_time TIMESTAMP;

ALTER TABLE bookings
    ADD CONSTRAINT chk_booking_time_range
        CHECK (end_time > start_time);