package com.example.carlog.validation;

import com.example.carlog.regression.ApiTestBase;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Validation of the data sent by the user: wrong data must be rejected with a clear error,
 * and nothing may be saved in the database when a request is rejected.
 */
class InputValidationTest extends ApiTestBase {

    /** Car -> Motor -> one empty intervention; returns the id of the intervention. */
    private long newIntervention() {
        long carId = create("/cars", "{\"name\":\"Test input\"}");
        long systemId = create("/cars/" + carId + "/systems", "{\"name\":\"Motor\"}");
        return create("/systems/" + systemId + "/interventions", "{\"name\":\"Reparatie\"}");
    }

    @Test
    void invalidDataIsRejectedAndNothingIsSaved() {
        long interventionId = newIntervention();
        List<String> invalidBodies = List.of(
                "{\"type\":\"part\",\"partName\":\"Ulei\",\"quantity\":1,\"unitPrice\":-5}", // negative price
                "{\"type\":\"part\",\"quantity\":1,\"unitPrice\":40}",                      // no name
                "{\"type\":\"mileage\",\"km\":\"multi\"}",                                  // text, not number
                "{\"type\":\"engine\"}",                                                    // unknown type
                "{\"type\":\"note\",\"text\": ");                                           // broken JSON

        for (String body : invalidBodies) {
            assertEquals(400, post("/interventions/" + interventionId + "/elements", body).status(), body);
        }

        assertEquals(0, get("/elements/" + interventionId).json().get("children").size());
    }

    @Test
    void errorMessageExplainsWhatIsWrong() {
        long interventionId = newIntervention();

        Response response = post("/interventions/" + interventionId + "/elements",
                "{\"type\":\"mileage\",\"km\":-1}");

        assertEquals(400, response.status());
        assertEquals("Field 'km' must be a positive number", response.json().get("error").asString());
    }

    @Test
    void missingElementGives404AndNothingIsSaved() {
        int carsBefore = get("/cars").json().size();

        assertEquals(404, post("/cars/999999/systems", "{\"name\":\"Motor\"}").status());
        assertEquals(404, delete("/elements/999999").status());

        assertEquals(carsBefore, get("/cars").json().size());
    }
}
