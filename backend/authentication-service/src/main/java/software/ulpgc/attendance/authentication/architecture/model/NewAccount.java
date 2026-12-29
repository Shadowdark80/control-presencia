package software.ulpgc.attendance.authentication.architecture.model;

import java.util.Objects;
import java.util.UUID;

public record NewAccount(UUID employeeId, Username username, Password password, Role role) {

    public NewAccount {
        Objects.requireNonNull(employeeId, "employeeId is required.");
        Objects.requireNonNull(username, "username is required.");
        Objects.requireNonNull(password, "password is required.");
        Objects.requireNonNull(role, "role is required.");
    }
}
