package com.danilgordienko.parking_backend.service;

import com.danilgordienko.parking_backend.model.dto.OwnerDto;
import com.danilgordienko.parking_backend.model.dto.OwnersDto;

public interface OwnerService {
    OwnersDto getAll();

    OwnerDto getOwnerByName(String name);

    OwnerDto getById(Long id);

    OwnerDto create(OwnerDto owner);

    OwnerDto update(OwnerDto owner, Long id);

    void delete(Long id);
}
