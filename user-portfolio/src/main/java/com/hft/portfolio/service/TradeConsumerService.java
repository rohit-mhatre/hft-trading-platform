package com.hft.portfolio.service;

import com.hft.common.model.Trade;
import com.hft.portfolio.entity.User;
import com.hft.portfolio.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TradeConsumerService {

    @Autowired
    private UserRepository userRepository;

    @KafkaListener(topics = "${kafka.topics.trades}", groupId = "${spring.kafka.consumer.group-id}")
    @Transactional
    public void consumeTrade(Trade trade) {
        System.out.println("Received trade: " + trade);

        // This is a simplified implementation
        // In a real system, you would update user balances, positions, etc.
        System.out.println("Trade processed: " + trade.getTradeId());
    }
}
