package com.danilgordienko.parking_backend.model.mapping;

import com.danilgordienko.parking_backend.model.Car;
import com.danilgordienko.parking_backend.model.CarWithOwner;
import com.danilgordienko.parking_backend.model.dto.CarDto;
import com.danilgordienko.parking_backend.model.dto.CarWithOwnerNameDto;
import com.danilgordienko.parking_backend.model.dto.CarsDto;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface CarMapping {

    CarDto toCarDto(Car car);
    List<CarWithOwnerNameDto> toCarDtoList(List<CarWithOwner> car);

    Car toCar(CarDto carDto);

    default CarsDto toCarsDto(List<CarWithOwnerNameDto> cars) {
        CarsDto dto = new CarsDto();
        dto.setCars(cars);
        return dto;
    }

}
