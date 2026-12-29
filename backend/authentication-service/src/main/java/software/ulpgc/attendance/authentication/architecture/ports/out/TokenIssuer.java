package software.ulpgc.attendance.authentication.architecture.ports.out;

import software.ulpgc.attendance.authentication.architecture.model.Identity;
import software.ulpgc.attendance.authentication.architecture.model.Session;

import java.util.Optional;

public interface TokenIssuer {
    Session issue(Identity identity);

    Optional<Identity> verify(String token);
}
