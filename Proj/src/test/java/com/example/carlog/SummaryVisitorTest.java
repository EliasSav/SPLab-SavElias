package com.example.carlog;

import com.example.carlog.dto.SummaryDto;
import com.example.carlog.model.*;
import com.example.carlog.visitors.SummaryVisitor;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class SummaryVisitorTest {

    private Car buildCar() {
        Car car = new Car("Test car", "B-99-TST", 2020);

        CarSystem motor = new CarSystem("Motor");
        car.addSystem(motor);
        Intervention revizie = new Intervention("Revizie", LocalDate.of(2026, 1, 10), InterventionType.SERVICE);
        motor.addIntervention(revizie);
        revizie.add(new Part("Ulei", 4, 50.0));      // 200
        revizie.add(new Mileage(100000));

        CarSystem frane = new CarSystem("Frane");
        car.addSystem(frane);
        Intervention placute = new Intervention("Placute", LocalDate.of(2026, 5, 1), InterventionType.REPAIR);
        frane.addIntervention(placute);
        placute.add(new Part("Placute fata", 1, 300.0)); // 300
        placute.add(new Mileage(112000));
        placute.add(new Note("schimbate la service"));
        placute.add(new Photo("http://example.com/p.jpg", "placute"));
        return car;
    }

    @Test
    void computesCostsAndCounters() {
        SummaryVisitor visitor = new SummaryVisitor();
        buildCar().accept(visitor);
        SummaryDto summary = visitor.getSummary();

        assertEquals(500.0, summary.totalCost(), 0.001);
        assertEquals(2, summary.systems());
        assertEquals(2, summary.interventions());
        assertEquals(2, summary.parts());
        assertEquals(1, summary.notes());
        assertEquals(1, summary.photos());
        assertEquals(200.0, summary.costPerSystem().get("Motor"), 0.001);
        assertEquals(300.0, summary.costPerSystem().get("Frane"), 0.001);
        assertEquals("Placute", summary.mostExpensiveIntervention());
    }

    @Test
    void warnsWhenServiceIsNeeded() {
        SummaryVisitor visitor = new SummaryVisitor();
        buildCar().accept(visitor);
        SummaryDto summary = visitor.getSummary();

        assertEquals(112000, (int) summary.currentKm());
        assertEquals(100000, (int) summary.lastServiceKm());
        assertEquals(12000, (int) summary.kmSinceService());
        assertTrue(summary.serviceDue()); // 12000 km > 10000 km interval
    }
}
