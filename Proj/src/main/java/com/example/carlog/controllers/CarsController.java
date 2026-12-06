package com.example.carlog.controllers;

import com.example.carlog.commands.AddCarCommand;
import com.example.carlog.commands.CommandExecutor;
import com.example.carlog.dto.CarDto;
import com.example.carlog.dto.CarRequest;
import com.example.carlog.dto.InterventionRow;
import com.example.carlog.model.Car;
import com.example.carlog.observer.ChangeEvent;
import com.example.carlog.observer.ChangeSubject;
import com.example.carlog.persistence.CarRepository;
import com.example.carlog.services.CarService;
import com.example.carlog.services.ElementFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/cars")
public class CarsController {
    private final CarRepository carRepository;
    private final ElementFactory factory;
    private final CarService carService;
    private final ChangeSubject changes;
    private final CommandExecutor executor;

    public CarsController(CarRepository carRepository,
                          ElementFactory factory,
                          CarService carService,
                          ChangeSubject changes,
                          CommandExecutor executor) {
        this.carRepository = carRepository;
        this.factory = factory;
        this.carService = carService;
        this.changes = changes;
        this.executor = executor;
    }

    // <view> list of cars (without the tree)
    @GetMapping
    public List<CarDto> getAll() {
        return carService.findAll();
    }

    // <view> the whole tree of a car
    @GetMapping("/{id}")
    public Car getById(@PathVariable Long id) {
        return carService.findCar(id);
    }

    // <add> a new car (root of the tree)
    @PostMapping
    public ResponseEntity<Car> create(@RequestBody CarRequest request) {
        Car car = executor.execute(new AddCarCommand(carRepository, factory.createCar(request)));
        changes.publish(new ChangeEvent("added", "Car", car.getId(), car.getId()));
        return ResponseEntity.created(URI.create("/cars/" + car.getId())).body(car);
    }

    // <view> flat list of interventions, sorted with a strategy: ?sort=date|cost|km
    @GetMapping("/{id}/interventions")
    public List<InterventionRow> interventions(@PathVariable Long id,
                                               @RequestParam(defaultValue = "date") String sort) {
        return carService.interventions(id, sort);
    }
}
