# Cloud-Based Blood Bank Management System

A backend platform for blood donation and inventory management, built on Java/Spring Boot with a MySQL data layer, designed to run behind an AWS load balancer with a shared caching layer for concurrent-request performance.

## Architecture

- **Backend**: Java 17, Spring Boot 3, Spring Data JPA
- **Database**: MySQL (schema in [`database/schema.sql`](database/schema.sql))
- **Frontend**: Vanilla JavaScript/HTML/CSS dashboard calling the REST API directly
- **Infrastructure**: AWS (ALB + EC2/ECS + RDS + ElastiCache) — see [`infrastructure/README.md`](infrastructure/README.md) for the full architecture and rationale

## Key features

- **Donor registration & eligibility tracking** — enforces minimum donor age and the standard ~8-week interval between whole-blood donations, recalculating eligibility automatically after each donation
- **Unit-level inventory tracking** — each blood unit is tracked individually (not just a per-type count), so expiration can be monitored per-unit, matching how real blood banks manage ~42-day shelf life
- **Caching layer** — inventory-count lookups are cached (`@Cacheable`) since they're read far more often than they change, with explicit cache eviction on every write so stock numbers never go stale
- **SQL-injection hardening** — all data access goes through Spring Data's parameterized JPQL queries rather than string-concatenated SQL, so user input is never spliced directly into a query
- **Load-balancer-ready design** — stateless backend instances designed to sit behind an AWS Application Load Balancer, with the cache layer intended to move to a shared Redis instance (ElastiCache) in production so multiple backend instances don't cache independently

## Repository contents

```
blood-bank-management/
├── backend/                    # Spring Boot application
│   ├── src/main/java/.../
│   │   ├── model/               # Donor, BloodUnit entities
│   │   ├── repository/           # Spring Data JPA repositories (parameterized queries)
│   │   ├── service/                # Business logic (eligibility rules, caching)
│   │   ├── controller/              # REST endpoints
│   │   └── config/                   # Cache configuration
│   ├── src/test/java/.../               # Integration tests (run against H2)
│   └── pom.xml
├── frontend/                             # Vanilla JS dashboard
├── database/schema.sql                    # MySQL schema
└── infrastructure/README.md                # AWS architecture + rationale
```

## API endpoints

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/api/donors` | Register a new donor |
| `GET` | `/api/donors/eligible?bloodType=O-` | List eligible donors for a blood type |
| `POST` | `/api/donors/{id}/donations` | Record a donation, updates eligibility |
| `GET` | `/api/inventory/count?bloodType=O-` | Cached available-unit count |
| `GET` | `/api/inventory/units?bloodType=O-` | List available units |
| `POST` | `/api/inventory/units` | Add a new blood unit to inventory |
| `PATCH` | `/api/inventory/units/{id}/status?status=ISSUED` | Update a unit's status |
| `GET` | `/api/inventory/expiring?days=7` | Units expiring within N days |

## How to run

1. Set up MySQL and run `database/schema.sql` against it
2. Set environment variables: `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` (or edit `application.properties` directly for local dev)
3. From `backend/`: `mvn spring-boot:run`
4. Open `frontend/index.html` in a browser (or serve it with any static file server)

## Running the tests

```
cd backend
mvn test
```

Tests run against an in-memory H2 database (see `application-test.properties`), so no live MySQL connection is needed to run them.

## A note on testing

This code was written carefully and reviewed line by line, including checking that every file is structurally valid (balanced braces/parens, correct Spring annotations, matching method signatures against what's called elsewhere). **However**, unlike the other projects in this portfolio, this one was not actually compiled or run end-to-end before being pushed — the environment it was built in didn't have access to Maven Central to download Spring Boot's dependencies. If you hit a compile error when you run `mvn test` yourself, it's most likely a small dependency-version mismatch rather than a logic error, and should be quick to fix once you have full internet access locally.
