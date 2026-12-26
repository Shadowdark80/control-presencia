package software.ulpgc.attendance.clocking.infrastructure.adapters.http;

import io.javalin.Javalin;
import software.ulpgc.attendance.clocking.architecture.dtos.PresenceResponse;
import software.ulpgc.attendance.clocking.architecture.ports.in.PresenceService;

public class PresenceController {
    private final PresenceService presences;
    private final JsonReplies json;

    PresenceController(PresenceService presences, JsonReplies json) {
        this.presences = presences;
        this.json = json;
    }

    public void register(Javalin app) {
        app.get("/api/presence", ctx -> json.reply(ctx, 200, PresenceResponse.from(presences.present())));
        app.get("/api/presence/{employeeId}", ctx -> json.reply(ctx, 200, PresenceResponse.from(presences.presenceOf(ctx.pathParam("employeeId")))));
    }
}
