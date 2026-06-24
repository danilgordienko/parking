package com.danilgordienko.parking_backend.model.mapping;

import com.danilgordienko.parking_backend.model.Booking;
import com.danilgordienko.parking_backend.model.BookingDetails;
import com.danilgordienko.parking_backend.model.dto.BookingDetailsDto;
import com.danilgordienko.parking_backend.model.dto.BookingDto;
import com.danilgordienko.parking_backend.model.dto.BookingsDto;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface BookingMapping {

    BookingDto toBookingDto(Booking booking);
    List<BookingDetailsDto> toBookingDetailsDtoList(List<BookingDetails> booking);

    Booking toBooking(BookingDto dto);

    default BookingsDto toBookingsDto(List<BookingDetailsDto> bookings){
        BookingsDto bookingsDto = new BookingsDto();
        bookingsDto.setBookings(bookings);
        return bookingsDto;
    }
}
