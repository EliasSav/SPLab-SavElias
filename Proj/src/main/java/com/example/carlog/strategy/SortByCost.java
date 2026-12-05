package com.example.carlog.strategy;

import com.example.carlog.dto.InterventionRow;

import java.util.Comparator;
import java.util.List;

/** Most expensive interventions first. */
public class SortByCost implements SortStrategy {
    @Override
    public void sort(List<InterventionRow> rows) {
        rows.sort(Comparator.comparingDouble(InterventionRow::cost).reversed());
    }
}
