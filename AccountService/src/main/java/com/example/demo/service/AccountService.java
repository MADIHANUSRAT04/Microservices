package com.example.demo.service;

import java.util.List;

import com.example.demo.model.Account;

public interface AccountService {

    Account createAccount(Account account);
    Account getAccount(String accountNumber);
    List<Account> getAllAccounts();

    Account updateBalance(String accountNumber, Double amount);
    Account updateStatus(String accountNumber, String status);
}
