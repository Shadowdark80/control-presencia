package software.ulpgc.attendance.schedule.infrastructure.adapters.http;

import com.google.gson.Gson;
import io.javalin.http.Context;

import java.util.Objects;

class JsonReplies {
    private final Gson gson;

    JsonReplies(Gson gson) {
        this.gson = gson;
    }

    <T> T read(Context ctx, Class<T> type) {
        return Objects.requireNonNull(gson.fromJson(ctx.body(), type), "Request body is required.");
    }

    void reply(Context ctx, int status, Object body) {
        ctx.status(status).contentType("application/json").result(gson.toJson(body));
    }
}
