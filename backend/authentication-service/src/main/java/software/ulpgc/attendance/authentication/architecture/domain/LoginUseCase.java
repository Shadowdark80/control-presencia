package software.ulpgc.attendance.authentication.architecture.domain;

import software.ulpgc.attendance.authentication.architecture.model.Account;
import software.ulpgc.attendance.authentication.architecture.model.AuthenticationEventType;
import software.ulpgc.attendance.authentication.architecture.model.Password;
import software.ulpgc.attendance.authentication.architecture.model.Session;
import software.ulpgc.attendance.authentication.architecture.model.Username;
import software.ulpgc.attendance.authentication.architecture.ports.in.LoginService;
import software.ulpgc.attendance.authentication.architecture.ports.out.TokenIssuer;

public class LoginUseCase implements LoginService {
    private final Credentials credentials;
    private final ActiveEmployees employees;
    private final TokenIssuer tokens;
    private final AuthenticationObservable events;

    public LoginUseCase(Credentials credentials, ActiveEmployees employees, TokenIssuer tokens, AuthenticationObservable events) {
        this.credentials = credentials;
        this.employees = employees;
        this.tokens = tokens;
        this.events = events;
    }

    @Override
    public Session login(Username username, Password password) {
        Account account = credentials.check(username, password).orElseThrow(() -> rejected(username));
        employees.requireActive(account.employeeId());
        events.notifyListeners(AuthenticationEventType.LOGIN_SUCCEEDED, username);
        return tokens.issue(account.identity());
    }

    private SecurityException rejected(Username username) {
        events.notifyListeners(AuthenticationEventType.LOGIN_FAILED, username);
        return new SecurityException("Invalid username or password.");
    }
}
