package com.example.carlog.dto;

import java.util.Map;

/** Result of GET /cars/{id}/summary */
public record SummaryDto(Long carId,
                         String carName,
                         double totalCost,
                         int systems,
                         int interventions,
                         int parts,
                         int notes,
                         int photos,
                         Map<String, Double> costPerSystem,
                         String mostExpensiveIntervention,
                         double mostExpensiveCost,
                         Integer currentKm,
                         Integer lastServiceKm,
                         Integer kmSinceService,
                         Integer serviceIntervalKm,
                         boolean serviceDue,
                         String serviceMessage) {
}
