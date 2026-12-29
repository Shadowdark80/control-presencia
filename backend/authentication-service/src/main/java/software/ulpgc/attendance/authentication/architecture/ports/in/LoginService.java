package software.ulpgc.attendance.authentication.architecture.ports.in;

import software.ulpgc.attendance.authentication.architecture.model.Password;
import software.ulpgc.attendance.authentication.architecture.model.Session;
import software.ulpgc.attendance.authentication.architecture.model.Username;

@FunctionalInterface
public interface LoginService {
    Session login(Username username, Password password);
}
