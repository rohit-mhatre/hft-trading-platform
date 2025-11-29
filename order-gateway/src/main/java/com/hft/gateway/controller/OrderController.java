package com.hft.gateway.controller;

import com.hft.common.model.Order;
import com.hft.gateway.service.OrderProducerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Autowired
    private OrderProducerService orderProducerService;

    @PostMapping
    public ResponseEntity<String> placeOrder(@RequestBody Order order) {
        // Generate order ID if not provided
        if (order.getOrderId() == null || order.getOrderId().isEmpty()) {
            order.setOrderId(UUID.randomUUID().toString());
        }

        // Set timestamp
        order.setTimestamp(System.currentTimeMillis());

        // Send to Kafka
        orderProducerService.sendOrder(order);

        return ResponseEntity.ok("Order placed: " + order.getOrderId());
    }
}
