package software.ulpgc.attendance.authentication.architecture.model;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public record Account(Identity identity, String passwordHash, Instant createdAt) {

    public Account {
        Objects.requireNonNull(identity, "identity is required.");
        Objects.requireNonNull(passwordHash, "passwordHash is required.");
        Objects.requireNonNull(createdAt, "createdAt is required.");
    }

    public static AccountBuilder builder() {
        return new AccountBuilder();
    }

    public UUID employeeId() {
        return identity.employeeId();
    }

    public Username username() {
        return identity.username();
    }

    public Role role() {
        return identity.role();
    }

    public AccountBuilder toBuilder() {
        return builder().employeeId(employeeId()).username(username()).role(role())
                .passwordHash(passwordHash).createdAt(createdAt);
    }

    @Override
    public String toString() {
        return "Account[identity=" + identity + ", passwordHash=****]";
    }
}
