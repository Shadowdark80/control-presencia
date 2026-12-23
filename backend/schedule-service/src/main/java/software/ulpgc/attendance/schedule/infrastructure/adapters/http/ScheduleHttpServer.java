package software.ulpgc.attendance.schedule.infrastructure.adapters.http;

import com.google.gson.Gson;
import io.javalin.Javalin;
import software.ulpgc.attendance.schedule.architecture.ports.in.AssignmentService;
import software.ulpgc.attendance.schedule.architecture.ports.in.CalendarService;
import software.ulpgc.attendance.schedule.architecture.ports.in.ScheduleService;
import software.ulpgc.attendance.schedule.architecture.ports.in.WorkdayService;

import java.util.Map;

public class ScheduleHttpServer {
    private final Javalin app;

    public ScheduleHttpServer(ScheduleService schedules, CalendarService calendars, AssignmentService assignments,
                              WorkdayService workdays, Gson gson) {
        JsonReplies json = new JsonReplies(gson);
        this.app = Javalin.create(config -> config.showJavalinBanner = false);
        app.get("/health", ctx -> json.reply(ctx, 200, Map.of("status", "UP")));
        new ScheduleController(schedules, json).register(app);
        new CalendarController(calendars, json).register(app);
        new AssignmentController(assignments, json).register(app);
        new WorkdayController(workdays, json).register(app);
        new ErrorHandler(gson).register(app);
    }

    public ScheduleHttpServer start(int port) {
        app.start(port);
        return this;
    }

    public int port() {
        return app.port();
    }

    public void stop() {
        app.stop();
    }
}
