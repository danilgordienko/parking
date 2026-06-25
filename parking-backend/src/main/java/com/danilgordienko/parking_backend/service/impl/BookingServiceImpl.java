package com.danilgordienko.parking_backend.service.impl;

import com.danilgordienko.parking_backend.dao.BookingDao;
import com.danilgordienko.parking_backend.exception.BookingNotPaidException;
import com.danilgordienko.parking_backend.exception.CarAlreadyHasSpotException;
import com.danilgordienko.parking_backend.exception.ResourceNotFoundException;
import com.danilgordienko.parking_backend.exception.SpotAlreadyOccupiedException;
import com.danilgordienko.parking_backend.model.ParkingSpot;
import com.danilgordienko.parking_backend.model.dto.*;
import com.danilgordienko.parking_backend.model.mapping.BookingMapping;
import com.danilgordienko.parking_backend.service.BookingService;
import com.danilgordienko.parking_backend.service.ParkingSpotService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class BookingServiceImpl implements BookingService {

    private final BookingDao bookingDao;
    private final ParkingSpotService parkingSpotService;
    private final BookingMapping bookingMapping;

    /**
     * Получает список всех бронирований.
     *
     * @return список бронирований
     */
    @Override
    public PageResponse<BookingDetailsDto> getAll(int page, int size) {
        log.debug("Getting all bookings");

        var bookings = bookingDao.getAllBookings(page, size);
        long total = bookingDao.countBookings();

        log.debug("Retrieved {} bookings", bookings.size());

        return new PageResponse<>(bookingMapping.toBookingDetailsDtoList(bookings), total, page, size);
    }

    /**
     * Получает бронирование по набору параметров.
     *
     * @param number номер автомобиля
     * @param name имя владельца
     * @return найденное бронирование
     */
    @Override
    public PageResponse<BookingDetailsDto> getBookingWithQuery(String number, String name, int page, int size) {
        log.debug("Getting booking with number={}, ownerName={}", number, name);

        var bookings = bookingDao.getBookingWithQuery(number, name, page, size);
        long total = bookingDao.countBookings();


        log.debug("Retrieved {} bookings with number={}, ownerName={}", bookings.size(), number, name);

        return new PageResponse<>(bookingMapping.toBookingDetailsDtoList(bookings), total, page, size);
    }

    /**
     * Создает новое бронирование и помечает парковочное место как занятое.
     *
     * @param booking данные бронирования
     * @return созданное бронирование
     * @throws SpotAlreadyOccupiedException если место уже занято
     */
    @Override
    @Transactional
    public BookingDto create(BookingDto booking) {
        log.debug("Creating booking for carId={}, spotId={}", booking.getCarId(), booking.getSpotId());

        var spot = parkingSpotService.getById(booking.getSpotId());

        validate(booking, spot);

        var createdBooking = bookingDao.createBooking(bookingMapping.toBooking(booking));

        spot.setOccupied(true);
        parkingSpotService.update(spot, booking.getSpotId());

        log.debug("Booking created successfully for spotId={}", booking.getSpotId());

        return bookingMapping.toBookingDto(createdBooking);
    }

    private void validate(BookingDto booking, ParkingSpotDto spot) {
        if (booking.getEndTime() != null &&
                booking.getEndTime().isBefore(booking.getStartTime())) {
            throw new IllegalArgumentException("End time must be after start time");
        }
        if (bookingDao.getActiveBookingByCarId(booking.getCarId()).isPresent())
            throw new CarAlreadyHasSpotException("Car with id " + booking.getCarId() + " has already spot");

        if (spot.isOccupied())
            throw new SpotAlreadyOccupiedException("Spot with id " + spot.getId() + " already occupied");
    }

    /**
     * Освобождает парковочное место и завершает бронирование.
     *
     * @param id идентификатор бронирования
     * @throws ResourceNotFoundException если бронирование не найдено
     */
    @Override
    @Transactional
    public void release(Long id) {
        log.info("Releasing booking with id={}", id);

        try {
            var spotId = bookingDao.getSpotId(id);
            var spot = parkingSpotService.getById(spotId);

            if (!bookingDao.getBookingPaymentStatus(id))
                throw new BookingNotPaidException("Booking with id " + id + " is not paid");

            bookingDao.releaseBooking(id);

            spot.setOccupied(false);
            parkingSpotService.update(spot, spotId);

            log.info("Booking with id={} released successfully, spotId={}", id, spotId);

        } catch (EmptyResultDataAccessException e) {
            throw new ResourceNotFoundException("Booking with " + id + " not found");
        }
    }

    /**
     * Отмечает бронирование как оплаченное.
     *
     * @param id идентификатор бронирования
     */
    @Override
    public void pay(Long id) {
        log.info("Paying booking with id={}", id);

        bookingDao.payBooking(id);

        log.info("Booking with id={} paid successfully", id);
    }
}
