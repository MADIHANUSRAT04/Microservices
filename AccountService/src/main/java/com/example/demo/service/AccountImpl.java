package com.example.demo.service;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.demo.exceptions.*;
import com.example.demo.model.Account;
import com.example.demo.repo.AccountRepository;

@Service
@RequiredArgsConstructor
@Slf4j
public class AccountImpl implements AccountService {

    private final AccountRepository repo;

    @Override
    public Account createAccount(Account account) {

        if (account.getHolderName() == null || account.getHolderName().isBlank()) {
            throw new InvalidStatusException("Holder name is required");
        }

        // Generate account number: first 3 letters + random 4 digits
        String name = account.getHolderName().trim().toUpperCase();

        String prefix = name.length() < 3 ? name : name.substring(0, 3);
        int rand = (int) (Math.random() * 9000) + 1000;

        String accNo = prefix + rand;

        log.info("Generated Account Number: {}", accNo);

        account.setAccountNumber(accNo);
        account.setBalance(0.0);
        account.setStatus("ACTIVE");

        return repo.save(account);
    }

    @Override
    public Account getAccount(String accountNumber) {
        return repo.findByAccountNumber(accountNumber)
                .orElseThrow(() ->
                        new AccountNotFoundException("Account not found: " + accountNumber));
    }

    @Override
    public Account updateBalance(String accountNumber, Double amount) {

        if (amount == null || amount < 0) {
            throw new InvalidAmountException("Amount must be positive");
        }

        Account acc = repo.findByAccountNumber(accountNumber)
                .orElseThrow(() ->
                        new AccountNotFoundException("Account not found: " + accountNumber));

        log.info("Updating balance {} -> {}", acc.getBalance(), amount);

        acc.setBalance(amount);
        return repo.save(acc);
    }

    @Override
    public Account updateStatus(String accountNumber, String status) {

        if (status == null || status.isBlank()) {
            throw new InvalidStatusException("Status is required");
        }

        String st = status.toUpperCase();
        if (!st.equals("ACTIVE") && !st.equals("INACTIVE")) {
            throw new InvalidStatusException("Status must be ACTIVE or INACTIVE");
        }

        Account acc = repo.findByAccountNumber(accountNumber)
                .orElseThrow(() ->
                        new AccountNotFoundException("Account not found: " + accountNumber));

        log.info("Updating status {} -> {}", acc.getStatus(), st);

        acc.setStatus(st);
        return repo.save(acc);
    }
    @Override
    public List<Account> getAllAccounts() {
        return repo.findAll(); // if empty, returns []
    }
}

