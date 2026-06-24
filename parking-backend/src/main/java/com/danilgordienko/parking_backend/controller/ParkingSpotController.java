package com.danilgordienko.parking_backend.controller;

import com.danilgordienko.parking_backend.model.dto.PageResponse;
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
    public ResponseEntity<PageResponse<ParkingSpotDto>> getSpots(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        log.info("Request for all spots");
        var response = spotService.getAll(page, size);
        log.info("Got spots, count: {}", response.content().size());
        return ResponseEntity.ok(response);
    }

    @GetMapping("status")
    public ResponseEntity<PageResponse<ParkingSpotDto>> getSpotsWithOccupancyStatus(
            @RequestParam boolean occupied,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        log.info("Request for spots with occupancy status {}", occupied);
        var response = spotService.getAllWithStatus(occupied, page, size);
        log.info("Got spots with occupancy status {}, count: {}", occupied, response.content().size());
        return ResponseEntity.ok(response);
    }

    @GetMapping("{id}")
    public ResponseEntity<ParkingSpotDto> getSpot(@PathVariable Long id) {
        log.info("Request for spot with id: {}", id);
        var response = spotService.getById(id);
        log.info("Got spot with id: {}", id);
        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<ParkingSpotDto> addSpot(@RequestBody @Valid ParkingSpotDto spot) {
        log.info("Request to add spot: {}", spot.getNumber());
        var response = spotService.create(spot);
        log.info("Added spot with id: {}", response.getId());
        return ResponseEntity.ok(response);
    }

    @PutMapping("{id}")
    public ResponseEntity<ParkingSpotDto> updateSpot(@RequestBody @Valid ParkingSpotDto spot, @PathVariable Long id) {
        log.info("Request to update spot with id: {}", spot.getId());
        var response = spotService.update(spot, id);
        log.info("Updated spot with id: {}", spot.getId());
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("{id}")
    public ResponseEntity<Void> deleteSpot(@PathVariable Long id) {
        log.info("Request to delete spot with id: {}", id);
        spotService.delete(id);
        log.info("Deleted spot with id: {}", id);
        return ResponseEntity.noContent().build();
    }
}