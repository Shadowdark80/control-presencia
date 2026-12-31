package software.ulpgc.attendance.authentication;

import software.ulpgc.attendance.authentication.architecture.domain.AccountRegistration;
import software.ulpgc.attendance.authentication.architecture.domain.AccountUseCase;
import software.ulpgc.attendance.authentication.architecture.domain.ActiveEmployees;
import software.ulpgc.attendance.authentication.architecture.domain.AuditUseCase;
import software.ulpgc.attendance.authentication.architecture.domain.AuthenticationObservable;
import software.ulpgc.attendance.authentication.architecture.domain.CompanyPolicy;
import software.ulpgc.attendance.authentication.architecture.domain.Credentials;
import software.ulpgc.attendance.authentication.architecture.domain.FirstOwner;
import software.ulpgc.attendance.authentication.architecture.domain.IdentityUseCase;
import software.ulpgc.attendance.authentication.architecture.domain.LimitedLogin;
import software.ulpgc.attendance.authentication.architecture.domain.LoginUseCase;
import software.ulpgc.attendance.authentication.architecture.domain.PasswordUseCase;
import software.ulpgc.attendance.authentication.architecture.model.NewAccount;
import software.ulpgc.attendance.authentication.architecture.ports.out.AccountRepositoryPort;
import software.ulpgc.attendance.authentication.architecture.ports.out.EmployeeDirectoryPort;
import software.ulpgc.attendance.authentication.architecture.ports.out.EventRepositoryPort;
import software.ulpgc.attendance.authentication.architecture.ports.out.PasswordHasher;
import software.ulpgc.attendance.authentication.architecture.ports.out.TokenIssuer;
import software.ulpgc.attendance.authentication.infrastructure.adapters.audit.LoggingAuditListener;
import software.ulpgc.attendance.authentication.infrastructure.adapters.audit.StoringAuditListener;
import software.ulpgc.attendance.authentication.infrastructure.adapters.http.Services;

import java.time.Clock;
import java.util.function.Supplier;

class Application {
    private final Clock clock;
    private final AccountRepositoryPort accounts;
    private final EventRepositoryPort eventLog;
    private final AuthenticationObservable events;
    private final Credentials credentials;
    private final ActiveEmployees employees;
    private final AccountRegistration registration;

    Application(AccountRepositoryPort accounts, EventRepositoryPort eventLog, EmployeeDirectoryPort directory, PasswordHasher hasher, Clock clock) {
        this.clock = clock;
        this.accounts = accounts;
        this.eventLog = eventLog;
        this.events = new AuthenticationObservable(clock).subscribe(new StoringAuditListener(eventLog)).subscribe(new LoggingAuditListener());
        this.credentials = new Credentials(accounts, hasher);
        this.employees = new ActiveEmployees(directory);
        this.registration = new AccountRegistration(accounts, employees, credentials, events, clock);
    }

    Application withFirstOwner(Supplier<NewAccount> owner) {
        new FirstOwner(accounts, registration).registerIfMissing(owner);
        return this;
    }

    Services services(TokenIssuer tokens) {
        return new Services(new LimitedLogin(new LoginUseCase(credentials, employees, tokens, events), clock),
                new IdentityUseCase(tokens, accounts),
                new AccountUseCase(accounts, registration, CompanyPolicy.grants(), events),
                new PasswordUseCase(accounts, credentials, events), new AuditUseCase(eventLog));
    }
}
