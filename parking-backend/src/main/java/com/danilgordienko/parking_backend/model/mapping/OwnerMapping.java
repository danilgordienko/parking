package com.danilgordienko.parking_backend.model.mapping;

import com.danilgordienko.parking_backend.model.Owner;
import com.danilgordienko.parking_backend.model.dto.OwnerDto;
import com.danilgordienko.parking_backend.model.dto.OwnersDto;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

import java.util.List;


@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface OwnerMapping {
    OwnerDto toOwnerDto(Owner owner);
    List<OwnerDto> toOwnerDtoList(List<Owner> owners);
    Owner toOwner(OwnerDto dto);

    default OwnersDto toOwnersDto(List<Owner> owners) {
        OwnersDto dto = new OwnersDto();
        dto.setOwners(owners.stream().map(this::toOwnerDto).toList());
        return dto;
    }
}
