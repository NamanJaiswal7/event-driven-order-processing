# Event-Driven Order Processing System

Hey there! 👋 Welcome to the **Event-Driven Order Processing System**.

 This is a backend service designed to demonstrate how to build reliable, decoupled microservice interactions using **Spring Boot 3** and **RabbitMQ**. It simulates a realistic e-commerce order lifecycle—from creation to validation, payment, and final notification—without tight coupling between components.

## 🚀 The Tech Stack

- **Java 17**: Modern, LTS goodness.
- **Spring Boot 3.2**: Because dependency injection is life.
- **RabbitMQ**: The messaging backbone handling our events.
- **PostgreSQL**: Reliable storage for order states.
- **Docker & Docker Compose**: For spinning up the whole infrastructure in one command.
- **Testcontainers**: For rock-solid integration testing.

## 🏗️ Architecture & Flow

The system is event-driven. Instead of one giant service doing everything in a single transaction, we break it down:

1.  **Order Service**: Receives a `POST /api/orders` request and persists the order in a `CREATED` state. It then fires an `OrderCreatedEvent`.
2.  **Validation Worker**: Listens for `OrderCreatedEvent`. It checks if the order is valid (simulated) and updates the status to `VALIDATED`. Emits `OrderValidatedEvent`.
3.  **Payment Worker**: Listens for `OrderValidatedEvent`. Processes the payment (simulated) and updates status to `PAID`. Emits `PaymentProcessedEvent`.
4.  **Notification Worker**: Listens for the final event and logs a "notification" (email/SMS placeholder).

### Why do it this way?
- **Scalability**: Workers can be scaled independently.
- **Resilience**: If the Payment service is down, orders just pile up in the queue instead of failing HTTP requests.
- **Reliability**: We use **Dead Letter Queues (DLQs)** and **Retries**. If a worker fails (e.g., db glitch), it retries automatically. If it keeps failing, the message is moved to a DLQ so we don't lose data.

## 🛠️ Getting Started

### Prerequisites
- Docker & Docker Compose
- Java 17+ (if running locally without Docker)

### Running with Docker Compose (Recommended)
This is the easiest way to see it the system action.

1.  **Start the infrastructure** (Postgres & RabbitMQ):
    ```bash
    docker-compose up -d
    ```
    *Note: Postgres runs on port **5433** to avoid conflicts with your local DB.*

2.  **Run the Application**:
    You can run it via Maven wrapper:
    ```bash
    ./mvnw spring-boot:run
    ```

### Testing the API
Once up and running on `localhost:8080`, you can create an order:

```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{"userId":"jdoe", "productId":"macbook-pro", "amount": 2500.0}'
```

Check the logs to see the magic happen:
```text
INFO ... OrderService     : Creating order for user: jdoe
INFO ... ValidationWorker : Order 1 validated successfully
INFO ... PaymentWorker    : Payment successful for order 1
INFO ... NotificationWorker : Sending notification: Order 1 payment successful.
```

## 🧪 Testing

I've included comprehensive integration tests using **Testcontainers**. These tests spin up real Postgres and RabbitMQ instances in Docker to verify the full flow.

Run them with:
```bash
./mvnw test
```

## 🛡️ Reliability Features implemented

- **Automatic Retries**: If a worker fails (e.g. optimistic locking failure or temp network issue), RabbitMQ retries the delivery 3 times with backoff.
- **Dead Letter Queues**: Bad messages that fail validation or exceed retries are routed to `dlq.queue` for manual inspection. No data is lost in the void.

---
*Built with ☕ and Distributed Systems patterns.*
