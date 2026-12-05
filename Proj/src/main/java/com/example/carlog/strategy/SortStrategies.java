package com.example.carlog.strategy;

/** Picks the sort strategy from the ?sort= request parameter. */
public final class SortStrategies {

    private SortStrategies() {
    }

    public static SortStrategy of(String name) {
        if (name == null || name.isBlank()) {
            return new SortByDate();
        }
        return switch (name.toLowerCase()) {
            case "date" -> new SortByDate();
            case "cost" -> new SortByCost();
            case "km", "mileage" -> new SortByMileage();
            default -> throw new IllegalArgumentException("Unknown sort: " + name + " (use date, cost or km)");
        };
    }
}
