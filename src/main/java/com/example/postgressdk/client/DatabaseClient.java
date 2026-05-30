package com.example.postgressdk.client;

import com.example.postgressdk.config.DatabaseConfig;
import com.example.postgressdk.connection.ConnectionManager;
import com.example.postgressdk.connector.PostgresConnector;
import com.example.postgressdk.model.QueryResult;
import com.example.postgressdk.transaction.TransactionCallback;

public class DatabaseClient implements AutoCloseable {

    private final PostgresConnector connector;

    private DatabaseClient(DatabaseConfig config) {
        ConnectionManager connectionManager = new ConnectionManager(config);
        this.connector = new PostgresConnector(connectionManager, config);
    }

    public static Builder builder() {
        return new Builder();
    }

    public static DatabaseClient fromConfig(DatabaseConfig config) {
        return builder()
                .host(config.getHost())
                .port(config.getPort())
                .database(config.getDatabase())
                .username(config.getUsername())
                .password(config.getPassword())
                .sslMode(config.getSslMode())
                .maximumPoolSize(config.getMaximumPoolSize())
                .connectionTimeoutMs(config.getConnectionTimeoutMs())
                .idleTimeoutMs(config.getIdleTimeoutMs())
                .maxLifetimeMs(config.getMaxLifetimeMs())
                .queryTimeoutSeconds(config.getQueryTimeoutSeconds())
                .build();
    }

    public QueryResult executeQuery(String query, Object... params) {
        return connector.executeQuery(query, params);
    }

    public QueryResult executeUpdate(String query, Object... params) {
        return connector.executeUpdate(query, params);
    }

    public void executeInTransaction(TransactionCallback callback) {
        connector.executeInTransaction(callback);
    }

    public boolean isHealthy() {
        return connector.isHealthy();
    }

    @Override
    public void close() {
        connector.close();
    }

    public static class Builder {

        private final DatabaseConfig.Builder configBuilder = DatabaseConfig.builder();

        public Builder host(String host) {
            configBuilder.host(host);
            return this;
        }

        public Builder port(int port) {
            configBuilder.port(port);
            return this;
        }

        public Builder database(String database) {
            configBuilder.database(database);
            return this;
        }

        public Builder username(String username) {
            configBuilder.username(username);
            return this;
        }

        public Builder password(String password) {
            configBuilder.password(password);
            return this;
        }

        public Builder sslMode(String sslMode) {
            configBuilder.sslMode(sslMode);
            return this;
        }

        public Builder maximumPoolSize(int maximumPoolSize) {
            configBuilder.maximumPoolSize(maximumPoolSize);
            return this;
        }

        public Builder connectionTimeoutMs(long connectionTimeoutMs) {
            configBuilder.connectionTimeoutMs(connectionTimeoutMs);
            return this;
        }

        public Builder idleTimeoutMs(long idleTimeoutMs) {
            configBuilder.idleTimeoutMs(idleTimeoutMs);
            return this;
        }

        public Builder maxLifetimeMs(long maxLifetimeMs) {
            configBuilder.maxLifetimeMs(maxLifetimeMs);
            return this;
        }

        public Builder queryTimeoutSeconds(long queryTimeoutSeconds) {
            configBuilder.queryTimeoutSeconds(queryTimeoutSeconds);
            return this;
        }

        public DatabaseClient build() {
            return new DatabaseClient(configBuilder.build());
        }
    }
}
