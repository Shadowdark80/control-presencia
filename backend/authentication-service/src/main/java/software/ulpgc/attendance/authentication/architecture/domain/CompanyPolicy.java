package software.ulpgc.attendance.authentication.architecture.domain;

import software.ulpgc.attendance.authentication.architecture.model.GrantPolicy;
import software.ulpgc.attendance.authentication.architecture.model.Role;

public final class CompanyPolicy {
    private CompanyPolicy() {
    }

    public static GrantPolicy grants() {
        return GrantPolicy
                .where(Role.OWNER).canGrant(Role.EMPLOYEE, Role.MANAGER, Role.OWNER)
                .and(Role.MANAGER).canGrant(Role.EMPLOYEE);
    }
}
