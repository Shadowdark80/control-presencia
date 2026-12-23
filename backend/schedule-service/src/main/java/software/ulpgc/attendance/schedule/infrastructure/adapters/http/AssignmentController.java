package software.ulpgc.attendance.schedule.infrastructure.adapters.http;

import io.javalin.Javalin;
import io.javalin.http.Context;
import software.ulpgc.attendance.schedule.architecture.dtos.AssignmentResponse;
import software.ulpgc.attendance.schedule.architecture.dtos.CreateAssignmentRequest;
import software.ulpgc.attendance.schedule.architecture.dtos.EndAssignmentRequest;
import software.ulpgc.attendance.schedule.architecture.ports.in.AssignmentService;

public class AssignmentController {
    private final AssignmentService assignments;
    private final JsonReplies json;

    AssignmentController(AssignmentService assignments, JsonReplies json) {
        this.assignments = assignments;
        this.json = json;
    }

    public void register(Javalin app) {
        app.post("/api/assignments", this::assign);
        app.get("/api/assignments", this::listOrFindByAssignee);
        app.get("/api/assignments/{id}", ctx -> json.reply(ctx, 200, AssignmentResponse.from(assignments.get(ctx.pathParam("id")))));
        app.post("/api/assignments/{id}/end", ctx -> json.reply(ctx, 200, AssignmentResponse.from(
                assignments.end(ctx.pathParam("id"), json.read(ctx, EndAssignmentRequest.class).requiredLastDay()))));
    }

    private void assign(Context ctx) {
        CreateAssignmentRequest request = json.read(ctx, CreateAssignmentRequest.class);
        json.reply(ctx, 201, AssignmentResponse.from(assignments.assign(request.requiredAssigneeType(),
                request.requiredAssigneeId(), request.requiredScheduleId(), request.requiredValidFrom(),
                request.optionalValidTo(), request.calendarId())));
    }

    private void listOrFindByAssignee(Context ctx) {
        String assigneeId = ctx.queryParam("assigneeId");
        json.reply(ctx, 200, AssignmentResponse.from(assigneeId == null ? assignments.list() : assignments.listFor(assigneeId)));
    }
}
