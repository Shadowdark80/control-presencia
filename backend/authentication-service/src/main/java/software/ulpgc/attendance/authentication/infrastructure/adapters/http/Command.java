package software.ulpgc.attendance.authentication.infrastructure.adapters.http;

@FunctionalInterface
public interface Command {
    void execute();
}
