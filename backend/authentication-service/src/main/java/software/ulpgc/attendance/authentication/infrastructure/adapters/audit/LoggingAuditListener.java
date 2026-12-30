package software.ulpgc.attendance.authentication.infrastructure.adapters.audit;

import software.ulpgc.attendance.authentication.architecture.model.AuthenticationEvent;
import software.ulpgc.attendance.authentication.architecture.ports.out.AuthenticationListener;

public class LoggingAuditListener implements AuthenticationListener {
    private static final System.Logger LOG = System.getLogger(LoggingAuditListener.class.getName());

    @Override
    public void onAuthenticationEvent(AuthenticationEvent event) {
        LOG.log(System.Logger.Level.INFO, event.type() + " " + event.username() + " at " + event.occurredAt());
    }
}
