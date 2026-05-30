package com.example.postgressdk.model;

import java.util.Collections;
import java.util.List;
import java.util.Map;

public class QueryResult {

    private final List<Map<String, Object>> rows;
    private final List<String> columnNames;
    private final int affectedRows;

    public QueryResult(List<Map<String, Object>> rows, List<String> columnNames) {
        this.rows = Collections.unmodifiableList(rows);
        this.columnNames = Collections.unmodifiableList(columnNames);
        this.affectedRows = -1;
    }

    public QueryResult(int affectedRows) {
        this.rows = List.of();
        this.columnNames = List.of();
        this.affectedRows = affectedRows;
    }

    public List<Map<String, Object>> getRows() {
        return rows;
    }

    public List<String> getColumnNames() {
        return columnNames;
    }

    public int getAffectedRows() {
        return affectedRows;
    }

    public boolean isUpdateResult() {
        return affectedRows >= 0;
    }

    public int getRowCount() {
        return rows.size();
    }
}
