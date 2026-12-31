# control-presencia

[![CI](https://github.com/Shadowdark80/control-presencia/actions/workflows/ci.yml/badge.svg)](https://github.com/Shadowdark80/control-presencia/actions/workflows/ci.yml)

Attendance control system (Ingeniería del Software II, ULPGC, extraordinary project): it registers clock-ins and clock-outs, defines schedules (office hours, split shifts, rotating shifts and on-call duty), evaluates the clockings against the assigned schedule and shows presence, lateness, worked hours and incidents.

> Work in progress: this README will grow with the system architecture diagram, the data model, the full HTTP contract, the mandatory screenshots, the verification and the own idea.

## System architecture

Java microservices with hexagonal architecture, deployed with Docker. nginx is the only entry point: it forwards each route to its service and balances the load between replicas. Every service has its own PostgreSQL database and services only share data through their HTTP APIs.

| Module | Responsibility | Database | nginx route | Status |
|---|---|---|---|---|
| `backend/employee-service` | Employees and teams | employee-db | `/api/employees`, `/api/teams` | Done |
| `backend/schedule-service` | Schedules (office, split, rotating, on-call), time slots, holiday calendars and assignments to an employee or team for a period | schedule-db | `/api/schedules`, `/api/calendars`, `/api/assignments`, `/api/expected-workdays` | Done |
| `backend/clocking-service` | Clock-in and clock-out events (append-only, with origin), duplicate and incoherent clocking checks, queries by employee and period | clocking-db | `/api/clockings`, `/api/presence` | Done |
| `backend/authentication-service` | Accounts of the employees, login with a signed token, roles (employee, manager, owner) and audit trail | authentication-db | `/api/auth` | Done |
| `backend/attendance-service` | Attendance computation: daily status, current presence, worked hours, deviation and incidents (with justification) | attendance-db | `/api/attendance`, `/api/incidents` | Pending |
| `backend/report-service` | Own idea: CSV reports by employee and period | none | `/api/reports` | Pending |
| `frontend/clock-app` | Clock in and out, current status | none | `/fichaje/` | Pending |
| `frontend/query-app` | Clockings, incidents and summaries by employee, day or period | none | `/consulta/` | Pending |
| `frontend/schedule-app` | Define schedules, slots, holidays and assignments | none | `/horarios/` | Pending |

Every service follows the same package layout:

```
software.ulpgc.attendance.<service>
├── Main                 the only place that picks concrete implementations
├── architecture         standard Java only
│   ├── model            domain classes
│   ├── domain           use cases
│   ├── ports/in         input interfaces
│   ├── ports/out        output interfaces (repositories, clients of other services)
│   └── dtos             JSON request and response classes
└── infrastructure
    └── adapters         HTTP, database and clients of other services
```

## Requirements

- JDK 27 and Maven 3.9 or newer to build and test each service.
- Docker with Docker Compose to run the whole system.

## Run

```bash
cp .env.example .env        # then change the passwords and fill in TOKEN_SECRET and OWNER_PASSWORD
docker compose up --build   # http://localhost
```

The root `pom.xml` only aggregates the services so IntelliJ opens them all and `mvn clean test` from the root tests every one; it is not a parent POM. Each service can also be built and tested on its own (`mvn clean test` inside its folder). See the README of each service for its HTTP contract and configuration.

## CI/CD

Two GitHub Actions workflows, in `.github/workflows/`:

| Workflow | When it runs | What it does |
|---|---|---|
| `ci.yml` | On each push to `develop1` or `master`, and on pull requests to `master` | Tests every microservice in parallel and saves their JaCoCo reports; then starts the whole system with Docker Compose and checks it through nginx: employees, a schedule assigned to an employee and their expected workdays |
| `release.yml` | When a tag like `v0.3.0` is pushed | Runs the same checks, publishes the Docker images in GitHub Container Registry with the version as their tag, and creates the GitHub release with the jars |

If any check fails, nothing is published. The text of a release comes from `.github/releases/<tag>.md` if that file exists (its first line, `# v0.3.0 - ...`, is the title); otherwise GitHub generates it.
