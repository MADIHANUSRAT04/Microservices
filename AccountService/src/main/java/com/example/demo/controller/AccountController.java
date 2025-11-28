package com.example.demo.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.*;
import com.example.demo.model.Account;
import com.example.demo.service.AccountService;

@RestController
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
@Slf4j
public class AccountController {

    private final AccountService service;

    @PostMapping
    public Account createAccount(@RequestBody Account account) {
        log.info("API: Create Account");
        return service.createAccount(account);
    }

    @GetMapping("/{acc}")
    public Account getAccount(@PathVariable String acc) {
        log.info("API: Get Account {}", acc);
        return service.getAccount(acc);
    }

    @PutMapping("/{acc}/balance")
    public Account updateBalance(@PathVariable String acc,
                                 @RequestBody Map<String, Object> request) {
        Double amount = Double.valueOf(request.get("amount").toString());
        log.info("API: Update Balance {}", acc);
        return service.updateBalance(acc, amount);
    }

    @PutMapping("/{acc}/status")
    public Account updateStatus(@PathVariable String acc,
                                @RequestBody Map<String, Object> request) {
        String status = request.get("status").toString();
        log.info("API: Update Status {}", acc);
        return service.updateStatus(acc, status);
    }
    
    @GetMapping
    public List<Account> getAllAccounts() {
        return service.getAllAccounts();
    }

}


