package com.example.carlog.dto;

import com.example.carlog.model.Car;

/** Short version of a car (without the tree), used for the list of cars. */
public record CarDto(Long id, String name, String plate, Integer modelYear, Integer serviceIntervalKm) {

    public static CarDto from(Car car) {
        return new CarDto(car.getId(), car.getName(), car.getPlate(), car.getModelYear(),
                car.getServiceIntervalKm());
    }
}
