package software.ulpgc.attendance.authentication.infrastructure.adapters.http.commands;

import software.ulpgc.attendance.authentication.architecture.dtos.EventResponse;
import software.ulpgc.attendance.authentication.architecture.model.Identity;
import software.ulpgc.attendance.authentication.infrastructure.adapters.http.Command;
import software.ulpgc.attendance.authentication.infrastructure.adapters.http.Input;
import software.ulpgc.attendance.authentication.infrastructure.adapters.http.Output;
import software.ulpgc.attendance.authentication.infrastructure.adapters.http.Services;

public record ListEventsCommand(Services services, Input input, Output output) implements Command {

    @Override
    public void execute() {
        Identity author = services.identities().identify(input.token());
        output.reply(200, EventResponse.from(services.audit().latestEvents(author)));
    }
}
