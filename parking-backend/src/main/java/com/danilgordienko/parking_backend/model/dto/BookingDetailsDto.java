package com.danilgordienko.parking_backend.model.dto;

import lombok.Data;

@Data
public class BookingDetailsDto {
    private Long id;
    private String spot;
    private String car;
    private boolean active = true;
    private boolean paid;
}
