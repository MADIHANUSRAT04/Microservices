package com.example.demo;

import com.example.demo.exceptions.InsufficientBalanceException;
import com.example.demo.exceptions.InvalidAmountException;
import com.example.demo.feignclient.AccountClient;
import com.example.demo.model.Transaction;
import com.example.demo.repo.TransactionRepository;
import com.example.demo.service.TransactionImpl;

import org.junit.jupiter.api.Test;
import org.mockito.*;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class TransactionServiceTest {

    @Mock
    private AccountClient accountClient;

    @Mock
    private TransactionRepository repo;

    @InjectMocks
    private TransactionImpl service;

    public TransactionServiceTest() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testDepositSuccess() {
        Map<String, Object> account = Map.of(
                "accountNumber", "MAD1234",
                "balance", 1000.0
        );

        when(accountClient.getAccount("MAD1234")).thenReturn(account);
        when(repo.save(any(Transaction.class))).thenAnswer(i -> i.getArguments()[0]);

        Map<String, Object> req = Map.of(
                "accountNumber", "MAD1234",
                "amount", 500
        );

        Transaction result = service.deposit(req);

        assertEquals("DEPOSIT", result.getType());
        assertEquals(500.0, result.getAmount());
    }

    @Test
    void testWithdrawInsufficientBalance() {
        Map<String, Object> account = Map.of(
                "accountNumber", "MAD1234",
                "balance", 100.0
        );

        when(accountClient.getAccount("MAD1234")).thenReturn(account);

        Map<String, Object> req = Map.of(
                "accountNumber", "MAD1234",
                "amount", 500
        );

        assertThrows(InsufficientBalanceException.class, () -> {
            service.withdraw(req);
        });
    }

    @Test
    void testDepositInvalidAmount() {
        Map<String, Object> req = Map.of(
                "accountNumber", "MAD1234",
                "amount", -50
        );

        assertThrows(InvalidAmountException.class, () -> {
            service.deposit(req);
        });
    }
}
