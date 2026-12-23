package software.ulpgc.attendance.schedule.infrastructure.adapters.http;

import io.javalin.Javalin;
import io.javalin.http.Context;
import software.ulpgc.attendance.schedule.architecture.dtos.ScheduleDto;
import software.ulpgc.attendance.schedule.architecture.ports.in.ScheduleService;

public class ScheduleController {
    private final ScheduleService schedules;
    private final JsonReplies json;

    ScheduleController(ScheduleService schedules, JsonReplies json) {
        this.schedules = schedules;
        this.json = json;
    }

    public void register(Javalin app) {
        app.post("/api/schedules", this::create);
        app.get("/api/schedules", ctx -> json.reply(ctx, 200, ScheduleDto.from(schedules.list())));
        app.get("/api/schedules/{id}", ctx -> json.reply(ctx, 200, ScheduleDto.from(schedules.get(ctx.pathParam("id")))));
    }

    private void create(Context ctx) {
        ScheduleDto request = json.read(ctx, ScheduleDto.class);
        json.reply(ctx, 201, ScheduleDto.from(schedules.create(request::toSchedule)));
    }
}
