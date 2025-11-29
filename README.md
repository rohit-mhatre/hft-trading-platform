# High-Frequency Trading (HFT) Simulation Platform

A high-performance, real-time stock trading simulation platform designed to mimic the architecture and mechanics of modern High-Frequency Trading systems. This project demonstrates enterprise-grade software engineering practices, distributed systems design, and low-latency processing capabilities.

## Project Overview

This platform is engineered as a distributed microservices system handling the full lifecycle of a trade, from order submission to matching, execution, and portfolio updates. It leverages an event-driven architecture to ensure scalability and decoupling between services.

### Key Capabilities

*   **Low Latency Matching**: Implements a Price-Time Priority (FIFO) matching algorithm using optimized in-memory data structures.
*   **Event-Driven Architecture**: Utilizes Apache Kafka for high-throughput, asynchronous message passing between services.
*   **Real-Time Data Streaming**: Provides live market data updates to clients via WebSockets.
*   **Disaster Recovery**: Features a robust recovery mechanism using Redis snapshots to restore system state after failures.
*   **Observability**: Integrated with Prometheus for real-time metrics monitoring, including latency tracking and throughput analysis.
*   **Scalability**: Designed with horizontal scalability in mind, supporting independent scaling of services and partitioned message processing.

## Architecture

The system is composed of seven distinct microservices, each with a specific responsibility:

1.  **Order Gateway**: The entry point for all order submissions. It provides a REST API for clients, validates incoming orders, and publishes them to the order processing stream.
2.  **Matching Engine**: The core of the platform. It consumes orders, maintains in-memory order books for multiple symbols, executes trades based on the Price-Time Priority algorithm, and publishes trade events.
3.  **Market Data Service**: Consumes trade events and broadcasts real-time market updates to connected frontend clients via WebSockets.
4.  **User Portfolio Service**: Manages user accounts, tracks positions, and calculates Realized and Unrealized P&L based on executed trades.
5.  **Simulation Bot**: An automated service used for load testing and market simulation. It generates synthetic order flow across multiple symbols to stress-test the system.
6.  **Infrastructure**:
    *   **Apache Kafka**: Message broker for order and trade events.
    *   **Apache Zookeeper**: Coordination service for Kafka.
    *   **Redis**: In-memory data store for order book snapshots and caching.
    *   **PostgreSQL**: Relational database for persistent storage of user profiles and positions.

### Technology Stack

*   **Core**: Java 21 (LTS), Spring Boot 3.x
*   **Messaging**: Apache Kafka
*   **Database**: PostgreSQL, Redis
*   **Monitoring**: Prometheus, Micrometer
*   **Build Tool**: Maven
*   **Containerization**: Docker, Docker Compose
*   **Frontend**: HTML5, JavaScript, WebSocket

## Advanced Features

### Prometheus Metrics & Monitoring
The system includes a comprehensive monitoring suite:
*   **Latency Tracking**: Measures sub-millisecond order processing time.
*   **Throughput Counters**: Tracks the number of orders processed and trades executed per second.
*   **Custom Metrics**: Exposes application-specific metrics via standard Prometheus endpoints.

### Disaster Recovery
To ensure high availability and data integrity:
*   **Periodic Snapshots**: Order books are serialized and snapshotted to Redis every 60 seconds.
*   **Automatic Recovery**: On startup, the Matching Engine automatically detects and restores the latest state from Redis, minimizing downtime.
*   **Isolation**: Snapshots are stored per-symbol, allowing for granular recovery.

### Market Orders & Order Cancellation
*   **Market Orders**: Support for immediate execution at the best available price.
*   **Limit Orders**: Standard limit orders resting in the order book until matched.
*   **Order Cancellation**: Full lifecycle management allowing users to cancel active orders.

### Position Tracking & P&L
*   **Real-Time Positions**: Tracks inventory and exposure for each user per symbol.
*   **P&L Calculation**: Automatically calculates Realized P&L upon closing positions and tracks Unrealized P&L based on current market prices.
*   **Weighted Average Price**: Maintains accurate cost basis for positions.

## Getting Started

### Prerequisites

*   Java 21
*   Maven 3.9+
*   Docker & Docker Compose

### Installation & Running

1.  **Start Infrastructure**
    Initialize the required services (Kafka, Zookeeper, Redis, PostgreSQL) using Docker Compose.
    ```bash
    docker-compose up -d
    ```

2.  **Build the Project**
    Compile and package all microservices.
    ```bash
    mvn clean install
    ```

3.  **Run Services**
    Each service can be started independently. It is recommended to run them in separate terminal windows or as background processes.

    *   **Order Gateway**: `mvn spring-boot:run -pl order-gateway`
    *   **Matching Engine**: `mvn spring-boot:run -pl matching-engine`
    *   **Market Data Service**: `mvn spring-boot:run -pl market-data`
    *   **User Portfolio Service**: `mvn spring-boot:run -pl user-portfolio`
    *   **Simulation Bot** (Optional): `mvn spring-boot:run -pl simulation-bot`

4.  **Access the Platform**
    *   **Frontend**: Open `frontend/index.html` in a web browser to view the dashboard.
    *   **API**: The Order Gateway API is available at `http://localhost:8080`.
    *   **Metrics**: Prometheus metrics are exposed at `http://localhost:8081/actuator/prometheus`.

## API Reference

### Order Management
*   `POST /api/orders`: Submit a new order (Limit or Market).
*   `DELETE /api/orders/{orderId}`: Cancel an existing order.

### Portfolio Management
*   `GET /api/positions/{userId}`: Retrieve all positions for a user.
*   `GET /api/positions/{userId}/{symbol}`: Retrieve a specific position.

## License

This project is licensed under the MIT License.

## Author

**Rohit**
Software Engineer specializing in Distributed Systems and High-Performance Computing.
