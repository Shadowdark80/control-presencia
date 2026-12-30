package software.ulpgc.attendance.authentication.infrastructure.adapters.http;

public interface Input {
    String param(String name);

    String token();

    <T> T body(Class<T> type);
}
