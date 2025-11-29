package com.hft.matching.core;

import com.hft.common.model.Order;
import com.hft.common.model.Trade;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class MatchingEngineTest {

        @Test
        void testFullMatch() {
                OrderBook orderBook = new OrderBook("AAPL");

                Order sellOrder = new Order(UUID.randomUUID().toString(), "user1", "AAPL", 100.0, 10, Order.Side.SELL,
                                Order.OrderType.LIMIT,
                                System.currentTimeMillis());
                orderBook.processOrder(sellOrder);

                Order buyOrder = new Order(UUID.randomUUID().toString(), "user2", "AAPL", 100.0, 10, Order.Side.BUY,
                                Order.OrderType.LIMIT,
                                System.currentTimeMillis());
                List<Trade> trades = orderBook.processOrder(buyOrder);

                assertEquals(1, trades.size());
                assertEquals(10, trades.get(0).getQuantity());
                assertEquals(100.0, trades.get(0).getPrice());

                assertTrue(orderBook.getSnapshot().getBids().isEmpty());
                assertTrue(orderBook.getSnapshot().getAsks().isEmpty());
        }

        @Test
        void testPartialMatch() {
                OrderBook orderBook = new OrderBook("AAPL");

                Order sellOrder = new Order(UUID.randomUUID().toString(), "user1", "AAPL", 100.0, 10, Order.Side.SELL,
                                Order.OrderType.LIMIT,
                                System.currentTimeMillis());
                orderBook.processOrder(sellOrder);

                Order buyOrder = new Order(UUID.randomUUID().toString(), "user2", "AAPL", 100.0, 5, Order.Side.BUY,
                                Order.OrderType.LIMIT,
                                System.currentTimeMillis());
                List<Trade> trades = orderBook.processOrder(buyOrder);

                assertEquals(1, trades.size());
                assertEquals(5, trades.get(0).getQuantity());

                assertEquals(0, orderBook.getSnapshot().getBids().size());
                assertEquals(1, orderBook.getSnapshot().getAsks().size());
                assertEquals(5, orderBook.getSnapshot().getAsks().get(0).getQuantity());
        }

        @Test
        void testNoMatch() {
                OrderBook orderBook = new OrderBook("AAPL");

                Order sellOrder = new Order(UUID.randomUUID().toString(), "user1", "AAPL", 100.0, 10, Order.Side.SELL,
                                Order.OrderType.LIMIT,
                                System.currentTimeMillis());
                orderBook.processOrder(sellOrder);

                Order buyOrder = new Order(UUID.randomUUID().toString(), "user2", "AAPL", 99.0, 10, Order.Side.BUY,
                                Order.OrderType.LIMIT,
                                System.currentTimeMillis());
                List<Trade> trades = orderBook.processOrder(buyOrder);

                assertEquals(0, trades.size());

                assertEquals(1, orderBook.getSnapshot().getBids().size());
                assertEquals(1, orderBook.getSnapshot().getAsks().size());
        }
}
