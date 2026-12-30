package software.ulpgc.attendance.authentication.infrastructure.adapters.audit;

import software.ulpgc.attendance.authentication.architecture.model.AuthenticationEvent;
import software.ulpgc.attendance.authentication.architecture.ports.out.AuthenticationListener;
import software.ulpgc.attendance.authentication.architecture.ports.out.EventRepositoryPort;

public class StoringAuditListener implements AuthenticationListener {
    private final EventRepositoryPort events;

    public StoringAuditListener(EventRepositoryPort events) {
        this.events = events;
    }

    @Override
    public void onAuthenticationEvent(AuthenticationEvent event) {
        events.save(event);
    }
}
