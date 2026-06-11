package com.danilgordienko.parking_backend.model;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ParkingSpot {
    private Long id;
    private String number;
    private boolean occupied;
    private LocalDateTime created_at;
}
