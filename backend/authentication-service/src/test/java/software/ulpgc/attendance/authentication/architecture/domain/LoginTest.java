package software.ulpgc.attendance.authentication.architecture.domain;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.authentication.TestApplication;
import software.ulpgc.attendance.authentication.architecture.model.FailedLogins;
import software.ulpgc.attendance.authentication.architecture.model.Password;
import software.ulpgc.attendance.authentication.architecture.model.Username;

import java.time.Duration;
import java.util.concurrent.RejectedExecutionException;

import static org.junit.jupiter.api.Assertions.*;

class LoginTest {
    private final TestApplication app = new TestApplication();

    private void failLogin() {
        assertThrows(SecurityException.class, () -> app.services.login().login(new Username("boss"), new Password("wrong")));
    }

    private void failLogins(int times) {
        for (int i = 0; i < times; i++) failLogin();
    }

    @Test
    void aSessionIdentifiesItsOwner() {
        assertEquals(app.owner(), app.services.identities().identify(app.login("boss").token()));
    }

    @Test
    void anUnknownUserGetsTheSameErrorAsAWrongPassword() {
        failLogin();
        assertThrows(SecurityException.class, () -> app.login("nobody"));
    }

    @Test
    void locksTheUsernameAfterFiveFailuresAndUnlocksItLater() {
        failLogins(5);
        assertThrows(RejectedExecutionException.class, () -> app.login("boss"));
        app.clock.advance(FailedLogins.LOCK_TIME);
        assertNotNull(app.login("boss").token());
    }

    @Test
    void aSuccessfulLoginForgetsTheFailures() {
        failLogins(4);
        app.login("boss");
        failLogins(4);
        assertNotNull(app.login("boss"));
    }

    @Test
    void theTokenExpires() {
        String token = app.login("boss").token();
        app.clock.advance(Duration.ofHours(1));
        assertThrows(SecurityException.class, () -> app.services.identities().identify(token));
    }
}
