# clocking-service

Microservice with the **clockings** of `control-presencia`: it records each clock-in and clock-out of an employee with its date, time, event type and origin, rejects duplicate and incoherent clockings, answers who is present now, and lists the clockings by employee and period.

It has a single responsibility (SRP): it records **what happened**. It does not judge it: comparing the clockings with the expected schedule (lateness, early exits, absences, worked hours) is the job of `attendance-service`. Employees belong to `employee-service`, which this service asks through its HTTP API, never through its database.

## Hexagonal architecture

```
software.ulpgc.attendance.clocking
├── Main                              composition: picks adapters from the environment and starts
├── architecture                      standard Java only, does not know infrastructure
│   ├── model                         Clocking, ClockingType, ClockingOrigin, Presence, EmployeeStatus
│   ├── domain                        ClockingUseCase, PresenceUseCase, KnownEmployees, Ids
│   ├── ports
│   │   ├── in                        ClockingService, PresenceService
│   │   └── out                       ClockingRepositoryPort, EmployeeDirectoryPort
│   └── dtos                          ClockRequest, ClockingResponse, PresenceResponse, ErrorResponse
└── infrastructure/adapters
    ├── http                          ClockingHttpServer, ClockingController, PresenceController,
    │                                 ErrorHandler (Javalin + Gson)
    ├── persistence                   JdbcClockingRepository (PostgreSQL), InMemoryClockingRepository,
    │                                 Database, SchemaMigration
    └── employees                     HttpEmployeeDirectory (client of employee-service)
```

- Dependencies go from `infrastructure` to `architecture`, never the other way round.
- The rules about which clocking can come next live in one class, `Presence`, so they are not scattered across the use cases and the controllers.
- `ClockingUseCase` receives a `java.time.Clock`: the server time and the time zone of the workplace are injected, so the tests control the time.

## Model

- `Clocking(id, employeeId, type, occurredAt, origin, note, recordedAt)`, an immutable record. Clockings are **append-only**: there is no route to change or delete one, so every incident can be traced back to them.
  - `type`: `IN` or `OUT`.
  - `occurredAt`: local date and time of the workplace (`TIME_ZONE`). `recordedAt`: the instant (UTC) when the server stored it.
  - `origin`: `WEB`, `CLOCKING_TERMINAL`, `MOBILE` or `MANUAL`. Every origin except `MANUAL` uses the **server clock**, so nobody can clock at a time of their choice. A `MANUAL` clocking is a correction by a supervisor (for example a forgotten clock-out): it gives its own time, which cannot be in the future, and needs a `note` that explains it.
- `Presence(employeeId, lastClocking)`: an employee is **present** when their last clocking is an `IN`. It accepts a new clocking only if:
  1. It is later than the last clocking of the employee.
  2. It is not a **duplicate**: the same type less than 2 minutes after the last one.
  3. It is coherent: no `IN` while present, no `OUT` without a previous `IN`.

A night shift or a 24 h duty is just an `IN` followed by an `OUT` on the next day.

## HTTP contract

All routes accept and return JSON. Dates use ISO format (`2026-01-31`) and date-times `2026-01-31T08:00`. nginx forwards `/api/clockings` and `/api/presence` to this service without rewriting the path.

| Method | Route | Body | Response |
|---|---|---|---|
| POST | `/api/clockings` | `{"employeeId":"…","type":"IN","origin":"CLOCKING_TERMINAL"}` | 201 + clocking |
| POST | `/api/clockings` (correction) | `{"employeeId":"…","type":"OUT","origin":"MANUAL","at":"2026-01-08T15:00","note":"Forgot to clock out"}` | 201 + clocking |
| GET | `/api/clockings?employeeId={id}&from={date}&to={date}` | | 200 + clockings of the employee in order |
| GET | `/api/clockings?from={date}&to={date}` | | 200 + clockings of every employee in order |
| GET | `/api/clockings/{id}` | | 200 + clocking |
| GET | `/api/presence` | | 200 + employees present now, by clock-in time |
| GET | `/api/presence/{employeeId}` | | 200 + presence of the employee |
| GET | `/health` | | 200 `{"status":"UP"}` |

`origin` is `WEB` when missing. In the queries `to` is optional (it defaults to `from`), both days are included, and a query covers at most 366 days.

```json
{
  "id": "00000000-0000-0000-0006-000000000001",
  "employeeId": "00000000-0000-0000-0001-000000000001",
  "type": "IN",
  "occurredAt": "2026-01-05T07:58",
  "origin": "CLOCKING_TERMINAL",
  "recordedAt": "2026-01-05T07:58:00Z"
}
```

```json
{
  "employeeId": "00000000-0000-0000-0001-000000000004",
  "status": "PRESENT",
  "since": "2026-01-07T19:30",
  "lastClocking": { "id": "00000000-0000-0000-0006-000000000017", "type": "IN", "...": "..." }
}
```

`status` is `PRESENT` or `ABSENT`; `since` is only filled when present and `lastClocking` is null if the employee never clocked.

### Errors

Every error returns `{"status": <code>, "message": "<reason>"}`, translated in one place (`ErrorHandler`) from standard Java exceptions:

| Code | When | Exception |
|---|---|---|
| 400 | Missing field, malformed JSON, date or id, unknown type or origin, a time or note on a non-MANUAL clocking, a MANUAL clocking without note or in the future, invalid range | `NullPointerException`, `JsonParseException`, `DateTimeParseException`, `IllegalArgumentException` |
| 404 | Employee or clocking does not exist | `NoSuchElementException` |
| 409 | Duplicate clocking, clock-in while present, clock-out without a clock-in, clocking earlier than the last one, inactive employee | `IllegalStateException` |
| 503 | employee-service cannot be reached | `UncheckedIOException` |
| 500 | Unexpected error | any other |

## Persistence

PostgreSQL through plain JDBC (`clocking-db`, its own database). `src/main/resources/db/V1__create_clockings.sql` creates the append-only table `clockings` with an index by employee and time. `V2__demo_data.sql` loads **fictitious** clockings of the demo employees of `employee-service` in the week of 5 January 2026, chosen to match the demo schedules of `schedule-service`:

| Employee | Clockings | Case |
|---|---|---|
| EMP-001 (office) | 5 Jan 07:58-15:02, 7 Jan 08:20-15:00, 8 Jan 08:00-13:30 | correct day, late entry, early exit |
| EMP-002 (office) | 5 Jan 08:03-15:00, 8 Jan 07:59-15:00 (the exit is MANUAL) | nothing on 7 Jan (absence), forgotten clock-out fixed by hand |
| EMP-003 (restaurant) | 7 Jan 11:58-16:01 and 19:41-23:30 | split shift, late on the second slot |
| EMP-004 (restaurant) | 7 Jan 12:00-16:00 and 19:30 | clock-out still pending: present |
| EMP-005 (nursing) | 9 Jan 22:55 to 10 Jan 07:02 | night shift |
| EMP-006 (on-call) | 5 Jan 07:55 to 6 Jan 08:05 | 24 h duty |

Both scripts are idempotent, so they run on every start and the data survives a restart.

## Configuration

| Variable | Default | Meaning |
|---|---|---|
| `PORT` | `8080` | HTTP port |
| `DB_URL` | none | JDBC URL, e.g. `jdbc:postgresql://clocking-db:5432/clockings`. If it is missing, the service runs with the in-memory repository (nothing persists) |
| `DB_USER`, `DB_PASSWORD` | empty | Database credentials |
| `EMPLOYEE_SERVICE_URL` | `http://employee-service:8080` | Base URL of employee-service |
| `TIME_ZONE` | `Atlantic/Canary` | Time zone of the workplace, used for `occurredAt` |

## Limits

- The checks of a new clocking are serialized inside one instance. With several replicas, two clockings of the same employee sent at the same moment to different replicas could both pass.
- A forgotten clock-out blocks the next clock-in until a supervisor adds the MANUAL clock-out.

## Build and run

JDK 27 and Maven 3.9 or newer.

```bash
mvn clean test          # 20 tests, JaCoCo report in target/site/jacoco
mvn package -DskipTests
java -jar target/clocking-service.jar
```

With Docker, from the root of the repository: `docker compose up --build`.
