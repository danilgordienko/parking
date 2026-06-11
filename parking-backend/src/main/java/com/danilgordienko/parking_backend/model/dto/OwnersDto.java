package com.danilgordienko.parking_backend.model.dto;

import lombok.Data;

import java.util.List;

@Data
public class OwnersDto {
    private List<OwnerDto> owners;
}
