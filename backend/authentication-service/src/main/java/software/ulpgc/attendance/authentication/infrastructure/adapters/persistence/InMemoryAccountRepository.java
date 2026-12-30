package software.ulpgc.attendance.authentication.infrastructure.adapters.persistence;

import software.ulpgc.attendance.authentication.architecture.model.Account;
import software.ulpgc.attendance.authentication.architecture.model.Username;
import software.ulpgc.attendance.authentication.architecture.ports.out.AccountRepositoryPort;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryAccountRepository implements AccountRepositoryPort {
    private final Map<UUID, Account> accounts = new ConcurrentHashMap<>();

    @Override
    public void save(Account account) {
        accounts.put(account.employeeId(), account);
    }

    @Override
    public Optional<Account> findByUsername(Username username) {
        return accounts.values().stream().filter(account -> account.username().equals(username)).findFirst();
    }

    @Override
    public Optional<Account> findByEmployee(UUID employeeId) {
        return Optional.ofNullable(accounts.get(employeeId));
    }

    @Override
    public List<Account> findAll() {
        return accounts.values().stream().sorted(Comparator.comparing(account -> account.username().value())).toList();
    }
}
