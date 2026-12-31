package software.ulpgc.attendance.authentication.architecture.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GrantPolicyTest {
    private final GrantPolicy policy = GrantPolicy.where(Role.OWNER).canGrant(Role.MANAGER, Role.OWNER)
            .and(Role.MANAGER).canGrant(Role.EMPLOYEE);

    @Test
    void allowsOnlyTheDeclaredGrants() {
        assertTrue(policy.allows(Role.OWNER, Role.OWNER));
        assertTrue(policy.allows(Role.MANAGER, Role.EMPLOYEE));
        assertFalse(policy.allows(Role.MANAGER, Role.MANAGER));
        assertFalse(policy.allows(Role.EMPLOYEE, Role.EMPLOYEE));
    }

    @Test
    void rejectsAForbiddenGrant() {
        assertThrows(IllegalCallerException.class, () -> policy.requireAllows(Role.EMPLOYEE, Role.OWNER));
    }
}
