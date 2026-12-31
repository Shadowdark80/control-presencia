package software.ulpgc.attendance.authentication.architecture.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UsernameAndPasswordTest {
    @Test
    void rejectsInvalidUsernames() {
        assertThrows(IllegalArgumentException.class, () -> new Username("a"));
        assertThrows(IllegalArgumentException.class, () -> new Username("ana lopez"));
        assertThrows(NullPointerException.class, () -> new Username(null));
    }

    @Test
    void rejectsShortAndLongNewPasswords() {
        assertThrows(IllegalArgumentException.class, () -> Password.createNewPassword("short"));
        assertThrows(IllegalArgumentException.class, () -> Password.createNewPassword("x".repeat(65)));
    }
}
