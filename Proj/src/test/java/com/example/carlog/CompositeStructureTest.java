package com.example.carlog;

import com.example.carlog.model.*;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class CompositeStructureTest {

    @Test
    void buildsTheTree() {
        Car car = new Car("Dacia Logan", "B-123-ABC", 2015);
        CarSystem motor = new CarSystem("Motor");
        Intervention revizie = new Intervention("Revizie", LocalDate.of(2026, 3, 10), InterventionType.SERVICE);

        car.addSystem(motor);
        motor.addIntervention(revizie);
        revizie.add(new Part("Ulei", 4, 45.0));
        revizie.add(new Mileage(120000));

        assertSame(motor, car.get(0));
        assertSame(revizie, motor.get(0));
        assertEquals(2, revizie.getChildren().size());
        assertSame(car, motor.getParent());
    }

    @Test
    void respectsTheLevelsOfTheTree() {
        Car car = new Car("Dacia Logan", "B-123-ABC", 2015);
        CarSystem motor = new CarSystem("Motor");

        // an intervention must be added to a system, not directly to a car
        assertThrows(IllegalArgumentException.class,
                () -> car.add(new Intervention("Revizie", LocalDate.now(), InterventionType.SERVICE)));
        // a part must be added to an intervention, not to a system
        assertThrows(IllegalArgumentException.class, () -> motor.add(new Part("Ulei", 1, 45.0)));
        // leaves cannot have children
        assertThrows(UnsupportedOperationException.class, () -> new Note("text").add(new Note("other")));
    }

    @Test
    void elementCannotHaveTwoParents() {
        Car car1 = new Car("Car 1", "B-01-AAA", 2015);
        Car car2 = new Car("Car 2", "B-02-BBB", 2018);
        CarSystem motor = new CarSystem("Motor");

        car1.addSystem(motor);
        assertThrows(IllegalStateException.class, () -> car2.addSystem(motor));
    }
}
