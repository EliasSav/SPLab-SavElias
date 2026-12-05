package com.example.carlog.strategy;

import com.example.carlog.dto.InterventionRow;

import java.util.Comparator;
import java.util.List;

/** Highest mileage (km) first. */
public class SortByMileage implements SortStrategy {
    @Override
    public void sort(List<InterventionRow> rows) {
        rows.sort(Comparator.comparing(InterventionRow::km,
                Comparator.nullsLast(Comparator.reverseOrder())));
    }
}
