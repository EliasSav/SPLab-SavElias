package com.example.carlog.validation;

import com.example.carlog.regression.ApiTestBase;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Validation tests: check, from the user's point of view, that the application does what the
 * requirements ask for: <add>, <view> and <summary> on the tree of a car, through the REST API.
 * Every test builds its own car, the same way a user would do it from the web page.
 */
class RequirementsValidationTest extends ApiTestBase {

    private long carId, motorId, franeId, pompaId;

    /**
     * Car -> Motor -> Revizie   (SERVICE, 2026-01-15): Ulei 4 x 50, Filtru 1 x 40, 100000 km = 240
     *              -> Pompa apa (REPAIR,  2026-04-10): Pompa 1 x 350, 104000 km            = 350
     *     -> Frane -> Placute   (REPAIR,  2026-06-20): Placute 1 x 220, 108500 km          = 220
     */
    private void buildCar() {
        carId = create("/cars", "{\"name\":\"Skoda Octavia\",\"plate\":\"CJ-10-VAL\",\"modelYear\":2017}");
        motorId = create("/cars/" + carId + "/systems", "{\"name\":\"Motor\"}");
        franeId = create("/cars/" + carId + "/systems", "{\"name\":\"Frane\"}");

        long revizieId = intervention(motorId, "Revizie", "2026-01-15", "SERVICE");
        leaf(revizieId, "{\"type\":\"part\",\"partName\":\"Ulei\",\"quantity\":4,\"unitPrice\":50}");
        leaf(revizieId, "{\"type\":\"part\",\"partName\":\"Filtru ulei\",\"quantity\":1,\"unitPrice\":40}");
        leaf(revizieId, "{\"type\":\"mileage\",\"km\":100000}");

        pompaId = intervention(motorId, "Pompa apa", "2026-04-10", "REPAIR");
        leaf(pompaId, "{\"type\":\"part\",\"partName\":\"Pompa apa\",\"quantity\":1,\"unitPrice\":350}");
        leaf(pompaId, "{\"type\":\"mileage\",\"km\":104000}");

        long placuteId = intervention(franeId, "Placute", "2026-06-20", "REPAIR");
        leaf(placuteId, "{\"type\":\"part\",\"partName\":\"Placute fata\",\"quantity\":1,\"unitPrice\":220}");
        leaf(placuteId, "{\"type\":\"mileage\",\"km\":108500}");
    }

    private long intervention(long systemId, String name, String date, String kind) {
        return create("/systems/" + systemId + "/interventions",
                "{\"name\":\"" + name + "\",\"performedOn\":\"" + date + "\",\"kind\":\"" + kind + "\"}");
    }

    private void leaf(long interventionId, String json) {
        create("/interventions/" + interventionId + "/elements", json);
    }

    private List<String> history(String sort) {
        List<String> titles = new ArrayList<>();
        for (JsonNode row : get("/cars/" + carId + "/interventions?sort=" + sort).json()) {
            titles.add(row.get("title").asString());
        }
        return titles;
    }

    private JsonNode summary() {
        return get("/cars/" + carId + "/summary").json();
    }

    @Test
    void userCanAddEveryLevelOfTheTree() {
        buildCar();

        JsonNode car = get("/cars/" + carId).json();
        JsonNode motor = car.get("children").get(0);
        JsonNode revizie = motor.get("children").get(0);

        assertEquals("Car", car.get("type").asString());
        assertEquals(2, car.get("children").size());
        assertEquals("CarSystem", motor.get("type").asString());
        assertEquals(2, motor.get("children").size());
        assertEquals("Intervention", revizie.get("type").asString());
        assertEquals(3, revizie.get("children").size());
    }

    @Test
    void userCanViewTheHistorySortedThreeWays() {
        buildCar();

        assertEquals(List.of("Placute", "Pompa apa", "Revizie"), history("date"));
        assertEquals(List.of("Pompa apa", "Revizie", "Placute"), history("cost"));
        assertEquals(List.of("Placute", "Pompa apa", "Revizie"), history("km"));
    }

    @Test
    void summaryMatchesTheDataEnteredByTheUser() {
        buildCar();

        JsonNode summary = summary();

        assertEquals(810.0, summary.get("totalCost").asDouble(), 0.001);
        assertEquals(590.0, summary.get("costPerSystem").get("Motor").asDouble(), 0.001);
        assertEquals(220.0, summary.get("costPerSystem").get("Frane").asDouble(), 0.001);
        assertEquals("Pompa apa", summary.get("mostExpensiveIntervention").asString());
        assertEquals(3, summary.get("interventions").asInt());
        assertEquals(4, summary.get("parts").asInt());
    }

    @Test
    void serviceWarningFollowsTheMileage() {
        buildCar();
        assertFalse(summary().get("serviceDue").asBoolean()); // 8500 km since the service

        // the user records an ITP at 110200 km => more than 10000 km since the service
        long itp = intervention(franeId, "ITP", "2026-09-01", "INSPECTION");
        leaf(itp, "{\"type\":\"mileage\",\"km\":110200}");

        assertTrue(summary().get("serviceDue").asBoolean());
    }

    @Test
    void deletingUpdatesTheViewAndTheSummary() {
        buildCar();

        assertEquals(204, delete("/elements/" + pompaId).status());

        assertEquals(404, get("/elements/" + pompaId).status());
        assertEquals(List.of("Placute", "Revizie"), history("date"));
        assertEquals(460.0, summary().get("totalCost").asDouble(), 0.001);
    }
}
