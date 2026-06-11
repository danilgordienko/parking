--liquibase formatted sql

--changeset danilgordienko:001-init

-- таблица владельцев
CREATE TABLE owners (
        id BIGSERIAL PRIMARY KEY,
        full_name VARCHAR(255) NOT NULL,
        phone VARCHAR(11) UNIQUE,
        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- таблица автомобилей
CREATE TABLE cars (
      id BIGSERIAL PRIMARY KEY,
      number VARCHAR(20) NOT NULL UNIQUE,
      brand VARCHAR(100),
      owner_id BIGINT NOT NULL,
      created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

      CONSTRAINT fk_car_owner
          FOREIGN KEY (owner_id)
              REFERENCES owners(id)
              ON DELETE CASCADE
);

-- парковочные места
CREATE TABLE parking_spots (
       id BIGSERIAL PRIMARY KEY,
       spot_number VARCHAR(20) NOT NULL UNIQUE,
       is_occupied BOOLEAN NOT NULL DEFAULT FALSE,
       created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- бронирования
CREATE TABLE bookings (
      id BIGSERIAL PRIMARY KEY,
      car_id BIGINT NOT NULL,
      spot_id BIGINT NOT NULL,
      start_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
      end_time TIMESTAMP,
      paid BOOLEAN NOT NULL DEFAULT FALSE,
      active BOOLEAN NOT NULL DEFAULT TRUE,
      created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

      CONSTRAINT fk_booking_car
          FOREIGN KEY (car_id)
              REFERENCES cars(id)
              ON DELETE CASCADE,

      CONSTRAINT fk_booking_spot
          FOREIGN KEY (spot_id)
              REFERENCES parking_spots(id)
              ON DELETE CASCADE
);

-- Индексы для поиска
CREATE INDEX idx_cars_plate_number ON cars(number);
CREATE INDEX idx_owners_full_name ON owners(full_name);
