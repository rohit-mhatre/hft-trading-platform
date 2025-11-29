package com.hft.simulation;

import com.hft.common.model.Order;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.client.RestTemplate;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@SpringBootApplication
public class SimulationBotApplication implements CommandLineRunner {

    @Value("${order-gateway.url}")
    private String orderGatewayUrl;

    private final RestTemplate restTemplate = new RestTemplate();
    private final Random random = new Random();
    private final String[] symbols = {"AAPL", "GOOGL", "MSFT", "AMZN", "TSLA"};
    private final String[] users = {"user1", "user2", "user3", "user4", "user5"};

    public static void main(String[] args) {
        SpringApplication.run(SimulationBotApplication.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        System.out.println("Starting Simulation Bot...");
        
        ScheduledExecutorService executor = Executors.newScheduledThreadPool(1);
        
        executor.scheduleAtFixedRate(() -> {
            try {
                generateRandomOrder();
            } catch (Exception e) {
                System.err.println("Error generating order: " + e.getMessage());
            }
        }, 0, 2, TimeUnit.SECONDS);
    }

    private void generateRandomOrder() {
        Order order = new Order();
        order.setOrderId(UUID.randomUUID().toString());
        order.setUserId(users[random.nextInt(users.length)]);
        order.setSymbol(symbols[random.nextInt(symbols.length)]);
        order.setSide(random.nextBoolean() ? Order.Side.BUY : Order.Side.SELL);
        order.setPrice(90 + random.nextDouble() * 20); // Price between 90 and 110
        order.setQuantity(1 + random.nextInt(20)); // Quantity between 1 and 20
        order.setTimestamp(System.currentTimeMillis());

        try {
            String response = restTemplate.postForObject(orderGatewayUrl, order, String.class);
            System.out.println("Generated order: " + order.getSide() + " " + order.getQuantity() + " " + order.getSymbol() + " @ $" + String.format("%.2f", order.getPrice()));
        } catch (Exception e) {
            System.err.println("Failed to send order: " + e.getMessage());
        }
    }
}
