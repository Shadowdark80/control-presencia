package software.ulpgc.attendance.employee.architecture.model;

import java.time.Instant;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;
import java.util.regex.Pattern;

public record Employee(UUID id, String code, String fullName, boolean active, Instant createdAt) {
    private static final Pattern CODE = Pattern.compile("[A-Za-z0-9_-]{3,20}");
    private static final int MAX_NAME_LENGTH = 80;

    public Employee {
        Objects.requireNonNull(id, "Employee id is required.");
        Objects.requireNonNull(code, "code is required.");
        Objects.requireNonNull(fullName, "fullName is required.");
        Objects.requireNonNull(createdAt, "Creation date is required.");
        requireValidCode(code);
        fullName = requireValidName(fullName);
    }

    public static Employee hireNewEmployee(UUID id, String code, String fullName, Instant createdAt) {
        return new Employee(id, code, fullName, true, createdAt);
    }

    public static String normalize(String code) {
        return code.toUpperCase(Locale.ROOT);
    }

    public String normalizedCode() {
        return normalize(code);
    }

    public Employee deactivate() {
        if (!active) throw new IllegalStateException("Employee " + code + " is already inactive.");
        return new Employee(id, code, fullName, false, createdAt);
    }

    private static void requireValidCode(String code) {
        if (!CODE.matcher(code).matches())
            throw new IllegalArgumentException("Invalid code '" + code + "': use 3-20 letters, digits, _ or -.");
    }

    private static String requireValidName(String fullName) {
        String name = fullName.strip();
        if (name.isEmpty() || name.length() > MAX_NAME_LENGTH)
            throw new IllegalArgumentException("fullName must have between 1 and " + MAX_NAME_LENGTH + " characters.");
        return name;
    }
}
