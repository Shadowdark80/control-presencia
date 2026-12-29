package software.ulpgc.attendance.authentication.architecture.ports.in;

import software.ulpgc.attendance.authentication.architecture.model.Account;
import software.ulpgc.attendance.authentication.architecture.model.Identity;
import software.ulpgc.attendance.authentication.architecture.model.NewAccount;
import software.ulpgc.attendance.authentication.architecture.model.Role;

import java.util.List;
import java.util.UUID;

public interface AccountService {
    Account create(Identity author, NewAccount request);

    List<Account> list(Identity author);

    Account changeRole(Identity author, UUID employeeId, Role role);
}
