package com.example.carlog.regression;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

/**
 * Base class for the API tests (non-regression and validation tests).
 * Starts the whole application on a random port (with the in-memory test database)
 * and calls the REST API over HTTP, exactly like the web page does.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public abstract class ApiTestBase {

    protected static final String DEMO_PLATE = "B-123-ABC";

    private static final HttpClient HTTP = HttpClient.newHttpClient();
    private static final JsonMapper JSON = JsonMapper.builder().build();

    @Value("${local.server.port}")
    protected int port;

    /** Status code + body of an HTTP response. */
    protected record Response(int status, String text) {
        public JsonNode json() {
            return JSON.readTree(text);
        }
    }

    protected Response get(String path) {
        return send(HttpRequest.newBuilder(uri(path)).GET());
    }

    protected Response post(String path, String jsonBody) {
        return send(HttpRequest.newBuilder(uri(path))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody)));
    }

    protected Response delete(String path) {
        return send(HttpRequest.newBuilder(uri(path)).DELETE());
    }

    /** POST that must succeed with 201 Created; returns the id of the new element. */
    protected long create(String path, String jsonBody) {
        Response response = post(path, jsonBody);
        if (response.status() != 201) {
            throw new AssertionError("POST " + path + " returned " + response.status() + ": " + response.text());
        }
        return response.json().get("id").asLong();
    }

    /** Id of the demo car added by DataSeeder at startup. */
    protected long demoCarId() {
        for (JsonNode car : get("/cars").json()) {
            if (DEMO_PLATE.equals(car.get("plate").asString())) {
                return car.get("id").asLong();
            }
        }
        throw new AssertionError("Demo car " + DEMO_PLATE + " not found");
    }

    private URI uri(String path) {
        return URI.create("http://localhost:" + port + path);
    }

    private Response send(HttpRequest.Builder request) {
        try {
            HttpResponse<String> response = HTTP.send(request.build(), HttpResponse.BodyHandlers.ofString());
            return new Response(response.statusCode(), response.body());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        }
    }
}
