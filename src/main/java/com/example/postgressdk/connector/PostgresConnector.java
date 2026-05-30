package com.example.postgressdk.connector;

import com.example.postgressdk.config.DatabaseConfig;
import com.example.postgressdk.connection.ConnectionManager;
import com.example.postgressdk.exception.QueryExecutionException;
import com.example.postgressdk.executor.QueryExecutor;
import com.example.postgressdk.model.QueryResult;
import com.example.postgressdk.transaction.TransactionCallback;
import com.example.postgressdk.transaction.TransactionOperations;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;

public class PostgresConnector implements AutoCloseable {

    private static final Logger log = LoggerFactory.getLogger(PostgresConnector.class);

    private final ConnectionManager connectionManager;
    private final QueryExecutor queryExecutor;
    private final DatabaseConfig config;

    public PostgresConnector(ConnectionManager connectionManager, DatabaseConfig config) {
        this.connectionManager = connectionManager;
        this.queryExecutor = new QueryExecutor();
        this.config = config;
    }

    public QueryResult executeQuery(String query, Object... params) {
        try (Connection connection = connectionManager.getConnection()) {
            log.debug("Executing query");
            return queryExecutor.executeQuery(
                    connection,
                    query,
                    config.getQueryTimeoutSeconds(),
                    params
            );
        } catch (Exception ex) {
            throw new QueryExecutionException("Query execution failed", ex);
        }
    }

    public QueryResult executeUpdate(String query, Object... params) {
        try (Connection connection = connectionManager.getConnection()) {
            log.debug("Executing update");
            return queryExecutor.executeUpdate(
                    connection,
                    query,
                    config.getQueryTimeoutSeconds(),
                    params
            );
        } catch (Exception ex) {
            throw new QueryExecutionException("Update execution failed", ex);
        }
    }

    public void executeInTransaction(TransactionCallback callback) {
        try (Connection connection = connectionManager.getConnection()) {
            boolean previousAutoCommit = connection.getAutoCommit();
            connection.setAutoCommit(false);

            TransactionOperations operations = new TransactionOperations() {
                @Override
                public QueryResult executeQuery(String query, Object... params) {
                    try {
                        return queryExecutor.executeQuery(
                                connection,
                                query,
                                config.getQueryTimeoutSeconds(),
                                params
                        );
                    } catch (Exception ex) {
                        throw new QueryExecutionException("Query execution failed in transaction", ex);
                    }
                }

                @Override
                public QueryResult executeUpdate(String query, Object... params) {
                    try {
                        return queryExecutor.executeUpdate(
                                connection,
                                query,
                                config.getQueryTimeoutSeconds(),
                                params
                        );
                    } catch (Exception ex) {
                        throw new QueryExecutionException("Update execution failed in transaction", ex);
                    }
                }
            };

            try {
                callback.execute(operations);
                connection.commit();
                log.debug("Transaction committed");
            } catch (Exception ex) {
                connection.rollback();
                log.warn("Transaction rolled back", ex);
                throw new QueryExecutionException("Transaction failed and was rolled back", ex);
            } finally {
                connection.setAutoCommit(previousAutoCommit);
            }
        } catch (QueryExecutionException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new QueryExecutionException("Transaction setup failed", ex);
        }
    }

    public boolean isHealthy() {
        return connectionManager.isHealthy();
    }

    @Override
    public void close() {
        connectionManager.close();
    }
}
