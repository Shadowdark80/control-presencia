package software.ulpgc.attendance.authentication.architecture.ports.out;

import software.ulpgc.attendance.authentication.architecture.model.Account;
import software.ulpgc.attendance.authentication.architecture.model.Username;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AccountRepositoryPort {
    void save(Account account);

    Optional<Account> findByUsername(Username username);

    Optional<Account> findByEmployee(UUID employeeId);

    List<Account> findAll();
}
