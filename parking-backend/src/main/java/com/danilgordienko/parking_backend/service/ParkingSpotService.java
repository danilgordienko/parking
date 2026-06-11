package com.danilgordienko.parking_backend.service;

import com.danilgordienko.parking_backend.model.dto.ParkingSpotDto;
import com.danilgordienko.parking_backend.model.dto.ParkingSpotsDto;

public interface ParkingSpotService {
    ParkingSpotsDto getAll();

    ParkingSpotsDto getAllWithStatus();

    ParkingSpotDto getById(Long id);

    ParkingSpotDto create(ParkingSpotDto spot);

    ParkingSpotDto update(ParkingSpotDto spot, Long id);

    void delete(Long id);
}
