package software.ulpgc.attendance.employee.architecture.model;

import java.time.Instant;
import java.util.HashSet;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

public record Team(UUID id, String name, Set<UUID> members, Instant createdAt) {
    private static final int MAX_NAME_LENGTH = 60;

    public Team {
        Objects.requireNonNull(id, "Team id is required.");
        Objects.requireNonNull(name, "name is required.");
        Objects.requireNonNull(createdAt, "Creation date is required.");
        name = requireValidName(name);
        members = Set.copyOf(Objects.requireNonNull(members, "Team members are required."));
    }

    public static Team createNewTeam(UUID id, String name, Instant createdAt) {
        return new Team(id, name, Set.of(), createdAt);
    }

    public static String normalize(String name) {
        return name.strip().toLowerCase(Locale.ROOT);
    }

    public String normalizedName() {
        return normalize(name);
    }

    public boolean teamHasMember(UUID employeeId) {
        return members.contains(employeeId);
    }

    public Team withMember(UUID employeeId) {
        Set<UUID> updated = new HashSet<>(members);
        updated.add(Objects.requireNonNull(employeeId, "Employee id is required."));
        return new Team(id, name, updated, createdAt);
    }

    public Team withoutMember(UUID employeeId) {
        if (!teamHasMember(employeeId))
            throw new NoSuchElementException("Employee " + employeeId + " is not a member of team " + name + ".");
        Set<UUID> updated = new HashSet<>(members);
        updated.remove(employeeId);
        return new Team(id, name, updated, createdAt);
    }

    private static String requireValidName(String name) {
        String trimmed = name.strip();
        if (trimmed.isEmpty() || trimmed.length() > MAX_NAME_LENGTH)
            throw new IllegalArgumentException("Team name must have between 1 and " + MAX_NAME_LENGTH + " characters.");
        return trimmed;
    }
}
