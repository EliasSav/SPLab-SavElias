package com.example.carlog.validation;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * Validation of the first requirement: the database runs on another machine (PostgreSQL in the cloud).
 * It uses the same db.properties as the application. Without it (e.g. a fresh clone from GitHub)
 * the tests are skipped, not failed. The tests only read from the database, they never change it.
 */
class CloudDatabaseValidationTest {

    private Properties connectionData() throws IOException {
        Path file = Path.of("db.properties");
        assumeTrue(Files.exists(file), "No db.properties: the cloud database tests are skipped");
        Properties data = new Properties();
        try (Reader reader = Files.newBufferedReader(file)) {
            data.load(reader);
        }
        return data;
    }

    @Test
    void databaseIsOnAnotherMachine() throws IOException {
        String url = connectionData().getProperty("DB_URL");

        assertTrue(url.startsWith("jdbc:postgresql://"), "the database must be PostgreSQL");
        assertFalse(url.contains("localhost") || url.contains("127.0.0.1"),
                "the database must not be on this computer");
    }

    @Test
    void cloudDatabaseAnswers() throws IOException, SQLException {
        Properties data = connectionData();

        try (Connection connection = DriverManager.getConnection(data.getProperty("DB_URL"),
                     data.getProperty("DB_USERNAME"), data.getProperty("DB_PASSWORD"));
             ResultSet result = connection.createStatement().executeQuery("select count(*) from element")) {

            assertTrue(result.next());
            assertTrue(result.getLong(1) >= 0);
        }
    }
}
