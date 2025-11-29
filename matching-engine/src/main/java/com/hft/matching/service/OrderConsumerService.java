package com.hft.matching.service;

import com.hft.common.model.Order;
import com.hft.common.model.Trade;
import com.hft.matching.core.OrderBook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class OrderConsumerService {

    @Autowired
    private TradeProducerService tradeProducerService;

    @Autowired
    private MetricsService metricsService;

    // One order book per symbol
    private final Map<String, OrderBook> orderBooks = new ConcurrentHashMap<>();

    @KafkaListener(topics = "${kafka.topics.orders}", groupId = "${spring.kafka.consumer.group-id}")
    public void consumeOrder(Order order) {
        io.micrometer.core.instrument.Timer.Sample sample = metricsService.startTimer();

        System.out.println("Received order: " + order);

        // Get or create order book for symbol
        OrderBook orderBook = orderBooks.computeIfAbsent(order.getSymbol(), OrderBook::new);

        // Process order and get trades
        List<Trade> trades = orderBook.processOrder(order);

        // Publish trades to Kafka
        for (Trade trade : trades) {
            tradeProducerService.sendTrade(trade);
        }

        // Record metrics
        metricsService.recordOrderProcessing(sample, trades.size());

        System.out.println("Processed order " + order.getOrderId() + ", generated " + trades.size() + " trades");
    }

    public Map<String, OrderBook> getOrderBooks() {
        return orderBooks;
    }
}
