package software.ulpgc.attendance.authentication.architecture.domain;

import software.ulpgc.attendance.authentication.architecture.model.Account;
import software.ulpgc.attendance.authentication.architecture.model.Identity;
import software.ulpgc.attendance.authentication.architecture.ports.in.IdentityService;
import software.ulpgc.attendance.authentication.architecture.ports.out.AccountRepositoryPort;
import software.ulpgc.attendance.authentication.architecture.ports.out.TokenIssuer;

public class IdentityUseCase implements IdentityService {
    private final TokenIssuer tokens;
    private final AccountRepositoryPort accounts;

    public IdentityUseCase(TokenIssuer tokens, AccountRepositoryPort accounts) {
        this.tokens = tokens;
        this.accounts = accounts;
    }

    @Override
    public Identity identify(String token) {
        return tokens.verify(token)
                .flatMap(identity -> accounts.findByEmployee(identity.employeeId()))
                .map(Account::identity)
                .orElseThrow(() -> new SecurityException("Invalid or expired token."));
    }
}
