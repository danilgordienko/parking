package com.danilgordienko.parking_backend.service;

import com.danilgordienko.parking_backend.model.dto.PageResponse;
import com.danilgordienko.parking_backend.model.dto.ParkingSpotDto;
import com.danilgordienko.parking_backend.model.dto.ParkingSpotsDto;

public interface ParkingSpotService {
    PageResponse<ParkingSpotDto> getAll(int page, int size);

    PageResponse<ParkingSpotDto> getAllWithStatus(boolean isOccupied, int page, int size);

    ParkingSpotDto getById(Long id);

    ParkingSpotDto create(ParkingSpotDto spot);

    ParkingSpotDto update(ParkingSpotDto spot, Long id);

    void delete(Long id);
}
