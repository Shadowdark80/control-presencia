# schedule-service

Microservice with the **schedules** of `control-presencia`: it defines the kinds of schedule that the project asks for (office hours, split shifts, rotating shifts and on-call duty), the holiday calendars, and the assignment of a schedule to an employee or a team for a period. From all of that it answers the question that the other services need: **what is this employee expected to work on each day?**

It has a single responsibility (SRP): it knows **when** people should work. Who the employees and teams are belongs to `employee-service`, which this service asks through its HTTP API, never through its database.

## Hexagonal architecture

```
software.ulpgc.attendance.schedule
├── Main                              composition: picks adapters from the environment and starts
├── architecture                      standard Java only, does not know infrastructure
│   ├── model                         Schedule (sealed) and OfficeSchedule, SplitSchedule, RotatingSchedule,
│   │                                 OnCallSchedule; TimeSlot, Shift, RotationDay, ScheduleRules, ScheduleType;
│   │                                 WorkCalendar, Holiday; Assignment, AssigneeType;
│   │                                 ExpectedWorkday, WorkdayStatus, EmployeeStatus
│   ├── domain                        ScheduleUseCase, CalendarUseCase, AssignmentUseCase, WorkdayUseCase
│   ├── ports
│   │   ├── in                        ScheduleService, CalendarService, AssignmentService, WorkdayService
│   │   └── out                       ScheduleRepositoryPort, CalendarRepositoryPort, AssignmentRepositoryPort,
│   │                                 EmployeeDirectoryPort
│   └── dtos                          ScheduleDto, TimeSlotDto, RotationDayDto, CreateCalendarRequest, HolidayDto,
│                                     CalendarResponse, CreateAssignmentRequest, EndAssignmentRequest,
│                                     AssignmentResponse, ShiftDto, ExpectedWorkdayResponse, ErrorResponse
└── infrastructure/adapters
    ├── http                          ScheduleHttpServer, ScheduleController, CalendarController,
    │                                 AssignmentController, WorkdayController, ErrorHandler (Javalin + Gson)
    ├── persistence                   Jdbc*Repository (PostgreSQL), InMemory*Repository, Database, SchemaMigration
    └── employees                     HttpEmployeeDirectory (client of employee-service)
```

- Dependencies go from `infrastructure` to `architecture`, never the other way round.
- **Open/closed and polymorphism**: `Schedule` is a sealed interface and each kind of schedule is its own record with its own `shiftsOn(date)`. Adding a new kind of schedule does not touch the others, and no use case switches over the type.
- **Dependency inversion**: `AssignmentUseCase` and `WorkdayUseCase` only know the `EmployeeDirectoryPort`. In production it is `HttpEmployeeDirectory`; in the tests it is an in-memory fake, so the use cases are tested without a network.
- The common rules of every schedule (name, tolerance, work days) live in `ScheduleRules` (DRY).

## Model

| Kind | Class | Definition | Example |
|---|---|---|---|
| Office hours | `OfficeSchedule` | One slot on each work day | 08:00-15:00, Monday to Friday |
| Split shift | `SplitSchedule` | Two slots on each work day with a break; the second starts after the first ends | 12:00-16:00 and 19:30-23:30, Tuesday to Sunday |
| Rotating shifts | `RotatingSchedule` | A cycle of days (shift or day off) that repeats from `cycleStart` | Morning, Morning, Afternoon, Afternoon, Night, Night, Off, Off |
| On-call duty | `OnCallSchedule` | A duty of up to 48 h that starts at `startTime` every `everyDays` days from `firstDuty` | 24 h from 08:00 every 4 days |

- A `TimeSlot` whose end is not after its start **crosses midnight** (23:00-07:00 lasts 8 h and ends the next day). The `Shift` it produces has full date-times, so a night shift belongs to the day it starts.
- Every schedule has a **tolerance** from 0 to 120 minutes: the margin that `attendance-service` will use before an entry counts as late or an exit as early. Names are unique ignoring case.
- `WorkCalendar(id, name, holidays)`: at most one holiday per date.
- `Assignment(id, assigneeType, assigneeId, scheduleId, validFrom, validTo, calendarId)`: `assigneeType` is `EMPLOYEE` or `TEAM`; `validTo` (no end) and `calendarId` (no holidays) are optional. Assignments of the same employee or team **cannot overlap**, and an assignment can be ended earlier but never extended.

### Expected workday

`WorkdayUseCase` computes, for each date, the `ExpectedWorkday` of an employee:

1. An assignment made to the employee **wins** over the assignment of one of their teams. If the employee is in several teams with a schedule on the same day, the answer is 409: the conflict must be solved with a direct assignment.
2. If the assignment's calendar has a holiday that day, the status is `HOLIDAY`.
3. Otherwise the schedule gives the shifts: `WORKING` with its shifts, or `DAY_OFF`.
4. A day without any assignment is `NO_SCHEDULE`. A query where every day is `NO_SCHEDULE` answers 404.

A query covers at most 366 days.

## HTTP contract

All routes accept and return JSON. Dates use ISO format (`2026-01-31`) and times `HH:mm`. nginx forwards `/api/schedules`, `/api/calendars`, `/api/assignments` and `/api/expected-workdays` to this service without rewriting the path.

| Method | Route | Body | Response |
|---|---|---|---|
| POST | `/api/schedules` | a schedule (see below) | 201 + schedule |
| GET | `/api/schedules` | | 200 + list sorted by name |
| GET | `/api/schedules/{id}` | | 200 + schedule |
| POST | `/api/calendars` | `{"name":"Canarias 2026"}` | 201 + calendar |
| GET | `/api/calendars` | | 200 + list sorted by name |
| GET | `/api/calendars/{id}` | | 200 + calendar |
| PUT | `/api/calendars/{id}/holidays/{date}` | `{"description":"Día de Canarias"}` | 200 + calendar |
| DELETE | `/api/calendars/{id}/holidays/{date}` | | 200 + calendar |
| POST | `/api/assignments` | `{"assigneeType":"TEAM","assigneeId":"…","scheduleId":"…","validFrom":"2026-01-01","validTo":null,"calendarId":"…"}` | 201 + assignment |
| GET | `/api/assignments` | | 200 + list sorted by start date |
| GET | `/api/assignments?assigneeId={id}` | | 200 + assignments of an employee or team |
| GET | `/api/assignments/{id}` | | 200 + assignment |
| POST | `/api/assignments/{id}/end` | `{"lastDay":"2026-06-30"}` | 200 + assignment |
| GET | `/api/expected-workdays?employeeId={id}&from={date}&to={date}` | | 200 + one expected workday per date (`to` is optional) |
| GET | `/health` | | 200 `{"status":"UP"}` |

Schedules share one JSON shape; only the fields of their `type` are filled:

```json
{"type":"OFFICE","name":"Oficina 08:00-15:00","toleranceMinutes":5,
 "workDays":["MONDAY","TUESDAY","WEDNESDAY","THURSDAY","FRIDAY"],"slots":[{"start":"08:00","end":"15:00"}]}

{"type":"SPLIT","name":"Restaurante partido","toleranceMinutes":5,"workDays":["TUESDAY","SUNDAY"],
 "slots":[{"start":"12:00","end":"16:00"},{"start":"19:30","end":"23:30"}]}

{"type":"ROTATING","name":"Enfermería rotativo","toleranceMinutes":10,"cycleStart":"2026-01-05",
 "cycle":[{"label":"Mañana","start":"07:00","end":"15:00"},{"label":"Noche","start":"23:00","end":"07:00"},{"label":"Libre"}]}

{"type":"ON_CALL","name":"Guardias 24 h","toleranceMinutes":15,"firstDuty":"2026-01-01",
 "startTime":"08:00","durationMinutes":1440,"everyDays":4}
```

A rotation day without `start` and `end` is a day off.

```json
{
  "employeeId": "00000000-0000-0000-0001-000000000005",
  "date": "2026-01-09",
  "status": "WORKING",
  "scheduleId": "00000000-0000-0000-0003-000000000003",
  "scheduleName": "Enfermería rotativo",
  "scheduleType": "ROTATING",
  "toleranceMinutes": 10,
  "expectedMinutes": 480,
  "shifts": [{"label": "Noche", "start": "2026-01-09T23:00", "end": "2026-01-10T07:00", "durationMinutes": 480}]
}
```

### Errors

Every error returns `{"status": <code>, "message": "<reason>"}`, translated in one place (`ErrorHandler`) from standard Java exceptions:

| Code | When | Exception |
|---|---|---|
| 400 | Missing field, malformed JSON, date or time, unknown type or day, invalid slot, tolerance or range | `NullPointerException`, `JsonParseException`, `DateTimeParseException`, `IllegalArgumentException` |
| 404 | Schedule, calendar, assignment, employee, team or holiday does not exist; no schedule in the range | `NoSuchElementException` |
| 409 | Name taken, holiday date taken, overlapping assignment, inactive employee, extending an assignment, employee in several teams with a schedule | `IllegalStateException` |
| 503 | employee-service cannot be reached | `UncheckedIOException` |
| 500 | Unexpected error | any other |

## Persistence

PostgreSQL through plain JDBC (`schedule-db`, its own database). `src/main/resources/db/V1__create_schedules.sql` creates the tables `schedules`, `calendars`, `holidays` and `assignments`. Each kind of schedule has different fields, so its definition is stored as the same JSON that the API uses, next to its own `name` and `type` columns.

`V2__demo_data.sql` loads **fictitious** data linked to the demo employees and teams of `employee-service`:

| Assigned to | Schedule | Calendar |
|---|---|---|
| Team Oficina (EMP-001, EMP-002) | Oficina 08:00-15:00, Monday to Friday | Canarias 2026 |
| Team Restaurante (EMP-003, EMP-004) | Restaurante partido, 12:00-16:00 and 19:30-23:30, Tuesday to Sunday | Canarias 2026 |
| EMP-005 | Enfermería rotativo: M, M, T, T, N (23:00-07:00), N, off, off from 2026-01-05 | none |
| EMP-006 | Guardias 24 h from 08:00 every 4 days from 2026-01-01 | none |

Both scripts are idempotent, so they run on every start and the data survives a restart.

## Configuration

| Variable | Default | Meaning |
|---|---|---|
| `PORT` | `8080` | HTTP port |
| `DB_URL` | none | JDBC URL, e.g. `jdbc:postgresql://schedule-db:5432/schedules`. If it is missing, the service runs with the in-memory repositories (nothing persists) |
| `DB_USER`, `DB_PASSWORD` | empty | Database credentials |
| `EMPLOYEE_SERVICE_URL` | `http://employee-service:8080` | Base URL of employee-service |

## Build and run

JDK 27 and Maven 3.9 or newer.

```bash
mvn clean test          # 31 tests, JaCoCo report in target/site/jacoco
mvn package -DskipTests
java -jar target/schedule-service.jar
```

With Docker, from the root of the repository: `docker compose up --build`.
