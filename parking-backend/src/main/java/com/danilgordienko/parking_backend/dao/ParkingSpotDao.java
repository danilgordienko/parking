package com.danilgordienko.parking_backend.dao;

import com.danilgordienko.parking_backend.model.ParkingSpot;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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
@Slf4j
public class ParkingSpotDao {

    private final JdbcTemplate jdbcTemplate;

    public List<ParkingSpot> getAllParkingSpots(int page, int size) {
        int offset = page * size;

        return jdbcTemplate.query(
                "SELECT *, ps.is_occupied AS occupied, ps.spot_number AS number " +
                        "FROM parking_spots ps " +
                        "ORDER BY ps.spot_number " +
                        "LIMIT ? OFFSET ?",
                new BeanPropertyRowMapper<>(ParkingSpot.class),
                size, offset);
    }

    public List<ParkingSpot> getAllParkingSpotsWithStatus(boolean isOccupied, int page, int size) {
        int offset = page * size;

        return jdbcTemplate.query(
                "SELECT *, ps.is_occupied AS occupied, ps.spot_number AS number " +
                        "FROM parking_spots ps " +
                        "WHERE ps.is_occupied = ? " +
                        "ORDER BY ps.spot_number " +
                        "LIMIT ? OFFSET ?",
                new BeanPropertyRowMapper<>(ParkingSpot.class),
                isOccupied, size, offset);
    }

    public long countParkingSpots() {
        return jdbcTemplate.queryForObject("SELECT COUNT(*) FROM parking_spots", Long.class);
    }

    public long countParkingSpotsWithStatus(boolean isOccupied) {
        return jdbcTemplate.queryForObject(
                "SELECT COUNT(*) " +
                    "FROM parking_spots ps " +
                    "WHERE ps.is_occupied = ?",
                Long.class, isOccupied);
    }

    public Optional<ParkingSpot> getParkingSpotById(Long id) {
        return jdbcTemplate.query(
                        "SELECT *, ps.is_occupied AS occupied, ps.spot_number AS number FROM parking_spots ps WHERE id = ?",
                        new BeanPropertyRowMapper<>(ParkingSpot.class), id)
                .stream()
                .findFirst();
    }

    public ParkingSpot createParkingSpot(ParkingSpot parkingSpot) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        LocalDateTime createdAt = LocalDateTime.now();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(
                    "INSERT INTO parking_spots (spot_number, is_occupied, created_at) VALUES (?, ?, ?)",
                    PreparedStatement.RETURN_GENERATED_KEYS
            );
            ps.setString(1, parkingSpot.getNumber());
            ps.setBoolean(2, parkingSpot.isOccupied());
            ps.setObject(3, createdAt);
            return ps;
        }, keyHolder);

        Number generatedId = (Number) keyHolder.getKeys().get("id");
        parkingSpot.setId(generatedId.longValue());
        parkingSpot.setCreatedAt(createdAt);

        return parkingSpot;
    }

    public ParkingSpot updateParkingSpot(ParkingSpot parkingSpot, Long id) {
        jdbcTemplate.update(
                "UPDATE parking_spots SET spot_number = ?, is_occupied = ? WHERE id = ?",
                parkingSpot.getNumber(),
                parkingSpot.isOccupied(),
                id);
        return parkingSpot;
    }

    public int delete(Long id) {
        return jdbcTemplate.update("DELETE FROM parking_spots WHERE id = ?", id);
    }
}