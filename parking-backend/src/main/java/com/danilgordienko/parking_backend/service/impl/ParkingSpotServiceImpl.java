package com.danilgordienko.parking_backend.service.impl;

import com.danilgordienko.parking_backend.dao.ParkingSpotDao;
import com.danilgordienko.parking_backend.exception.ResourceNotFoundException;
import com.danilgordienko.parking_backend.model.ParkingSpot;
import com.danilgordienko.parking_backend.model.dto.PageResponse;
import com.danilgordienko.parking_backend.model.dto.ParkingSpotDto;
import com.danilgordienko.parking_backend.model.dto.ParkingSpotsDto;
import com.danilgordienko.parking_backend.model.mapping.ParkingSpotMapping;
import com.danilgordienko.parking_backend.service.ParkingSpotService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ParkingSpotServiceImpl implements ParkingSpotService {

    private final ParkingSpotDao parkingSpotDao;
    private final ParkingSpotMapping parkingSpotMapping;

    /**
     * Получает список всех парковочных мест.
     *
     * @return список парковочных мест
     */
    @Override
    public PageResponse<ParkingSpotDto> getAll(int page, int size) {
        log.debug("Getting all parking spots");

        var spots = parkingSpotDao.getAllParkingSpots(page, size);
        long total = parkingSpotDao.countParkingSpots();

        log.debug("Retrieved {} parking spots", spots.size());

        return new PageResponse<>(parkingSpotMapping.toParkingSpotList(spots), total, page, size);
    }

    /**
     * Получает список парковочных мест с определенным статусом.
     *
     * @return список парковочных мест со статусом
     */
    @Override
    public PageResponse<ParkingSpotDto> getAllWithStatus(boolean isOccupied, int page, int size) {
        log.debug("Getting all parking spots with status={}", isOccupied);

        var spots = parkingSpotDao.getAllParkingSpotsWithStatus(isOccupied, page, size);
        long total = parkingSpotDao.countParkingSpotsWithStatus(isOccupied);

        log.debug("Retrieved {} parking spots", spots.size());

        return new PageResponse<>(parkingSpotMapping.toParkingSpotList(spots), total, page, size);
    }

    /**
     * Получает парковочное место по идентификатору.
     *
     * @param id идентификатор парковочного места
     * @return найденное парковочное место
     * @throws ResourceNotFoundException если парковочное место не найдено
     */
    @Override
    public ParkingSpotDto getById(Long id) {
        log.debug("Getting parking spot with id={}", id);

        var spot = parkingSpotDao.getParkingSpotById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Parking spot with id " + id + " not found"));

        log.debug("Parking spot with id={} found, number", spot.getNumber());

        return parkingSpotMapping.toParkingSpotDto(spot);
    }

    /**
     * Создает новое парковочное место.
     *
     * @param spot данные парковочного места
     * @return созданное парковочное место
     */
    @Override
    public ParkingSpotDto create(ParkingSpotDto spot) {
        log.debug("Creating parking spot: {}", spot);

        var createdSpot = parkingSpotDao.createParkingSpot(
                parkingSpotMapping.toParkingSpot(spot));

        log.debug("Parking spot {} created successfully", spot);

        return parkingSpotMapping.toParkingSpotDto(createdSpot);
    }

    /**
     * Обновляет данные парковочного места.
     *
     * @param spot новые данные парковочного места
     * @param id идентификатор парковочного места
     * @return обновленное парковочное место
     */
    @Override
    public ParkingSpotDto update(ParkingSpotDto spot, Long id) {
        log.debug("Updating parking spot with id={}", id);

        parkingSpotDao.updateParkingSpot(
                parkingSpotMapping.toParkingSpot(spot), id);
        spot.setId(id);

        log.debug("Parking spot with id={} updated successfully", id);

        return spot;
    }

    /**
     * Удаляет парковочное место по идентификатору.
     *
     * @param id идентификатор парковочного места
     * @throws ResourceNotFoundException если парковочное место не найдено
     */
    @Override
    public void delete(Long id) {
        log.debug("Deleting parking spot with id={}", id);

        if (parkingSpotDao.delete(id) == 0)
            throw new ResourceNotFoundException("Parking spot with id " + id + " not found");

        log.debug("Parking spot with id={} deleted successfully", id);
    }
}
