package software.ulpgc.attendance.authentication.architecture.model;

import java.util.Objects;

public record Password(String value) {
    private static final int MIN_LENGTH = 8;
    private static final int MAX_LENGTH = 64;

    public Password {
        Objects.requireNonNull(value, "password is required.");
    }

    public static Password createNewPassword(String value) {
        return new Password(value).requireAllowedLength();
    }

    private Password requireAllowedLength() {
        if (value.length() >= MIN_LENGTH && value.length() <= MAX_LENGTH) return this;
        throw new IllegalArgumentException("The password must have between " + MIN_LENGTH + " and " + MAX_LENGTH + " characters.");
    }

    @Override
    public String toString() {
        return "Password[****]";
    }
}
