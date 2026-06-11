package com.danilgordienko.parking_backend.model.dto;

import lombok.Data;

import java.util.List;

@Data
public class BookingsDto {
    private List<BookingDetailsDto> bookings;
}
