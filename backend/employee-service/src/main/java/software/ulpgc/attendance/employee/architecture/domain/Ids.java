package software.ulpgc.attendance.employee.architecture.domain;

import java.util.Objects;
import java.util.UUID;

final class Ids {
    private Ids() {
    }

    static UUID parse(String value, String name) {
        return UUID.fromString(Objects.requireNonNull(value, name + " is required."));
    }
}
