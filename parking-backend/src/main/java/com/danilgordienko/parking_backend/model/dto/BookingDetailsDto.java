package com.danilgordienko.parking_backend.model.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class BookingDetailsDto {
    private Long id;
    private String spot;
    private String car;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private boolean active = true;
    private boolean paid;
}
