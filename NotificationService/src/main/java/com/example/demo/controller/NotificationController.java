package com.example.demo.controller;

import lombok.extern.slf4j.Slf4j;

import java.util.Map;

import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api/notifications")
@Slf4j
public class NotificationController {

    @PostMapping("/send")
    public Map<String, Object> sendNotification(@RequestBody Map<String, Object> request) {

        log.info("NOTIFICATION SENT: {}", request);

        return Map.of(
                "status", "SUCCESS",
                "message", "Notification processed",
                "data", request
        );
    }
}
