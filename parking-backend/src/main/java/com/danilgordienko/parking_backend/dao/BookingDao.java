package com.danilgordienko.parking_backend.dao;

import com.danilgordienko.parking_backend.model.Booking;
import com.danilgordienko.parking_backend.model.BookingDetails;
import com.danilgordienko.parking_backend.model.Car;
import com.danilgordienko.parking_backend.model.dto.BookingDetailsDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
@Slf4j
public class BookingDao {

    private final JdbcTemplate jdbcTemplate;
    private final NamedParameterJdbcTemplate namedParameterJdbcTemplate;

    public List<BookingDetails> getAllBookings(int page, int size) {
        int offset = page * size;
        return jdbcTemplate.query(
                    "SELECT b.*, ps.spot_number AS spot, c.number AS car " +
                        "FROM bookings b " +
                        "JOIN parking_spots ps ON b.spot_id = ps.id " +
                        "JOIN cars c ON b.car_id = c.id " +
                        "LIMIT ? OFFSET ?",
                new BeanPropertyRowMapper<>(BookingDetails.class),
                size, offset
        );
    }

    public long countBookings() {
        return jdbcTemplate.queryForObject("SELECT COUNT(*) FROM bookings", Long.class);
    }

    public List<BookingDetails> getBookingWithQuery(String number, String name, int page, int size) {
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

        int offset = page * size;

        sql.append(" LIMIT :size OFFSET :offset");
        params.addValue("size", size);
        params.addValue("offset", offset);

        return namedParameterJdbcTemplate.query(
                sql.toString(),
                params,
                new BeanPropertyRowMapper<>(BookingDetails.class)
        );
    }

    public Optional<Booking> getActiveBookingByCarId(Long carId) {
        return jdbcTemplate.query(
                "SELECT * " +
                "FROM bookings b " +
                "WHERE b.car_id = ? AND b.active = true",
                new BeanPropertyRowMapper<>(Booking.class), carId)
                .stream().findFirst();
    }

    public Booking createBooking(Booking booking) {
        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(
                    "INSERT INTO bookings (car_id, spot_id, paid, active, created_at) VALUES (?, ?, ?, ?, ?)",
                    PreparedStatement.RETURN_GENERATED_KEYS
            );
            ps.setLong(1, booking.getCarId());
            ps.setLong(2, booking.getSpotId());
            ps.setBoolean(3, false);
            ps.setBoolean(4, true);
            ps.setObject(5, LocalDateTime.now());
            return ps;
        }, keyHolder);

        Number generatedId = (Number) keyHolder.getKeys().get("id");
        booking.setId(generatedId.longValue());

        return booking;
    }

    public Boolean getBookingPaymentStatus(Long id) {
        return jdbcTemplate.queryForObject("SELECT b.paid FROM bookings b WHERE b.id = ?", Boolean.class, id);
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
