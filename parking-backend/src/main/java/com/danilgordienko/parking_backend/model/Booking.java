package com.danilgordienko.parking_backend.model;

import lombok.Data;

import java.sql.Timestamp;
import java.time.LocalDateTime;

@Data
public class Booking {
    private Long id;
    private Long carId;
    private Long spotId;
    private boolean paid;
    private boolean active;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private LocalDateTime createdAt;
}
