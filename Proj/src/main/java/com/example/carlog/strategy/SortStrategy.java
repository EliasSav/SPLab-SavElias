package com.example.carlog.strategy;

import com.example.carlog.dto.InterventionRow;

import java.util.List;

/** Strategy pattern: different ways of ordering the interventions. */
public interface SortStrategy {
    void sort(List<InterventionRow> rows);
}
