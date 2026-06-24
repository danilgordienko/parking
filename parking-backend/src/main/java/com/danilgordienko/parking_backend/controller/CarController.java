package com.danilgordienko.parking_backend.controller;

import com.danilgordienko.parking_backend.model.dto.*;
import com.danilgordienko.parking_backend.service.CarService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("api/v1/cars/")
@RequiredArgsConstructor
@Slf4j
public class CarController {

    private final CarService carService;

    @GetMapping
    public ResponseEntity<PageResponse<CarWithOwnerNameDto>> getCars(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        log.info("Request for cars");
        var response = carService.getCars(page, size);
        log.info("Get car, count: {}", response.content().size());
        return ResponseEntity.ok(response);
    }

    @GetMapping("{id}")
    public ResponseEntity<CarDto> getCar(@PathVariable Long id) {
        log.info("Request for car with id: {}", id);
        var response = carService.getCar(id);
        log.info("Get car with id: {}", id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("search")
    public ResponseEntity<CarWithOwnerNameDto> getCar(@RequestParam("number") String number) {
        log.info("Request for cars with number: {}", number);
        var response = carService.getCar(number);
        log.info("Get car with number: {}", number);
        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<CarDto> addCar(@RequestBody @Valid CarDto car) {
        log.info("Request for add car");
        var response = carService.addCar(car);
        log.info("Add car");
        return ResponseEntity.ok(response);
    }

    @PutMapping("{id}")
    public ResponseEntity<CarDto> updateCar(@PathVariable Long id, @RequestBody @Valid CarDto car) {
        log.info("Request for update car with id: {}", id);
        var response = carService.updateCar(car, id);
        log.info("Update car with id: {}", id);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("{id}")
    public ResponseEntity<Void> deleteCar(@PathVariable Long id) {
        log.info("Request for delete car with id: {}", id);
        carService.deleteCar(id);
        log.info("PDelete car with id: {}", id);
        return ResponseEntity.noContent().build();
    }
}
