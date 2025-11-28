package com.example.demo.service;
import java.util.List;
import java.util.Map;

import com.example.demo.model.Transaction;

public interface TransactionService {

    Transaction deposit(Map<String, Object> request);
    Transaction withdraw(Map<String, Object> request);
    Transaction transfer(Map<String, Object> request);
    List<Transaction> getTransactions(String accountNumber);
}

