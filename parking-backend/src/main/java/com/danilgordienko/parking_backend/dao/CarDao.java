package com.danilgordienko.parking_backend.dao;

import com.danilgordienko.parking_backend.model.Car;
import com.danilgordienko.parking_backend.model.CarWithOwner;
import com.danilgordienko.parking_backend.model.dto.CarWithOwnerNameDto;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class CarDao {

    private final JdbcTemplate jdbcTemplate;

    public List<Car> getAllCars() {
        return jdbcTemplate.query("SELECT * FROM cars", new BeanPropertyRowMapper<>(Car.class));
    }

    public List<CarWithOwner> getAllCarsWithOwners(int page, int size) {
        int offset = page * size;
        return jdbcTemplate.query(
                "SELECT c.id, o.full_name AS owner, c.number, c.brand " +
                        "FROM cars c " +
                        "JOIN owners o ON c.owner_id = o.id " +
                        "ORDER BY id " +
                        "LIMIT ? OFFSET ?",
                new BeanPropertyRowMapper<>(CarWithOwner.class),
                size, offset
        );
    }

    public long countCars() {
        return jdbcTemplate.queryForObject("SELECT COUNT(*) FROM cars", Long.class);
    }

    public Optional<CarWithOwnerNameDto> getCarByNumber(String number) {
        return jdbcTemplate.query(
                "SELECT c.id, o.full_name AS owner, c.number, c.brand " +
                        "FROM cars c " +
                        "JOIN owners o ON c.owner_id = o.id " +
                        "WHERE c.number = ?",
                new BeanPropertyRowMapper<>(CarWithOwnerNameDto.class), number)
                .stream()
                .findFirst();
    }

    public Optional<Car> getCarById(Long id) {
        return jdbcTemplate.query("SELECT * FROM cars WHERE id=?", new BeanPropertyRowMapper<>(Car.class), id)
                .stream()
                .findFirst();
    }

    public Car createCar(Car car) {
        jdbcTemplate.update("INSERT INTO cars (number, brand, owner_id, created_at) VALUES (?, ?, ?, ?)",
                car.getNumber(), car.getBrand(), car.getOwnerId(), LocalDateTime.now());
        return car;
    }

    public Car updateCar(Car car, Long id) {
        jdbcTemplate.update(
                "UPDATE cars SET number = ?, brand = ?, owner_id = ? WHERE id = ?",
                car.getNumber(), car.getBrand(), car.getOwnerId(), id);
        return car;
    }

    public int delete(Long id) {
        return jdbcTemplate.update("DELETE FROM cars WHERE id = ?", id);

    }
}
