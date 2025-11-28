package com.example.demo.controllers;


import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import com.example.demo.model.Transaction;
import com.example.demo.service.TransactionService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
@Slf4j
public class TransactionController {

    private final TransactionService service;

    @PostMapping("/deposit")
    public Transaction deposit(@RequestBody Map<String, Object> request) {
        return service.deposit(request);
    }

    @PostMapping("/withdraw")
    public Transaction withdraw(@RequestBody Map<String, Object> request) {
        return service.withdraw(request);
    }

    @PostMapping("/transfer")
    public Transaction transfer(@RequestBody Map<String, Object> request) {
        return service.transfer(request);
    }

    @GetMapping("/account/{acc}")
    public List<Transaction> getTransactions(@PathVariable String acc) {
        return service.getTransactions(acc);
    }
}

