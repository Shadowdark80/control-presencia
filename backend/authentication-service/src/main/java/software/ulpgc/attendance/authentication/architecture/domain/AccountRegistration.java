package software.ulpgc.attendance.authentication.architecture.domain;

import software.ulpgc.attendance.authentication.architecture.model.Account;
import software.ulpgc.attendance.authentication.architecture.model.AuthenticationEventType;
import software.ulpgc.attendance.authentication.architecture.model.NewAccount;
import software.ulpgc.attendance.authentication.architecture.ports.out.AccountRepositoryPort;

import java.time.Clock;

public class AccountRegistration {
    private final AccountRepositoryPort accounts;
    private final ActiveEmployees employees;
    private final Credentials credentials;
    private final AuthenticationObservable events;
    private final Clock clock;

    public AccountRegistration(AccountRepositoryPort accounts, ActiveEmployees employees, Credentials credentials,
                               AuthenticationObservable events, Clock clock) {
        this.accounts = accounts;
        this.employees = employees;
        this.credentials = credentials;
        this.events = events;
        this.clock = clock;
    }

    public synchronized Account register(NewAccount request) {
        employees.requireActive(request.employeeId());
        requireFree(request);
        accounts.save(accountOf(request));
        events.notifyListeners(AuthenticationEventType.ACCOUNT_CREATED, request.username());
        return accounts.findByEmployee(request.employeeId()).orElseThrow();
    }

    private Account accountOf(NewAccount request) {
        return Account.builder().employeeId(request.employeeId()).username(request.username()).role(request.role())
                .passwordHash(credentials.protect(request.password())).createdAt(clock.instant()).build();
    }

    private void requireFree(NewAccount request) {
        if (accounts.findByEmployee(request.employeeId()).isPresent())
            throw new IllegalStateException("Employee " + request.employeeId() + " already has an account.");
        if (accounts.findByUsername(request.username()).isPresent())
            throw new IllegalStateException("Username '" + request.username() + "' is already taken.");
    }
}
