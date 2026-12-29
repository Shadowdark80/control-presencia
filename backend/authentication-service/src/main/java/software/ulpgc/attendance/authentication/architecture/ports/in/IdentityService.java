package software.ulpgc.attendance.authentication.architecture.ports.in;

import software.ulpgc.attendance.authentication.architecture.model.Identity;

@FunctionalInterface
public interface IdentityService {
    Identity identify(String token);
}
