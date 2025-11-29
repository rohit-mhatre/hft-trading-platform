package com.hft.matching.service;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.stereotype.Service;

@Service
public class MetricsService {

    private final Timer orderProcessingTimer;
    private final Counter ordersProcessedCounter;
    private final Counter tradesExecutedCounter;

    public MetricsService(MeterRegistry meterRegistry) {
        this.orderProcessingTimer = Timer.builder("order.processing.time")
                .description("Time taken to process an order")
                .tag("service", "matching-engine")
                .register(meterRegistry);

        this.ordersProcessedCounter = Counter.builder("orders.processed")
                .description("Total number of orders processed")
                .tag("service", "matching-engine")
                .register(meterRegistry);

        this.tradesExecutedCounter = Counter.builder("trades.executed")
                .description("Total number of trades executed")
                .tag("service", "matching-engine")
                .register(meterRegistry);
    }

    public Timer.Sample startTimer() {
        return Timer.start();
    }

    public void recordOrderProcessing(Timer.Sample sample, int tradesGenerated) {
        sample.stop(orderProcessingTimer);
        ordersProcessedCounter.increment();
        tradesExecutedCounter.increment(tradesGenerated);
    }
}
