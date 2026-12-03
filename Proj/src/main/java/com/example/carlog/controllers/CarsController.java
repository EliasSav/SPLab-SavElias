package com.example.carlog.controllers;

import com.example.carlog.commands.AddCarCommand;
import com.example.carlog.commands.CommandExecutor;
import com.example.carlog.dto.CarRequest;
import com.example.carlog.model.Car;
import com.example.carlog.persistence.CarRepository;
import com.example.carlog.services.ElementFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/cars")
public class CarsController {
    private final CarRepository carRepository;
    private final ElementFactory factory;
    private final CommandExecutor executor;

    public CarsController(CarRepository carRepository,
                          ElementFactory factory,
                          CommandExecutor executor) {
        this.carRepository = carRepository;
        this.factory = factory;
        this.executor = executor;
    }

    // <add> a new car (root of the tree)
    @PostMapping
    public ResponseEntity<Car> create(@RequestBody CarRequest request) {
        Car car = executor.execute(new AddCarCommand(carRepository, factory.createCar(request)));
        return ResponseEntity.created(URI.create("/cars/" + car.getId())).body(car);
    }
}
