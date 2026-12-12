# Payment Gateway Microservice

A Razorpay-inspired payment gateway built as a distributed Spring Boot microservice system. The project demonstrates merchant onboarding, API authentication, order and payment lifecycles, card tokenization, asynchronous events, webhooks, settlements, and production-style infrastructure.

## Key Features

- **Merchant and authentication management** - Merchant signup, activation, JWT login, refresh tokens, secure HTTP-only cookies, and merchant-scoped authorization.
- **API key management** - Generate, list, revoke, and rotate API keys with hashed secrets and Redis-backed API-key caching.
- **Gateway security** - API-key and JWT authentication at the gateway, route-specific authentication rules, merchant context propagation, and Redis caching.
- **Order management** - Create, retrieve, cancel, and list payments for orders with merchant isolation.
- **Payment lifecycle** - Initiate, authorize, capture, and fail payments across UPI, cards, net banking, and wallets.
- **Payment state transitions** - Explicit state-machine-style transitions for authorization and capture operations.
- **Card vault** - AES-encrypted card storage and reusable vault tokens instead of passing raw card details through payment flows.
- **Idempotency** - Redis-backed idempotency handling through a shared HTTP filter and payment authorization replay protection.
- **Rate limiting** - Fixed-window, sliding-window, and token-bucket Redis rate-limit implementations.
- **Asynchronous reliability** - Transactional outbox publishing, Kafka event streams, scheduled delivery, and ShedLock-protected schedulers.
- **Webhooks** - Configurable merchant webhook targets, signed delivery, retry queues, exponential retry scheduling, and DLQ event recording.
- **Settlements** - Daily settlement scheduling, captured-payment aggregation, bank transfer simulation, and settlement status callbacks.
- **Resilience and testing** - Resilience4j circuit breakers, configurable normal/slow/failure chaos modes, and JMeter load testing.
- **Observability** - Spring Actuator, Prometheus metrics, Grafana dashboards, Micrometer, and Zipkin distributed tracing.
- **Cloud-native deployment** - Docker Compose for local infrastructure, Jib container builds, and Kubernetes/Kind manifests.

## Architecture

```text
                         ┌────────────────────┐
                         │   API Gateway      │
                         │ JWT / API-key auth │
                         └─────────┬──────────┘
                                   │
          ┌─────────── Eureka Service Discovery ───────────┐
          │                                                │
          ├── Merchant Service ─── PostgreSQL / Redis     │
          ├── Payment Service  ─── PostgreSQL / Redis / Kafka
          ├── Vault Service    ─── PostgreSQL             │
          └── Operations Service ─ PostgreSQL / Redis / Kafka
                                   │
                         Spring Cloud Config
                                   │
                         External Git config repo
```

Supporting infrastructure includes Redis for caching, idempotency and locking; PostgreSQL databases per business service; Kafka for event delivery; Prometheus and Grafana for metrics; and Zipkin for traces.

## Services

| Service | Responsibility | Default container port |
|---|---|---|
| `api-gateway` | Routes requests and authenticates JWT/API-key traffic | 8080 |
| `discovery-service` | Netflix Eureka service registry | 8761 |
| `config-service` | Spring Cloud Config backed by a Git repository | 8888 |
| `merchant-service` | Merchants, users, authentication, API keys, customers, and webhook configuration | 9010 |
| `payment-service` | Orders, payments, captures, payment gateways, and payment outbox | 9030 |
| `vault-service` | Card validation, AES encryption, and payment card tokenization | 9040 |
| `operations-service` | Webhooks, settlements, retries, DLQ records, and operations outbox | 9020 |
| `common-lib` | Shared entities, DTOs, caches, security, idempotency, rate limits, and resilience configuration | Library |

## API Overview

The gateway exposes the following public route groups. Authenticated routes expect the gateway to establish a merchant context from a valid JWT cookie or API key.

| Route group | Main operations |
|---|---|
| `/v1/auth` | Merchant signup, login, and refresh-token rotation |
| `/v1/merchants` | Merchant activation |
| `/v1/merchants/api-keys` | Create, list, revoke, and rotate API keys |
| `/v1/merchants/webhooks` | Create, read, update, and delete webhook configurations |
| `/v1/orders` | Create orders, retrieve orders, cancel orders, and list order payments |
| `/v1/payments` | Initiate payments and capture authorized payments |
| `/v1/vault` | Tokenize card data |

Payment initiation accepts `X-Idempotency-Key` for replay-safe requests. The service also publishes payment status events to Kafka using an outbox pattern.

Internal service routes are used for merchant lookups, customer lookup/create operations, API-key validation, settlement views, and payment settlement callbacks.

## Technology Stack

- Java 25
- Spring Boot 4.2
- Spring Cloud Config, Eureka, and OpenFeign
- Spring Data JPA and PostgreSQL
- Spring Security and Spring Crypto
- Redis
- Apache Kafka
- Resilience4j
- MapStruct and Lombok
- Micrometer, Prometheus, Grafana, and Zipkin
- Maven and Gradle
- Docker/Jib and Kubernetes/Kind
- JMeter

## Prerequisites

- Java 25
- Docker with Docker Compose
- Maven 3.x or the Maven wrappers included in each module
- Kubernetes and Kind for Kubernetes deployment
- A Git repository and credentials for Spring Cloud Config
- JMeter 5.6+ for load testing

## Local Infrastructure

Start PostgreSQL, Redis, and Kafka from the repository root:

```bash
docker compose -f docker/databases/docker-compose.yml up -d
docker compose -f docker/messaging/docker-compose.yml up -d
docker compose -f docker/observability/docker-compose.yaml up -d
```

Infrastructure endpoints:

| Component | URL |
|---|---|
| Eureka | http://localhost:8761 |
| Kafka Control Center | http://localhost:9021 |
| Prometheus | http://localhost:9090 |
| Grafana | http://localhost:3000 |
| Zipkin | http://localhost:9411 |
| Redis | `localhost:6379` |
| PostgreSQL | Merchant `5432`, Payment `5433`, Vault `5434`, Operations `5435` |

## Environment Configuration

Copy the example and supply real values:

```bash
cp .env.example .env
```

The example file includes secret and Spring Cloud Config variables for JWT signing, webhook encryption, vault encryption, Git-backed configuration, databases, and Grafana.

The config service requires:

- `GIT_CONFIG_REPO`
- `GIT_CONFIG_USERNAME`
- `GIT_CONFIG_PASSWORD`
- `GIT_CONFIG_DEFAULT_BRANCH`

The applications load their configuration through `CONFIG_SERVER_URL` and therefore need the config and Eureka services to be reachable before the remaining services start.

## Running the Services

Install the shared library locally first:

```bash
cd common-lib
./mvnw install -DskipTests
cd ..
```

Start infrastructure and discovery/configuration services first:

```bash
cd discovery-service && ./mvnw spring-boot:run
cd ../config-service && ./gradlew bootRun
```

Then run the application modules in separate terminals:

```bash
cd merchant-service && ./mvnw spring-boot:run
cd payment-service && ./mvnw spring-boot:run
cd vault-service && ./mvnw spring-boot:run
cd operations-service && ./mvnw spring-boot:run
cd api-gateway && ./mvnw spring-boot:run
```

The default gateway and discovery ports are `8080` and `8761`. All Spring modules use the Maven wrapper except `config-service`, which uses Gradle.

## Kubernetes with Kind

Create a local Kind cluster:

```bash
kind create cluster \
  --name payment-gateway-clone \
  --config k8s/kind-config.yaml
```

Populate `k8s/k8s-secrets.env` from the repository secret names, then deploy all resources:

```bash
kubectl apply -k k8s
```

The Kind configuration maps the gateway NodePort to `http://localhost:8080`.

Useful status commands:

```bash
kubectl get pods -n razorpay-core
kubectl get services -n razorpay-core
kubectl logs -n razorpay-core deployment/api-gateway
```

Remove the local cluster when finished:

```bash
kind delete cluster --name payment-gateway-clone
```

## Load Testing

A JMeter plan is available at `load-testing/PGLoadTest.jmx`. It can generate API keys, run payment-gateway scenarios, and produce an HTML report.

```bash
cd load-testing
jmeter -n \
  -t PGLoadTest.jmx \
  -l results.jtl \
  -e -o report
```

The plan defaults to `localhost:8080` and supports JMeter properties such as `accessToken`, `numKeys`, and `apiKeysFile`. Existing generated results and the HTML report are under `load-testing/`.

## Project Structure

```text
.
├── api-gateway/          Gateway routing and authentication
├── common-lib/           Shared domain, security, cache, and resilience code
├── config-service/       Git-backed Spring Cloud Config
├── discovery-service/    Eureka registry
├── merchant-service/     Merchants, auth, API keys, customers, webhooks
├── payment-service/      Orders, payments, captures, gateways, outbox
├── vault-service/        Encrypted card tokenization
├── operations-service/   Webhooks, settlements, retries, and DLQ
├── docker/               Database, messaging, and observability Compose files
├── k8s/                  Kind and Kubernetes manifests
└── load-testing/         JMeter plan and generated report
```
