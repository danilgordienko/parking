package com.danilgordienko.parking_backend.service;

import com.danilgordienko.parking_backend.model.dto.BookingDetailsDto;
import com.danilgordienko.parking_backend.model.dto.BookingDto;
import com.danilgordienko.parking_backend.model.dto.BookingsDto;
import com.danilgordienko.parking_backend.model.dto.PageResponse;

public interface BookingService {
    PageResponse<BookingDetailsDto> getAll(int page, int size);

    PageResponse<BookingDetailsDto> getBookingWithQuery(String plate, String name, int page, int size );

    BookingDto create(BookingDto booking);

    void release(Long id);

    void pay(Long id);
}
