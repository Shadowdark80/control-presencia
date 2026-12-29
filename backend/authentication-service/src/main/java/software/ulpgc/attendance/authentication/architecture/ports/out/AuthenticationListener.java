package software.ulpgc.attendance.authentication.architecture.ports.out;

import software.ulpgc.attendance.authentication.architecture.model.AuthenticationEvent;

@FunctionalInterface
public interface AuthenticationListener {
    void onAuthenticationEvent(AuthenticationEvent event);
}
