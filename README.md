# Payment Gateway Microservice

> A production-inspired Razorpay-style payment platform built with Java 25, Spring Boot 4.2, distributed infrastructure, and event-driven reliability patterns.

![Java](https://img.shields.io/badge/Java-25-orange?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.2-brightgreen?logo=springboot&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-18-blue?logo=postgresql&logoColor=white)
![Kafka](https://img.shields.io/badge/Apache%20Kafka-Event%20Driven-black?logo=apachekafka&logoColor=white)
![Redis](https://img.shields.io/badge/Redis-7-red?logo=redis&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-Containers-2496ED?logo=docker&logoColor=white)
![Kubernetes](https://img.shields.io/badge/Kubernetes-Kind-326CE5?logo=kubernetes&logoColor=white)

## Why This Project?

This repository explores how a real payment gateway can be split into independently deployable services without losing consistency, security, or operational visibility.

It covers the complete merchant journey: onboarding and authentication, API-key issuance, order creation, card tokenization, payment authorization and capture, webhook delivery, and settlement processing.

**Key engineering themes**

- Merchant-scoped authorization and API isolation
- Idempotent, replay-safe payment requests
- Transactional outbox and Kafka-based asynchronous delivery
- Redis-backed caching, rate limits, and distributed locks
- Signed webhooks with retries and dead-letter recovery
- Card data protection through AES encryption and vault tokens
- Circuit breakers and configurable failure/latency simulation
- Containerized infrastructure and Kubernetes deployment
- Metrics, tracing, health checks, load testing, and resilience testing

## System Overview

```text
                         ┌─────────────────────────┐
                         │       API Gateway       │
                         │ JWT + API-key security  │
                         └────────────┬────────────┘
                                      │
             ┌────────────────────────┼────────────────────────┐
             │                        │                        │
     ┌───────▼────────┐      ┌────────▼───────┐       ┌────────▼────────┐
     │ Merchant Service│      │Payment Service │       │ Vault Service   │
     │ Auth, merchants │      │ Orders, payments│      │ Card encryption │
     │ API keys, hooks │      │ outbox, capture │      │ reusable tokens │
     └───────┬────────┘      └────────┬───────┘       └────────┬────────┘
             │                        │                        │
             └───────────────┬────────┴────────────────────────┘
                             │
                    ┌────────▼────────┐
                    │Operations Service│
                    │ Webhooks, retries│
                    │ settlements, DLQ │
                    └────────┬─────────┘
                             │
       ┌─────────────────────┼──────────────────────┐
       │                     │                      │
  PostgreSQL              Kafka                   Redis
 per service           event stream          cache / locks
```

Supporting infrastructure includes **Eureka** for service discovery, **Spring Cloud Config** for external configuration, **Prometheus** and **Grafana** for metrics, and **Zipkin** for distributed tracing.

## Services

| Service | Responsibility | Port |
|---|---|---:|
| `api-gateway` | Routing, JWT/API-key authentication, merchant context propagation | 8080 |
| `discovery-service` | Eureka service registry | 8761 |
| `config-service` | Git-backed Spring Cloud Config server | 8888 |
| `merchant-service` | Merchants, users, login, API keys, customers, webhook configuration | 9010 |
| `operations-service` | Settlement processing, webhook delivery, retries, and DLQ | 9020 |
| `payment-service` | Orders, payments, authorization, capture, and outbox events | 9030 |
| `vault-service` | Card validation, AES encryption, and payment card tokens | 9040 |
| `common-lib` | Shared entities, security, caches, idempotency, resilience, and exceptions | Library |

## Core Capabilities

### Authentication and merchant isolation

- Merchant signup and activation
- JWT login with refresh-token rotation
- Secure HTTP-only cookies
- API-key creation, revocation, and rotation
- API-key, JWT, and internal-route security rules
- Merchant context propagated through the gateway and services

### Payment lifecycle

- Order creation and retrieval
- Order cancellation
- Card, UPI, net-banking, and wallet payment initiation
- Authorization and capture state transitions
- Redis-backed idempotency with `X-Idempotency-Key`
- Replay protection for payment authorization

### Card vault

- Raw card details are exchanged for opaque vault tokens
- AES-based encryption for sensitive card fields
- Card brand and expiry validation
- Separate PostgreSQL storage for the vault service

### Reliability and asynchronous processing

- Transactional outbox in payment and operations services
- Kafka event publishing and consumer processing
- Scheduled outbox polling with ShedLock Redis locks
- Signed webhook delivery
- Exponential retry scheduling
- DLQ event recording
- Resilience4j circuit breakers
- Fixed-window, sliding-window, and token-bucket rate limiters

### Operations and observability

- Daily settlement scheduling
- Captured-payment aggregation and bank-transfer simulation
- Settlement callback simulation
- Spring Actuator health and Prometheus metrics
- Grafana dashboards
- Zipkin distributed tracing
- Normal, slow, and failure chaos modes for resilience testing

## Design Patterns Used

| Pattern | Implementation in this project |
|---|---|
| Microservices | Independent merchant, payment, vault, operations, gateway, discovery, and config services |
| API Gateway | Centralized routing and JWT/API-key authentication in `api-gateway` |
| Database per Service | Separate PostgreSQL databases for merchant, payment, vault, and operations domains |
| Adapter | Payment method adapters translate card, UPI, wallet, and net-banking flows behind `PaymentAdapter` |
| Strategy | Payment processor implementations are selected through `PaymentProcessorRouter` based on payment method |
| Router / Registry | Maps such as `PaymentGatewayRouter` and `PaymentProcessorRouter` resolve the correct implementation at runtime |
| Transactional Outbox | Payment and operations records are written locally and published reliably through outbox pollers |
| Event-Driven Architecture | Kafka carries payment and operations events between asynchronous components |
| Saga-inspired Coordination | Payment authorization and callback processing coordinate partial state across services |
| Circuit Breaker | Resilience4j protects inter-service calls and can fall back or simulate failure |
| Retry and Dead-Letter Queue | Webhook delivery retries with backoff and records exhausted events in a DLQ |
| Idempotency | Redis-backed request storage prevents duplicate payment processing for the same idempotency key |
| Cache-Aside | Redis API-key and auth caches serve as a fast side path before service lookup |
| Distributed Lock | ShedLock with Redis prevents duplicate execution of scheduled jobs across instances |
| Rate-Limiter | Fixed-window, sliding-window, and token-bucket implementations protect API access |
| Repository | Spring Data JPA repositories encapsulate persistence for each domain |
| Filter / Interceptor | HTTP filters handle idempotency, merchant context, authentication, and request augmentation |
| DTO / Mapper | Request/response DTOs and MapStruct mappers isolate external contracts from entities |
| Shared Configuration | `common-lib` centralizes security, caching, exceptions, idempotency, and resilience beans |

## API Surface

All public requests enter through `http://localhost:8080`. Routes marked as protected require a valid JWT cookie or API key.

| Route group | Operations |
|---|---|
| `/v1/auth` | `signup`, `login`, `refresh` |
| `/v1/merchants` | Merchant activation |
| `/v1/merchants/api-keys` | Create, list, revoke, rotate |
| `/v1/merchants/webhooks` | Create, retrieve, update, delete |
| `/v1/orders` | Create, retrieve, cancel, list payments |
| `/v1/payments` | Initiate, capture |
| `/v1/vault` | Tokenize card data |

Example payment initiation:

```bash
curl --request POST http://localhost:8080/v1/payments \
  --user "<key-id>:<key-secret>" \
  --header "Content-Type: application/json" \
  --header "X-Idempotency-Key: demo-payment-001" \
  --data '{
    "orderId": "<order-id>",
    "method": "CARD",
    "vaultToken": "<vault-token>",
    "amount": 499
  }'
```

Internal endpoints support service-to-service merchant lookups, customer lookup/create operations, vault access, settlement views, and Kafka-driven operations.

## Technology Stack

| Area | Technologies |
|---|---|
| Language | Java 25 |
| Framework | Spring Boot 4.2, Spring MVC, Spring Security |
| Cloud | Spring Cloud Config, Eureka, OpenFeign |
| Persistence | Spring Data JPA, PostgreSQL |
| Messaging | Apache Kafka |
| Caching and locking | Redis, ShedLock |
| Security | JJWT, Spring Crypto, AES encryption |
| Resilience | Resilience4j |
| Mapping | MapStruct, Lombok |
| Observability | Actuator, Micrometer, Prometheus, Grafana, Zipkin |
| Build and deployment | Maven, Gradle, Jib, Docker Compose, Kubernetes, Kind |
| Testing and performance | Spring tests, JUnit, JMeter |

## Running Locally

### Prerequisites

- Java 25
- Docker and Docker Compose
- Maven 3.x, or the Maven wrappers included in each Maven module
- Git credentials for a Spring Cloud Config repository
- Kubernetes and Kind only for the Kubernetes setup
- JMeter 5.6+ only for load testing

### 1. Configure environment variables

Copy the example file and replace placeholders with real values:

```bash
cp .env.example .env
```

The configuration covers JWT signing, webhook encryption, vault encryption, Git-backed configuration, database credentials, and Grafana credentials.

The config service reads an external Git repository:

```text
GIT_CONFIG_REPO
GIT_CONFIG_USERNAME
GIT_CONFIG_PASSWORD
GIT_CONFIG_DEFAULT_BRANCH
```

### 2. Start infrastructure

```bash
docker compose -f docker/databases/docker-compose.yml up -d
docker compose -f docker/messaging/docker-compose.yml up -d
docker compose -f docker/observability/docker-compose.yaml up -d
```

| Component | URL |
|---|---|
| Eureka | http://localhost:8761 |
| Kafka Control Center | http://localhost:9021 |
| Prometheus | http://localhost:9090 |
| Grafana | http://localhost:3000 |
| Zipkin | http://localhost:9411 |
| Gateway | http://localhost:8080 |
| Redis | `localhost:6379` |
| PostgreSQL | Ports `5432`–`5435` |

### 3. Install the shared library

```bash
cd common-lib
./mvnw install -DskipTests
cd ..
```

### 4. Start core infrastructure services

Start each service in a separate terminal:

```bash
cd discovery-service && ./mvnw spring-boot:run
cd config-service && ./gradlew bootRun
```

Wait until Eureka and the config server are available, then start the application services:

```bash
cd merchant-service && ./mvnw spring-boot:run
cd payment-service && ./mvnw spring-boot:run
cd vault-service && ./mvnw spring-boot:run
cd operations-service && ./mvnw spring-boot:run
cd api-gateway && ./mvnw spring-boot:run
```

## Kubernetes with Kind

Create a local cluster:

```bash
kind create cluster \
  --name payment-gateway-clone \
  --config k8s/kind-config.yaml
```

Create or populate `k8s/k8s-secrets.env`, then deploy:

```bash
kubectl apply -k k8s
```

The Kind configuration exposes the gateway on `http://localhost:8080`.

Useful commands:

```bash
kubectl get pods -n razorpay-core
kubectl get services -n razorpay-core
kubectl logs -n razorpay-core deployment/api-gateway
```

Remove the cluster when finished:

```bash
kind delete cluster --name payment-gateway-clone
```

## Load Testing

A JMeter plan is available at `load-testing/PGLoadTest.jmx`.

```bash
cd load-testing
jmeter -n \
  -t PGLoadTest.jmx \
  -l results.jtl \
  -e -o report
```

The latest committed JMeter report contains **68,924 samples** across order and payment scenarios with **0% errors**. The recorded total throughput was approximately **180 requests/second**.

Open `load-testing/report/index.html` after regenerating or viewing the existing report.

> Load-test results vary by machine and local infrastructure. Treat the committed numbers as a recorded exercise, not a hardware-independent benchmark.

## Repository Structure

```text
.
├── api-gateway/          Gateway routing and authentication
├── common-lib/           Shared domain and infrastructure utilities
├── config-service/       Git-backed configuration server
├── discovery-service/    Eureka registry
├── merchant-service/     Merchants, auth, API keys, customers, webhooks
├── operations-service/   Settlements, webhooks, retries, and DLQ
├── payment-service/      Orders, payments, captures, and outbox
├── vault-service/        Card encryption and tokenization
├── docker/               Database, Kafka, and observability Compose files
├── k8s/                  Kind cluster and Kubernetes manifests
└── load-testing/         JMeter plan and HTML report
```

## Security Notes

- Use real secret values and never commit populated `.env` or Kubernetes secret files.
- Encrypt webhook secrets and vault master material outside test environments.
- Rotate JWT signing keys and merchant API keys periodically.
- Rebuild and scan container images before production use.
- Replace simulated payment and settlement adapters with authenticated integrations.

## Author

**Mohit Sadhwani**

- GitHub: [@m-ohit-s](https://github.com/m-ohit-s)
- Repository: [m-ohit-s/Payment-Gateway-Microservice](https://github.com/m-ohit-s/Payment-Gateway-Microservice)
