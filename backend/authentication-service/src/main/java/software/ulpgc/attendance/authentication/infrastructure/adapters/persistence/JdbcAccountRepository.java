package software.ulpgc.attendance.authentication.infrastructure.adapters.persistence;

import software.ulpgc.attendance.authentication.architecture.model.Account;
import software.ulpgc.attendance.authentication.architecture.model.Username;
import software.ulpgc.attendance.authentication.architecture.ports.out.AccountRepositoryPort;

import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class JdbcAccountRepository implements AccountRepositoryPort {
    private static final String UPDATE = "UPDATE accounts SET role = ?, password_hash = ? WHERE employee_id = ?";
    private static final String INSERT = "INSERT INTO accounts (employee_id, username, role, password_hash, created_at) VALUES (?, ?, ?, ?, ?)";
    private static final String SELECT = "SELECT employee_id, username, role, password_hash, created_at FROM accounts ";

    private final Database database;

    public JdbcAccountRepository(Database database) {
        this.database = database;
    }

    @Override
    public void save(Account account) {
        database.inTransaction(connection -> update(account).update(connection) > 0 || insert(account).update(connection) > 0);
    }

    @Override
    public Optional<Account> findByUsername(Username username) {
        return find(Sql.of(SELECT + "WHERE username = ?").with(username.value())).stream().findFirst();
    }

    @Override
    public Optional<Account> findByEmployee(UUID employeeId) {
        return find(Sql.of(SELECT + "WHERE employee_id = ?").with(employeeId)).stream().findFirst();
    }

    @Override
    public List<Account> findAll() {
        return find(Sql.of(SELECT + "ORDER BY username"));
    }

    private List<Account> find(Sql sql) {
        return database.inTransaction(connection -> sql.query(connection, AccountRow::read));
    }

    private static Sql update(Account account) {
        return Sql.of(UPDATE).with(account.role().name()).with(account.passwordHash()).with(account.employeeId());
    }

    private static Sql insert(Account account) {
        return Sql.of(INSERT).with(account.employeeId()).with(account.username().value()).with(account.role().name())
                .with(account.passwordHash()).with(account.createdAt().atOffset(ZoneOffset.UTC));
    }
}
