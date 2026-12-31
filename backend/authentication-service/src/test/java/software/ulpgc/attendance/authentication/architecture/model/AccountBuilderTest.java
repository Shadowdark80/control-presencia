package software.ulpgc.attendance.authentication.architecture.model;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class AccountBuilderTest {
    private final Account account = Account.builder().employeeId(new UUID(1, 1)).username(new Username(" Ana "))
            .passwordHash("hash").createdAt(Instant.EPOCH).build();

    @Test
    void buildsAnEmployeeAccountByDefault() {
        assertEquals(Role.EMPLOYEE, account.role());
        assertEquals("ana", account.username().value());
    }

    @Test
    void copiesTheAccountChangingOnlyOnePart() {
        Account manager = account.toBuilder().role(Role.MANAGER).build();
        assertEquals(Role.MANAGER, manager.role());
        assertEquals(account, manager.toBuilder().role(Role.EMPLOYEE).build());
    }

    @Test
    void rejectsAnIncompleteAccount() {
        assertThrows(NullPointerException.class, () -> Account.builder().build());
    }

    @Test
    void neverPrintsSecrets() {
        assertFalse(account.toString().contains("passwordHash=hash"));
        assertEquals("Password[****]", new Password("a-fake-password").toString());
    }
}
