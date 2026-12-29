package software.ulpgc.attendance.authentication.architecture.domain;

import software.ulpgc.attendance.authentication.architecture.model.Account;
import software.ulpgc.attendance.authentication.architecture.model.AuthenticationEventType;
import software.ulpgc.attendance.authentication.architecture.model.GrantPolicy;
import software.ulpgc.attendance.authentication.architecture.model.Identity;
import software.ulpgc.attendance.authentication.architecture.model.NewAccount;
import software.ulpgc.attendance.authentication.architecture.model.Role;
import software.ulpgc.attendance.authentication.architecture.ports.in.AccountService;
import software.ulpgc.attendance.authentication.architecture.ports.out.AccountRepositoryPort;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

public class AccountUseCase implements AccountService {
    private final AccountRepositoryPort accounts;
    private final AccountRegistration registration;
    private final GrantPolicy policy;
    private final AuthenticationObservable events;

    public AccountUseCase(AccountRepositoryPort accounts, AccountRegistration registration, GrantPolicy policy, AuthenticationObservable events) {
        this.accounts = accounts;
        this.registration = registration;
        this.policy = policy;
        this.events = events;
    }

    @Override
    public Account create(Identity author, NewAccount request) {
        policy.requireAllows(author.role(), request.role());
        return registration.register(request);
    }

    @Override
    public List<Account> list(Identity author) {
        return accounts.findAll().stream().filter(account -> policy.allows(author.role(), account.role())).toList();
    }

    @Override
    public Account changeRole(Identity author, UUID employeeId, Role role) {
        if (author.belongsTo(employeeId)) throw new IllegalStateException("Nobody can change their own role.");
        Account account = accounts.findByEmployee(employeeId)
                .orElseThrow(() -> new NoSuchElementException("Employee " + employeeId + " has no account."));
        policy.requireAllows(author.role(), account.role());
        policy.requireAllows(author.role(), role);
        return replace(account.toBuilder().role(role).build());
    }

    private Account replace(Account account) {
        accounts.save(account);
        events.notifyListeners(AuthenticationEventType.ROLE_CHANGED, account.username());
        return account;
    }
}
