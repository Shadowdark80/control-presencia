package software.ulpgc.attendance.employee.infrastructure.adapters.http;

import com.google.gson.Gson;
import io.javalin.Javalin;
import software.ulpgc.attendance.employee.architecture.ports.in.EmployeeService;
import software.ulpgc.attendance.employee.architecture.ports.in.TeamService;

import java.util.Map;

public class EmployeeHttpServer {
    private final Javalin app;

    public EmployeeHttpServer(EmployeeService employees, TeamService teams, Gson gson) {
        JsonReplies json = new JsonReplies(gson);
        this.app = Javalin.create(config -> config.showJavalinBanner = false);
        app.get("/health", ctx -> json.reply(ctx, 200, Map.of("status", "UP")));
        new EmployeeController(employees, teams, json).register(app);
        new TeamController(teams, json).register(app);
        new ErrorHandler(gson).register(app);
    }

    public EmployeeHttpServer start(int port) {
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
