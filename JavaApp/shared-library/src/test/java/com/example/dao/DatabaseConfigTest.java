package com.example.dao;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests the database settings read from the environment variables (NFR06).
 */
class DatabaseConfigTest {

    private static final String URL = "jdbc:oracle:thin:@localhost:1521/XEPDB1";

    @Test
    void missingUrlGivesAClearError() {
        DaoException error = assertThrows(DaoException.class, () ->
                DatabaseConfig.create(Map.of("DB_USER", "SHOPROBOT", "DB_PASSWORD", "secret")));
        assertTrue(error.getMessage().contains("DB_URL"));
    }

    @Test
    void missingPasswordGivesAClearError() {
        DaoException error = assertThrows(DaoException.class, () ->
                DatabaseConfig.create(Map.of("DB_URL", URL, "DB_USER", "SHOPROBOT")));
        assertTrue(error.getMessage().contains("DB_PASSWORD"));
    }

    @Test
    void blankUserGivesAClearError() {
        DaoException error = assertThrows(DaoException.class, () ->
                DatabaseConfig.create(Map.of("DB_URL", URL, "DB_USER", " ", "DB_PASSWORD", "secret")));
        assertTrue(error.getMessage().contains("DB_USER"));
    }

    @Test
    void allVariablesCreateADataSource() {
        assertNotNull(DatabaseConfig.create(
                Map.of("DB_URL", URL, "DB_USER", "SHOPROBOT", "DB_PASSWORD", "secret")));
    }
}
