package com.example.carlog.services;

import com.example.carlog.dto.CarDto;
import com.example.carlog.dto.InterventionRow;
import com.example.carlog.dto.SummaryDto;
import com.example.carlog.model.Car;
import com.example.carlog.model.Element;
import com.example.carlog.persistence.CarRepository;
import com.example.carlog.persistence.ElementRepository;
import com.example.carlog.strategy.SortStrategies;
import com.example.carlog.visitors.InterventionCollector;
import com.example.carlog.visitors.SummaryVisitor;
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

    /** View: all interventions of a car as a flat list, sorted with the chosen strategy. */
    public List<InterventionRow> interventions(Long carId, String sort) {
        InterventionCollector collector = new InterventionCollector();
        findCar(carId).accept(collector);
        List<InterventionRow> rows = collector.getRows();
        SortStrategies.of(sort).sort(rows);
        return rows;
    }

    /** Summary: the SummaryVisitor walks the whole tree of the car. */
    public SummaryDto summary(Long carId) {
        SummaryVisitor visitor = new SummaryVisitor();
        findCar(carId).accept(visitor);
        return visitor.getSummary();
    }

    /** Walks up the tree (child -> parent) until it reaches the car. */
    public Long findCarIdOf(Long elementId) {
        Long currentId = elementId;
        Element current = elementRepository.findById(currentId)
                .orElseThrow(() -> new NotFoundException("Element", elementId));
        while (!(current instanceof Car)) {
            current = elementRepository.findParentOf(currentId)
                    .orElseThrow(() -> new NotFoundException("Parent of element", elementId));
            currentId = current.getId();
        }
        return currentId;
    }
}
