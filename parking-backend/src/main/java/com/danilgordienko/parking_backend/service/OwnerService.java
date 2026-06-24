package com.danilgordienko.parking_backend.service;

import com.danilgordienko.parking_backend.model.dto.OwnerDto;
import com.danilgordienko.parking_backend.model.dto.OwnersDto;
import com.danilgordienko.parking_backend.model.dto.PageResponse;

public interface OwnerService {
    PageResponse<OwnerDto> getAll(int page, int size);

    OwnerDto getOwnerByName(String name);

    OwnerDto getById(Long id);

    OwnerDto create(OwnerDto owner);

    OwnerDto update(OwnerDto owner, Long id);

    void delete(Long id);
}
