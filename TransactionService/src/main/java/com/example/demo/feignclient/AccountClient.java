package com.example.demo.feignclient;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@FeignClient(
        name = "AccountService",
        fallback = AccountClientFallback.class
)
public interface AccountClient {

    @GetMapping("/api/accounts/{accountNumber}")
    Map<String, Object> getAccount(@PathVariable String accountNumber);

    @PutMapping("/api/accounts/{accountNumber}/balance")
    Map<String, Object> updateBalance(@PathVariable String accountNumber,
                                      @RequestBody Map<String, Object> body);
}

