package software.ulpgc.attendance.authentication.architecture.dtos;

import software.ulpgc.attendance.authentication.architecture.model.NewAccount;
import software.ulpgc.attendance.authentication.architecture.model.Password;
import software.ulpgc.attendance.authentication.architecture.model.Username;

import java.util.UUID;

public record AccountRequest(String employeeId, String username, String password, String role) {

    public NewAccount toNewAccount() {
        return new NewAccount(UUID.fromString(Required.value(employeeId, "employeeId")), new Username(username),
                Password.createNewPassword(password), Required.role(role));
    }
}
