package com.example.carlog.unit;

import com.example.carlog.dto.SummaryDto;
import com.example.carlog.model.*;
import com.example.carlog.visitors.SummaryVisitor;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/** Unit tests for SummaryVisitor: costs and the "service needed" warning (every 10000 km). */
class SummaryVisitorRulesTest {

    private final Car car = new Car("Test car", "B-99-TST", 2020);
    private final CarSystem motor = new CarSystem("Motor");

    SummaryVisitorRulesTest() {
        car.addSystem(motor);
    }

    /** Adds an intervention of the given kind, at the given km, to the Motor system. */
    private Intervention add(InterventionType kind, int km) {
        Intervention intervention = new Intervention(kind + " " + km, LocalDate.of(2026, 1, 1), kind);
        motor.addIntervention(intervention);
        intervention.add(new Mileage(km));
        return intervention;
    }

    private SummaryDto summary() {
        SummaryVisitor visitor = new SummaryVisitor();
        car.accept(visitor);
        return visitor.getSummary();
    }

    @Test
    void carWithoutMileageNeedsNoService() {
        SummaryDto summary = summary();

        assertFalse(summary.serviceDue());
        assertEquals("Nu exista kilometraj inregistrat", summary.serviceMessage());
        assertEquals(0.0, summary.totalCost(), 0.001);
    }

    @Test
    void underTheIntervalNoServiceIsNeeded() {
        add(InterventionType.SERVICE, 100000);
        add(InterventionType.REPAIR, 105000);

        SummaryDto summary = summary();

        assertEquals(5000, (int) summary.kmSinceService());
        assertFalse(summary.serviceDue());
        assertEquals("Urmatoarea revizie peste 5000 km", summary.serviceMessage());
    }

    @Test
    void afterTheIntervalServiceIsNeeded() {
        add(InterventionType.SERVICE, 100000);
        add(InterventionType.INSPECTION, 110000);

        SummaryDto summary = summary();

        assertEquals(10000, (int) summary.kmSinceService());
        assertTrue(summary.serviceDue());
    }

    @Test
    void findsTheTotalAndTheMostExpensiveIntervention() {
        add(InterventionType.SERVICE, 1000).add(new Part("Ulei", 4, 50.0));          // 200
        add(InterventionType.REPAIR, 2000).add(new Part("Kit distributie", 1, 850.0)); // 850

        SummaryDto summary = summary();

        assertEquals(1050.0, summary.totalCost(), 0.001);
        assertEquals("REPAIR 2000", summary.mostExpensiveIntervention());
        assertEquals(850.0, summary.mostExpensiveCost(), 0.001);
    }
}
