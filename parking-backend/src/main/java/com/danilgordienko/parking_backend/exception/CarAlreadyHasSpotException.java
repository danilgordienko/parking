package com.danilgordienko.parking_backend.exception;

public class CarAlreadyHasSpotException extends BusinessException {
    public CarAlreadyHasSpotException(String message) {
        super(message);
    }
}
