package com.danilgordienko.parking_backend.service.impl;

import com.danilgordienko.parking_backend.dao.CarDao;
import com.danilgordienko.parking_backend.exception.ResourceNotFoundException;
import com.danilgordienko.parking_backend.model.dto.CarDto;
import com.danilgordienko.parking_backend.model.dto.CarWithOwnerNameDto;
import com.danilgordienko.parking_backend.model.dto.CarsDto;
import com.danilgordienko.parking_backend.model.dto.PageResponse;
import com.danilgordienko.parking_backend.model.mapping.CarMapping;
import com.danilgordienko.parking_backend.service.CarService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class CarServiceImpl implements CarService {

    private final CarDao carDao;
    private final CarMapping carMapping;

    /**
     * Получает список всех автомобилей вместе с владельцами.
     *
     * @return список автомобилей
     */
    @Override
    public PageResponse<CarWithOwnerNameDto> getCars(int page, int size) {
        log.debug("Getting all cars");

        var cars = carDao.getAllCarsWithOwners(page, size);
        long total = carDao.countCars();

        log.debug("Retrieved {} cars", cars.size());

        return new PageResponse<>(carMapping.toCarDtoList(cars), total, page, size);
    }

    /**
     * Получает автомобиль по идентификатору.
     *
     * @param id идентификатор автомобиля
     * @return найденный автомобиль
     * @throws ResourceNotFoundException если автомобиль не найден
     */
    @Override
    public CarDto getCar(Long id) {
        log.debug("Getting car with id={}", id);

        var car = carDao.getCarById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Car with id " + id + " not found"));

        log.debug("Car with id={} found", id);

        return carMapping.toCarDto(car);
    }

    /**
     * Получает автомобиль по государственному номеру.
     *
     * @param number государственный номер автомобиля
     * @return найденный автомобиль
     */
    @Override
    public CarWithOwnerNameDto getCar(String number) {
        log.debug("Getting car with number={}", number);
        var car = carDao.getCarByNumber(number)
                .orElseThrow(() -> new ResourceNotFoundException("Car with number " + number + " not found"));

        log.debug("Car with number={} found", number);

        return car;
    }

    /**
     * Создает новый автомобиль.
     *
     * @param car данные автомобиля
     * @return созданный автомобиль
     */
    @Override
    public CarDto addCar(CarDto car) {
        log.debug("Creating car: {}", car.getNumber());

        var createdCar = carDao.createCar(carMapping.toCar(car));

        log.debug("Car created successfully");

        return carMapping.toCarDto(createdCar);
    }

    /**
     * Удаляет автомобиль по идентификатору.
     *
     * @param id идентификатор автомобиля
     * @throws ResourceNotFoundException если автомобиль не найден
     */
    @Override
    public void deleteCar(Long id) {
        log.debug("Deleting car with id={}", id);

        if (carDao.delete(id) == 0)
            throw new ResourceNotFoundException("Car with id " + id + " not found");

        log.debug("Car with id={} deleted successfully", id);
    }

    /**
     * Обновляет данные автомобиля.
     *
     * @param car новые данные автомобиля
     * @param id идентификатор автомобиля
     * @return обновленный автомобиль
     */
    @Override
    public CarDto updateCar(CarDto car, Long id) {
        log.debug("Updating car with id={}", id);

        var updatedCar = carDao.updateCar(carMapping.toCar(car), id);
        updatedCar.setId(id);

        log.debug("Car with id={} updated successfully", id);

        return carMapping.toCarDto(updatedCar);
    }
}
