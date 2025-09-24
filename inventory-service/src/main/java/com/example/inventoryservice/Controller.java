package com.example.inventoryservice;

import java.util.Map;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/inventory")
public class Controller {

    @PostMapping("/{orderId}")
    public Map<String, String> reserveInventory(@PathVariable("orderId") String orderId) {
        return Map.of("result", "Inventory reserved for order " + orderId);
    }
}
