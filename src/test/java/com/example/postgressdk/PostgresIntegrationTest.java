package com.example.postgressdk;

import com.example.postgressdk.client.DatabaseClient;
import com.example.postgressdk.exception.QueryExecutionException;
import com.example.postgressdk.model.QueryResult;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Testcontainers(disabledWithoutDocker = true)
class PostgresIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("testdb")
            .withUsername("test")
            .withPassword("test");

    private static DatabaseClient client;

    @BeforeAll
    static void setUp() {
        client = DatabaseClient.builder()
                .host(postgres.getHost())
                .port(postgres.getMappedPort(5432))
                .database(postgres.getDatabaseName())
                .username(postgres.getUsername())
                .password(postgres.getPassword())
                .maximumPoolSize(2)
                .build();

        client.executeUpdate("""
                CREATE TABLE IF NOT EXISTS sdk_users (
                    id SERIAL PRIMARY KEY,
                    name TEXT NOT NULL
                )
                """);
    }

    @AfterAll
    static void tearDown() {
        if (client != null) {
            client.close();
        }
    }

    @Test
    void healthCheckPasses() {
        assertTrue(client.isHealthy());
    }

    @Test
    void executesSelectQuery() {
        QueryResult result = client.executeQuery("SELECT 1 AS value");

        assertEquals(1, result.getRowCount());
        assertEquals(List.of("value"), result.getColumnNames());
        assertEquals(1, result.getRows().get(0).get("value"));
    }

    @Test
    void executesParameterizedUpdateAndSelect() {
        client.executeUpdate("DELETE FROM sdk_users");

        QueryResult insertResult = client.executeUpdate(
                "INSERT INTO sdk_users (name) VALUES (?)",
                "alice"
        );

        assertEquals(1, insertResult.getAffectedRows());

        QueryResult selectResult = client.executeQuery(
                "SELECT name FROM sdk_users WHERE name = ?",
                "alice"
        );

        assertEquals(1, selectResult.getRowCount());
        assertEquals("alice", selectResult.getRows().get(0).get("name"));
    }

    @Test
    void rollsBackFailedTransaction() {
        client.executeUpdate("DELETE FROM sdk_users");

        try {
            client.executeInTransaction(tx -> {
                tx.executeUpdate("INSERT INTO sdk_users (name) VALUES (?)", "bob");
                throw new RuntimeException("force rollback");
            });
        } catch (QueryExecutionException ignored) {
            // expected
        }

        QueryResult result = client.executeQuery("SELECT COUNT(*) AS total FROM sdk_users");
        assertEquals(0L, ((Number) result.getRows().get(0).get("total")).longValue());
    }

    @Test
    void commitsSuccessfulTransaction() {
        client.executeUpdate("DELETE FROM sdk_users");

        client.executeInTransaction(tx -> {
            tx.executeUpdate("INSERT INTO sdk_users (name) VALUES (?)", "carol");
            tx.executeUpdate("INSERT INTO sdk_users (name) VALUES (?)", "dave");
        });

        QueryResult result = client.executeQuery("SELECT COUNT(*) AS total FROM sdk_users");
        assertEquals(2L, ((Number) result.getRows().get(0).get("total")).longValue());
    }
}
