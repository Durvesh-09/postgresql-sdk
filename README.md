# Dynamic Production PostgreSQL SDK: Integration Guide

## Overview
The **Dynamic Production PostgreSQL SDK** is a lightweight, production-ready Java library designed to simplify interactions with PostgreSQL databases. It abstracts away JDBC boilerplate while providing high-performance connection pooling (via HikariCP), dynamic query execution, parameterized SQL, and robust transaction management.

## Features
- Dynamic SQL with no hardcoded table names
- HikariCP connection pooling with leak detection
- Parameterized queries to prevent SQL injection
- SELECT and write operations (INSERT/UPDATE/DELETE)
- Transaction support with automatic rollback
- Config validation
- SSL support
- Query timeouts
- Structured logging via SLF4J
- Health check helper

## Prerequisites
Before integrating this SDK into your project, ensure your environment meets the following requirements:
*   **Java Version**: JDK 17 or higher.
*   **Build Tool**: Maven 3.8+ (or Gradle equivalent).
*   **Database**: PostgreSQL 12 or higher (tested via testcontainers with Postgres 16).

## Build & Test

Build the project locally:
```bash
mvn clean install
```

Run the tests (Unit tests run without Docker. Integration tests use Testcontainers and require Docker):
```bash
mvn test
```

## 1. Installation

If the project is deployed to a remote repository (like GitHub Packages, as defined in the `pom.xml`), you can include it in your project's `pom.xml`:

```xml
<dependency>
    <groupId>com.example</groupId>
    <artifactId>dynamic-production-postgres-sdk</artifactId>
    <version>1.0.0</version>
</dependency>
```

## 2. Configuration

You can configure the SDK in two ways: Programmatically via a Builder, or dynamically via Environment Variables.

### Option A: Environment Variables (Recommended for Cloud/Docker)
The SDK provides a built-in method to read standard environment variables.

```java
DatabaseConfig config = DatabaseConfig.fromEnvironment();
```

**Supported Environment Variables:**

| Variable | Required | Default | Description |
| :--- | :---: | :--- | :--- |
| `PG_HOST` | No | `localhost` | The hostname of the PostgreSQL server. |
| `PG_PORT` | No | `5432` | The port the database is listening on. |
| `PG_DATABASE` | **Yes** | — | The name of the database to connect to. |
| `PG_USERNAME` | **Yes** | — | Database user role. |
| `PG_PASSWORD` | **Yes** | — | Database password. |
| `PG_SSL_MODE` | No | — | SSL mode (e.g., `disable`, `require`, `verify-full`). |
| `PG_MAX_POOL_SIZE`| No | `10` | Maximum number of connections in the Hikari pool. |

### Option B: Programmatic Builder
If you are integrating this into an application with its own configuration management (like Spring Boot or Quarkus), map your config to the `DatabaseConfig.Builder`:

```java
DatabaseConfig config = DatabaseConfig.builder()
        .host("db.production.internal")
        .port(5432)
        .database("companydb")
        .username("admin")
        .password("super_secret")
        .sslMode("require")
        .maximumPoolSize(20)
        .connectionTimeoutMs(30_000)
        .queryTimeoutSeconds(15)
        .build();
```

## 3. Core Usage Examples

### Initialization and Resource Management
The main entry point is the `DatabaseClient`. **It is highly recommended to use a try-with-resources block** or register it as a singleton bean with a designated teardown method to ensure the connection pool shuts down gracefully.

```java
try (DatabaseClient client = DatabaseClient.fromConfig(config)) {
    // Application logic here
}
// Client is automatically closed here, releasing the HikariCP pool.
```

### Health Checks
Before handling traffic, you can verify database connectivity:

```java
if (!client.isHealthy()) {
    throw new IllegalStateException("Database is not reachable.");
}
```

### Executing SELECT Queries (Data Reading)
Use `executeQuery` for any queries returning a dataset. Always use parameterized queries (using `?`) to prevent SQL injection.

```java
QueryResult result = client.executeQuery(
        "SELECT id, name, active FROM users WHERE role = ? AND active = ?", 
        "ADMIN", 
        true
);

System.out.println("Columns: " + result.getColumnNames()); // [id, name, active]

// Iterate over results. Each row is a Map<String, Object>
for (Map<String, Object> row : result.getRows()) {
    System.out.println("ID: " + row.get("id") + ", Name: " + row.get("name"));
}
```

### Executing UPDATE / INSERT / DELETE (Data Modification)
Use `executeUpdate` for Data Manipulation Language (DML) or Data Definition Language (DDL).

```java
QueryResult result = client.executeUpdate(
        "INSERT INTO audit_log (event_type, details) VALUES (?, ?)",
        "USER_LOGIN",
        "User 42 logged in successfully"
);

System.out.println("Rows inserted: " + result.getAffectedRows());
```

### Transactions
The SDK handles transactions via callbacks. If an exception is thrown inside the callback, the SDK will **automatically roll back** the entire transaction.

```java
client.executeInTransaction(tx -> {
    // 'tx' exposes executeUpdate and executeQuery just like DatabaseClient
    tx.executeUpdate("UPDATE accounts SET balance = balance - ? WHERE id = ?", 500, 1);
    tx.executeUpdate("UPDATE accounts SET balance = balance + ? WHERE id = ?", 500, 2);
    
    // If an exception occurs here, the above updates are rolled back
});
// Automatically commits upon successful completion of the block
```

## 4. Crucial Considerations for Developers

### 1. Connection Pool Lifecycle
*   **Do not create multiple `DatabaseClient` instances for the same database.**
*   Create **one instance at application startup** and share it across your services.
*   **Always call `client.close()`** during application shutdown. Failing to do so can lead to connection leaks on the database server.

### 2. SQL Injection Prevention
*   **Never concatenate strings to build SQL queries.** 
*   Always use the `?` placeholders and pass variables as trailing arguments.

### 3. Immutable Result Sets
*   The `QueryResult` object returned by the SDK uses an **unmodifiable collection** for its rows. Attempting to add or modify data inside `result.getRows()` will throw an `UnsupportedOperationException`.

### 4. Exception Handling
*   The SDK throws custom *unchecked exceptions* (e.g., `QueryExecutionException`, `ConnectionException`, `ConfigurationException`). You are not forced to write `try-catch` blocks everywhere, but you *must* have a global exception handler in your application.

### 5. Pool Sizing and Timeouts
*   Balance the default `maximumPoolSize` (10) against your PostgreSQL server's `max_connections` limit.
*   Increase `queryTimeoutSeconds` (default: 30) if your application performs long-running batch processing.

### 6. Transaction Thread Safety
*   The `TransactionCallback` executes synchronously on the calling thread. Ensure that logic placed inside the `executeInTransaction` block does not involve long-running blocking external HTTP calls to prevent connection pool exhaustion.

## Project Structure

```
src/main/java/com/example/postgressdk/
├── client/          Public API
├── config/          Database configuration
├── connection/      HikariCP pool management
├── connector/       PostgreSQL operations
├── executor/        SQL execution
├── model/           QueryResult
├── transaction/     Transaction callback API
└── exception/       SDK exceptions
```
