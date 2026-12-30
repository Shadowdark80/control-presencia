package software.ulpgc.attendance.authentication.infrastructure.adapters.http;

import software.ulpgc.attendance.authentication.architecture.ports.in.AccountService;
import software.ulpgc.attendance.authentication.architecture.ports.in.AuditService;
import software.ulpgc.attendance.authentication.architecture.ports.in.IdentityService;
import software.ulpgc.attendance.authentication.architecture.ports.in.LoginService;
import software.ulpgc.attendance.authentication.architecture.ports.in.PasswordService;

public record Services(LoginService login, IdentityService identities, AccountService accounts,
                       PasswordService passwords, AuditService audit) {
}
