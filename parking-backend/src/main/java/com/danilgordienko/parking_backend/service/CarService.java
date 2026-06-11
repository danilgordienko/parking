package com.danilgordienko.parking_backend.service;

import com.danilgordienko.parking_backend.model.dto.CarDto;
import com.danilgordienko.parking_backend.model.dto.CarWithOwnerNameDto;
import com.danilgordienko.parking_backend.model.dto.CarsDto;

public interface CarService {
    CarsDto getCars();

    CarDto getCar(Long id);

    CarWithOwnerNameDto getCar(String number);

    CarDto addCar(CarDto car);

    void deleteCar(Long id);

    CarDto updateCar(CarDto car, Long id);
}
