# Backend - Spring Boot User API

RESTful API built with Spring Boot 3.5.7, providing user management, JWT authentication, and Kafka event streaming for audit logging.

## **Overview**

This Spring Boot backend provides:
- **RESTful API** with JWT authentication
- **User management** with role-based access control
- **Kafka event streaming** for audit logging
- **PostgreSQL database** integration
- **Swagger documentation** for API exploration
- **Docker containerization** for easy deployment

## **Technology Stack**

- **Spring Boot 3.5.7** - Main framework
- **Spring Security** - Authentication & authorization
- **Spring Data JPA** - Database operations
- **PostgreSQL 14** - Primary database
- **Apache Kafka 7.4.0** - Event streaming
- **Zookeeper** - Kafka coordination
- **JWT** - Token-based authentication
- **BCrypt** - Password encryption
- **Swagger/OpenAPI 3** - API documentation
- **Docker & Docker Compose** - Containerization
- **Maven** - Build automation
- Testing
- Troubleshooting
- Extending events

## Overview
- Language/Framework: Java 17, Spring Boot 3.x
- Persistence: PostgreSQL (dev/prod), H2 (tests)
- Messaging: Apache Kafka (Confluent images via Docker Compose)
- Security: JWT-based auth
- Docs: Swagger/OpenAPI (SwaggerConfig)

## Architecture
```
[Client]
   |  HTTP (JWT)
   v
[Spring Boot Backend]  ---JDBC--->  [PostgreSQL]
         |  produce JSON
         v
      [Kafka]  <---ZK--->  [Zookeeper]
         |  consume JSON
         v
[AuditLog Service]  ---JPA--->  [user_audit_log]
```

- docker-compose services: postgres, zookeeper, kafka, backend
- Healthchecks: ZK/Kafka/Postgres expose simple health; backend waits on them

## How it works
1) Authenticate
   - POST `/auth/login` with `email` and `password` → returns JWT.
2) Create/Update/Delete user
   - Controllers call `UserService` to persist `User` in Postgres.
   - A JSON event is published to Kafka topic `user-events` via `KafkaProducerService`.
3) Consume & persist audit
   - `UserEventConsumer` (`@KafkaListener`) receives messages from `user-events`.
   - Parses JSON and writes `UserAuditLog` rows to Postgres.

Key code
- `UserApiApplication` — `@EnableKafka` boots listener containers.
- `controller/UserManagementController` — produces events on user changes.
- `kafka/UserEventConsumer` — consumes events and writes audit log.
- `config/KafkaConfig` — declares the `user-events` topic (1 partition).
- `repository/*` — Spring Data JPA repositories.
- `model/User`, `model/UserAuditLog` — JPA entities.

## Kafka details
- Topic: `user-events` (1 partition, RF=1 in dev)
- Producer:
  - Bootstrap: `kafka:9092`
  - Key/value serializer: String
  - Idempotence enabled by Spring defaults in this app (see logs)
- Consumer:
  - Group id: `user-api-group`
  - `auto-offset-reset=earliest`
  - `enable.auto.commit=false` (container commits on successful processing)
- Error handling:
  - Malformed JSON logged and skipped (can add dead-letter topic later)

Event examples
- USER_CREATED: `{ "eventType": "USER_CREATED", "userId": 3, "email": "...", "role": "USER" }`
- USER_UPDATED: `{ "eventType": "USER_UPDATED", "userId": 3, "email": "..." }`
- USER_DELETED: `{ "eventType": "USER_DELETED", "userId": 3 }`

## Run locally (optional)
Prereq: Docker Desktop

```powershell
# Start services
docker compose up -d

# Check status
docker compose ps

# Tail backend logs
docker compose logs --no-color --tail=200 backend
```

## Swagger UI
- Open API docs UI: http://localhost:8080/swagger-ui/index.html
- Raw OpenAPI JSON: http://localhost:8080/v3/api-docs

Grouped API docs (tabs in Swagger UI):
- Auth: http://localhost:8080/v3/api-docs/auth
- Users (Admin): http://localhost:8080/v3/api-docs/users-admin
- Users (Self): http://localhost:8080/v3/api-docs/users-self
- Admin: http://localhost:8080/v3/api-docs/admin

Swagger UI features:
- **Tags**: Endpoints are organized by tags (Auth, Users (Admin), Users (Self), Admin)
- **Groups**: Use the dropdown in Swagger UI to switch between API groups
- **Operation summaries**: Each endpoint has a description

Authorize with JWT in Swagger UI:
1) Use the Auth endpoint to get a token:
   ```powershell
   $jwt = (Invoke-RestMethod -Method Post -Uri http://localhost:8080/auth/login -ContentType 'application/json' -Body '{"email":"admin@example.com","password":"admin123"}').token
   ```
2) Click the **Authorize** button (🔓) in Swagger UI.
3) In the value field enter: `Bearer <paste-your-token>`
4) Try secured endpoints, e.g. POST /api/users.

## API quickstart (optional)
```powershell
# Login (default admin created on startup)
$jwt = (Invoke-RestMethod -Method Post -Uri http://localhost:8080/auth/login -ContentType 'application/json' -Body '{"email":"admin@example.com","password":"admin123"}').token

# Create a user (produces Kafka event)
$payload = @{ name = 'Kafka E2E'; email = ('kafka.e2e.' + (Get-Date -Format yyyyMMddHHmmss) + '@example.com'); password = 'Secret123!'; role = 'USER' } | ConvertTo-Json
Invoke-RestMethod -Method Post -Uri http://localhost:8080/api/users -Headers @{ Authorization = ('Bearer ' + $jwt) } -ContentType 'application/json' -Body $payload

# Confirm audit log persisted
docker compose exec -T postgres psql -U postgres -d userdb -c "SELECT id, user_id, event_type, left(event_details,80), created_at FROM user_audit_log ORDER BY id DESC LIMIT 5;"
```

## Testing
```powershell
# Run unit + integration tests
./mvnw.cmd test
```
- Tests use H2 with `src/test/resources/application-test.properties`.

## Troubleshooting
- Kafka not starting: ensure Zookeeper is healthy first (`docker compose ps`).
- Backend starts but no events consumed:
  - Verify `@EnableKafka` is present (it is).
  - Check `SPRING_KAFKA_BOOTSTRAP_SERVERS=kafka:9092` env in compose.
- DB errors: confirm Postgres healthy; inspect backend logs for SQL exceptions.

## Extending events
- Add new event types (e.g., `PASSWORD_RESET`).
- Evolve payloads: consider schema registry (Avro/JSON Schema/Protobuf) for compatibility.
- Add a dead-letter topic and error handler for malformed/failed messages.

## Notes
- In dev, `spring.jpa.hibernate.ddl-auto=update`. For production, prefer Flyway/Liquibase.
- Actuator (optional): add `spring-boot-starter-actuator` and expose `/actuator/health` for richer backend healthchecks.
