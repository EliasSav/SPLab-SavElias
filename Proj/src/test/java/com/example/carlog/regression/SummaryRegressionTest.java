package com.example.carlog.regression;

import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;

import static org.junit.jupiter.api.Assertions.*;

/** Regression tests for <summary>: the exact values computed today must not change after refactoring. */
class SummaryRegressionTest extends ApiTestBase {

    @Test
    void summaryOfTheDemoCar() {
        Response response = get("/cars/" + demoCarId() + "/summary");
        assertEquals(200, response.status());
        JsonNode summary = response.json();

        assertEquals("Dacia Logan", summary.get("carName").asString());
        assertEquals(1865.0, summary.get("totalCost").asDouble(), 0.001);
        assertEquals(3, summary.get("systems").asInt());
        assertEquals(4, summary.get("interventions").asInt());
        assertEquals(6, summary.get("parts").asInt());
        assertEquals(1, summary.get("notes").asInt());
        assertEquals(1, summary.get("photos").asInt());
    }

    @Test
    void costPerSystemOfTheDemoCar() {
        JsonNode costPerSystem = get("/cars/" + demoCarId() + "/summary").json().get("costPerSystem");

        assertEquals(1165.0, costPerSystem.get("Motor").asDouble(), 0.001);
        assertEquals(220.0, costPerSystem.get("Frane").asDouble(), 0.001);
        assertEquals(480.0, costPerSystem.get("Electrice").asDouble(), 0.001);
    }

    @Test
    void mostExpensiveInterventionOfTheDemoCar() {
        JsonNode summary = get("/cars/" + demoCarId() + "/summary").json();

        assertEquals("Schimb kit distributie", summary.get("mostExpensiveIntervention").asString());
        assertEquals(850.0, summary.get("mostExpensiveCost").asDouble(), 0.001);
    }

    @Test
    void serviceWarningOfTheDemoCar() {
        JsonNode summary = get("/cars/" + demoCarId() + "/summary").json();

        assertEquals(131200, summary.get("currentKm").asInt());
        assertEquals(120000, summary.get("lastServiceKm").asInt());
        assertEquals(11200, summary.get("kmSinceService").asInt());
        assertTrue(summary.get("serviceDue").asBoolean());
        assertTrue(summary.get("serviceMessage").asString().startsWith("Revizie necesara"));
    }

    @Test
    void summaryIsUpdatedAfterAdding() {
        long carId = create("/cars", "{\"name\":\"Summary\",\"serviceIntervalKm\":15000}");
        long systemId = create("/cars/" + carId + "/systems", "{\"name\":\"Motor\"}");
        long interventionId = create("/systems/" + systemId + "/interventions",
                "{\"name\":\"Revizie\",\"kind\":\"SERVICE\"}");
        create("/interventions/" + interventionId + "/elements",
                "{\"type\":\"part\",\"partName\":\"Ulei\",\"quantity\":4,\"unitPrice\":50}");
        create("/interventions/" + interventionId + "/elements", "{\"type\":\"mileage\",\"km\":50000}");

        JsonNode summary = get("/cars/" + carId + "/summary").json();

        assertEquals(200.0, summary.get("totalCost").asDouble(), 0.001);
        assertEquals(1, summary.get("interventions").asInt());
        assertEquals(0, summary.get("kmSinceService").asInt());
        assertFalse(summary.get("serviceDue").asBoolean());
        assertEquals("Urmatoarea revizie peste 15000 km", summary.get("serviceMessage").asString());
    }

    @Test
    void emptyCarHasAnEmptySummary() {
        long carId = create("/cars", "{\"name\":\"Goala\"}");

        JsonNode summary = get("/cars/" + carId + "/summary").json();

        assertEquals(0.0, summary.get("totalCost").asDouble(), 0.001);
        assertEquals(0, summary.get("systems").asInt());
        assertFalse(summary.get("serviceDue").asBoolean());
        assertEquals("Nu exista kilometraj inregistrat", summary.get("serviceMessage").asString());
    }
}
