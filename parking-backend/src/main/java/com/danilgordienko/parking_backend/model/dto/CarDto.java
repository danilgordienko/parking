package com.danilgordienko.parking_backend.model.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CarDto {
    private Long id;
    @JsonProperty("owner_id")
    @NotNull
    private Long ownerId;
    @NotBlank(message = "Number is required")
    private String number;
    @NotBlank(message = "Brand is required")
    private String brand;
}
