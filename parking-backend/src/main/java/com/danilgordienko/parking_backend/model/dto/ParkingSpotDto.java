package com.danilgordienko.parking_backend.model.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ParkingSpotDto {
    private Long id;
    @NotBlank(message = "Number is required")
    private String number;
    private boolean occupied;
}
