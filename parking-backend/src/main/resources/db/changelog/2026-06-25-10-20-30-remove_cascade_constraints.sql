--liquibase formatted sql

--changeset danilgordienko:2026-06-25-10-20-30-remove_cascade_constraints

-- bookings.car_id
ALTER TABLE bookings
DROP CONSTRAINT fk_booking_car;

ALTER TABLE bookings
    ADD CONSTRAINT fk_booking_car
        FOREIGN KEY (car_id)
            REFERENCES cars(id);

-- bookings.spot_id
ALTER TABLE bookings
DROP CONSTRAINT fk_booking_spot;

ALTER TABLE bookings
    ADD CONSTRAINT fk_booking_spot
        FOREIGN KEY (spot_id)
            REFERENCES parking_spots(id);

-- cars.owner_id
ALTER TABLE cars
DROP CONSTRAINT fk_car_owner;

ALTER TABLE cars
    ADD CONSTRAINT fk_car_owner
        FOREIGN KEY (owner_id)
            REFERENCES owners(id);