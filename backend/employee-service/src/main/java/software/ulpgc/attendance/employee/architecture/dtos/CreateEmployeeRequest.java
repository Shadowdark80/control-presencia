package software.ulpgc.attendance.employee.architecture.dtos;

import java.util.Objects;

public record CreateEmployeeRequest(String code, String fullName) {

    public String requiredCode() {
        return Objects.requireNonNull(code, "code is required.");
    }

    public String requiredFullName() {
        return Objects.requireNonNull(fullName, "fullName is required.");
    }
}
