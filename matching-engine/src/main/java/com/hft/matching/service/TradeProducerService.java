package com.hft.matching.service;

import com.hft.common.model.Trade;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class TradeProducerService {

    @Autowired
    private KafkaTemplate<String, Trade> kafkaTemplate;

    @Value("${kafka.topics.trades}")
    private String tradesTopic;

    public void sendTrade(Trade trade) {
        kafkaTemplate.send(tradesTopic, trade.getSymbol(), trade);
        System.out.println("Published trade: " + trade);
    }
}
