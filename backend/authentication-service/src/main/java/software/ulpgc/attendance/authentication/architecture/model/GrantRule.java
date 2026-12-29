package software.ulpgc.attendance.authentication.architecture.model;

import java.util.Set;

public record GrantRule(GrantPolicy policy, Role granter) {

    public GrantPolicy canGrant(Role... granted) {
        return policy.with(granter, Set.of(granted));
    }
}
