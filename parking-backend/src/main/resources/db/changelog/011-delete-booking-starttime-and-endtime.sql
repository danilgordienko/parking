--liquibase formatted sql

--changeset danilgordienko:011-delete-booking-starttime-and-endtime
ALTER TABLE bookings DROP COLUMN start_time;
ALTER TABLE bookings DROP COLUMN end_time;