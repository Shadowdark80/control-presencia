package software.ulpgc.attendance.authentication.architecture.ports.in;

import software.ulpgc.attendance.authentication.architecture.model.AuthenticationEvent;
import software.ulpgc.attendance.authentication.architecture.model.Identity;

import java.util.List;

@FunctionalInterface
public interface AuditService {
    List<AuthenticationEvent> latestEvents(Identity author);
}
