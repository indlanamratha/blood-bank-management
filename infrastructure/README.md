# AWS Infrastructure

This describes the deployment architecture the backend is built to run against. It's written as a deployment guide rather than live Terraform/CloudFormation, since this is a portfolio project rather than an actively-hosted one.

## Architecture

```
                        ┌─────────────────┐
                        │  Application     │
                        │  Load Balancer   │
                        │  (AWS ALB)       │
                        └────────┬─────────┘
                                 │
                 ┌───────────────┼───────────────┐
                 ▼               ▼               ▼
          ┌───────────┐  ┌───────────┐  ┌───────────┐
          │ EC2/ECS    │  │ EC2/ECS   │  │ EC2/ECS   │
          │ backend #1 │  │ backend #2│  │ backend #3│
          └─────┬──────┘  └─────┬─────┘  └─────┬─────┘
                 │               │               │
                 └───────────────┼───────────────┘
                                 ▼
                        ┌─────────────────┐
                        │  Amazon RDS      │
                        │  (MySQL)         │
                        └─────────────────┘
                                 ▲
                                 │
                        ┌─────────────────┐
                        │  ElastiCache     │
                        │  (Redis)         │
                        └─────────────────┘
```

## Components

| Component | Purpose |
|---|---|
| **Application Load Balancer** | Distributes incoming requests across multiple backend instances, so no single instance becomes a bottleneck under concurrent load — this is the load-balancing referenced in the project summary. |
| **EC2/ECS backend instances** | Run the Spring Boot application (2+ instances for redundancy and to actually make load balancing meaningful) |
| **Amazon RDS (MySQL)** | Managed relational database — matches `database/schema.sql` |
| **ElastiCache (Redis)** | Production replacement for the in-memory `ConcurrentMapCacheManager` used in `CacheConfig.java` — needed once there's more than one backend instance, so all instances share the same cache instead of each caching independently and disagreeing with each other |

## Why caching + load balancing together

These two pieces solve related but different problems:

- **Load balancing** spreads request volume across multiple identical backend instances, so throughput scales roughly linearly as instances are added.
- **Caching** reduces how often each instance needs to hit the database at all, for the specific endpoints (inventory counts) that are read far more often than they change.

Without caching, adding more backend instances behind the load balancer would just shift the bottleneck downstream to the database, since every instance still queries it independently for every request. Caching absorbs a large share of the read traffic before it ever reaches the database.

## Security notes

- Database credentials are read from environment variables (`DB_URL`, `DB_USERNAME`, `DB_PASSWORD` — see `application.properties`), not hardcoded, and are intended to be sourced from AWS Secrets Manager in a real deployment.
- The database connection uses a dedicated least-privilege application user rather than root (see the commented-out `CREATE USER` statement in `schema.sql`).
- All data queries go through parameterized JPQL via Spring Data repositories (see `DonorRepository.java` / `BloodInventoryRepository.java`), not raw string-concatenated SQL — this is what actually prevents SQL injection, not just a firewall rule.
