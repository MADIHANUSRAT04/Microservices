package com.example.demo.exceptions;

public class AccountNotFoundInTransactionException extends RuntimeException {
    public AccountNotFoundInTransactionException(String message) {
        super(message);
    }
}
