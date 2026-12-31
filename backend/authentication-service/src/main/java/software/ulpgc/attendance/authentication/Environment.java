package software.ulpgc.attendance.authentication;

import software.ulpgc.attendance.authentication.architecture.model.NewAccount;
import software.ulpgc.attendance.authentication.architecture.model.Password;
import software.ulpgc.attendance.authentication.architecture.model.Role;
import software.ulpgc.attendance.authentication.architecture.model.Username;
import software.ulpgc.attendance.authentication.infrastructure.adapters.persistence.Database;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;

record Environment(Map<String, String> variables) {

    Optional<String> optional(String name) {
        return Optional.ofNullable(variables.get(name)).filter(value -> !value.isBlank());
    }

    String required(String name) {
        return optional(name).orElseThrow(() -> new IllegalStateException(name + " is not set."));
    }

    int number(String name, int defaultValue) {
        return optional(name).map(Integer::parseInt).orElse(defaultValue);
    }

    Optional<Database> database() {
        return optional("DB_URL").map(url -> new Database(url, optional("DB_USER").orElse(""), optional("DB_PASSWORD").orElse("")));
    }

    NewAccount firstOwner() {
        return new NewAccount(UUID.fromString(required("OWNER_EMPLOYEE_ID")), new Username(required("OWNER_USERNAME")),
                Password.createNewPassword(required("OWNER_PASSWORD")), Role.OWNER);
    }
}
