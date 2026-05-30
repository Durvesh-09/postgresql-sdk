package com.example.postgressdk.executor;

import com.example.postgressdk.model.QueryResult;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class QueryExecutor {

    public QueryResult executeQuery(
            Connection connection,
            String query,
            long queryTimeoutSeconds,
            Object... params
    ) throws Exception {

        validateSql(query);

        List<Map<String, Object>> rows = new ArrayList<>();
        List<String> columnNames = new ArrayList<>();

        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setQueryTimeout((int) queryTimeoutSeconds);
            bindParams(statement, params);

            try (ResultSet resultSet = statement.executeQuery()) {
                ResultSetMetaData metaData = resultSet.getMetaData();
                int columnCount = metaData.getColumnCount();

                for (int i = 1; i <= columnCount; i++) {
                    columnNames.add(metaData.getColumnLabel(i));
                }

                while (resultSet.next()) {
                    Map<String, Object> row = new HashMap<>();

                    for (int i = 1; i <= columnCount; i++) {
                        row.put(metaData.getColumnLabel(i), resultSet.getObject(i));
                    }

                    rows.add(row);
                }
            }
        }

        return new QueryResult(rows, columnNames);
    }

    public QueryResult executeUpdate(
            Connection connection,
            String query,
            long queryTimeoutSeconds,
            Object... params
    ) throws Exception {

        validateSql(query);

        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setQueryTimeout((int) queryTimeoutSeconds);
            bindParams(statement, params);
            int affectedRows = statement.executeUpdate();
            return new QueryResult(affectedRows);
        }
    }

    private void bindParams(PreparedStatement statement, Object... params) throws Exception {
        for (int i = 0; i < params.length; i++) {
            statement.setObject(i + 1, params[i]);
        }
    }

    private void validateSql(String query) {
        if (query == null || query.isBlank()) {
            throw new IllegalArgumentException("SQL query must not be null or blank");
        }
    }
}
