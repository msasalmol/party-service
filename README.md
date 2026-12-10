# party-service

Customer management service for a simplified **TMF-based telecom BSS** system, built to
learn microservices with Spring Boot. It implements a subset of
**TMF632 Party Management** (Individual).

> Built only from the public TM Forum Open API specifications and my own design.
> Not affiliated with TM Forum.

## Part of the TMF BSS system
| Service | TMF API | Port |
|---|---|---|
| **party-service** (this repo) | TMF632 Party / TMF629 Customer | 8081 |
| quote-service (CPQ) | TMF648 Quote Management | 8082 |
| catalog-service | TMF620 Product Catalog | 8083 |
| ordering-service | TMF622 Product Ordering | 8084 |
| inventory-service | TMF637 Product Inventory | 8085 |

Each service has its own repository and its own database.

## Tech stack
Java 25 · Spring Boot 4.2 · Spring Data JPA / Hibernate 7 · PostgreSQL 17 · Flyway · Maven

## API
Contract (API-first): [`src/main/resources/openapi/party-management.yaml`](src/main/resources/openapi/party-management.yaml)

| Method | Path | Description | Status |
|---|---|---|---|
| POST | `/tmf-api/partyManagement/v4/individual` | Create an individual | 🚧 in progress |
| GET | `/tmf-api/partyManagement/v4/individual` | List individuals (`offset`, `limit`) | 🚧 in progress |
| GET | `/tmf-api/partyManagement/v4/individual/{id}` | Retrieve an individual | 🚧 in progress |

## Run locally

### 1. Database (one time)
```sql
CREATE ROLE party_user LOGIN PASSWORD '<your-password>';
CREATE DATABASE party_db OWNER party_user;
```
Tables are created automatically by Flyway on startup.

### 2. Start the service
```powershell
$env:PARTY_DB_PASSWORD="<your-password>"
.\mvnw spring-boot:run
```

### 3. Check it's running
```
GET http://localhost:8081/actuator/health   →   {"status":"UP"}
```

## Configuration
| Variable | Default | Description |
|---|---|---|
| `PARTY_DB_PASSWORD` | – (required) | Password for `party_user` |

## Project structure
```
src/main/java/com/tmf/bss/party/     application code (package by feature)
src/main/resources/openapi/          API contract
src/main/resources/db/migration/     Flyway migrations (never edit an applied one)
docs/db-design.md                    database design decisions
docs/adr/                            architecture decision records
```

## Roadmap
- [x] Phase 0: service setup, API contract, Flyway schema
- [ ] Phase 0: entity, repository, REST endpoints
- [ ] Resilience, API gateway, service discovery
- [ ] Kafka events, Outbox, Saga
- [ ] JWT security, distributed tracing, Docker Compose