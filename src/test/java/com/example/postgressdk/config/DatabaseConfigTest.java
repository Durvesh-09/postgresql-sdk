package com.example.postgressdk.config;

import com.example.postgressdk.exception.ConfigurationException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DatabaseConfigTest {

    @Test
    void buildsValidConfigWithDefaults() {
        DatabaseConfig config = DatabaseConfig.builder()
                .host("localhost")
                .database("companydb")
                .username("postgres")
                .password("secret")
                .build();

        assertEquals("jdbc:postgresql://localhost:5432/companydb", config.getJdbcUrl());
        assertEquals(DatabaseConfig.DEFAULT_MAX_POOL_SIZE, config.getMaximumPoolSize());
        assertEquals(DatabaseConfig.DEFAULT_QUERY_TIMEOUT_SECONDS, config.getQueryTimeoutSeconds());
    }

    @Test
    void includesSslModeInJdbcUrl() {
        DatabaseConfig config = DatabaseConfig.builder()
                .host("db.example.com")
                .port(5432)
                .database("companydb")
                .username("postgres")
                .password("secret")
                .sslMode("require")
                .build();

        assertEquals(
                "jdbc:postgresql://db.example.com:5432/companydb?sslmode=require",
                config.getJdbcUrl()
        );
    }

    @Test
    void rejectsMissingHost() {
        ConfigurationException ex = assertThrows(ConfigurationException.class, () ->
                DatabaseConfig.builder()
                        .database("companydb")
                        .username("postgres")
                        .password("secret")
                        .build()
        );

        assertTrue(ex.getMessage().contains("host"));
    }

    @Test
    void rejectsInvalidPort() {
        assertThrows(ConfigurationException.class, () ->
                DatabaseConfig.builder()
                        .host("localhost")
                        .port(0)
                        .database("companydb")
                        .username("postgres")
                        .password("secret")
                        .build()
        );
    }

    @Test
    void rejectsMissingDatabase() {
        assertThrows(ConfigurationException.class, () ->
                DatabaseConfig.builder()
                        .host("localhost")
                        .username("postgres")
                        .password("secret")
                        .build()
        );
    }
}
