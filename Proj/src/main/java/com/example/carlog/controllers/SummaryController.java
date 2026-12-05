package com.example.carlog.controllers;

import com.example.carlog.dto.SummaryDto;
import com.example.carlog.services.CarService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SummaryController {
    private final CarService carService;

    public SummaryController(CarService carService) {
        this.carService = carService;
    }

    // <summary> costs, counters and the "service needed" warning for a car
    @GetMapping("/cars/{id}/summary")
    public SummaryDto summary(@PathVariable Long id) {
        return carService.summary(id);
    }
}
