package software.ulpgc.attendance.authentication.architecture.domain;

import software.ulpgc.attendance.authentication.architecture.model.AuthenticationEvent;
import software.ulpgc.attendance.authentication.architecture.model.AuthenticationEventType;
import software.ulpgc.attendance.authentication.architecture.model.Username;
import software.ulpgc.attendance.authentication.architecture.ports.out.AuthenticationListener;

import java.time.Clock;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class AuthenticationObservable {
    private static final System.Logger LOG = System.getLogger(AuthenticationObservable.class.getName());

    private final List<AuthenticationListener> listeners = new CopyOnWriteArrayList<>();
    private final Clock clock;

    public AuthenticationObservable(Clock clock) {
        this.clock = clock;
    }

    public AuthenticationObservable subscribe(AuthenticationListener listener) {
        listeners.add(listener);
        return this;
    }

    public void unsubscribe(AuthenticationListener listener) {
        listeners.remove(listener);
    }

    public void notifyListeners(AuthenticationEventType type, Username username) {
        AuthenticationEvent event = new AuthenticationEvent(type, username, clock.instant());
        listeners.forEach(listener -> notifySafely(listener, event));
    }

    private static void notifySafely(AuthenticationListener listener, AuthenticationEvent event) {
        try {
            listener.onAuthenticationEvent(event);
        } catch (RuntimeException error) {
            LOG.log(System.Logger.Level.WARNING, "A listener failed with " + event.type() + ": " + error.getMessage());
        }
    }
}
