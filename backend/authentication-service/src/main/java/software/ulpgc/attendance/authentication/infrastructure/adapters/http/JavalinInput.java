package software.ulpgc.attendance.authentication.infrastructure.adapters.http;

import com.google.gson.Gson;
import io.javalin.http.Context;

import java.util.Objects;
import java.util.Optional;

class JavalinInput implements Input {
    private static final String BEARER = "Bearer ";

    private final Context context;
    private final Gson gson;

    JavalinInput(Context context, Gson gson) {
        this.context = context;
        this.gson = gson;
    }

    @Override
    public String param(String name) {
        return context.pathParam(name);
    }

    @Override
    public String token() {
        return Optional.ofNullable(context.header("Authorization"))
                .filter(header -> header.startsWith(BEARER))
                .map(header -> header.substring(BEARER.length()))
                .orElseThrow(() -> new SecurityException("Missing header Authorization: Bearer <token>."));
    }

    @Override
    public <T> T body(Class<T> type) {
        return Objects.requireNonNull(gson.fromJson(context.body(), type), "Request body is required.");
    }
}
