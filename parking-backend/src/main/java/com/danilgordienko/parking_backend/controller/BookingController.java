package com.danilgordienko.parking_backend.controller;

import com.danilgordienko.parking_backend.model.dto.BookingDetailsDto;
import com.danilgordienko.parking_backend.model.dto.BookingDto;
import com.danilgordienko.parking_backend.model.dto.BookingsDto;
import com.danilgordienko.parking_backend.model.dto.PageResponse;
import com.danilgordienko.parking_backend.service.BookingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("api/v1/bookings/")
@RequiredArgsConstructor
@Slf4j
public class BookingController {

    private final BookingService bookingService;

    @GetMapping
    public ResponseEntity<PageResponse<BookingDetailsDto>> getBookings(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        log.info("GET /api/v1/bookings/ - Request for bookings");
        var response = bookingService.getAll(page, size);
        log.info("GET /api/v1/bookings/ - Got bookings, count: {}", response.content().size());
        return ResponseEntity.ok(response);
    }

    @GetMapping("search")
    public ResponseEntity<PageResponse<BookingDetailsDto>> getBookingsWithQuery(
            @RequestParam(required = false) String number,
            @RequestParam(required = false) String name,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        log.info("GET /api/v1/bookings/ - Request for bookings, number: {}, name: {} ", number, name );
        var response = bookingService.getBookingWithQuery(number, name, page, size );
        log.info("GET /api/v1/bookings/ - Got bookings, count: {}", response.content().size());
        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<BookingDto> addBooking(@RequestBody @Valid BookingDto booking) {
        log.info("POST /api/v1/bookings/ - Request to create booking, carId: {}, spotId: {}", booking.getCarId(), booking.getSpotId());
        var response = bookingService.create(booking);
        log.info("POST /api/v1/bookings/ - Created booking with id: {}", response.getId());
        return ResponseEntity.ok(response);
    }

    @PatchMapping("{id}/release")
    public ResponseEntity<Void> releaseBooking(@PathVariable Long id) {
        log.info("PUT /api/v1/bookings/{}/release - Request to release booking with id: {}", id, id);
        bookingService.release(id);
        log.info("PUT /api/v1/bookings/{}/release - Released booking with id: {}", id, id);
        return ResponseEntity.ok().build();
    }

    @PatchMapping("{id}/pay")
    public ResponseEntity<Void> payBooking(@PathVariable Long id) {
        log.info("PATCH /api/v1/bookings/{}/pay - Request to mark booking as paid, id: {}", id, id);
        bookingService.pay(id);
        log.info("PATCH /api/v1/bookings/{}/pay - Marked booking as paid, id: {}", id, id);
        return ResponseEntity.ok().build();
    }
}