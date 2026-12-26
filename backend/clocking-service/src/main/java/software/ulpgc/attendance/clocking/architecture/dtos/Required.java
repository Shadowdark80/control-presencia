package software.ulpgc.attendance.clocking.architecture.dtos;

import java.util.Objects;

final class Required {
    private Required() {
    }

    static <T> T value(T value, String name) {
        return Objects.requireNonNull(value, name + " is required.");
    }
}
