package software.ulpgc.attendance.authentication.infrastructure.adapters.http.commands;

import software.ulpgc.attendance.authentication.infrastructure.adapters.http.Command;
import software.ulpgc.attendance.authentication.infrastructure.adapters.http.Output;

import java.util.Map;

public record HealthCommand(Output output) implements Command {

    @Override
    public void execute() {
        output.reply(200, Map.of("status", "UP"));
    }
}
