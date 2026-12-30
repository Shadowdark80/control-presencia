package software.ulpgc.attendance.authentication.infrastructure.adapters.http.commands;

import software.ulpgc.attendance.authentication.architecture.dtos.AccountRequest;
import software.ulpgc.attendance.authentication.architecture.dtos.AccountResponse;
import software.ulpgc.attendance.authentication.architecture.model.Identity;
import software.ulpgc.attendance.authentication.infrastructure.adapters.http.Command;
import software.ulpgc.attendance.authentication.infrastructure.adapters.http.Input;
import software.ulpgc.attendance.authentication.infrastructure.adapters.http.Output;
import software.ulpgc.attendance.authentication.infrastructure.adapters.http.Services;

public record CreateAccountCommand(Services services, Input input, Output output) implements Command {

    @Override
    public void execute() {
        Identity author = services.identities().identify(input.token());
        AccountRequest request = input.body(AccountRequest.class);
        output.reply(201, AccountResponse.from(services.accounts().create(author, request.toNewAccount())));
    }
}
