# Mini Banking Notification System

An event-driven microservices system simulating a banking transaction pipeline.

## Architecture
- **transaction-api** — REST API that accepts transactions and publishes events to Kafka
- **notification-service** — Kafka consumer that processes events and stores notifications

## Tech Stack
Java 17 | Spring Boot 3 | Apache Kafka | PostgreSQL | Docker Compose | GitLab CI/CD | JUnit 5 | Mockito | Swagger

## Running locally
```bash
docker compose up -d
./mvnw spring-boot:run
```

## API Documentation
- Transaction API: http://localhost:8080/swagger-ui.html
- Notification Service: http://localhost:8081/swagger-ui.html
