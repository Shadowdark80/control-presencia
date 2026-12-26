package software.ulpgc.attendance.clocking.infrastructure.adapters.http;

import com.google.gson.Gson;
import io.javalin.Javalin;
import software.ulpgc.attendance.clocking.architecture.ports.in.ClockingService;
import software.ulpgc.attendance.clocking.architecture.ports.in.PresenceService;

import java.util.Map;

public class ClockingHttpServer {
    private final Javalin app;

    public ClockingHttpServer(ClockingService clockings, PresenceService presences, Gson gson) {
        JsonReplies json = new JsonReplies(gson);
        this.app = Javalin.create(config -> config.showJavalinBanner = false);
        app.get("/health", ctx -> json.reply(ctx, 200, Map.of("status", "UP")));
        new ClockingController(clockings, json).register(app);
        new PresenceController(presences, json).register(app);
        new ErrorHandler(gson).register(app);
    }

    public ClockingHttpServer start(int port) {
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
