package software.ulpgc.attendance.authentication.architecture.domain;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.authentication.TestClock;
import software.ulpgc.attendance.authentication.architecture.model.AuthenticationEvent;
import software.ulpgc.attendance.authentication.architecture.model.AuthenticationEventType;
import software.ulpgc.attendance.authentication.architecture.model.Username;
import software.ulpgc.attendance.authentication.architecture.ports.out.AuthenticationListener;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AuthenticationObservableTest {
    private final List<AuthenticationEvent> received = new ArrayList<>();
    private final AuthenticationObservable observable = new AuthenticationObservable(new TestClock());

    @Test
    void aFailingListenerDoesNotStopTheOthers() {
        observable.subscribe(event -> { throw new IllegalStateException("broken"); }).subscribe(received::add);
        observable.notifyListeners(AuthenticationEventType.LOGIN_FAILED, new Username("ana"));
        assertEquals(AuthenticationEventType.LOGIN_FAILED, received.getFirst().type());
    }

    @Test
    void anUnsubscribedListenerReceivesNothing() {
        AuthenticationListener listener = received::add;
        observable.subscribe(listener).unsubscribe(listener);
        observable.notifyListeners(AuthenticationEventType.LOGIN_FAILED, new Username("ana"));
        assertTrue(received.isEmpty());
    }
}
