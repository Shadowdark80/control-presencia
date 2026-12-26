package software.ulpgc.attendance.clocking.infrastructure.adapters.http;

import io.javalin.Javalin;
import io.javalin.http.Context;
import software.ulpgc.attendance.clocking.architecture.dtos.ClockRequest;
import software.ulpgc.attendance.clocking.architecture.dtos.ClockingResponse;
import software.ulpgc.attendance.clocking.architecture.ports.in.ClockingService;

import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;

public class ClockingController {
    private final ClockingService clockings;
    private final JsonReplies json;

    ClockingController(ClockingService clockings, JsonReplies json) {
        this.clockings = clockings;
        this.json = json;
    }

    public void register(Javalin app) {
        app.post("/api/clockings", this::clock);
        app.get("/api/clockings", this::list);
        app.get("/api/clockings/{id}", ctx -> json.reply(ctx, 200, ClockingResponse.from(clockings.get(ctx.pathParam("id")))));
    }

    private void clock(Context ctx) {
        ClockRequest request = json.read(ctx, ClockRequest.class);
        json.reply(ctx, 201, ClockingResponse.from(clockings.clock(request.requiredEmployeeId(), request.requiredType(),
                request.originOrWeb(), request.optionalAt(), request.note())));
    }

    private void list(Context ctx) {
        LocalDate from = LocalDate.parse(Objects.requireNonNull(ctx.queryParam("from"), "from is required."));
        LocalDate to = Optional.ofNullable(ctx.queryParam("to")).map(LocalDate::parse).orElse(from);
        String employeeId = ctx.queryParam("employeeId");
        json.reply(ctx, 200, ClockingResponse.from(employeeId == null
                ? clockings.listBetween(from, to)
                : clockings.listFor(employeeId, from, to)));
    }
}
