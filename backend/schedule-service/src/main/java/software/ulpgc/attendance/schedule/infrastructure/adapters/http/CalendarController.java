package software.ulpgc.attendance.schedule.infrastructure.adapters.http;

import io.javalin.Javalin;
import io.javalin.http.Context;
import software.ulpgc.attendance.schedule.architecture.dtos.CalendarResponse;
import software.ulpgc.attendance.schedule.architecture.dtos.CreateCalendarRequest;
import software.ulpgc.attendance.schedule.architecture.dtos.HolidayDto;
import software.ulpgc.attendance.schedule.architecture.ports.in.CalendarService;

import java.time.LocalDate;

public class CalendarController {
    private final CalendarService calendars;
    private final JsonReplies json;

    CalendarController(CalendarService calendars, JsonReplies json) {
        this.calendars = calendars;
        this.json = json;
    }

    public void register(Javalin app) {
        app.post("/api/calendars", ctx -> json.reply(ctx, 201,
                CalendarResponse.from(calendars.create(json.read(ctx, CreateCalendarRequest.class).requiredName()))));
        app.get("/api/calendars", ctx -> json.reply(ctx, 200, CalendarResponse.from(calendars.list())));
        app.get("/api/calendars/{id}", ctx -> json.reply(ctx, 200, CalendarResponse.from(calendars.get(ctx.pathParam("id")))));
        app.put("/api/calendars/{id}/holidays/{date}", this::addHoliday);
        app.delete("/api/calendars/{id}/holidays/{date}", ctx -> json.reply(ctx, 200,
                CalendarResponse.from(calendars.removeHoliday(ctx.pathParam("id"), LocalDate.parse(ctx.pathParam("date"))))));
    }

    private void addHoliday(Context ctx) {
        HolidayDto holiday = json.read(ctx, HolidayDto.class);
        LocalDate date = LocalDate.parse(ctx.pathParam("date"));
        json.reply(ctx, 200, CalendarResponse.from(calendars.addHoliday(ctx.pathParam("id"), date, holiday.requiredDescription())));
    }
}
