package com.danilgordienko.parking_backend.model.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;


@Data
public class BookingDto {
    private Long id;
    @JsonProperty("spot_id")
    @NotNull(message = "spot id is required")
    private Long spotId;
    @JsonProperty("car_id")
    @NotNull(message = "car id is required")
    private Long carId;
    @JsonProperty("start_time")
    @NotNull(message = "start time is required")
    private LocalDateTime startTime;
    @JsonProperty("end_time")
    private LocalDateTime endTime;
    private boolean active = true;
    private boolean paid;
}
