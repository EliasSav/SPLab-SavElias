package com.example.carlog.strategy;

import com.example.carlog.dto.InterventionRow;

import java.util.Comparator;
import java.util.List;

/** Newest interventions first. */
public class SortByDate implements SortStrategy {
    @Override
    public void sort(List<InterventionRow> rows) {
        rows.sort(Comparator.comparing(InterventionRow::performedOn,
                Comparator.nullsLast(Comparator.reverseOrder())));
    }
}
