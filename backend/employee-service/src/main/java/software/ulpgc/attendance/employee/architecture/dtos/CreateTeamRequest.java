package software.ulpgc.attendance.employee.architecture.dtos;

import java.util.Objects;

public record CreateTeamRequest(String name) {

    public String requiredName() {
        return Objects.requireNonNull(name, "name is required.");
    }
}
