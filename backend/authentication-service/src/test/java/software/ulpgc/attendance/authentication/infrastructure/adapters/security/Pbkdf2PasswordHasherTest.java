package software.ulpgc.attendance.authentication.infrastructure.adapters.security;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.authentication.architecture.model.Password;

import static org.junit.jupiter.api.Assertions.*;

class Pbkdf2PasswordHasherTest {
    private final Pbkdf2PasswordHasher hasher = new Pbkdf2PasswordHasher(10);
    private final Password password = new Password("a-fake-password");

    @Test
    void matchesOnlyTheSamePassword() {
        assertTrue(hasher.matches(password, hasher.hash(password)));
        assertFalse(hasher.matches(new Password("another"), hasher.hash(password)));
    }

    @Test
    void usesADifferentSaltEachTime() {
        assertNotEquals(hasher.hash(password), hasher.hash(password));
    }
}
