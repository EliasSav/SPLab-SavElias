package com.example.carlog.regression;

import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Regression tests for <view>: list of cars, the car tree, any node, sorted history, web page. */
class ViewRegressionTest extends ApiTestBase {

    @Test
    void listsTheDemoCar() {
        Response response = get("/cars");

        assertEquals(200, response.status());
        JsonNode demo = get("/cars/" + demoCarId()).json();
        assertEquals("Dacia Logan", demo.get("name").asString());
        assertEquals(2015, demo.get("modelYear").asInt());
        assertEquals(10000, demo.get("serviceIntervalKm").asInt());
    }

    @Test
    void returnsTheWholeTreeOfACar() {
        Response response = get("/cars/" + demoCarId());
        assertEquals(200, response.status());

        JsonNode car = response.json();
        assertEquals("Car", car.get("type").asString());
        JsonNode systems = car.get("children");
        assertEquals(3, systems.size());
        assertEquals("Motor", systems.get(0).get("name").asString());
        assertEquals("Frane", systems.get(1).get("name").asString());
        assertEquals("Electrice", systems.get(2).get("name").asString());

        JsonNode motorInterventions = systems.get(0).get("children");
        assertEquals(2, motorInterventions.size());
        JsonNode revizie = motorInterventions.get(0);
        assertEquals("Intervention", revizie.get("type").asString());
        assertEquals("SERVICE", revizie.get("kind").asString());
        assertEquals("2026-03-10", revizie.get("performedOn").asString());
        // 3 parts + mileage + note
        assertEquals(5, revizie.get("children").size());
    }

    @Test
    void returnsAnyNodeOfTheTree() {
        JsonNode frane = get("/cars/" + demoCarId()).json().get("children").get(1);
        long franeId = frane.get("id").asLong();

        Response response = get("/elements/" + franeId);

        assertEquals(200, response.status());
        assertEquals("CarSystem", response.json().get("type").asString());
        assertEquals("Frane", response.json().get("name").asString());
        assertEquals("Placute frana fata", response.json().get("children").get(0).get("name").asString());
    }

    @Test
    void sortsTheHistoryByDate() {
        assertEquals(List.of("Baterie noua", "Schimb kit distributie", "Placute frana fata", "Revizie: ulei + filtre"),
                titles("/cars/" + demoCarId() + "/interventions?sort=date"));
    }

    @Test
    void sortsTheHistoryByCost() {
        assertEquals(List.of("Schimb kit distributie", "Baterie noua", "Revizie: ulei + filtre", "Placute frana fata"),
                titles("/cars/" + demoCarId() + "/interventions?sort=cost"));
    }

    @Test
    void sortsTheHistoryByMileage() {
        assertEquals(List.of("Baterie noua", "Schimb kit distributie", "Placute frana fata", "Revizie: ulei + filtre"),
                titles("/cars/" + demoCarId() + "/interventions?sort=km"));
    }

    @Test
    void historyRowsHaveSystemCostAndKm() {
        JsonNode first = get("/cars/" + demoCarId() + "/interventions?sort=cost").json().get(0);

        assertEquals("Motor", first.get("system").asString());
        assertEquals(850.0, first.get("cost").asDouble(), 0.001);
        assertEquals(128500, first.get("km").asInt());
    }

    @Test
    void servesTheWebPage() {
        Response response = get("/");

        assertEquals(200, response.status());
        assertTrue(response.text().contains("Car Maintenance Log"));
    }

    private List<String> titles(String path) {
        Response response = get(path);
        assertEquals(200, response.status());
        List<String> titles = new ArrayList<>();
        for (JsonNode row : response.json()) {
            titles.add(row.get("title").asString());
        }
        return titles;
    }
}
