package com.example.postgressdk.executor;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class QueryExecutorTest {

    private final QueryExecutor queryExecutor = new QueryExecutor();

    @Test
    void rejectsBlankQuery() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                queryExecutor.executeQuery(null, "   ", 30)
        );

        assertEquals("SQL query must not be null or blank", ex.getMessage());
    }
}
