package com.hft.common.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Order {
    private String orderId;
    private String userId;
    private String symbol;
    private double price;
    private int quantity;
    private Side side;
    private OrderType type = OrderType.LIMIT; // Default to LIMIT
    private long timestamp;

    public enum Side {
        BUY, SELL
    }

    public enum OrderType {
        LIMIT, MARKET
    }
}
