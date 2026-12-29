package software.ulpgc.attendance.authentication.architecture.model;

import java.util.Objects;
import java.util.UUID;

public record Identity(UUID employeeId, Username username, Role role) {

    public Identity {
        Objects.requireNonNull(employeeId, "employeeId is required.");
        Objects.requireNonNull(username, "username is required.");
        Objects.requireNonNull(role, "role is required.");
    }

    public boolean belongsTo(UUID otherEmployeeId) {
        return employeeId.equals(otherEmployeeId);
    }
}
