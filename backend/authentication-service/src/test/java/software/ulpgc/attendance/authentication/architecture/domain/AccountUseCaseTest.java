package software.ulpgc.attendance.authentication.architecture.domain;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.authentication.FakeEmployeeDirectory;
import software.ulpgc.attendance.authentication.TestApplication;
import software.ulpgc.attendance.authentication.architecture.model.AuthenticationEventType;
import software.ulpgc.attendance.authentication.architecture.model.Identity;
import software.ulpgc.attendance.authentication.architecture.model.Password;
import software.ulpgc.attendance.authentication.architecture.model.Role;

import java.util.NoSuchElementException;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class AccountUseCaseTest {
    private final TestApplication app = new TestApplication();
    private final Identity manager = app.create(FakeEmployeeDirectory.ANA, "ana", Role.MANAGER);

    private void createAs(Identity author, UUID employeeId, String username, Role role) {
        app.services.accounts().create(author, TestApplication.newAccount(employeeId, username, role));
    }

    @Test
    void aManagerOnlyManagesEmployees() {
        createAs(manager, FakeEmployeeDirectory.LUIS, "luis", Role.EMPLOYEE);
        assertEquals(1, app.services.accounts().list(manager).size());
        assertEquals(3, app.services.accounts().list(app.owner()).size());
        assertThrows(IllegalCallerException.class, () -> app.services.accounts().changeRole(manager, FakeEmployeeDirectory.LUIS, Role.MANAGER));
        assertThrows(IllegalCallerException.class, () -> app.services.accounts().changeRole(manager, FakeEmployeeDirectory.BOSS, Role.EMPLOYEE));
    }

    @Test
    void rejectsRepeatedAccountsAndUnknownOrInactiveEmployees() {
        assertThrows(IllegalStateException.class, () -> createAs(app.owner(), FakeEmployeeDirectory.ANA, "other", Role.EMPLOYEE));
        assertThrows(IllegalStateException.class, () -> createAs(app.owner(), FakeEmployeeDirectory.LUIS, "ANA", Role.EMPLOYEE));
        assertThrows(IllegalStateException.class, () -> createAs(app.owner(), FakeEmployeeDirectory.FORMER, "former", Role.EMPLOYEE));
        assertThrows(NoSuchElementException.class, () -> createAs(app.owner(), new UUID(9, 9), "ghost", Role.EMPLOYEE));
    }

    @Test
    void aRoleChangeAppliesToTokensAlreadyIssued() {
        String token = app.login("ana").token();
        app.services.accounts().changeRole(app.owner(), FakeEmployeeDirectory.ANA, Role.EMPLOYEE);
        assertEquals(Role.EMPLOYEE, app.services.identities().identify(token).role());
    }

    @Test
    void nobodyChangesTheirOwnRole() {
        assertThrows(IllegalStateException.class, () -> app.services.accounts().changeRole(app.owner(), FakeEmployeeDirectory.BOSS, Role.EMPLOYEE));
    }

    @Test
    void changesThePasswordOnlyWithTheCurrentOne() {
        Password next = Password.createNewPassword("another-fake-one");
        assertThrows(IllegalCallerException.class, () -> app.services.passwords().changePassword(manager, next, next));
        app.services.passwords().changePassword(manager, TestApplication.PASSWORD, next);
        assertThrows(SecurityException.class, () -> app.login("ana"));
        assertNotNull(app.services.login().login(manager.username(), next));
    }

    @Test
    void onlyTheOwnerReadsTheAuditTrail() {
        assertEquals(AuthenticationEventType.ACCOUNT_CREATED, app.services.audit().latestEvents(app.owner()).getFirst().type());
        assertThrows(IllegalCallerException.class, () -> app.services.audit().latestEvents(manager));
    }
}
