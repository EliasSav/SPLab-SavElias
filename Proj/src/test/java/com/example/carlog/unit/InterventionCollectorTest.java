package com.example.carlog.unit;

import com.example.carlog.dto.InterventionRow;
import com.example.carlog.model.*;
import com.example.carlog.visitors.InterventionCollector;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Unit tests for InterventionCollector: the Visitor that turns the tree into a flat history. */
class InterventionCollectorTest {

    @Test
    void oneRowForEveryInterventionWithItsSystemCostAndKm() {
        Car car = new Car("Dacia", "B-01-AAA", 2015);
        CarSystem motor = new CarSystem("Motor");
        CarSystem frane = new CarSystem("Frane");
        car.addSystem(motor);
        car.addSystem(frane);
        Intervention revizie = new Intervention("Revizie", LocalDate.of(2026, 1, 1), InterventionType.SERVICE);
        motor.addIntervention(revizie);
        revizie.add(new Part("Ulei", 2, 100.0));
        revizie.add(new Part("Filtru", 1, 50.0));
        revizie.add(new Mileage(98000));
        frane.addIntervention(new Intervention("Placute", LocalDate.of(2026, 3, 1), InterventionType.REPAIR));

        InterventionCollector collector = new InterventionCollector();
        car.accept(collector);
        List<InterventionRow> rows = collector.getRows();

        assertEquals(2, rows.size());
        assertEquals("Motor", rows.get(0).system());
        assertEquals(250.0, rows.get(0).cost(), 0.001);
        assertEquals(98000, (int) rows.get(0).km());
        assertEquals("Frane", rows.get(1).system());
        assertEquals(0.0, rows.get(1).cost(), 0.001); // no parts
        assertNull(rows.get(1).km());                  // no mileage
    }
}
