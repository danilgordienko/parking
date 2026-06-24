package com.danilgordienko.parking_backend.service.impl;

import com.danilgordienko.parking_backend.dao.OwnerDao;
import com.danilgordienko.parking_backend.exception.ResourceNotFoundException;
import com.danilgordienko.parking_backend.model.dto.OwnerDto;
import com.danilgordienko.parking_backend.model.dto.OwnersDto;
import com.danilgordienko.parking_backend.model.dto.PageResponse;
import com.danilgordienko.parking_backend.model.dto.ParkingSpotDto;
import com.danilgordienko.parking_backend.model.mapping.OwnerMapping;
import com.danilgordienko.parking_backend.service.OwnerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class OwnerServiceImpl implements OwnerService {

    private final OwnerDao ownerDao;
    private final OwnerMapping ownerMapping;

    /**
     * Получает список всех владельцев.
     *
     * @return список владельцев
     */
    @Override
    public PageResponse<OwnerDto> getAll(int page, int size) {
        log.debug("Getting owners, page={}, size={}", page, size);

        var owners = ownerDao.getAllOwners(page, size);
        long total = ownerDao.countOwners();

        log.debug("Retrieved {} owners (total: {})", owners.size(), total);

        return new PageResponse<>(ownerMapping.toOwnerDtoList(owners), total, page, size);
    }

    /**
     * Получает владельца по имени.
     *
     * @param name имя владельца
     * @return найденный владелец
     */
    @Override
    public OwnerDto getOwnerByName(String name) {
        log.debug("Getting owner with name={}", name);

        var owner = ownerDao.getOwnerByName(name)
                .orElseThrow(() -> new ResourceNotFoundException("Owner with name " + name + " not found"));

        log.debug("Owner with name={} found", name);

        return ownerMapping.toOwnerDto(owner);
    }

    /**
     * Получает владельца по идентификатору.
     *
     * @param id идентификатор владельца
     * @return найденный владелец
     * @throws ResourceNotFoundException если владелец не найден
     */
    @Override
    public OwnerDto getById(Long id) {
        log.debug("Getting owner with id={}", id);

        var owner = ownerDao.getOwnerById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Owner with id " + id + " not found"));

        log.debug("Owner with id={} found", id);

        return ownerMapping.toOwnerDto(owner);
    }

    /**
     * Создает нового владельца.
     *
     * @param owner данные владельца
     * @return созданный владелец
     */
    @Override
    public OwnerDto create(OwnerDto owner) {
        log.debug("Creating owner with name: {}", owner.getFullName());

        var createdOwner = ownerDao.createOwner(ownerMapping.toOwner(owner));

        log.debug("Owner with name: {} created successfully", owner.getFullName());

        return ownerMapping.toOwnerDto(createdOwner);
    }

    /**
     * Обновляет данные владельца.
     *
     * @param owner новые данные владельца
     * @param id идентификатор владельца
     * @return обновленный владелец
     */
    @Override
    public OwnerDto update(OwnerDto owner, Long id) {
        log.debug("Updating owner with id={}", id);

        ownerDao.updateOwner(ownerMapping.toOwner(owner), id);
        owner.setId(id);

        log.debug("Owner with id={} updated successfully", id);

        return owner;
    }

    /**
     * Удаляет владельца по идентификатору.
     *
     * @param id идентификатор владельца
     * @throws ResourceNotFoundException если владелец не найден
     */
    @Override
    public void delete(Long id) {
        log.debug("Deleting owner with id={}", id);

        if (ownerDao.delete(id) == 0)
            throw new ResourceNotFoundException("Owner with id " + id + " not found");

        log.debug("Owner with id={} deleted successfully", id);
    }
}
