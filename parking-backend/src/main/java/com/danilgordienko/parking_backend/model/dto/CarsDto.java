package com.danilgordienko.parking_backend.model.dto;

import lombok.Data;

import java.util.List;

@Data
public class CarsDto {
    private List<CarWithOwnerNameDto> cars;
}
