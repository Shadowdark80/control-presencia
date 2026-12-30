package software.ulpgc.attendance.authentication.infrastructure.adapters.http;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import io.javalin.Javalin;
import software.ulpgc.attendance.authentication.architecture.dtos.ErrorResponse;

import java.io.UncheckedIOException;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.concurrent.RejectedExecutionException;

public class ErrorHandler {
    private static final Map<Class<? extends Exception>, Integer> STATUS_BY_ERROR = Map.of(
            NullPointerException.class, 400,
            JsonParseException.class, 400,
            IllegalArgumentException.class, 400,
            SecurityException.class, 401,
            IllegalCallerException.class, 403,
            NoSuchElementException.class, 404,
            IllegalStateException.class, 409,
            RejectedExecutionException.class, 429,
            UncheckedIOException.class, 503);

    private final Gson gson;

    public ErrorHandler(Gson gson) {
        this.gson = gson;
    }

    public void register(Javalin app) {
        app.exception(Exception.class, (error, context) -> handle(error, new JavalinOutput(context, gson)));
    }

    static int statusOf(Exception error) {
        return STATUS_BY_ERROR.entrySet().stream().filter(entry -> entry.getKey().isInstance(error))
                .map(Map.Entry::getValue).findFirst().orElse(500);
    }

    static void handle(Exception error, Output output) {
        int status = statusOf(error);
        output.reply(status, new ErrorResponse(status, status == 500 ? "Unexpected error." : error.getMessage()));
    }
}
