# E-Commerce Microservices Backend

Production-style backend scaffold for an e-commerce platform built with Java 17, Spring Boot, Spring Cloud, Kafka, Redis, PostgreSQL, Docker, and observability tooling.

## Architecture

Client -> API Gateway -> Services -> PostgreSQL

Cross-cutting capabilities:

- Spring Cloud Config Server for centralized configuration
- Eureka Discovery Server for service registration and load-balanced routing
- JWT security for authentication and protected APIs
- Kafka for order events and notification processing
- Redis for product caching and gateway rate limiting
- Resilience4j for fault tolerance in service-to-service calls
- ELK stack and Zipkin for observability
- GitHub Actions and Jenkins for CI/CD automation

## Modules

- `common-lib`: shared DTOs, error handling, and Kafka event model
- `config-server`: central configuration service using a native file-backed config repo
- `discovery-server`: Eureka registry
- `api-gateway`: Spring Cloud Gateway with route definitions, JWT validation, and rate limiting
- `user-service`: user registration, lookup, and login with JWT issuance
- `product-service`: product CRUD with Redis caching
- `order-service`: order placement, product validation, and Kafka event publishing
- `notification-service`: Kafka consumer for order notifications

## Run Order

1. Start infrastructure: `docker compose up -d postgres redis zookeeper kafka elasticsearch logstash kibana zipkin`
2. Start config and discovery services
3. Start business services and gateway
4. Call the gateway on `http://localhost:8080`

## Default Ports

- Gateway: `8080`
- User service: `8081`
- Product service: `8082`
- Order service: `8083`
- Notification service: `8084`
- Config server: `8888`
- Discovery server: `8761`

## Key Endpoints

- `POST /auth/register`
- `POST /auth/login`
- `GET /users/{id}`
- `GET /products/{id}`
- `POST /orders`

## Config Repository

Central configuration files live in [`config-repo`](./config-repo). The config server is set up in native mode so the project works locally without requiring a separate remote Git repository.

## Build

The project is structured as a Maven multi-module build. In an environment with Maven installed:

```bash
mvn clean verify
```

## CI/CD

- GitHub Actions workflow: [`.github/workflows/ci.yml`](./.github/workflows/ci.yml)
- Jenkins pipeline: [`Jenkinsfile`](./Jenkinsfile)

