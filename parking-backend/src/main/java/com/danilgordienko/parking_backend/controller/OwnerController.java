package com.danilgordienko.parking_backend.controller;

import com.danilgordienko.parking_backend.model.dto.OwnerDto;
import com.danilgordienko.parking_backend.model.dto.OwnersDto;
import com.danilgordienko.parking_backend.model.dto.PageResponse;
import com.danilgordienko.parking_backend.service.OwnerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/v1/owners/")
@RequiredArgsConstructor
@Slf4j
public class OwnerController {

    private final OwnerService ownerService;

    @GetMapping
    public ResponseEntity<PageResponse<OwnerDto>> getOwners(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        log.info("GET /api/v1/owners/ - Request for owners");
        var response = ownerService.getAll(page, size);
        log.info("GET /api/v1/owners/ - Got owners, count: {}", response.content().size());
        return ResponseEntity.ok(response);
    }

    @GetMapping("search")
    public ResponseEntity<OwnerDto> getOwnersByName(@RequestParam String name) {
        log.info("GET /api/v1/owners/ - Request for owners, name filter: {}", name);
        var response = ownerService.getOwnerByName(name);
        log.info("GET /api/v1/owners/ - Got owner with name: {}", response.getFullName());
        return ResponseEntity.ok(response);
    }

    @GetMapping("{id}")
    public ResponseEntity<OwnerDto> getOwner(@PathVariable Long id) {
        log.info("GET /api/v1/owners/{} - Request for owner with id: {}", id, id);
        var response = ownerService.getById(id);
        log.info("GET /api/v1/owners/{} - Got owner with id: {}", id, id);
        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<OwnerDto> addOwner(@RequestBody @Valid OwnerDto owner) {
        log.info("POST /api/v1/owners/ - Request to add owner: {}", owner.getFullName());
        var response = ownerService.create(owner);
        log.info("POST /api/v1/owners/ - Added owner with id: {}", response.getId());
        return ResponseEntity.ok(response);
    }

    @PutMapping("{id}")
    public ResponseEntity<OwnerDto> updateOwner(@RequestBody @Valid OwnerDto owner, @PathVariable Long id) {
        log.info("PUT /api/v1/owners/{} - Request to update owner with id: {}", owner.getId(), owner.getId());
        var response = ownerService.update(owner, id);
        log.info("PUT /api/v1/owners/{} - Updated owner with id: {}", owner.getId(), owner.getId());
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("{id}")
    public ResponseEntity<Void> deleteOwner(@PathVariable Long id) {
        log.info("DELETE /api/v1/owners/{} - Request to delete owner with id: {}", id, id);
        ownerService.delete(id);
        log.info("DELETE /api/v1/owners/{} - Deleted owner with id: {}", id, id);
        return ResponseEntity.noContent().build();
    }
}