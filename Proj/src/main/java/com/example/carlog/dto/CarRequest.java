package com.example.carlog.dto;

/** Body for POST /cars */
public record CarRequest(String name, String plate, Integer modelYear, Integer serviceIntervalKm) {
}
