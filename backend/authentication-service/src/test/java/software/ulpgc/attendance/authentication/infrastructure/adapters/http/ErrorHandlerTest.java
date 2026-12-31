package software.ulpgc.attendance.authentication.infrastructure.adapters.http;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.authentication.architecture.dtos.ErrorResponse;

import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class ErrorHandlerTest {
    private final AtomicReference<Object> body = new AtomicReference<>();

    @Test
    void mapsBusinessErrors() {
        assertEquals(409, ErrorHandler.statusOf(new IllegalStateException()));
        assertEquals(429, ErrorHandler.statusOf(new RejectedExecutionException()));
        assertEquals(400, ErrorHandler.statusOf(new NumberFormatException()));
    }

    @Test
    void hidesTheDetailsOfUnexpectedErrors() {
        ErrorHandler.handle(new RuntimeException("secret detail"), (status, reply) -> body.set(reply));
        assertEquals(new ErrorResponse(500, "Unexpected error."), body.get());
    }
}
