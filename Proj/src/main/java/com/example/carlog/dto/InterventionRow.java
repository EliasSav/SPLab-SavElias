package com.example.carlog.dto;

import com.example.carlog.model.InterventionType;

import java.time.LocalDate;

/** One row in the flat list of interventions of a car. */
public record InterventionRow(Long id,
                              String system,
                              String title,
                              LocalDate performedOn,
                              InterventionType kind,
                              double cost,
                              Integer km) {
}
