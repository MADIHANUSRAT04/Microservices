package com.example.demo.feignclient;

import org.springframework.stereotype.Component;
import java.util.Map;

@Component
public class AccountClientFallback implements AccountClient {

    @Override
    public Map<String, Object> getAccount(String accountNumber) {
        return null; // signify failure
    }

    @Override
    public Map<String, Object> updateBalance(String accountNumber, Map<String, Object> body) {
        return null;
    }
}
