package com.example.carlog.visitors;

import com.example.carlog.dto.SummaryDto;
import com.example.carlog.model.*;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Visitor that walks the tree of a car (pre-order: Car, System, Intervention, leaves...)
 * and computes the summary: costs, counters and the "service needed" warning.
 */
public class SummaryVisitor implements Visitor {
    private Car car;
    private int systems, interventions, parts, notes, photos;
    private double totalCost;
    private final Map<String, Double> costPerSystem = new LinkedHashMap<>();
    private final Map<Intervention, Double> costPerIntervention = new LinkedHashMap<>();

    private String currentSystem;
    private Intervention currentIntervention;

    private Integer currentKm;      // highest km found anywhere
    private Integer lastServiceKm;  // highest km of a SERVICE intervention

    @Override
    public void visit(Car car) {
        this.car = car;
    }

    @Override
    public void visit(CarSystem system) {
        systems++;
        currentSystem = system.getName();
        costPerSystem.putIfAbsent(currentSystem, 0.0);
    }

    @Override
    public void visit(Intervention intervention) {
        interventions++;
        currentIntervention = intervention;
        costPerIntervention.put(intervention, 0.0);
    }

    @Override
    public void visit(Note note) {
        notes++;
    }

    @Override
    public void visit(Photo photo) {
        photos++;
    }

    @Override
    public void visit(Part part) {
        parts++;
        double cost = part.getCost();
        totalCost += cost;
        if (currentSystem != null) {
            costPerSystem.merge(currentSystem, cost, Double::sum);
        }
        if (currentIntervention != null) {
            costPerIntervention.merge(currentIntervention, cost, Double::sum);
        }
    }

    @Override
    public void visit(Mileage mileage) {
        int km = mileage.getKm();
        if (currentKm == null || km > currentKm) {
            currentKm = km;
        }
        if (currentIntervention != null && currentIntervention.getKind() == InterventionType.SERVICE
                && (lastServiceKm == null || km > lastServiceKm)) {
            lastServiceKm = km;
        }
    }

    public SummaryDto getSummary() {
        Map.Entry<Intervention, Double> mostExpensive = costPerIntervention.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .orElse(null);

        int interval = car != null && car.getServiceIntervalKm() != null
                ? car.getServiceIntervalKm() : Car.DEFAULT_SERVICE_INTERVAL_KM;
        Integer kmSinceService = currentKm != null && lastServiceKm != null ? currentKm - lastServiceKm : null;

        boolean serviceDue;
        String message;
        if (currentKm == null) {
            serviceDue = false;
            message = "Nu exista kilometraj inregistrat";
        } else if (lastServiceKm == null) {
            serviceDue = true;
            message = "Nu exista nicio revizie (SERVICE) inregistrata - fa o revizie!";
        } else if (kmSinceService >= interval) {
            serviceDue = true;
            message = "Revizie necesara! Au trecut " + kmSinceService + " km de la ultima revizie (interval "
                    + interval + " km)";
        } else {
            serviceDue = false;
            message = "Urmatoarea revizie peste " + (interval - kmSinceService) + " km";
        }

        Map<String, Double> rounded = new LinkedHashMap<>();
        costPerSystem.forEach((system, cost) -> rounded.put(system, round(cost)));

        return new SummaryDto(
                car != null ? car.getId() : null,
                car != null ? car.getName() : null,
                round(totalCost),
                systems, interventions, parts, notes, photos,
                rounded,
                mostExpensive != null ? mostExpensive.getKey().getName() : null,
                mostExpensive != null ? round(mostExpensive.getValue()) : 0,
                currentKm, lastServiceKm, kmSinceService, interval,
                serviceDue, message);
    }

    private static double round(double value) {
        return Math.round(value * 100) / 100.0;
    }
}
