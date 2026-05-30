package com.example.postgressdk;

import com.example.postgressdk.client.DatabaseClient;
import com.example.postgressdk.config.DatabaseConfig;
import com.example.postgressdk.model.QueryResult;

public class Main {

    public static void main(String[] args) {
        DatabaseConfig config = DatabaseConfig.fromEnvironment();

        // Join all args to robustly handle command line queries passed without quotes
        String query = args.length > 0 ? String.join(" ", args) : "SELECT NOW()";

        try (DatabaseClient client = DatabaseClient.fromConfig(config)) {

            if (!client.isHealthy()) {
                System.err.println("Database health check failed");
                client.close(); // Gracefully close the connection pool before exiting
                System.exit(1);
            }

            QueryResult result;
            String queryPrefix = query.trim().toUpperCase();

            // Route to executeUpdate for DML/DDL queries, otherwise default to executeQuery
            if (queryPrefix.matches("^(INSERT|UPDATE|DELETE|CREATE|DROP|ALTER|TRUNCATE).*")) {
                result = client.executeUpdate(query);
            } else {
                result = client.executeQuery(query);
            }

            if (result.isUpdateResult()) {
                System.out.println("Affected rows: " + result.getAffectedRows());
            } else {
                System.out.println("Columns: " + result.getColumnNames());
                result.getRows().forEach(System.out::println);
            }
        }
    }
}
