package software.ulpgc.attendance.authentication.architecture.model;

import java.util.EnumMap;
import java.util.Map;
import java.util.Set;

public final class GrantPolicy {
    private final Map<Role, Set<Role>> grants;

    private GrantPolicy(Map<Role, Set<Role>> grants) {
        this.grants = Map.copyOf(grants);
    }

    public static GrantRule where(Role granter) {
        return new GrantRule(new GrantPolicy(Map.of()), granter);
    }

    public GrantRule and(Role granter) {
        return new GrantRule(this, granter);
    }

    GrantPolicy with(Role granter, Set<Role> granted) {
        Map<Role, Set<Role>> updated = new EnumMap<>(Role.class);
        updated.putAll(grants);
        updated.put(granter, granted);
        return new GrantPolicy(updated);
    }

    public boolean allows(Role granter, Role granted) {
        return grants.getOrDefault(granter, Set.of()).contains(granted);
    }

    public void requireAllows(Role granter, Role granted) {
        if (!allows(granter, granted))
            throw new IllegalCallerException("The role " + granter + " cannot manage accounts with the role " + granted + ".");
    }
}
