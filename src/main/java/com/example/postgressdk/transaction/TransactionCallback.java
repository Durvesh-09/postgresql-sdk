package com.example.postgressdk.transaction;

import com.example.postgressdk.model.QueryResult;

@FunctionalInterface
public interface TransactionCallback {

    void execute(TransactionOperations operations) throws Exception;
}
