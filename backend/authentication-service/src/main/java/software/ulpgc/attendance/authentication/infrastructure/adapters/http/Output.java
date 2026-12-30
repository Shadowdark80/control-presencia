package software.ulpgc.attendance.authentication.infrastructure.adapters.http;

@FunctionalInterface
public interface Output {
    void reply(int status, Object body);
}
