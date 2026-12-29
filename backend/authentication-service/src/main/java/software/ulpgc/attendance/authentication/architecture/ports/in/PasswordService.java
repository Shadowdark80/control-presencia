package software.ulpgc.attendance.authentication.architecture.ports.in;

import software.ulpgc.attendance.authentication.architecture.model.Identity;
import software.ulpgc.attendance.authentication.architecture.model.Password;

@FunctionalInterface
public interface PasswordService {
    void changePassword(Identity author, Password current, Password next);
}
