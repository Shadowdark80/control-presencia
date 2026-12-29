package software.ulpgc.attendance.authentication.architecture.model;

import java.time.Instant;
import java.util.Objects;

public record Session(String token, Instant expiresAt, Identity identity) {

    public Session {
        Objects.requireNonNull(token, "token is required.");
        Objects.requireNonNull(expiresAt, "expiresAt is required.");
        Objects.requireNonNull(identity, "identity is required.");
    }

    @Override
    public String toString() {
        return "Session[token=****, expiresAt=" + expiresAt + ", identity=" + identity + "]";
    }
}
