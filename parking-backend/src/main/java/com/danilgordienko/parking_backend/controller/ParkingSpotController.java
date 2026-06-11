package com.danilgordienko.parking_backend.controller;

import com.danilgordienko.parking_backend.model.dto.ParkingSpotDto;
import com.danilgordienko.parking_backend.model.dto.ParkingSpotsDto;
import com.danilgordienko.parking_backend.model.dto.ParkingSpotStatusDto;
import com.danilgordienko.parking_backend.service.ParkingSpotService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/v1/spots/")
@RequiredArgsConstructor
@Slf4j
public class ParkingSpotController {

    private final ParkingSpotService spotService;

    @GetMapping
    public ResponseEntity<ParkingSpotsDto> getSpots() {
        log.info("GET /api/v1/spots/ - Request for all spots");
        var response = spotService.getAll();
        log.info("GET /api/v1/spots/ - Got spots, count: {}", response.getParkingSpots().size());
        return ResponseEntity.ok(response);
    }

    @GetMapping("status")
    public ResponseEntity<ParkingSpotsDto> getSpotsWithStatus() {
        log.info("GET /api/v1/spots/status - Request for spots with occupancy status");
        var response = spotService.getAllWithStatus();
        log.info("GET /api/v1/spots/status - Got spots with status, count: {}", response.getParkingSpots().size());
        return ResponseEntity.ok(response);
    }

    @GetMapping("{id}")
    public ResponseEntity<ParkingSpotDto> getSpot(@PathVariable Long id) {
        log.info("GET /api/v1/spots/{} - Request for spot with id: {}", id, id);
        var response = spotService.getById(id);
        log.info("GET /api/v1/spots/{} - Got spot with id: {}", id, id);
        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<ParkingSpotDto> addSpot(@RequestBody @Valid ParkingSpotDto spot) {
        log.info("POST /api/v1/spots/ - Request to add spot: {}", spot.getNumber());
        var response = spotService.create(spot);
        log.info("POST /api/v1/spots/ - Added spot with id: {}", response.getId());
        return ResponseEntity.ok(response);
    }

    @PutMapping("{id}")
    public ResponseEntity<ParkingSpotDto> updateSpot(@RequestBody @Valid ParkingSpotDto spot, @PathVariable Long id) {
        log.info("PUT /api/v1/spots/{} - Request to update spot with id: {}", spot.getId(), spot.getId());
        var response = spotService.update(spot, id);
        log.info("PUT /api/v1/spots/{} - Updated spot with id: {}", spot.getId(), spot.getId());
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("{id}")
    public ResponseEntity<Void> deleteSpot(@PathVariable Long id) {
        log.info("DELETE /api/v1/spots/{} - Request to delete spot with id: {}", id, id);
        spotService.delete(id);
        log.info("DELETE /api/v1/spots/{} - Deleted spot with id: {}", id, id);
        return ResponseEntity.noContent().build();
    }
}