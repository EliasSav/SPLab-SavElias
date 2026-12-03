package com.example.carlog.services;

import com.example.carlog.dto.CarRequest;
import com.example.carlog.dto.ElementRequest;
import com.example.carlog.model.*;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/** Factory: builds the right Element from a request, based on its "type". */
@Component
public class ElementFactory {

    public Car createCar(CarRequest request) {
        Car car = new Car(required(request.name(), "name"), request.plate(), request.modelYear());
        if (request.serviceIntervalKm() != null && request.serviceIntervalKm() > 0) {
            car.setServiceIntervalKm(request.serviceIntervalKm());
        }
        return car;
    }

    public Element create(ElementRequest request) {
        String type = required(request.type(), "type").toLowerCase();
        return switch (type) {
            case "system" -> new CarSystem(required(request.name(), "name"));
            case "intervention" -> new Intervention(
                    required(request.name(), "name"),
                    request.performedOn() != null ? request.performedOn() : LocalDate.now(),
                    parseKind(request.kind()));
            case "note" -> new Note(required(request.text(), "text"));
            case "photo" -> new Photo(required(request.url(), "url"), request.caption());
            case "part" -> new Part(
                    required(request.partName(), "partName"),
                    request.quantity() != null ? request.quantity() : 1,
                    positive(request.unitPrice(), "unitPrice"));
            case "mileage" -> new Mileage(positive(request.km(), "km").intValue());
            default -> throw new IllegalArgumentException("Unknown element type: " + request.type());
        };
    }

    private InterventionType parseKind(String kind) {
        if (kind == null || kind.isBlank()) {
            return InterventionType.REPAIR;
        }
        return InterventionType.valueOf(kind.trim().toUpperCase());
    }

    private String required(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Field '" + field + "' is required");
        }
        return value.trim();
    }

    private <N extends Number> N positive(N value, String field) {
        if (value == null || value.doubleValue() < 0) {
            throw new IllegalArgumentException("Field '" + field + "' must be a positive number");
        }
        return value;
    }
}
