package com.example.carlog.unit;

import com.example.carlog.dto.InterventionRow;
import com.example.carlog.model.InterventionType;
import com.example.carlog.strategy.*;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Unit tests for the Strategy pattern used to sort the history of a car. */
class SortStrategyTest {

    private InterventionRow row(String title, LocalDate date, double cost, Integer km) {
        return new InterventionRow(null, "Motor", title, date, InterventionType.REPAIR, cost, km);
    }

    private List<InterventionRow> rows() {
        return new ArrayList<>(List.of(
                row("B", LocalDate.of(2026, 3, 1), 50, 120000),
                row("A", LocalDate.of(2026, 5, 1), 850, 131200),
                row("C", LocalDate.of(2025, 9, 1), 300, 110000)));
    }

    private List<String> titles(List<InterventionRow> rows) {
        return rows.stream().map(InterventionRow::title).toList();
    }

    @Test
    void sortByDateShowsTheNewestFirst() {
        List<InterventionRow> rows = rows();

        new SortByDate().sort(rows);

        assertEquals(List.of("A", "B", "C"), titles(rows));
    }

    @Test
    void sortByCostShowsTheMostExpensiveFirst() {
        List<InterventionRow> rows = rows();

        new SortByCost().sort(rows);

        assertEquals(List.of("A", "C", "B"), titles(rows));
    }

    @Test
    void strategyIsChosenByName() {
        assertTrue(SortStrategies.of(null) instanceof SortByDate); // the default
        assertTrue(SortStrategies.of("cost") instanceof SortByCost);
        assertTrue(SortStrategies.of("km") instanceof SortByMileage);
        assertThrows(IllegalArgumentException.class, () -> SortStrategies.of("price"));
    }
}
