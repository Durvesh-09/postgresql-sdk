package com.example.postgressdk.model;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class QueryResultTest {

    @Test
    void queryResultExposesRowsAndColumns() {
        Map<String, Object> row = Map.of("id", 1, "name", "alice");
        QueryResult result = new QueryResult(List.of(row), List.of("id", "name"));

        assertEquals(1, result.getRowCount());
        assertEquals(List.of("id", "name"), result.getColumnNames());
        assertFalse(result.isUpdateResult());
        assertEquals(-1, result.getAffectedRows());
    }

    @Test
    void updateResultExposesAffectedRows() {
        QueryResult result = new QueryResult(3);

        assertTrue(result.isUpdateResult());
        assertEquals(3, result.getAffectedRows());
        assertTrue(result.getRows().isEmpty());
    }

    @Test
    void rowsAreUnmodifiable() {
        List<Map<String, Object>> rows = new ArrayList<>();
        rows.add(new HashMap<>(Map.of("id", 1)));

        QueryResult result = new QueryResult(rows, List.of("id"));

        assertThrows(UnsupportedOperationException.class, () -> result.getRows().add(Map.of()));
    }
}
