package com.hft.gateway.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
public class OrderCancellationController {

    @DeleteMapping("/{orderId}")
    public ResponseEntity<String> cancelOrder(@PathVariable String orderId) {
        // In a real implementation, this would publish a cancellation event to Kafka
        // The matching engine would then remove the order from the order book
        System.out.println("Cancellation requested for order: " + orderId);
        return ResponseEntity.ok("Order cancellation requested: " + orderId);
    }
}
