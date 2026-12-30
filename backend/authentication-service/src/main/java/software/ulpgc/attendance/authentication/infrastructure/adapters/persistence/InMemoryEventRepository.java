package software.ulpgc.attendance.authentication.infrastructure.adapters.persistence;

import software.ulpgc.attendance.authentication.architecture.model.AuthenticationEvent;
import software.ulpgc.attendance.authentication.architecture.ports.out.EventRepositoryPort;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class InMemoryEventRepository implements EventRepositoryPort {
    private final List<AuthenticationEvent> events = new CopyOnWriteArrayList<>();

    @Override
    public void save(AuthenticationEvent event) {
        events.add(event);
    }

    @Override
    public List<AuthenticationEvent> findLatest(int limit) {
        return events.reversed().stream().limit(limit).toList();
    }
}
