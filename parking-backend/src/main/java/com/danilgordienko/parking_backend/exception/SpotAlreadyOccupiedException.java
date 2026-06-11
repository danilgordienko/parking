package com.danilgordienko.parking_backend.exception;

public class SpotAlreadyOccupiedException extends BusinessException {
    public SpotAlreadyOccupiedException(String message) {
        super(message);
    }
}
