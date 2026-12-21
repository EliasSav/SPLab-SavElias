package com.example.carlog.regression;

import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;

import static org.junit.jupiter.api.Assertions.*;

/** Regression tests for <add>: every level of the tree Car -> CarSystem -> Intervention -> leaves. */
class AddRegressionTest extends ApiTestBase {

    @Test
    void addsACar() {
        Response response = post("/cars",
                "{\"name\":\"VW Golf\",\"plate\":\"TM-07-ABC\",\"modelYear\":2019,\"serviceIntervalKm\":15000}");

        assertEquals(201, response.status());
        JsonNode car = response.json();
        assertNotNull(car.get("id"));
        assertEquals("VW Golf", car.get("name").asString());
        assertEquals("TM-07-ABC", car.get("plate").asString());
        assertEquals(15000, car.get("serviceIntervalKm").asInt());
    }

    @Test
    void usesTheDefaultServiceIntervalWhenMissing() {
        long carId = create("/cars", "{\"name\":\"Fara interval\"}");

        assertEquals(10000, get("/cars/" + carId).json().get("serviceIntervalKm").asInt());
    }

    @Test
    void addsAWholeBranchOfTheTree() {
        long carId = create("/cars", "{\"name\":\"Audi A4\",\"plate\":\"AR-44-UDI\",\"modelYear\":2018}");
        long systemId = create("/cars/" + carId + "/systems", "{\"name\":\"Motor\"}");
        long interventionId = create("/systems/" + systemId + "/interventions",
                "{\"name\":\"Schimb ulei\",\"performedOn\":\"2026-11-20\",\"kind\":\"SERVICE\"}");
        create("/interventions/" + interventionId + "/elements",
                "{\"type\":\"part\",\"partName\":\"Ulei 5W30\",\"quantity\":5,\"unitPrice\":40}");
        create("/interventions/" + interventionId + "/elements", "{\"type\":\"mileage\",\"km\":180000}");
        create("/interventions/" + interventionId + "/elements", "{\"type\":\"note\",\"text\":\"service X\"}");
        create("/interventions/" + interventionId + "/elements",
                "{\"type\":\"photo\",\"url\":\"/img/placute-vechi.svg\",\"caption\":\"factura\"}");

        JsonNode car = get("/cars/" + carId).json();
        JsonNode system = car.get("children").get(0);
        JsonNode intervention = system.get("children").get(0);
        JsonNode leaves = intervention.get("children");

        assertEquals("Motor", system.get("name").asString());
        assertEquals("Schimb ulei", intervention.get("name").asString());
        assertEquals("SERVICE", intervention.get("kind").asString());
        assertEquals(4, leaves.size());
        assertEquals("Part", leaves.get(0).get("type").asString());
        assertEquals(200.0, leaves.get(0).get("cost").asDouble(), 0.001);
        assertEquals("Mileage", leaves.get(1).get("type").asString());
        assertEquals(180000, leaves.get(1).get("km").asInt());
        assertEquals("Note", leaves.get(2).get("type").asString());
        assertEquals("Photo", leaves.get(3).get("type").asString());
    }

    @Test
    void interventionGetsDefaultsForDateAndKind() {
        long carId = create("/cars", "{\"name\":\"Defaults\"}");
        long systemId = create("/cars/" + carId + "/systems", "{\"name\":\"Frane\"}");

        Response response = post("/systems/" + systemId + "/interventions", "{\"name\":\"Placute\"}");

        assertEquals(201, response.status());
        assertEquals("REPAIR", response.json().get("kind").asString());
        assertNotNull(response.json().get("performedOn"));
    }

    @Test
    void partQuantityDefaultsToOne() {
        long carId = create("/cars", "{\"name\":\"Cantitate\"}");
        long systemId = create("/cars/" + carId + "/systems", "{\"name\":\"Electrice\"}");
        long interventionId = create("/systems/" + systemId + "/interventions", "{\"name\":\"Baterie\"}");

        Response response = post("/interventions/" + interventionId + "/elements",
                "{\"type\":\"part\",\"partName\":\"Baterie 70Ah\",\"unitPrice\":480}");

        assertEquals(201, response.status());
        assertEquals(1, response.json().get("quantity").asInt());
        assertEquals(480.0, response.json().get("cost").asDouble(), 0.001);
    }

    @Test
    void newElementIsReturnedWithItsLocation() {
        long carId = create("/cars", "{\"name\":\"Location\"}");

        Response response = post("/cars/" + carId + "/systems", "{\"name\":\"Suspensie\"}");
        long systemId = response.json().get("id").asLong();

        assertEquals(201, response.status());
        assertEquals(200, get("/elements/" + systemId).status());
    }
}
