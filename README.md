# Sugarfit Technical Assignment - Java Service Starter Template

Production-ready Spring Boot starter with clear module boundaries and minimal default features.

## 1) How to run locally

### Prerequisites
- Java 17+
- Maven 3.9+

### Run
```bash
mvn spring-boot:run
```
Default server port is `8181`.
Zero-config default: no local Postgres is required. If `DB_URL` is not provided, app boots with in-memory H2.

### Run with profile
```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=staging
```

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=prod
```

### Test
```bash
mvn test
```

### Verify endpoints
```bash
curl -s http://localhost:8181/health
```

```bash
curl -s -X POST http://localhost:8181/example \
  -H 'Content-Type: application/json' \
  -d '{"userId":"123","value":42}'
```

Expected response from `/example`:
```json
{
  "status": "SUCCESS",
  "requestId": "uuid-string"
}
```

### Swagger UI
- `http://localhost:8181/swagger-ui/index.html`
- OpenAPI JSON: `http://localhost:8181/v3/api-docs`

### Structured logs (JSON)
- Logs are emitted in JSON format via Logback + `logstash-logback-encoder`.
- Trace fields (`traceId`, `correlationId`) from MDC are included in log events.

### Docker
```bash
docker build -t sugarfit-service-template .
docker run --rm -p 8181:8181 -e SPRING_PROFILES_ACTIVE=prod sugarfit-service-template
```

## 2) Design decisions

- **Feature-first packaging** for maintainability in growing microservices.
- Every module is split into: `controller`, `dto` (`request`/`response`), `repository`, `service` (interface + implementation), `model`.
- Added **global exception handling** for predictable API errors.
- Added input validation for request DTOs (`@NotBlank`, `@NotNull`, `@Min`) with clean `400` JSON errors.
- Added distributed tracing context propagation with **TraceId/CorrelationId** via filter:
- `X-Trace-Id` and `X-Correlation-Id` are accepted/generated and returned in response headers.
- Both IDs are injected into MDC for log correlation across request flow.
- Added structured JSON logging via Logback (`logback-spring.xml`).
- Added JPA auditing fields (`createdAt`, `updatedAt`) for persistence hygiene.
- Added Lombok and constructor-based DI (`@RequiredArgsConstructor`) to keep classes concise and testable.
- Added OpenAPI/Swagger annotations for endpoint and schema documentation.
- Added Flyway migration baseline and profile-aware config (`dev`, `staging`, `prod`).
- Added Postgres support with H2 fallback defaults for local/dev resilience.
- Added configurable CORS policy via `app.cors.*`.
- Customized `/health` to probe database and cache, and return dependency-wise details.

## 3) Assumptions

- `/example` persists requests as a simple demonstration of service + repository wiring.
- If `DB_URL/DB_USERNAME/DB_PASSWORD` are not provided, service falls back to H2.
- `/health` is currently exposed for local development and assignment validation.
- Assignment asks minimal business logic, so focus is on architecture and operability defaults.

## 4) Future roadmap

- Add structured JSON logging and distributed tracing (OpenTelemetry).
- Restrict `/health` exposure to trusted monitoring services only (private network, allowlist, or mTLS).
- Add authentication and authorization layer using JWT (with role/permission-based access control).
- Add API versioning strategy (`/api/v1`, `/api/v2`) with deprecation policy.
- Add rate limiting/throttling per client (e.g., Bucket4j or gateway-level controls).
- Add module-level unit tests and integration tests with Testcontainers.
- Add CI/CD pipelines (lint/test/build/security scan + automated deploy).
- Add resilience patterns (timeouts, retries, circuit breakers) where external integrations exist.
