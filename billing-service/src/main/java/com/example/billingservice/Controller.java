package com.example.billingservice;

import java.util.Map;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/billing")
public class Controller {

    @PostMapping("/{orderId}")
    public Map<String, String> processPayment(@PathVariable("orderId") String orderId) {
        return Map.of("result", "Payment processed for order " + orderId);
    }
}
