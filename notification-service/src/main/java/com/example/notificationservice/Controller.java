package com.example.notificationservice;

import java.util.Map;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/notify")
public class Controller {

    @PostMapping("/{orderId}")
    public Map<String, String> sendNotification(@PathVariable("orderId") String orderId) {
        return Map.of("result", "Notification sent for order " + orderId);
    }
}
