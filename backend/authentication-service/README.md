# authentication-service

Microservice with the **accounts and roles** of `control-presencia`: it logs employees in, issues a signed session token, answers who owns a token and what role they have, manages the accounts and keeps an audit trail.

It has a single responsibility (SRP): it knows **who you are and what role you have**. The data of the employees belongs to `employee-service`, which this service asks through its HTTP API, never through its database.

## Hexagonal architecture

```
software.ulpgc.attendance.authentication
├── Main, Application, Environment    composition: picks adapters from the environment and starts
├── architecture                      standard Java only, does not know infrastructure
│   ├── model                         Account, AccountBuilder, Identity, Username, Password, Role, Session,
│   │                                 GrantPolicy, GrantRule, FailedLogins, AuthenticationEvent
│   ├── domain                        LoginUseCase, LimitedLogin, IdentityUseCase, AccountUseCase, PasswordUseCase,
│   │                                 AuditUseCase, AuthenticationObservable, AccountRegistration, CompanyPolicy
│   ├── ports
│   │   ├── in                        LoginService, IdentityService, AccountService, PasswordService, AuditService
│   │   └── out                       AccountRepositoryPort, EventRepositoryPort, EmployeeDirectoryPort,
│   │                                 PasswordHasher, TokenIssuer, AuthenticationListener
│   └── dtos                          JSON request and response classes
└── infrastructure/adapters
    ├── http                          AuthenticationHttpServer, Routes, Command, Input, Output, ErrorHandler
    │   └── commands                  one class per HTTP operation
    ├── persistence                   JDBC (PostgreSQL) and in-memory repositories, Sql, Database, SchemaMigration
    ├── security                      Pbkdf2PasswordHasher, JwtTokenIssuer, HmacSigner
    ├── audit                         StoringAuditListener, LoggingAuditListener
    └── employees                     HttpEmployeeDirectory (client of employee-service)
```

## Design patterns

| Pattern | Where | Problem it solves |
|---|---|---|
| Builder | `Account.builder()`, `account.toBuilder()` | An account has five parts. Each one is named, the role has a default, and changing one part copies the rest without mutating the account |
| Fluent API | `GrantPolicy.where(OWNER).canGrant(…).and(MANAGER).canGrant(…)`, `Sql.of(…).with(…)`, `Routes.get(…).post(…)` | The rules, queries and routes read like sentences |
| Observer | `AuthenticationObservable` | The use cases announce what happened without knowing who reacts |
| Listener | `AuthenticationListener`: `StoringAuditListener`, `LoggingAuditListener` | A new reaction is a new class. A listener that fails does not break the login or the other listeners |
| Decorator | `LimitedLogin` wraps `LoginUseCase` | The lock after several failures is added without touching the login (SRP, OCP) |
| Command | `Command`, `CommandFactory` and `commands/*` | Each HTTP operation is one class and adding one does not change the others |
| Adapter | `JavalinInput`, `JavalinOutput`, repositories, `HttpEmployeeDirectory`, `Pbkdf2PasswordHasher`, `JwtTokenIssuer` | The libraries stay behind interfaces of this service (DIP) |
| Factory method | `Password.createNewPassword`, `FailedLogins.firstAt`, `Sql.of`, `*Response.from` | The creation has a name and its own rules |
| Dependency injection | constructors, wired only in `Application` and `Main` | The tests replace the clock, the repositories and the directory |

## Roles

| Role | Can manage accounts with the role | Reads the audit trail |
|---|---|---|
| `EMPLOYEE` | none | no |
| `MANAGER` | `EMPLOYEE` | no |
| `OWNER` | `EMPLOYEE`, `MANAGER`, `OWNER` | yes |

Nobody can change their own role, so there is always at least one owner. The rules live in one class, `CompanyPolicy`.

The first owner comes from the environment variables `OWNER_*` and is created only when there are no accounts. Every other account is created by an owner or a manager for an active employee of `employee-service`; there is no public registration.

## HTTP contract

All routes accept and return JSON. nginx forwards `/api/auth` to this service without rewriting the path. Every route except the login and `/health` needs the header `Authorization: Bearer <token>`.

| Method | Route | Body | Response |
|---|---|---|---|
| POST | `/api/auth/login` | `{"username":"…","password":"…"}` | 200 + session |
| GET | `/api/auth/me` | | 200 + identity of the token |
| PUT | `/api/auth/me/password` | `{"currentPassword":"…","newPassword":"…"}` | 200 + identity |
| POST | `/api/auth/accounts` | `{"employeeId":"…","username":"…","password":"…","role":"EMPLOYEE"}` | 201 + account |
| GET | `/api/auth/accounts` | | 200 + accounts that the author can manage |
| PUT | `/api/auth/accounts/{employeeId}/role` | `{"role":"MANAGER"}` | 200 + account |
| GET | `/api/auth/events` | | 200 + latest 100 events, newest first (owner only) |
| GET | `/health` | | 200 `{"status":"UP"}` |

```json
{
  "token": "…",
  "expiresAt": "2026-01-12T10:00:00Z",
  "account": { "employeeId": "00000000-0000-0000-0001-000000000001", "username": "owner", "role": "OWNER" }
}
```

Usernames have 3 to 20 characters (letters, digits, `.`, `_`, `-`) and ignore case. Passwords have 8 to 64 characters. No response ever includes a password or its hash.

### Errors

Every error returns `{"status": <code>, "message": "<reason>"}`, translated in one place (`ErrorHandler`) from standard Java exceptions:

| Code | When | Exception |
|---|---|---|
| 400 | Missing field, malformed JSON or id, unknown role, invalid username or password length | `NullPointerException`, `JsonParseException`, `IllegalArgumentException` |
| 401 | Wrong username or password (same message for both), missing, forged or expired token | `SecurityException` |
| 403 | The role is not enough, or the current password is not correct | `IllegalCallerException` |
| 404 | Employee or account does not exist | `NoSuchElementException` |
| 409 | Username taken, employee with an account already, inactive employee, own role change | `IllegalStateException` |
| 429 | Five failed logins: the username is locked for 15 minutes | `RejectedExecutionException` |
| 503 | employee-service cannot be reached | `UncheckedIOException` |
| 500 | Unexpected error (the details are not shown) | any other |

## Security

- Passwords are stored as PBKDF2-HMAC-SHA256 with 210 000 iterations and a random salt for each one, and compared in constant time.
- The token is a JWT signed with HMAC-SHA256. The service does not start if `TOKEN_SECRET` has fewer than 32 bytes.
- The role is read from the database on every request, so a role change applies at once to tokens already issued.

## Persistence

PostgreSQL through plain JDBC (`authentication-db`, its own database). `src/main/resources/db/V1__create_accounts.sql` creates `accounts` and `authentication_events`. The script is idempotent. There are no demo accounts, because their passwords would be public.

## Configuration

| Variable | Default | Meaning |
|---|---|---|
| `PORT` | `8080` | HTTP port |
| `DB_URL` | none | JDBC URL. If it is missing, the service runs with the in-memory repositories (nothing persists) |
| `DB_USER`, `DB_PASSWORD` | empty | Database credentials |
| `EMPLOYEE_SERVICE_URL` | `http://employee-service:8080` | Base URL of employee-service |
| `TOKEN_SECRET` | none, mandatory | Secret that signs the tokens, 32 bytes or more |
| `TOKEN_TTL_MINUTES` | `120` | Duration of a session |
| `OWNER_EMPLOYEE_ID`, `OWNER_USERNAME`, `OWNER_PASSWORD` | none, mandatory while there are no accounts | First account, with the role `OWNER` |

## Limits

- The other services do not ask for the token yet: this module provides the login, and protecting their routes is a later step.
- A session cannot be closed before it expires, and changing the password or deactivating the employee does not cancel the tokens already issued.
- The count of failed logins lives in memory: each replica has its own and a restart clears it.
- An unknown username is rejected faster than a wrong password, so the response time can reveal which usernames exist.

## Build and run

JDK 27 and Maven 3.9 or newer.

```bash
mvn clean test          # 43 tests, JaCoCo report in target/site/jacoco
mvn package -DskipTests
java -jar target/authentication-service.jar
```

With Docker, from the root of the repository: `docker compose up --build`.
