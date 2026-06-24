package com.danilgordienko.parking_backend.dao;

import com.danilgordienko.parking_backend.model.Car;
import com.danilgordienko.parking_backend.model.CarWithOwner;
import com.danilgordienko.parking_backend.model.dto.CarWithOwnerNameDto;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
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
        KeyHolder keyHolder = new GeneratedKeyHolder();
        LocalDateTime createdAt = LocalDateTime.now();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(
                    "INSERT INTO cars (number, brand, owner_id, created_at) VALUES (?, ?, ?, ?)",
                    PreparedStatement.RETURN_GENERATED_KEYS
            );
            ps.setString(1, car.getNumber());
            ps.setString(2, car.getBrand());
            ps.setLong(3, car.getOwnerId());
            ps.setObject(4, createdAt);
            return ps;
        }, keyHolder);

        Number generatedId = (Number) keyHolder.getKeys().get("id");
        car.setId(generatedId.longValue());
        car.setCreatedAt(createdAt);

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
