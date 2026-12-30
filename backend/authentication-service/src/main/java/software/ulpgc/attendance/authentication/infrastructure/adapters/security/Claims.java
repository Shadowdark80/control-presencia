package software.ulpgc.attendance.authentication.infrastructure.adapters.security;

import software.ulpgc.attendance.authentication.architecture.model.Identity;
import software.ulpgc.attendance.authentication.architecture.model.Role;
import software.ulpgc.attendance.authentication.architecture.model.Username;

import java.time.Instant;
import java.util.UUID;

record Claims(String sub, String username, String role, long exp) {

    static Claims of(Identity identity, Instant expiresAt) {
        return new Claims(identity.employeeId().toString(), identity.username().value(), identity.role().name(),
                expiresAt.getEpochSecond());
    }

    boolean isValidAt(Instant now) {
        return exp > now.getEpochSecond();
    }

    Identity toIdentity() {
        return new Identity(UUID.fromString(sub), new Username(username), Role.valueOf(role));
    }
}
