package com.hft.matching.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hft.common.model.OrderBook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
public class RedisSnapshotService {

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private static final String ORDERBOOK_PREFIX = "orderbook:";
    private static final long SNAPSHOT_TTL_HOURS = 24;

    public void saveOrderBookSnapshot(String symbol, OrderBook orderBook) {
        try {
            String key = ORDERBOOK_PREFIX + symbol;
            String json = objectMapper.writeValueAsString(orderBook);
            redisTemplate.opsForValue().set(key, json, SNAPSHOT_TTL_HOURS, TimeUnit.HOURS);
            System.out.println("Saved order book snapshot for " + symbol);
        } catch (JsonProcessingException e) {
            System.err.println("Error saving order book snapshot: " + e.getMessage());
        }
    }

    public OrderBook loadOrderBookSnapshot(String symbol) {
        try {
            String key = ORDERBOOK_PREFIX + symbol;
            String json = redisTemplate.opsForValue().get(key);
            if (json != null) {
                OrderBook snapshot = objectMapper.readValue(json, OrderBook.class);
                System.out.println("Loaded order book snapshot for " + symbol);
                return snapshot;
            }
        } catch (Exception e) {
            System.err.println("Error loading order book snapshot: " + e.getMessage());
        }
        return null;
    }

    public void deleteOrderBookSnapshot(String symbol) {
        String key = ORDERBOOK_PREFIX + symbol;
        redisTemplate.delete(key);
    }
}
