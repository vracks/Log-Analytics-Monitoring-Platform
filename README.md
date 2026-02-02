# Log Analytics & Monitoring Platform (LAMP)

A comprehensive observability platform built with Angular 17 and Spring Boot 3, designed for real-time log analytics, metrics collection, alerting, and distributed tracing.

## Table of Contents

- [Overview](#overview)
- [Architecture](#architecture)
- [Technology Stack](#technology-stack)
- [Prerequisites](#prerequisites)
- [Getting Started](#getting-started)
- [Service Reference](#service-reference)
- [Phase 1: Core Infrastructure](#phase-1-core-infrastructure)
- [Phase 2: Log Processing](#phase-2-log-processing)
- [Phase 3: Metrics & Dashboards](#phase-3-metrics--dashboards)
- [Phase 4: Alerting & Notifications](#phase-4-alerting--notifications)
- [Phase 5: Distributed Tracing](#phase-5-distributed-tracing)
- [API Documentation](#api-documentation)
- [Testing & Verification](#testing--verification)
- [Troubleshooting](#troubleshooting)
- [Project Structure](#project-structure)
- [Contributing](#contributing)

---

## Overview

LAMP is a microservices-based observability platform providing:

- **Log Management**: Ingest, search, and analyze logs in real-time with WebSocket streaming
- **Metrics & Dashboards**: Prometheus-powered metrics with custom dashboards and widgets
- **Alerting & Notifications**: Configurable alert rules with multi-channel notifications (Email, Slack, Webhook, PagerDuty, Teams)
- **Distributed Tracing**: Jaeger-backed trace search with service dependency mapping
- **Authentication**: JWT-based auth with role-based access control

### Implementation Status

| Phase | Status | Components |
|-------|--------|------------|
| Phase 1 | Complete | PostgreSQL, Redis, API Gateway, Auth Service |
| Phase 2 | Complete | Kafka, OpenSearch, Log Service, Ingestion Service |
| Phase 3 | Complete | Prometheus, Metrics Service, Dashboard Service |
| Phase 4 | Complete | Alert Service, Notification Service |
| Phase 5 | Complete | Jaeger, OpenTelemetry Collector, Tracing Service |

---

## Architecture

```
                                      ┌──────────────────┐
                                      │    Frontend       │
                                      │   (Angular 17)    │
                                      │     :4200         │
                                      └────────┬─────────┘
                                               │
                                               ▼
                                      ┌──────────────────┐
                                      │   API Gateway     │
                                      │ (Spring Cloud)    │
                                      │     :8080         │
                                      └────────┬─────────┘
                                               │
          ┌────────────┬───────────┬───────────┼───────────┬───────────┬───────────┐
          │            │           │           │           │           │           │
          ▼            ▼           ▼           ▼           ▼           ▼           ▼
   ┌────────────┐ ┌──────────┐ ┌──────────┐ ┌──────────┐ ┌──────────┐ ┌──────────┐ ┌──────────┐
   │   Auth     │ │   Log    │ │ Metrics  │ │  Alert   │ │ Tracing  │ │Dashboard │ │Notifica- │
   │  Service   │ │ Service  │ │ Service  │ │ Service  │ │ Service  │ │ Service  │ │  tion    │
   │   :8081    │ │  :8082   │ │  :8083   │ │  :8084   │ │  :8085   │ │  :8086   │ │  :8088   │
   └─────┬──────┘ └────┬─────┘ └────┬─────┘ └────┬─────┘ └────┬─────┘ └────┬─────┘ └────┬─────┘
         │              │            │            │            │            │            │
         ▼              ▼            ▼            ▼            ▼            ▼            ▼
   ┌──────────┐  ┌──────────┐ ┌──────────┐ ┌──────────┐ ┌──────────┐ ┌──────────┐ ┌──────────┐
   │PostgreSQL│  │OpenSearch │ │Prometheus│ │  Kafka   │ │  Jaeger  │ │PostgreSQL│ │  Kafka   │
   │  :5432   │  │  :9200   │ │  :9090   │ │  :9092   │ │  :16686  │ │  :5432   │ │  :9092   │
   └──────────┘  └──────────┘ └──────────┘ └──────────┘ └──────────┘ └──────────┘ └──────────┘
         │
         ▼
   ┌──────────┐        ┌──────────────┐
   │  Redis   │        │  Ingestion   │
   │  :6379   │        │   Service    │
   └──────────┘        │    :8087     │
                       └──────────────┘
```

---

## Technology Stack

### Backend
| Component | Technology | Version |
|-----------|------------|---------|
| Runtime | Java | 17 |
| Framework | Spring Boot | 3.2.1 |
| API Gateway | Spring Cloud Gateway | 2023.0.0 |
| Security | Spring Security + JWT | jjwt 0.12.3 |
| ORM | Spring Data JPA / Hibernate | - |
| Messaging | Spring Kafka | - |
| Documentation | OpenAPI / Springdoc | 2.3.0 |

### Frontend
| Component | Technology | Version |
|-----------|------------|---------|
| Framework | Angular | 17.1.0 |
| UI Library | PrimeNG | 17.6.0 |
| CSS Framework | PrimeFlex | 3.3.1 |
| Charts | Chart.js / ECharts | 4.5.1 / 5.4.3 |

### Infrastructure
| Component | Technology | Version |
|-----------|------------|---------|
| Database | PostgreSQL | 15-alpine |
| Cache | Redis | 7-alpine |
| Message Broker | Apache Kafka | 7.5.0 |
| Search Engine | OpenSearch | 2.11.0 |
| Metrics | Prometheus | latest |
| Tracing | Jaeger | 1.52 |
| Telemetry Collector | OpenTelemetry Collector | 0.91.0 |

---

## Prerequisites

- **Docker** (v20.10+) and **Docker Compose** (v2.0+)
- **Java 17** (for local development)
- **Maven 3.8+** (for local development)
- **Node.js 20+** and **npm** (for frontend development)

---

## Getting Started

### Quick Start with Docker Compose Profiles

```bash
# Start everything (all phases)
docker-compose --profile phase5 up -d

# Or start specific phases
docker-compose --profile phase2 up -d   # Core + Log Processing
docker-compose --profile phase3 up -d   # + Metrics & Dashboards
docker-compose --profile phase4 up -d   # + Alerting & Notifications
docker-compose --profile phase5 up -d   # + Distributed Tracing
```

### Step-by-Step Startup (Local Development)

Follow this order to start all components properly.

#### Step 1: Start Infrastructure Services

```bash
# Start databases, cache, and message broker
docker-compose up -d postgres redis zookeeper
# Wait ~10 seconds for Zookeeper
docker-compose up -d kafka
# Wait ~15 seconds for Kafka
docker-compose up -d opensearch prometheus
# Wait ~30 seconds for OpenSearch
```

Optional infrastructure UIs:
```bash
docker-compose up -d opensearch-dashboards   # OpenSearch UI at :5601
```

For Phase 5 (tracing):
```bash
docker-compose up -d jaeger otel-collector
```

#### Step 2: Build All Backend Services

```bash
cd backend
mvn clean package -DskipTests
```

#### Step 3: Start Backend Services (in order)

Start these in separate terminals or background processes. The order matters — Auth Service must be running before the API Gateway.

```bash
# 1. Auth Service (must start first — other services depend on it via gateway)
cd backend/auth-service
mvn spring-boot:run

# 2. API Gateway (start after Auth Service is healthy)
cd backend/api-gateway
mvn spring-boot:run

# 3. Log Service
cd backend/log-service
mvn spring-boot:run

# 4. Ingestion Service
cd backend/ingestion-service
mvn spring-boot:run

# 5. Metrics Service
cd backend/metrics-service
mvn spring-boot:run

# 6. Dashboard Service
cd backend/dashboard-service
mvn spring-boot:run

# 7. Alert Service
cd backend/alert-service
mvn spring-boot:run

# 8. Notification Service
cd backend/notification-service
mvn spring-boot:run

# 9. Tracing Service (requires Jaeger to be running)
cd backend/tracing-service
mvn spring-boot:run
```

#### Step 4: Start Frontend

```bash
cd frontend
npm install
npm start
```

Access the application at **http://localhost:4200**

#### Step 5: Verify Services Are Healthy

```bash
curl http://localhost:8080/actuator/health   # API Gateway
curl http://localhost:8081/actuator/health   # Auth Service
curl http://localhost:8082/actuator/health   # Log Service
curl http://localhost:8083/actuator/health   # Metrics Service
curl http://localhost:8084/actuator/health   # Alert Service
curl http://localhost:8085/actuator/health   # Tracing Service
curl http://localhost:8086/actuator/health   # Dashboard Service
curl http://localhost:8087/actuator/health   # Ingestion Service
curl http://localhost:8088/actuator/health   # Notification Service
```

All should return `{"status":"UP"}`.

---

## Service Reference

### Port Assignments

| Service | Port | Description |
|---------|------|-------------|
| **Application Services** | | |
| Frontend | 4200 | Angular UI |
| API Gateway | 8080 | Central routing, auth filter, rate limiting |
| Auth Service | 8081 | JWT authentication, user management |
| Log Service | 8082 | Log search, aggregation, WebSocket streaming |
| Metrics Service | 8083 | Prometheus query proxy |
| Alert Service | 8084 | Alert rules, instances, silences |
| Tracing Service | 8085 | Trace search, service registry |
| Dashboard Service | 8086 | Dashboard and widget management |
| Ingestion Service | 8087 | Log ingestion (HTTP + Kafka) |
| Notification Service | 8088 | Multi-channel notification dispatch |
| **Infrastructure** | | |
| PostgreSQL | 5432 | Primary database |
| Redis | 6379 | Cache, sessions, rate limiting |
| Kafka | 9092 | Message broker |
| Zookeeper | 2181 | Kafka coordination |
| OpenSearch | 9200 | Log search engine |
| OpenSearch Dashboards | 5601 | OpenSearch UI |
| Prometheus | 9090 | Metrics time-series database |
| Jaeger UI | 16686 | Trace visualization |
| Jaeger Collector (OTLP gRPC) | 4317 | Trace collection |
| Jaeger Collector (OTLP HTTP) | 4318 | Trace collection |

---

## Phase 1: Core Infrastructure

Foundation with authentication and API routing.

### Components

- **PostgreSQL (5432)**: Primary database for user management, auth tokens, dashboards, alerts, services, notifications. Initialized with UUID and pgcrypto extensions.
- **Redis (6379)**: Session storage, caching, rate limiting, JWT token blacklisting.
- **API Gateway (8080)**: Central entry point with JWT validation, rate limiting (100 req/s), circuit breakers (Resilience4j), CORS config.
- **Auth Service (8081)**: User registration/login, JWT access + refresh tokens, roles (ADMIN, USER, VIEWER), BCrypt passwords.

---

## Phase 2: Log Processing

Log ingestion, storage, and full-text search.

### Components

- **Zookeeper (2181)**: Kafka cluster coordination.
- **Kafka (9092)**: Message broker for `log-events` topic.
- **OpenSearch (9200)**: Full-text search engine for log storage with `logs-*` index pattern.
- **OpenSearch Dashboards (5601)**: Optional web UI for OpenSearch.
- **Log Service (8082)**: Log search/aggregation APIs, WebSocket real-time streaming, saved searches, Kafka consumer.
- **Ingestion Service (8087)**: HTTP log ingestion, batch processing (100 logs/batch, 5s timeout), Kafka producer.

---

## Phase 3: Metrics & Dashboards

Prometheus metrics collection and custom dashboards.

### Components

- **Prometheus (9090)**: Time-series database with PromQL, service discovery, scraping all backend services.
- **Metrics Service (8083)**: Proxy for Prometheus queries.
- **Dashboard Service (8086)**: Dashboard/widget CRUD with layout positioning and variable templating.

### Metrics Service Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/v1/metrics/query` | Execute PromQL instant query |
| POST | `/api/v1/metrics/query_range` | Execute PromQL range query |
| GET | `/api/v1/metrics/labels` | Get available labels |
| GET | `/api/v1/metrics/label/{name}/values` | Get label values |
| GET | `/api/v1/metrics/series` | Get metric series |
| GET | `/api/v1/metrics/targets` | Get scrape targets |

### Dashboard Service Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/v1/dashboards` | List dashboards |
| GET | `/api/v1/dashboards/{id}` | Get dashboard by ID |
| POST | `/api/v1/dashboards` | Create dashboard |
| PUT | `/api/v1/dashboards/{id}` | Update dashboard |
| DELETE | `/api/v1/dashboards/{id}` | Delete dashboard |
| GET | `/api/v1/widgets` | List widgets for dashboard |
| POST | `/api/v1/widgets` | Create widget |
| PUT | `/api/v1/widgets/{id}` | Update widget |
| DELETE | `/api/v1/widgets/{id}` | Delete widget |

---

## Phase 4: Alerting & Notifications

Alert rule management and multi-channel notification dispatch.

### Components

- **Alert Service (8084)**: Alert rule CRUD (threshold, anomaly, composite, absence), instance lifecycle (firing/acknowledged/silenced/resolved), silence management, Kafka event publishing, Prometheus integration.
- **Notification Service (8088)**: Multi-channel dispatch (Email, Slack, Webhook, PagerDuty, Teams), Kafka consumer for alert events, notification history, async processing.

### Alert Rules Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/v1/alerts/rules` | List alert rules |
| GET | `/api/v1/alerts/rules/{id}` | Get rule by ID |
| POST | `/api/v1/alerts/rules` | Create alert rule |
| PUT | `/api/v1/alerts/rules/{id}` | Update alert rule |
| DELETE | `/api/v1/alerts/rules/{id}` | Delete alert rule |
| POST | `/api/v1/alerts/rules/{id}/toggle` | Toggle rule enabled/disabled |

### Alert Instances Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/v1/alerts/instances` | List alert instances |
| GET | `/api/v1/alerts/instances/{id}` | Get instance by ID |
| POST | `/api/v1/alerts/instances/{id}/acknowledge` | Acknowledge alert |
| POST | `/api/v1/alerts/instances/{id}/resolve` | Resolve alert |
| POST | `/api/v1/alerts/instances/{id}/silence` | Silence alert |
| GET | `/api/v1/alerts/instances/stats` | Get alert statistics |

### Alert Silences Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/v1/alerts/silences` | List silences |
| POST | `/api/v1/alerts/silences` | Create silence |
| DELETE | `/api/v1/alerts/silences/{id}` | Delete silence |
| POST | `/api/v1/alerts/silences/{id}/expire` | Expire silence |

### Notification Channel Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/v1/notification-channels` | List channels |
| GET | `/api/v1/notification-channels/{id}` | Get channel by ID |
| POST | `/api/v1/notification-channels` | Create channel |
| PUT | `/api/v1/notification-channels/{id}` | Update channel |
| DELETE | `/api/v1/notification-channels/{id}` | Delete channel |
| POST | `/api/v1/notification-channels/{id}/toggle` | Toggle channel |
| POST | `/api/v1/notification-channels/test` | Send test notification |

### Notification History Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/v1/notifications/history` | List notification history |
| GET | `/api/v1/notifications/history/{id}` | Get history entry |

---

## Phase 5: Distributed Tracing

Jaeger-backed trace search and service dependency mapping.

### Components

- **Jaeger (16686)**: Distributed tracing backend with UI for trace visualization. Receives traces via OTLP (gRPC :4317, HTTP :4318) and Jaeger protocol (:14268).
- **OpenTelemetry Collector**: Receives traces from applications, processes and exports to Jaeger, metrics to Prometheus, logs to Kafka.
- **Tracing Service (8085)**: Proxies Jaeger Query API for trace search, manages service registry in PostgreSQL, syncs services/operations from Jaeger.

### Trace Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/v1/traces/search` | Search traces (service, operation, tags, time range) |
| GET | `/api/v1/traces/{traceId}` | Get trace by ID with all spans |
| GET | `/api/v1/traces/services` | List services from Jaeger |
| GET | `/api/v1/traces/services/{service}/operations` | Get operations for a service |

### Service Registry Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/v1/services` | List registered services |
| GET | `/api/v1/services/{id}` | Get service details |
| GET | `/api/v1/services/{id}/operations` | Get service operations |
| POST | `/api/v1/services/sync` | Sync services from Jaeger |

---

## API Documentation

### Swagger UI

| Service | URL |
|---------|-----|
| Auth Service | http://localhost:8081/swagger-ui.html |
| Log Service | http://localhost:8082/swagger-ui.html |
| Metrics Service | http://localhost:8083/swagger-ui.html |
| Alert Service | http://localhost:8084/swagger-ui.html |
| Tracing Service | http://localhost:8085/swagger-ui.html |
| Dashboard Service | http://localhost:8086/swagger-ui.html |
| Ingestion Service | http://localhost:8087/swagger-ui.html |
| Notification Service | http://localhost:8088/swagger-ui.html |

### OpenAPI JSON

| Service | URL |
|---------|-----|
| Auth Service | http://localhost:8081/v3/api-docs |
| Log Service | http://localhost:8082/v3/api-docs |
| Metrics Service | http://localhost:8083/v3/api-docs |
| Alert Service | http://localhost:8084/v3/api-docs |
| Tracing Service | http://localhost:8085/v3/api-docs |
| Dashboard Service | http://localhost:8086/v3/api-docs |
| Ingestion Service | http://localhost:8087/v3/api-docs |
| Notification Service | http://localhost:8088/v3/api-docs |

---

## Testing & Verification

### 1. Verify Infrastructure

```bash
# PostgreSQL
docker exec -it lamp-postgres psql -U lamp_user -d lamp -c "\dt"

# Redis
docker exec -it lamp-redis redis-cli ping
# Expected: PONG

# Kafka topics
docker exec -it lamp-kafka kafka-topics --list --bootstrap-server localhost:9092

# OpenSearch cluster health
curl -s http://localhost:9200/_cluster/health?pretty | grep status
# Expected: "green" or "yellow"

# Prometheus targets
curl -s http://localhost:9090/api/v1/targets | head -c 200

# Jaeger services
curl -s http://localhost:16686/api/services
```

### 2. Authentication Flow

```bash
# Register
curl -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "email": "test@example.com",
    "password": "Test@123456",
    "firstName": "Test",
    "lastName": "User"
  }'

# Login (save the accessToken from the response)
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username": "testuser", "password": "Test@123456"}'

# Verify token
curl http://localhost:8080/api/v1/users/me \
  -H "Authorization: Bearer <accessToken>"
```

### 3. Log Ingestion & Search

```bash
# Ingest a log
curl -X POST http://localhost:8080/api/v1/ingest/log \
  -H "Content-Type: application/json" \
  -d '{
    "timestamp": "2026-01-15T10:30:00Z",
    "level": "INFO",
    "message": "Test log message",
    "service": "test-service",
    "host": "localhost"
  }'

# Search logs
curl -X POST http://localhost:8080/api/v1/logs/search \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <token>" \
  -d '{"query": "test", "page": 0, "size": 10}'
```

### 4. Metrics Query

```bash
curl -X POST http://localhost:8080/api/v1/metrics/query \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <token>" \
  -d '{"query": "up"}'
```

### 5. Dashboard CRUD

```bash
# Create dashboard
curl -X POST http://localhost:8080/api/v1/dashboards \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <token>" \
  -d '{"name": "System Overview", "description": "Main dashboard"}'

# List dashboards
curl http://localhost:8080/api/v1/dashboards \
  -H "Authorization: Bearer <token>"
```

### 6. Alert Rules

```bash
# Create alert rule
curl -X POST http://localhost:8080/api/v1/alerts/rules \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <token>" \
  -d '{
    "name": "High Error Rate",
    "type": "threshold",
    "source": "metrics",
    "query": "rate(http_requests_total{status=~\"5..\"}[5m])",
    "condition": {"operator": "gt", "threshold": 0.05},
    "severity": "critical"
  }'

# Get alert stats
curl http://localhost:8080/api/v1/alerts/instances/stats \
  -H "Authorization: Bearer <token>"
```

### 7. Trace Search

```bash
# Search traces for a service
curl "http://localhost:8080/api/v1/traces/search?service=api-gateway&limit=10" \
  -H "Authorization: Bearer <token>"

# List traced services
curl http://localhost:8080/api/v1/traces/services \
  -H "Authorization: Bearer <token>"

# Get specific trace
curl http://localhost:8080/api/v1/traces/<traceId> \
  -H "Authorization: Bearer <token>"
```

### 8. Frontend Verification

1. Open **http://localhost:4200**
2. Register or log in
3. Navigate through: **Logs** (search, filter, real-time stream) | **Metrics** (PromQL queries) | **Dashboards** (create dashboards, add widgets) | **Alerts** (rules, instances, silences, notification channels) | **Tracing** (search traces by service, view span details)

---

## Troubleshooting

### Services Won't Start

```bash
docker-compose ps                          # Check container status
docker-compose logs -f <service-name>      # View service logs
```

### Database Connection Issues

```bash
docker-compose logs postgres
docker exec -it lamp-postgres psql -U lamp_user -d lamp -c "\dt"
```

### Kafka Connection Issues

```bash
docker-compose logs zookeeper
docker-compose logs kafka
docker exec -it lamp-kafka kafka-topics --list --bootstrap-server localhost:9092
```

### OpenSearch Not Starting

OpenSearch requires `vm.max_map_count >= 262144`:

```bash
# Linux
sudo sysctl -w vm.max_map_count=262144
echo "vm.max_map_count=262144" | sudo tee -a /etc/sysctl.conf

# Windows (WSL2)
wsl -d docker-desktop sysctl -w vm.max_map_count=262144
```

### JWT Token Issues

- Access tokens expire after 1 hour by default
- Use the refresh token endpoint to obtain a new access token
- Ensure `JWT_SECRET` is consistent across services

### Rate Limiting (429 Errors)

```bash
docker exec -it lamp-redis redis-cli KEYS "*rate*"
docker exec -it lamp-redis redis-cli FLUSHDB    # Dev only
```

### Jaeger Not Receiving Traces

- Verify Jaeger is running: `curl http://localhost:16686/api/services`
- Check OTel Collector logs: `docker-compose logs otel-collector`
- Ensure applications export traces to `localhost:4317` (gRPC) or `localhost:4318` (HTTP)

### Reset Everything

```bash
docker-compose down -v    # Stop all and remove volumes
docker-compose --profile phase5 up -d   # Start fresh
```

---

## Project Structure

```
Log-Analytics-Monitoring-Platform/
├── backend/
│   ├── common/               # Shared DTOs, utilities (ApiResponse, etc.)
│   ├── api-gateway/          # Spring Cloud Gateway (:8080)
│   ├── auth-service/         # Authentication & user management (:8081)
│   ├── log-service/          # Log search & streaming (:8082)
│   ├── metrics-service/      # Prometheus query proxy (:8083)
│   ├── alert-service/        # Alert rules & instances (:8084)
│   ├── tracing-service/      # Trace search & service registry (:8085)
│   ├── dashboard-service/    # Dashboard & widget management (:8086)
│   ├── ingestion-service/    # Log ingestion (:8087)
│   ├── notification-service/ # Notification dispatch (:8088)
│   └── pom.xml               # Parent Maven POM
├── frontend/
│   ├── src/
│   │   ├── app/
│   │   │   ├── core/         # Services, guards, interceptors, models
│   │   │   ├── features/     # Feature modules (logs, metrics, alerts, tracing, dashboards)
│   │   │   ├── layout/       # Main layout, sidebar, header
│   │   │   └── shared/       # Shared components
│   │   └── environments/     # Environment configs
│   ├── angular.json
│   └── package.json
├── infrastructure/
│   ├── postgres/
│   │   └── init.sql          # Database initialization (all tables)
│   ├── prometheus/
│   │   └── prometheus.yml    # Prometheus scrape configuration
│   └── otel/
│       └── otel-collector-config.yml  # OTel Collector pipelines
├── docker-compose.yml        # All services with profile support
├── .env.example              # Environment template
└── README.md
```

---

## Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

---

## License

This project is licensed under the MIT License - see the LICENSE file for details.
