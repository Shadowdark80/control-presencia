package software.ulpgc.attendance.authentication.architecture.model;

import java.time.Instant;
import java.util.UUID;

public class AccountBuilder {
    private UUID employeeId;
    private Username username;
    private Role role = Role.EMPLOYEE;
    private String passwordHash;
    private Instant createdAt;

    AccountBuilder() {
    }

    public AccountBuilder employeeId(UUID employeeId) {
        this.employeeId = employeeId;
        return this;
    }

    public AccountBuilder username(Username username) {
        this.username = username;
        return this;
    }

    public AccountBuilder role(Role role) {
        this.role = role;
        return this;
    }

    public AccountBuilder passwordHash(String passwordHash) {
        this.passwordHash = passwordHash;
        return this;
    }

    public AccountBuilder createdAt(Instant createdAt) {
        this.createdAt = createdAt;
        return this;
    }

    public Account build() {
        return new Account(new Identity(employeeId, username, role), passwordHash, createdAt);
    }
}
