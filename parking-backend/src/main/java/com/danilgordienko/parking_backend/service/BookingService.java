package com.danilgordienko.parking_backend.service;

import com.danilgordienko.parking_backend.model.dto.BookingDto;
import com.danilgordienko.parking_backend.model.dto.BookingsDto;

public interface BookingService {
    BookingsDto getAll();

    BookingsDto getBookingWithQuery(String plate, String name );

    BookingDto create(BookingDto booking);

    void release(Long id);

    void pay(Long id);
}
