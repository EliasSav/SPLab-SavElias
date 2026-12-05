package com.example.carlog.services;

import com.example.carlog.dto.CarDto;
import com.example.carlog.model.Car;
import com.example.carlog.model.Element;
import com.example.carlog.persistence.CarRepository;
import com.example.carlog.persistence.ElementRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/** Read operations (view + summary) over the car tree. */
@Service
public class CarService {
    private final CarRepository carRepository;
    private final ElementRepository elementRepository;

    public CarService(CarRepository carRepository, ElementRepository elementRepository) {
        this.carRepository = carRepository;
        this.elementRepository = elementRepository;
    }

    public List<CarDto> findAll() {
        return carRepository.findAll().stream().map(CarDto::from).toList();
    }

    public Car findCar(Long id) {
        return carRepository.findById(id).orElseThrow(() -> new NotFoundException("Car", id));
    }

    public Element findElement(Long id) {
        return elementRepository.findById(id).orElseThrow(() -> new NotFoundException("Element", id));
    }
}
