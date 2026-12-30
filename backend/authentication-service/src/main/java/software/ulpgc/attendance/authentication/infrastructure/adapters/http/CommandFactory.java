package software.ulpgc.attendance.authentication.infrastructure.adapters.http;

@FunctionalInterface
public interface CommandFactory {
    Command create(Input input, Output output);
}
