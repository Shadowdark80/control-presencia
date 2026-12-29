package software.ulpgc.attendance.authentication.architecture.domain;

import software.ulpgc.attendance.authentication.architecture.model.Account;
import software.ulpgc.attendance.authentication.architecture.model.AuthenticationEventType;
import software.ulpgc.attendance.authentication.architecture.model.Identity;
import software.ulpgc.attendance.authentication.architecture.model.Password;
import software.ulpgc.attendance.authentication.architecture.ports.in.PasswordService;
import software.ulpgc.attendance.authentication.architecture.ports.out.AccountRepositoryPort;

public class PasswordUseCase implements PasswordService {
    private final AccountRepositoryPort accounts;
    private final Credentials credentials;
    private final AuthenticationObservable events;

    public PasswordUseCase(AccountRepositoryPort accounts, Credentials credentials, AuthenticationObservable events) {
        this.accounts = accounts;
        this.credentials = credentials;
        this.events = events;
    }

    @Override
    public void changePassword(Identity author, Password current, Password next) {
        Account account = credentials.check(author.username(), current)
                .orElseThrow(() -> new IllegalCallerException("The current password is not correct."));
        accounts.save(account.toBuilder().passwordHash(credentials.protect(next)).build());
        events.notifyListeners(AuthenticationEventType.PASSWORD_CHANGED, account.username());
    }
}
