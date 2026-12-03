package com.example.carlog.commands;

import com.example.carlog.model.Car;
import com.example.carlog.persistence.CarRepository;

public class AddCarCommand implements Command<Car> {
    private final CarRepository repo;
    private final Car car;

    public AddCarCommand(CarRepository repo, Car car) {
        this.repo = repo;
        this.car = car;
    }

    @Override
    public Car execute() {
        return repo.save(car);
    }
}
