package software.ulpgc.attendance.authentication.architecture.model;

import java.time.Instant;
import java.util.Objects;

public record AuthenticationEvent(AuthenticationEventType type, Username username, Instant occurredAt) {

    public AuthenticationEvent {
        Objects.requireNonNull(type, "type is required.");
        Objects.requireNonNull(username, "username is required.");
        Objects.requireNonNull(occurredAt, "occurredAt is required.");
    }
}
