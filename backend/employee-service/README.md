# employee-service

Microservice with the **employees and teams** of `control-presencia`. It registers employees with a unique code, groups them in teams (so a schedule can be assigned to a whole team) and lets the other services check that an employee exists and is active.

It has a single responsibility (SRP): it knows **who** works, not **when**. Schedules and assignments belong to `schedule-service`, clock-ins and clock-outs to `clocking-service`, and the attendance computation to `attendance-service`.

## Hexagonal architecture

```
software.ulpgc.attendance.employee
├── Main                              composition: picks adapters from the environment and starts
├── architecture                      standard Java only, does not know infrastructure
│   ├── model                         Employee, Team
│   ├── domain                        EmployeeUseCase, TeamUseCase (use cases)
│   ├── ports
│   │   ├── in                        EmployeeService, TeamService
│   │   └── out                       EmployeeRepositoryPort, TeamRepositoryPort
│   └── dtos                          CreateEmployeeRequest, CreateTeamRequest, EmployeeResponse,
│                                     TeamResponse, ErrorResponse
└── infrastructure/adapters
    ├── http                          EmployeeHttpServer, EmployeeController, TeamController,
    │                                 ErrorHandler (Javalin + Gson)
    └── persistence                   JdbcEmployeeRepository, JdbcTeamRepository (PostgreSQL),
                                      InMemoryEmployeeRepository, InMemoryTeamRepository,
                                      Database, SchemaMigration
```

- Dependencies go from `infrastructure` to `architecture`, never the other way round.
- The use cases only know the ports; the tests replace the database with the in-memory repositories.
- `TeamUseCase` depends on the `EmployeeService` port, not on a repository of employees, so the rules about employees (exists, is active) live in one place (DRY).

## Model

- `Employee(id, code, fullName, active, createdAt)`, an immutable record.
  - `code`: 3 to 20 letters, digits, `_` or `-`, **unique ignoring case** (`emp-001` and `EMP-001` are the same employee).
  - `fullName`: 1 to 80 characters.
  - `active`: an employee is never deleted, only deactivated, so their clockings and incidents stay traceable.
- `Team(id, name, members, createdAt)`, an immutable record with the ids of its members. Names are unique ignoring case. Inactive employees cannot join a team.

## HTTP contract

All routes accept and return JSON. nginx forwards `/api/employees` and `/api/teams` to this service without rewriting the path.

| Method | Route | Body | Response |
|---|---|---|---|
| POST | `/api/employees` | `{"code":"EMP-001","fullName":"Persona Oficina 1"}` | 201 + employee |
| GET | `/api/employees` | | 200 + list of employees sorted by code |
| GET | `/api/employees?code=emp-001` | | 200 + employee (case-insensitive) |
| GET | `/api/employees/{id}` | | 200 + employee |
| POST | `/api/employees/{id}/deactivation` | | 200 + employee with `active: false` |
| GET | `/api/employees/{id}/teams` | | 200 + teams of the employee |
| POST | `/api/teams` | `{"name":"Oficina"}` | 201 + team |
| GET | `/api/teams` | | 200 + list of teams sorted by name |
| GET | `/api/teams/{id}` | | 200 + team |
| PUT | `/api/teams/{id}/members/{employeeId}` | | 200 + team |
| DELETE | `/api/teams/{id}/members/{employeeId}` | | 200 + team |
| GET | `/health` | | 200 `{"status":"UP"}` |

```json
{
  "id": "00000000-0000-0000-0001-000000000001",
  "code": "EMP-001",
  "fullName": "Persona Oficina 1",
  "active": true,
  "createdAt": "2026-01-01T00:00:00Z"
}
```

```json
{
  "id": "00000000-0000-0000-0002-000000000001",
  "name": "Oficina",
  "members": ["00000000-0000-0000-0001-000000000001", "00000000-0000-0000-0001-000000000002"],
  "createdAt": "2026-01-01T00:00:00Z"
}
```

### Errors

Every error returns `{"status": <code>, "message": "<reason>"}`, translated in one place (`ErrorHandler`) from standard Java exceptions:

| Code | When | Exception |
|---|---|---|
| 400 | Missing field, empty or malformed JSON, invalid code or name, malformed id | `NullPointerException`, `JsonParseException`, `IllegalArgumentException` |
| 404 | Employee or team does not exist, or the employee is not a member of the team | `NoSuchElementException` |
| 409 | Code or team name already taken, employee already inactive, inactive employee joining a team | `IllegalStateException` |
| 500 | Unexpected error | any other |

## Persistence

PostgreSQL through plain JDBC (`employee-db`, its own database). The schema is created by `src/main/resources/db/V1__create_employees.sql` on start-up. `V2__demo_data.sql` loads **fictitious** test data (no real personal data) with fixed ids, used by the other services to seed their own examples:

| Code | Name | Team |
|---|---|---|
| EMP-001, EMP-002 | Persona Oficina 1, 2 | Oficina (office hours) |
| EMP-003, EMP-004 | Persona Restaurante 1, 2 | Restaurante (split shift) |
| EMP-005 | Persona Enfermería 1 | Hospital (rotating shifts) |
| EMP-006 | Persona Guardias 1 | Hospital (on-call duty) |

Both scripts are idempotent, so they run on every start and the data survives a restart.

## Configuration

| Variable | Default | Meaning |
|---|---|---|
| `PORT` | `8080` | HTTP port |
| `DB_URL` | none | JDBC URL, e.g. `jdbc:postgresql://employee-db:5432/employees`. If it is missing, the service runs with the in-memory repositories (nothing persists) |
| `DB_USER`, `DB_PASSWORD` | empty | Database credentials |

## Build and run

JDK 27 and Maven 3.9 or newer.

```bash
mvn clean test          # 33 tests, JaCoCo report in target/site/jacoco
mvn package -DskipTests
java -jar target/employee-service.jar
```

With Docker, from the root of the repository: `docker compose up --build`.
