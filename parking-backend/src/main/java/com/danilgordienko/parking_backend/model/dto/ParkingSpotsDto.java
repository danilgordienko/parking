package com.danilgordienko.parking_backend.model.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
public class ParkingSpotsDto {
    @JsonProperty("parking_spots")
    private List<ParkingSpotDto> parkingSpots;
}
