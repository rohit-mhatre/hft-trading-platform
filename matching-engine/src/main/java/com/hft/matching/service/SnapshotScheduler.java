package com.hft.matching.service;

import com.hft.matching.core.OrderBook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@EnableScheduling
public class SnapshotScheduler {

    @Autowired
    private OrderConsumerService orderConsumerService;

    @Autowired
    private RedisSnapshotService redisSnapshotService;

    @Scheduled(fixedRate = 60000) // Every minute
    public void snapshotOrderBooks() {
        Map<String, OrderBook> orderBooks = orderConsumerService.getOrderBooks();
        for (Map.Entry<String, OrderBook> entry : orderBooks.entrySet()) {
            String symbol = entry.getKey();
            OrderBook orderBook = entry.getValue();
            com.hft.common.model.OrderBook snapshot = orderBook.getSnapshot();
            redisSnapshotService.saveOrderBookSnapshot(symbol, snapshot);
        }
        if (!orderBooks.isEmpty()) {
            System.out.println("Snapshotted " + orderBooks.size() + " order books to Redis");
        }
    }
}
