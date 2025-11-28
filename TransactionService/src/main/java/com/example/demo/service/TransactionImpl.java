package com.example.demo.service;

import com.example.demo.exceptions.*;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;

import com.example.demo.feignclient.AccountClient;
import com.example.demo.model.Transaction;
import com.example.demo.repo.TransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class TransactionImpl implements TransactionService {

    private final TransactionRepository repo;
    private final AccountClient accountClient;

    private String generateTxnId() {
        return "TXN-" + System.currentTimeMillis();
    }

    //FALLBACKS 

    // Fallback for deposit() and withdraw()
    public Transaction accountFallback(Map<String, Object> req, Throwable ex) {

        String acc = req.containsKey("accountNumber")
                ? String.valueOf(req.get("accountNumber"))
                : "UNKNOWN";

        log.error(" CIRCUIT BREAKER ACTIVE – AccountService DOWN. Reason: {}", ex.getMessage());

        Transaction fallback = new Transaction();
        fallback.setTransactionId(generateTxnId());
        fallback.setSourceAccount(acc);
        fallback.setType("SERVICE_UNAVAILABLE");
        fallback.setStatus("FAILED");
        fallback.setAmount(0.0);
        fallback.setTimestamp(new Date());
        fallback.setDestinationAccount(null);

        return fallback;
    }

    // Fallback for transfer()
    public Transaction transferFallback(Map<String, Object> req, Throwable ex) {

        String from = req.containsKey("sourceAccount")
                ? String.valueOf(req.get("sourceAccount"))
                : "UNKNOWN";

        log.error("CIRCUIT BREAKER ACTIVE – AccountService DOWN (TRANSFER). Reason: {}", ex.getMessage());

        Transaction fallback = new Transaction();
        fallback.setTransactionId(generateTxnId());
        fallback.setSourceAccount(from);
        fallback.setDestinationAccount(null);
        fallback.setType("SERVICE_UNAVAILABLE");
        fallback.setAmount(0.0);
        fallback.setTimestamp(new Date());
        fallback.setStatus("FAILED");

        return fallback;
    }

    // DEPOSIT

    @Override
    @CircuitBreaker(name = "accountService", fallbackMethod = "accountFallback")
    public Transaction deposit(Map<String, Object> req) {

        String acc = String.valueOf(req.get("accountNumber"));
        Double amount = Double.valueOf(String.valueOf(req.get("amount")));

        if (amount <= 0) {
            throw new InvalidAmountException("Amount must be greater than 0");
        }

        // Call Account Service
        Map<String, Object> account = accountClient.getAccount(acc);
        if (account == null) {
            throw new AccountNotFoundInTransactionException("Account not found: " + acc);
        }

        Double oldBalance = Double.valueOf(String.valueOf(account.get("balance")));
        Double newBalance = oldBalance + amount;

        accountClient.updateBalance(acc, Map.of("amount", newBalance));

        Transaction t = new Transaction();
        t.setTransactionId(generateTxnId());
        t.setType("DEPOSIT");
        t.setAmount(amount);
        t.setSourceAccount(acc);
        t.setDestinationAccount(null);
        t.setTimestamp(new Date());
        t.setStatus("SUCCESS");

        Transaction saved = repo.save(t);
        log.info("Deposit Saved: {}", saved);

        return saved;
    }

    //  WITHDRAW 

    @Override
    @CircuitBreaker(name = "accountService", fallbackMethod = "accountFallback")
    public Transaction withdraw(Map<String, Object> req) {

        String acc = String.valueOf(req.get("accountNumber"));
        Double amount = Double.valueOf(String.valueOf(req.get("amount")));

        if (amount <= 0) {
            throw new InvalidAmountException("Amount must be greater than 0");
        }

        Map<String, Object> account = accountClient.getAccount(acc);
        if (account == null) {
            throw new AccountNotFoundInTransactionException("Account not found: " + acc);
        }

        Double oldBalance = Double.valueOf(String.valueOf(account.get("balance")));

        if (oldBalance < amount) {
            throw new InsufficientBalanceException("Insufficient Balance: " + acc);
        }

        Double newBalance = oldBalance - amount;
        accountClient.updateBalance(acc, Map.of("amount", newBalance));

        Transaction t = new Transaction();
        t.setTransactionId(generateTxnId());
        t.setType("WITHDRAW");
        t.setAmount(amount);
        t.setSourceAccount(acc);
        t.setDestinationAccount(null);
        t.setTimestamp(new Date());
        t.setStatus("SUCCESS");

        Transaction saved = repo.save(t);
        log.info("Withdraw Saved: {}", saved);

        return saved;
    }

    // TRANSFER 

    @Override
    @CircuitBreaker(name = "accountService", fallbackMethod = "transferFallback")
    public Transaction transfer(Map<String, Object> req) {

        String from = String.valueOf(req.get("sourceAccount"));
        String to   = String.valueOf(req.get("destinationAccount"));
        Double amount = Double.valueOf(String.valueOf(req.get("amount")));

        if (amount <= 0) {
            throw new InvalidAmountException("Amount must be greater than 0");
        }

        if (from.equals(to)) {
            throw new InvalidTransferException("Source and destination cannot be same");
        }

        Map<String, Object> accFrom = accountClient.getAccount(from);
        if (accFrom == null) {
            throw new AccountNotFoundInTransactionException("Account not found: " + from);
        }

        Map<String, Object> accTo = accountClient.getAccount(to);
        if (accTo == null) {
            throw new AccountNotFoundInTransactionException("Account not found: " + to);
        }

        Double fromBalance = Double.valueOf(String.valueOf(accFrom.get("balance")));
        Double toBalance   = Double.valueOf(String.valueOf(accTo.get("balance")));

        if (fromBalance < amount) {
            throw new InsufficientBalanceException("Insufficient Balance: " + from);
        }

        accountClient.updateBalance(from, Map.of("amount", fromBalance - amount));
        accountClient.updateBalance(to,   Map.of("amount", toBalance + amount));

        Transaction t = new Transaction();
        t.setTransactionId(generateTxnId());
        t.setType("TRANSFER");
        t.setAmount(amount);
        t.setSourceAccount(from);
        t.setDestinationAccount(to);
        t.setTimestamp(new Date());
        t.setStatus("SUCCESS");

        Transaction saved = repo.save(t);
        log.info("Transfer Saved: {}", saved);

        return saved;
    }

    // GET TRANSACTIONS

    @Override
    public List<Transaction> getTransactions(String accountNo) {
        return repo.findBySourceAccount(accountNo);
    }
}
