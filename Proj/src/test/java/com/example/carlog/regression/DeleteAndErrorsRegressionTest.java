package com.example.carlog.regression;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Regression tests for deleting and for the error answers (400 invalid data, 404 missing id). */
class DeleteAndErrorsRegressionTest extends ApiTestBase {

    private static final long MISSING_ID = 999_999L;

    @Test
    void deletingANodeDeletesEverythingUnderIt() {
        long carId = create("/cars", "{\"name\":\"De sters\"}");
        long systemId = create("/cars/" + carId + "/systems", "{\"name\":\"Motor\"}");
        long interventionId = create("/systems/" + systemId + "/interventions", "{\"name\":\"Ulei\"}");

        assertEquals(204, delete("/elements/" + systemId).status());

        assertEquals(0, get("/cars/" + carId).json().get("children").size());
        assertEquals(404, get("/elements/" + interventionId).status());
    }

    @Test
    void deletingACarRemovesItFromTheList() {
        long carId = create("/cars", "{\"name\":\"Masina stearsa\",\"plate\":\"DEL-01\"}");

        assertEquals(204, delete("/elements/" + carId).status());

        assertEquals(404, get("/cars/" + carId).status());
        assertFalse(get("/cars").text().contains("DEL-01"));
    }

    @Test
    void missingIdsReturn404() {
        assertEquals(404, get("/cars/" + MISSING_ID).status());
        assertEquals(404, get("/elements/" + MISSING_ID).status());
        assertEquals(404, get("/cars/" + MISSING_ID + "/summary").status());
        assertEquals(404, post("/systems/" + MISSING_ID + "/interventions", "{\"name\":\"x\"}").status());
        assertEquals(404, delete("/elements/" + MISSING_ID).status());
    }

    @Test
    void notFoundErrorHasAMessage() {
        Response response = get("/cars/" + MISSING_ID);

        assertTrue(response.json().get("error").asString().contains("not found"));
    }

    @Test
    void carWithoutNameIsRejected() {
        Response response = post("/cars", "{\"plate\":\"B-00-AAA\"}");

        assertEquals(400, response.status());
        assertTrue(response.json().get("error").asString().contains("name"));
    }

    @Test
    void elementsMustBeAddedOnTheRightLevel() {
        long carId = create("/cars", "{\"name\":\"Niveluri\"}");
        long systemId = create("/cars/" + carId + "/systems", "{\"name\":\"Motor\"}");

        // an intervention cannot be added directly to a car (the endpoint for systems receives a car id)
        assertEquals(400, post("/systems/" + carId + "/interventions", "{\"name\":\"x\"}").status());
        // a part cannot be added directly to a system
        assertEquals(400, post("/interventions/" + systemId + "/elements",
                "{\"type\":\"part\",\"partName\":\"Ulei\",\"unitPrice\":10}").status());
    }

    @Test
    void invalidLeavesAreRejected() {
        long carId = create("/cars", "{\"name\":\"Frunze invalide\"}");
        long systemId = create("/cars/" + carId + "/systems", "{\"name\":\"Motor\"}");
        long interventionId = create("/systems/" + systemId + "/interventions", "{\"name\":\"Ulei\"}");
        String path = "/interventions/" + interventionId + "/elements";

        assertEquals(400, post(path, "{\"type\":\"rocket\"}").status());
        assertEquals(400, post(path, "{\"type\":\"part\",\"partName\":\"Ulei\",\"unitPrice\":-5}").status());
        assertEquals(400, post(path, "{\"type\":\"mileage\"}").status());
        assertEquals(400, post(path, "{\"type\":\"note\",\"text\":\"\"}").status());
    }

    @Test
    void unknownInterventionKindIsRejected() {
        long carId = create("/cars", "{\"name\":\"Tip gresit\"}");
        long systemId = create("/cars/" + carId + "/systems", "{\"name\":\"Motor\"}");

        assertEquals(400, post("/systems/" + systemId + "/interventions",
                "{\"name\":\"x\",\"kind\":\"TUNING\"}").status());
    }

    @Test
    void unknownSortIsRejected() {
        assertEquals(400, get("/cars/" + demoCarId() + "/interventions?sort=price").status());
    }
}
