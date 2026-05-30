package com.example.postgressdk.transaction;

import com.example.postgressdk.model.QueryResult;

public interface TransactionOperations {

    QueryResult executeQuery(String query, Object... params);

    QueryResult executeUpdate(String query, Object... params);
}
