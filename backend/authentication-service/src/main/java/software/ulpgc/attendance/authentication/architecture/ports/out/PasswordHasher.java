package software.ulpgc.attendance.authentication.architecture.ports.out;

import software.ulpgc.attendance.authentication.architecture.model.Password;

public interface PasswordHasher {
    String hash(Password password);

    boolean matches(Password password, String storedHash);
}
