package com.danilgordienko.parking_backend.dao;

import com.danilgordienko.parking_backend.model.ParkingSpot;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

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

    public long countParkingSpots() {
        return jdbcTemplate.queryForObject("SELECT COUNT(*) FROM parking_spots", Long.class);
    }

    public Optional<ParkingSpot> getParkingSpotById(Long id) {
        return jdbcTemplate.query(
                        "SELECT *, ps.is_occupied AS occupied, ps.spot_number AS number FROM parking_spots ps WHERE id = ?",
                        new BeanPropertyRowMapper<>(ParkingSpot.class), id)
                .stream()
                .findFirst();
    }

    public ParkingSpot createParkingSpot(ParkingSpot parkingSpot) {
        jdbcTemplate.update(
                "INSERT INTO parking_spots (spot_number, is_occupied, created_at) VALUES (?, ?, ?)",
                parkingSpot.getNumber(),
                parkingSpot.isOccupied(),
                LocalDateTime.now());
        return parkingSpot;
    }

    public ParkingSpot updateParkingSpot(ParkingSpot parkingSpot, Long id) {
        int a = jdbcTemplate.update(
                "UPDATE parking_spots SET spot_number = ?, is_occupied = ? WHERE id = ?",
                parkingSpot.getNumber(),
                parkingSpot.isOccupied(),
                id);
        log.info("a " + a + " a " + parkingSpot.isOccupied());
        return parkingSpot;
    }

    public int delete(Long id) {
        return jdbcTemplate.update("DELETE FROM parking_spots WHERE id = ?", id);
    }
}