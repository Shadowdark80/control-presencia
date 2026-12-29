package software.ulpgc.attendance.authentication.architecture.model;

import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;

public record Username(String value) {
    private static final Pattern ALLOWED = Pattern.compile("[a-z0-9._-]{3,20}");

    public Username {
        value = Objects.requireNonNull(value, "username is required.").strip().toLowerCase(Locale.ROOT);
        if (!ALLOWED.matcher(value).matches())
            throw new IllegalArgumentException("Invalid username: use 3-20 letters, digits, dots, _ or -.");
    }

    @Override
    public String toString() {
        return value;
    }
}
