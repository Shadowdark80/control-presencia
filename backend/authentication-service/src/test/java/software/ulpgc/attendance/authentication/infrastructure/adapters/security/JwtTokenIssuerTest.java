package software.ulpgc.attendance.authentication.infrastructure.adapters.security;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.authentication.TestClock;
import software.ulpgc.attendance.authentication.architecture.model.Identity;
import software.ulpgc.attendance.authentication.architecture.model.Role;
import software.ulpgc.attendance.authentication.architecture.model.Username;

import java.time.Duration;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class JwtTokenIssuerTest {
    private final Identity ana = new Identity(new UUID(1, 2), new Username("ana"), Role.EMPLOYEE);
    private final JwtTokenIssuer issuer = issuerWith("a".repeat(32));

    private static JwtTokenIssuer issuerWith(String secret) {
        return new JwtTokenIssuer(secret, Duration.ofHours(1), new TestClock());
    }

    @Test
    void verifiesItsOwnTokens() {
        assertEquals(Optional.of(ana), issuer.verify(issuer.issue(ana).token()));
    }

    @Test
    void rejectsForgedAndMalformedTokens() {
        assertTrue(issuer.verify(issuerWith("b".repeat(32)).issue(ana).token()).isEmpty());
        assertTrue(issuer.verify(withRoleOwner(issuer.issue(ana).token())).isEmpty());
        assertTrue(issuer.verify("not-a-token").isEmpty());
        assertTrue(issuer.verify("a.%%%.c").isEmpty());
    }

    private static String withRoleOwner(String token) {
        String[] parts = token.split("\\.");
        return parts[0] + "." + Base64Url.encode(Base64Url.decodeText(parts[1]).replace("EMPLOYEE", "OWNER")) + "." + parts[2];
    }

    @Test
    void rejectsAShortSecret() {
        assertThrows(IllegalArgumentException.class, () -> issuerWith("short"));
    }
}
