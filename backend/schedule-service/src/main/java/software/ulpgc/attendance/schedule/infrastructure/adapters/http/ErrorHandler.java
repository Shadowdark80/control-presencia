package software.ulpgc.attendance.schedule.infrastructure.adapters.http;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import io.javalin.Javalin;
import io.javalin.http.Context;
import software.ulpgc.attendance.schedule.architecture.dtos.ErrorResponse;

import java.io.UncheckedIOException;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.NoSuchElementException;

public class ErrorHandler {
    private static final Map<Class<? extends Exception>, Integer> STATUS_BY_ERROR = statusByError();

    private final Gson gson;

    public ErrorHandler(Gson gson) {
        this.gson = gson;
    }

    public void register(Javalin app) {
        app.exception(Exception.class, this::handle);
    }

    static int statusOf(Exception error) {
        return STATUS_BY_ERROR.entrySet().stream()
                .filter(entry -> entry.getKey().isInstance(error))
                .map(Map.Entry::getValue)
                .findFirst()
                .orElse(500);
    }

    private static Map<Class<? extends Exception>, Integer> statusByError() {
        Map<Class<? extends Exception>, Integer> statuses = new LinkedHashMap<>();
        statuses.put(NullPointerException.class, 400);
        statuses.put(JsonParseException.class, 400);
        statuses.put(DateTimeParseException.class, 400);
        statuses.put(IllegalArgumentException.class, 400);
        statuses.put(NoSuchElementException.class, 404);
        statuses.put(IllegalStateException.class, 409);
        statuses.put(UncheckedIOException.class, 503);
        return statuses;
    }

    private void handle(Exception error, Context ctx) {
        int status = statusOf(error);
        ctx.status(status).contentType("application/json").result(gson.toJson(new ErrorResponse(status, error.getMessage())));
    }
}
