package com.danilgordienko.parking_backend.model;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class BookingDetails {
    private Long id;
    private String spot;
    private String car;
    private boolean active = true;
    private boolean paid;
    private LocalDateTime createdAt;
}
