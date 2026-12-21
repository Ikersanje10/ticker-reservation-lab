# Ticket Reservation Lab

This project is a hands-on Java and Spring Boot lab for learning how to handle
concurrency, transactions, and idempotency with PostgreSQL. It recreates problems
that can arise in a ticketing system with thousands of users: requests can
compete for the last seat, fail halfway through a reservation, or retry after
the server has already saved the reservation. The goal is to verify correctness
in those situations, not to benchmark how many users the system can handle.

## What the lab covers

- **Transactions:** Reserving seats and saving the reservation happen in the
  same transaction. An integration test forces a failure after saving and
  checks that both the seat deduction and the reservation are rolled back.
- **Concurrency:** A conditional update only deducts seats if enough remain.
  When two requests with different keys compete for the last seat, only one
  succeeds.
- **Idempotency:** A PostgreSQL transaction-level lock serializes requests
  using the same key before looking up an existing reservation. A database
  uniqueness constraint also prevents duplicate keys.
- **Database migrations:** Flyway versions schema changes alongside the
  application code, from the initial schema to the constraint that makes
  idempotency keys unique. Flyway tracks which migrations have run and applies
  pending ones in order. This lets a team review schema changes in Git and
  apply them consistently across environments. Hibernate validates the schema
  rather than changing it automatically.

## Run locally

With Docker and Docker Compose running, execute these commands from the
repository root:

```sh
docker compose -f .devcontainer/compose.yaml up -d
docker compose -f .devcontainer/compose.yaml exec -w /app backend sh ./mvnw spring-boot:run
```

Compose starts PostgreSQL 18 and a Java 25 development container. The second
command starts Spring Boot; Flyway applies the database migrations on startup.
The API is available at `http://localhost:8080`.

To stop the containers, run `docker compose -f .devcontainer/compose.yaml down`.

## Run the integration tests

With Java 25 and Docker available on your machine, run the following from the
`reservations-lab` directory:

```sh
./mvnw -Dtest=ReservationIntegrationTest test
```

On Windows, use `.\mvnw.cmd -Dtest=ReservationIntegrationTest test`. Testcontainers
starts a separate PostgreSQL 18 instance, so the tests do not need the Compose
environment.

## Reservation API

`POST /events/{id}/reservations?seats=N` requires an `Idempotency-Key` UUID.
Reusing the key for the same event and seat count returns the original reservation
with `200 OK`, even for concurrent requests, without reducing capacity again.
Reusing it for a different event or seat count returns `409 Conflict`.