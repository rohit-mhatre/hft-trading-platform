package com.hft.marketdata.service;

import com.hft.common.model.Trade;
import com.hft.marketdata.controller.MarketDataWebSocketHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class TradeConsumerService {

    @Autowired
    private MarketDataWebSocketHandler webSocketHandler;

    @KafkaListener(topics = "${kafka.topics.trades}", groupId = "${spring.kafka.consumer.group-id}")
    public void consumeTrade(Trade trade) {
        System.out.println("Broadcasting trade: " + trade);
        webSocketHandler.broadcast(trade);
    }
}
