package software.ulpgc.attendance.schedule.infrastructure.adapters.http;

import io.javalin.Javalin;
import io.javalin.http.Context;
import software.ulpgc.attendance.schedule.architecture.dtos.ExpectedWorkdayResponse;
import software.ulpgc.attendance.schedule.architecture.ports.in.WorkdayService;

import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;

public class WorkdayController {
    private final WorkdayService workdays;
    private final JsonReplies json;

    WorkdayController(WorkdayService workdays, JsonReplies json) {
        this.workdays = workdays;
        this.json = json;
    }

    public void register(Javalin app) {
        app.get("/api/expected-workdays", this::expectedWorkdays);
    }

    private void expectedWorkdays(Context ctx) {
        LocalDate from = LocalDate.parse(Objects.requireNonNull(ctx.queryParam("from"), "from is required."));
        LocalDate to = Optional.ofNullable(ctx.queryParam("to")).map(LocalDate::parse).orElse(from);
        json.reply(ctx, 200, ExpectedWorkdayResponse.from(workdays.expectedWorkdays(ctx.queryParam("employeeId"), from, to)));
    }
}
