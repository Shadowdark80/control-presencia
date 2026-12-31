package software.ulpgc.attendance.authentication.infrastructure.adapters.persistence;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.authentication.architecture.model.Account;
import software.ulpgc.attendance.authentication.architecture.model.AuthenticationEvent;
import software.ulpgc.attendance.authentication.architecture.model.AuthenticationEventType;
import software.ulpgc.attendance.authentication.architecture.model.Role;
import software.ulpgc.attendance.authentication.architecture.model.Username;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class JdbcRepositoriesTest {
    private final Database database = SchemaMigration.apply(new Database("jdbc:h2:mem:" + UUID.randomUUID() + ";MODE=PostgreSQL;DB_CLOSE_DELAY=-1", "sa", ""));
    private final JdbcAccountRepository accounts = new JdbcAccountRepository(database);
    private final JdbcEventRepository events = new JdbcEventRepository(database);
    private final Account ana = Account.builder().employeeId(new UUID(1, 2)).username(new Username("ana"))
            .passwordHash("hash").createdAt(Instant.parse("2026-01-12T08:00:00Z")).build();

    @Test
    void savesFindsAndUpdatesAnAccount() {
        accounts.save(ana);
        assertEquals(Optional.of(ana), accounts.findByUsername(new Username("ana")));
        accounts.save(ana.toBuilder().role(Role.MANAGER).build());
        assertEquals(Role.MANAGER, accounts.findByEmployee(ana.employeeId()).orElseThrow().role());
        assertEquals(1, accounts.findAll().size());
    }

    @Test
    void theDatabaseRejectsARepeatedUsername() {
        accounts.save(ana);
        assertThrows(RuntimeException.class, () -> accounts.save(ana.toBuilder().employeeId(new UUID(1, 3)).build()));
    }

    @Test
    void returnsTheNewestEventsFirst() {
        events.save(new AuthenticationEvent(AuthenticationEventType.LOGIN_FAILED, ana.username(), ana.createdAt()));
        events.save(new AuthenticationEvent(AuthenticationEventType.LOGIN_SUCCEEDED, ana.username(), ana.createdAt()));
        assertEquals(AuthenticationEventType.LOGIN_SUCCEEDED, events.findLatest(1).getFirst().type());
    }

    @Test
    void applyingTheSchemaTwiceKeepsTheData() {
        accounts.save(ana);
        SchemaMigration.apply(database);
        assertEquals(List.of(ana), accounts.findAll());
    }
}
