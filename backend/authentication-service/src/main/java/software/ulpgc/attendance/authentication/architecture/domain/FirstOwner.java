package software.ulpgc.attendance.authentication.architecture.domain;

import software.ulpgc.attendance.authentication.architecture.model.NewAccount;
import software.ulpgc.attendance.authentication.architecture.ports.out.AccountRepositoryPort;

import java.util.function.Supplier;

public class FirstOwner {
    private final AccountRepositoryPort accounts;
    private final AccountRegistration registration;

    public FirstOwner(AccountRepositoryPort accounts, AccountRegistration registration) {
        this.accounts = accounts;
        this.registration = registration;
    }

    public void registerIfMissing(Supplier<NewAccount> owner) {
        if (accounts.findAll().isEmpty()) registration.register(owner.get());
    }
}
