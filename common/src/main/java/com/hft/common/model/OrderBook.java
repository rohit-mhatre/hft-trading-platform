package com.hft.common.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderBook {
    private String symbol;
    private List<OrderBookEntry> bids;
    private List<OrderBookEntry> asks;
    private long timestamp;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class OrderBookEntry {
        private double price;
        private int quantity;
    }
}
