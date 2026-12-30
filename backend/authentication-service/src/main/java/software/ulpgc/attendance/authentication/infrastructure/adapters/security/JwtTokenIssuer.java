package software.ulpgc.attendance.authentication.infrastructure.adapters.security;

import com.google.gson.Gson;
import software.ulpgc.attendance.authentication.architecture.model.Identity;
import software.ulpgc.attendance.authentication.architecture.model.Session;
import software.ulpgc.attendance.authentication.architecture.ports.out.TokenIssuer;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;

public class JwtTokenIssuer implements TokenIssuer {
    private static final String HEADER = Base64Url.encode("{\"alg\":\"HS256\",\"typ\":\"JWT\"}");

    private final Gson gson = new Gson();
    private final HmacSigner signer;
    private final Duration timeToLive;
    private final Clock clock;

    public JwtTokenIssuer(String secret, Duration timeToLive, Clock clock) {
        this.signer = new HmacSigner(secret);
        this.timeToLive = timeToLive;
        this.clock = clock;
    }

    @Override
    public Session issue(Identity identity) {
        Instant expiresAt = Instant.ofEpochSecond(clock.instant().plus(timeToLive).getEpochSecond());
        String unsigned = HEADER + "." + Base64Url.encode(gson.toJson(Claims.of(identity, expiresAt)));
        return new Session(unsigned + "." + Base64Url.encode(signer.sign(unsigned)), expiresAt, identity);
    }

    @Override
    public Optional<Identity> verify(String token) {
        try {
            return Optional.of(token.split("\\.")).filter(this::isSigned).map(this::claimsOf)
                    .filter(claims -> claims.isValidAt(clock.instant())).map(Claims::toIdentity);
        } catch (RuntimeException malformed) {
            return Optional.empty();
        }
    }

    private boolean isSigned(String[] parts) {
        return parts.length == 3 && HEADER.equals(parts[0]) && signer.verifies(parts[0] + "." + parts[1], Base64Url.decode(parts[2]));
    }

    private Claims claimsOf(String[] parts) {
        return gson.fromJson(Base64Url.decodeText(parts[1]), Claims.class);
    }
}
