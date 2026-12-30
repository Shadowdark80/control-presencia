package software.ulpgc.attendance.authentication.architecture.dtos;

import software.ulpgc.attendance.authentication.architecture.model.Role;

import java.util.Locale;
import java.util.Objects;

final class Required {
    private Required() {
    }

    static <T> T value(T value, String name) {
        return Objects.requireNonNull(value, name + " is required.");
    }

    static Role role(String value) {
        return Role.valueOf(value(value, "role").strip().toUpperCase(Locale.ROOT));
    }
}
