package software.ulpgc.attendance.authentication.architecture.domain;

import software.ulpgc.attendance.authentication.architecture.model.Account;
import software.ulpgc.attendance.authentication.architecture.model.Password;
import software.ulpgc.attendance.authentication.architecture.model.Username;
import software.ulpgc.attendance.authentication.architecture.ports.out.AccountRepositoryPort;
import software.ulpgc.attendance.authentication.architecture.ports.out.PasswordHasher;

import java.util.Optional;

public class Credentials {
    private final AccountRepositoryPort accounts;
    private final PasswordHasher hasher;

    public Credentials(AccountRepositoryPort accounts, PasswordHasher hasher) {
        this.accounts = accounts;
        this.hasher = hasher;
    }

    public Optional<Account> check(Username username, Password password) {
        return accounts.findByUsername(username).filter(account -> hasher.matches(password, account.passwordHash()));
    }

    public String protect(Password password) {
        return hasher.hash(password);
    }
}
