package com.hft.gateway.service;

import com.hft.common.model.Order;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class OrderProducerService {

    @Autowired
    private KafkaTemplate<String, Order> kafkaTemplate;

    @Value("${kafka.topics.orders}")
    private String ordersTopic;

    public void sendOrder(Order order) {
        kafkaTemplate.send(ordersTopic, order.getSymbol(), order);
    }
}
