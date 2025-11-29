package com.hft.matching.core;

import com.hft.common.model.Order;
import com.hft.common.model.Trade;

import java.util.*;

public class OrderBook {
    private final String symbol;
    // Price -> List of Orders (FIFO)
    private final TreeMap<Double, LinkedList<Order>> bids = new TreeMap<>(Collections.reverseOrder());
    private final TreeMap<Double, LinkedList<Order>> asks = new TreeMap<>();

    public OrderBook(String symbol) {
        this.symbol = symbol;
    }

    public List<Trade> processOrder(Order order) {
        List<Trade> trades = new ArrayList<>();

        // For market orders, set price to extreme values to ensure matching
        if (order.getType() == Order.OrderType.MARKET) {
            if (order.getSide() == Order.Side.BUY) {
                order.setPrice(Double.MAX_VALUE); // Buy at any price
            } else {
                order.setPrice(0.0); // Sell at any price
            }
        }

        if (order.getSide() == Order.Side.BUY) {
            matchBuyOrder(order, trades);
        } else {
            matchSellOrder(order, trades);
        }
        return trades;
    }

    private void matchBuyOrder(Order buyOrder, List<Trade> trades) {
        Iterator<Map.Entry<Double, LinkedList<Order>>> askIterator = asks.entrySet().iterator();
        while (askIterator.hasNext() && buyOrder.getQuantity() > 0) {
            Map.Entry<Double, LinkedList<Order>> entry = askIterator.next();
            Double askPrice = entry.getKey();
            LinkedList<Order> ordersAtPrice = entry.getValue();

            if (buyOrder.getPrice() < askPrice) {
                break; // No match possible
            }

            matchOrders(buyOrder, ordersAtPrice, trades);

            if (ordersAtPrice.isEmpty()) {
                askIterator.remove();
            }
        }

        if (buyOrder.getQuantity() > 0) {
            bids.computeIfAbsent(buyOrder.getPrice(), k -> new LinkedList<>()).add(buyOrder);
        }
    }

    private void matchSellOrder(Order sellOrder, List<Trade> trades) {
        Iterator<Map.Entry<Double, LinkedList<Order>>> bidIterator = bids.entrySet().iterator();
        while (bidIterator.hasNext() && sellOrder.getQuantity() > 0) {
            Map.Entry<Double, LinkedList<Order>> entry = bidIterator.next();
            Double bidPrice = entry.getKey();
            LinkedList<Order> ordersAtPrice = entry.getValue();

            if (sellOrder.getPrice() > bidPrice) {
                break; // No match possible
            }

            matchOrders(sellOrder, ordersAtPrice, trades);

            if (ordersAtPrice.isEmpty()) {
                bidIterator.remove();
            }
        }

        if (sellOrder.getQuantity() > 0) {
            asks.computeIfAbsent(sellOrder.getPrice(), k -> new LinkedList<>()).add(sellOrder);
        }
    }

    private void matchOrders(Order incomingOrder, LinkedList<Order> restingOrders, List<Trade> trades) {
        Iterator<Order> iterator = restingOrders.iterator();
        while (iterator.hasNext() && incomingOrder.getQuantity() > 0) {
            Order restingOrder = iterator.next();
            int matchQuantity = Math.min(incomingOrder.getQuantity(), restingOrder.getQuantity());

            Trade trade = new Trade(
                    UUID.randomUUID().toString(),
                    incomingOrder.getSide() == Order.Side.BUY ? incomingOrder.getOrderId() : restingOrder.getOrderId(),
                    incomingOrder.getSide() == Order.Side.SELL ? incomingOrder.getOrderId() : restingOrder.getOrderId(),
                    symbol,
                    restingOrder.getPrice(), // Trade price is determined by the resting order
                    matchQuantity,
                    System.currentTimeMillis());
            trades.add(trade);

            incomingOrder.setQuantity(incomingOrder.getQuantity() - matchQuantity);
            restingOrder.setQuantity(restingOrder.getQuantity() - matchQuantity);

            if (restingOrder.getQuantity() == 0) {
                iterator.remove();
            }
        }
    }

    public com.hft.common.model.OrderBook getSnapshot() {
        List<com.hft.common.model.OrderBook.OrderBookEntry> bidEntries = new ArrayList<>();
        List<com.hft.common.model.OrderBook.OrderBookEntry> askEntries = new ArrayList<>();

        bids.forEach((price, orders) -> {
            int totalQty = orders.stream().mapToInt(Order::getQuantity).sum();
            bidEntries.add(new com.hft.common.model.OrderBook.OrderBookEntry(price, totalQty));
        });

        asks.forEach((price, orders) -> {
            int totalQty = orders.stream().mapToInt(Order::getQuantity).sum();
            askEntries.add(new com.hft.common.model.OrderBook.OrderBookEntry(price, totalQty));
        });

        return new com.hft.common.model.OrderBook(symbol, bidEntries, askEntries, System.currentTimeMillis());
    }
}
