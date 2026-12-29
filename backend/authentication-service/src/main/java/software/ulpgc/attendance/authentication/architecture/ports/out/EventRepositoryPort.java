package software.ulpgc.attendance.authentication.architecture.ports.out;

import software.ulpgc.attendance.authentication.architecture.model.AuthenticationEvent;

import java.util.List;

public interface EventRepositoryPort {
    void save(AuthenticationEvent event);

    List<AuthenticationEvent> findLatest(int limit);
}
