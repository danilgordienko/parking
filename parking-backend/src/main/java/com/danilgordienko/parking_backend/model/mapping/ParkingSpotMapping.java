package com.danilgordienko.parking_backend.model.mapping;

import com.danilgordienko.parking_backend.model.Owner;
import com.danilgordienko.parking_backend.model.ParkingSpot;
import com.danilgordienko.parking_backend.model.dto.OwnersDto;
import com.danilgordienko.parking_backend.model.dto.ParkingSpotDto;
import com.danilgordienko.parking_backend.model.dto.ParkingSpotsDto;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ParkingSpotMapping {

    ParkingSpotDto toParkingSpotDto(ParkingSpot parkingSpot);

    List<ParkingSpotDto> toParkingSpotList(List<ParkingSpot> parkingSpot);

    ParkingSpot toParkingSpot(ParkingSpotDto parkingSpotDto);

    default ParkingSpotsDto toParkingSpotsDto(List<ParkingSpot> spots) {
        ParkingSpotsDto dto = new ParkingSpotsDto();
        dto.setParkingSpots(spots.stream().map(this::toParkingSpotDto).toList());
        return dto;
    }
}
