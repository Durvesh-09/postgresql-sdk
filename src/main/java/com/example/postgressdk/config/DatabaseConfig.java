package com.example.postgressdk.config;

import com.example.postgressdk.exception.ConfigurationException;

public class DatabaseConfig {

    public static final int DEFAULT_PORT = 5432;
    public static final int DEFAULT_MAX_POOL_SIZE = 10;
    public static final long DEFAULT_CONNECTION_TIMEOUT_MS = 30_000;
    public static final long DEFAULT_IDLE_TIMEOUT_MS = 600_000;
    public static final long DEFAULT_MAX_LIFETIME_MS = 1_800_000;
    public static final long DEFAULT_QUERY_TIMEOUT_SECONDS = 30;

    private final String host;
    private final int port;
    private final String database;
    private final String username;
    private final String password;
    private final String sslMode;
    private final int maximumPoolSize;
    private final long connectionTimeoutMs;
    private final long idleTimeoutMs;
    private final long maxLifetimeMs;
    private final long queryTimeoutSeconds;

    private DatabaseConfig(Builder builder) {
        this.host = builder.host;
        this.port = builder.port;
        this.database = builder.database;
        this.username = builder.username;
        this.password = builder.password;
        this.sslMode = builder.sslMode;
        this.maximumPoolSize = builder.maximumPoolSize;
        this.connectionTimeoutMs = builder.connectionTimeoutMs;
        this.idleTimeoutMs = builder.idleTimeoutMs;
        this.maxLifetimeMs = builder.maxLifetimeMs;
        this.queryTimeoutSeconds = builder.queryTimeoutSeconds;
    }

    public static DatabaseConfig fromEnvironment() {
        return builder()
                .host(env("PG_HOST", "localhost"))
                .port(Integer.parseInt(env("PG_PORT", String.valueOf(DEFAULT_PORT))))
                .database(requireEnv("PG_DATABASE"))
                .username(requireEnv("PG_USERNAME"))
                .password(requireEnv("PG_PASSWORD"))
                .sslMode(env("PG_SSL_MODE", null))
                .maximumPoolSize(Integer.parseInt(env("PG_MAX_POOL_SIZE", String.valueOf(DEFAULT_MAX_POOL_SIZE))))
                .build();
    }

    private static String env(String key, String defaultValue) {
        String value = System.getenv(key);
        return value == null || value.isBlank() ? defaultValue : value.trim();
    }

    private static String requireEnv(String key) {
        String value = System.getenv(key);
        if (value == null || value.isBlank()) {
            throw new ConfigurationException("Missing required environment variable: " + key);
        }
        return value.trim();
    }

    public String getJdbcUrl() {
        StringBuilder url = new StringBuilder("jdbc:postgresql://")
                .append(host)
                .append(":")
                .append(port)
                .append("/")
                .append(database);

        if (sslMode != null && !sslMode.isBlank()) {
            url.append("?sslmode=").append(sslMode);
        }

        return url.toString();
    }

    public String getHost() {
        return host;
    }

    public int getPort() {
        return port;
    }

    public String getDatabase() {
        return database;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public String getSslMode() {
        return sslMode;
    }

    public int getMaximumPoolSize() {
        return maximumPoolSize;
    }

    public long getConnectionTimeoutMs() {
        return connectionTimeoutMs;
    }

    public long getIdleTimeoutMs() {
        return idleTimeoutMs;
    }

    public long getMaxLifetimeMs() {
        return maxLifetimeMs;
    }

    public long getQueryTimeoutSeconds() {
        return queryTimeoutSeconds;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {

        private String host;
        private int port = DEFAULT_PORT;
        private String database;
        private String username;
        private String password;
        private String sslMode;
        private int maximumPoolSize = DEFAULT_MAX_POOL_SIZE;
        private long connectionTimeoutMs = DEFAULT_CONNECTION_TIMEOUT_MS;
        private long idleTimeoutMs = DEFAULT_IDLE_TIMEOUT_MS;
        private long maxLifetimeMs = DEFAULT_MAX_LIFETIME_MS;
        private long queryTimeoutSeconds = DEFAULT_QUERY_TIMEOUT_SECONDS;

        public Builder host(String host) {
            this.host = host;
            return this;
        }

        public Builder port(int port) {
            this.port = port;
            return this;
        }

        public Builder database(String database) {
            this.database = database;
            return this;
        }

        public Builder username(String username) {
            this.username = username;
            return this;
        }

        public Builder password(String password) {
            this.password = password;
            return this;
        }

        public Builder sslMode(String sslMode) {
            this.sslMode = sslMode;
            return this;
        }

        public Builder maximumPoolSize(int maximumPoolSize) {
            this.maximumPoolSize = maximumPoolSize;
            return this;
        }

        public Builder connectionTimeoutMs(long connectionTimeoutMs) {
            this.connectionTimeoutMs = connectionTimeoutMs;
            return this;
        }

        public Builder idleTimeoutMs(long idleTimeoutMs) {
            this.idleTimeoutMs = idleTimeoutMs;
            return this;
        }

        public Builder maxLifetimeMs(long maxLifetimeMs) {
            this.maxLifetimeMs = maxLifetimeMs;
            return this;
        }

        public Builder queryTimeoutSeconds(long queryTimeoutSeconds) {
            this.queryTimeoutSeconds = queryTimeoutSeconds;
            return this;
        }

        public DatabaseConfig build() {
            validate();
            return new DatabaseConfig(this);
        }

        private void validate() {
            if (host == null || host.isBlank()) {
                throw new ConfigurationException("host is required");
            }
            if (port <= 0 || port > 65535) {
                throw new ConfigurationException("port must be between 1 and 65535");
            }
            if (database == null || database.isBlank()) {
                throw new ConfigurationException("database is required");
            }
            if (username == null || username.isBlank()) {
                throw new ConfigurationException("username is required");
            }
            if (password == null) {
                throw new ConfigurationException("password is required");
            }
            if (maximumPoolSize < 1) {
                throw new ConfigurationException("maximumPoolSize must be at least 1");
            }
            if (connectionTimeoutMs < 1) {
                throw new ConfigurationException("connectionTimeoutMs must be positive");
            }
            if (queryTimeoutSeconds < 1) {
                throw new ConfigurationException("queryTimeoutSeconds must be positive");
            }
        }
    }

    @Override
    public String toString() {
        return "DatabaseConfig{host='" + host + "', port=" + port + ", database='" + database
                + "', username='" + username + "', sslMode='" + sslMode + "', maximumPoolSize="
                + maximumPoolSize + "}";
    }
}
