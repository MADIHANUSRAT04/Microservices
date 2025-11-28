package com.example.demo;


import com.example.demo.exceptions.AccountNotFoundException;
import com.example.demo.model.Account;
import com.example.demo.repo.AccountRepository;
import com.example.demo.service.AccountImpl;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class AccountServiceTest {

    @Mock
    private AccountRepository repo;

    @InjectMocks
    private AccountImpl service;

    public AccountServiceTest() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testGetAccountSuccess() {
        Account account = new Account();
        account.setAccountNumber("MAD1111");
        account.setHolderName("Madiha");
        account.setBalance(2000.0);
        account.setStatus("ACTIVE");

        when(repo.findByAccountNumber("MAD1111"))
                .thenReturn(Optional.of(account));

        Account result = service.getAccount("MAD1111");

        assertEquals("Madiha", result.getHolderName());
        assertEquals(2000.0, result.getBalance());
    }

    @Test
    void testGetAccountFail() {
        when(repo.findByAccountNumber("INVALID"))
                .thenReturn(Optional.empty());

        assertThrows(AccountNotFoundException.class, () -> {
            service.getAccount("INVALID");
        });
    }
}
