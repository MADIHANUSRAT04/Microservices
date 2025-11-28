package com.example.demo.feignclient;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
@FeignClient(name = "NotificationService")
public interface NotificationClient {

    @PostMapping("/api/notifications/send")
    Map<String, Object> send(@RequestBody Map<String, Object> request);
}

