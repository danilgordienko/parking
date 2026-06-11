package com.danilgordienko.parking_backend.model;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Car {
    private Long id;
    private String number;
    private String brand;
    private Long ownerId;
    private LocalDateTime created_at;
}
