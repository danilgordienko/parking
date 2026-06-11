package com.danilgordienko.parking_backend.model.dto;

import lombok.Data;

@Data
public class CarWithOwnerNameDto {
    private Long id;
    private String owner;
    private String number;
    private String brand;
}
