package software.ulpgc.attendance.authentication.architecture.domain;

import software.ulpgc.attendance.authentication.architecture.model.AuthenticationEvent;
import software.ulpgc.attendance.authentication.architecture.model.Identity;
import software.ulpgc.attendance.authentication.architecture.model.Role;
import software.ulpgc.attendance.authentication.architecture.ports.in.AuditService;
import software.ulpgc.attendance.authentication.architecture.ports.out.EventRepositoryPort;

import java.util.List;

public class AuditUseCase implements AuditService {
    private static final int MAX_EVENTS = 100;

    private final EventRepositoryPort events;

    public AuditUseCase(EventRepositoryPort events) {
        this.events = events;
    }

    @Override
    public List<AuthenticationEvent> latestEvents(Identity author) {
        if (author.role() != Role.OWNER) throw new IllegalCallerException("Only an OWNER can see the audit trail.");
        return events.findLatest(MAX_EVENTS);
    }
}
