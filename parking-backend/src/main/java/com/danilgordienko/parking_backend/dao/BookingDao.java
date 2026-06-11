package com.danilgordienko.parking_backend.dao;

import com.danilgordienko.parking_backend.model.Booking;
import com.danilgordienko.parking_backend.model.Car;
import com.danilgordienko.parking_backend.model.dto.BookingDetailsDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class BookingDao {

    private final JdbcTemplate jdbcTemplate;
    private final NamedParameterJdbcTemplate namedParameterJdbcTemplate;

    public List<BookingDetailsDto> getAllBookings() {
        return jdbcTemplate.query(
                    "SELECT b.*, ps.spot_number AS spot, c.number AS car " +
                        "FROM bookings b " +
                        "JOIN parking_spots ps ON b.spot_id = ps.id " +
                        "JOIN cars c ON b.car_id = c.id",
                new BeanPropertyRowMapper<>(BookingDetailsDto.class));
    }

    public List<BookingDetailsDto> getBookingWithQuery(String number, String name) {
        StringBuilder sql = new StringBuilder("""
        SELECT b.*, c.number AS car, o.full_name, ps.spot_number AS spot
        FROM bookings b
        JOIN cars c ON b.car_id = c.id
        JOIN owners o ON c.owner_id = o.id
        JOIN parking_spots ps ON b.spot_id = ps.id
        WHERE 1=1
    """);

        MapSqlParameterSource params = new MapSqlParameterSource();

        if (number != null && !number.trim().isEmpty()) {
            sql.append(" AND c.number = :number");
            params.addValue("number", number);
        }

        if (name != null && !name.trim().isEmpty()) {
            sql.append(" AND o.full_name = :name");
            params.addValue("name", name);
        }

        return namedParameterJdbcTemplate.query(
                sql.toString(),
                params,
                new BeanPropertyRowMapper<>(BookingDetailsDto.class)
        );
    }
    public Booking createBooking(Booking booking) {
        jdbcTemplate.update("INSERT INTO bookings (car_id, spot_id, paid, active, created_at) VALUES (?, ?, ?, ?, ?)",
                booking.getCarId(), booking.getSpotId(), false, true, LocalDateTime.now());
        return booking;
    }

    public void releaseBooking(Long id) {
        jdbcTemplate.update(
                "UPDATE bookings SET active = ? WHERE id = ?",
                false, id);
    }

    public void payBooking(Long id) {
        jdbcTemplate.update(
                "UPDATE bookings SET paid = ? WHERE id = ?",
                true, id);
    }

    public Long getSpotId(Long id) {
        return jdbcTemplate.queryForObject("SELECT b.spot_id FROM bookings b WHERE b.id = ?", Long.class, id);
    }
}
