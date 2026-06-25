package com.danilgordienko.parking_backend.exception;

public class BookingNotPaidException extends BusinessException {
    public BookingNotPaidException(String message) {
        super(message);
    }
}
