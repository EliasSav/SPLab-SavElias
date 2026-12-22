package com.example.carlog.unit;

import com.example.carlog.model.*;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/** Unit tests for the Composite pattern: Car -> CarSystem -> Intervention -> leaves. */
class CompositeTreeTest {

    private Intervention intervention(String title) {
        return new Intervention(title, LocalDate.of(2026, 6, 1), InterventionType.REPAIR);
    }

    @Test
    void addSetsTheParentAndKeepsTheOrder() {
        CarSystem motor = new CarSystem("Motor");
        Intervention first = intervention("Ulei");
        Intervention second = intervention("Curea");

        motor.add(first);
        motor.add(second);

        assertEquals(2, motor.getChildren().size());
        assertSame(first, motor.get(0));
        assertSame(second, motor.get(1));
        assertSame(motor, second.getParent());
    }

    @Test
    void carContainsOnlySystems() {
        Car car = new Car("Dacia", "B-01-AAA", 2015);

        car.add(new CarSystem("Motor"));
        IllegalArgumentException error =
                assertThrows(IllegalArgumentException.class, () -> car.add(new Note("text")));

        assertEquals("Car cannot contain Note", error.getMessage());
        assertEquals(1, car.getChildren().size());
    }

    @Test
    void interventionContainsOnlyLeaves() {
        Intervention revizie = intervention("Revizie");

        revizie.add(new Note("service Popescu"));
        revizie.add(new Part("Ulei", 4, 45.0));
        revizie.add(new Mileage(120000));

        assertThrows(IllegalArgumentException.class, () -> revizie.add(new CarSystem("Motor")));
        assertEquals(3, revizie.getChildren().size());
    }

    @Test
    void leavesCannotHaveChildren() {
        Part part = new Part("Ulei", 4, 45.0);

        assertThrows(UnsupportedOperationException.class, () -> part.add(new Note("x")));
        assertEquals(180.0, part.getCost(), 0.001);
    }
}
