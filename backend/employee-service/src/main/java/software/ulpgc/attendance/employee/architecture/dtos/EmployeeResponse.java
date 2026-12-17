package software.ulpgc.attendance.employee.architecture.dtos;

import software.ulpgc.attendance.employee.architecture.model.Employee;

import java.util.List;

public record EmployeeResponse(String id, String code, String fullName, boolean active, String createdAt) {

    public static EmployeeResponse from(Employee employee) {
        return new EmployeeResponse(employee.id().toString(), employee.code(), employee.fullName(),
                employee.active(), employee.createdAt().toString());
    }

    public static List<EmployeeResponse> from(List<Employee> employees) {
        return employees.stream().map(EmployeeResponse::from).toList();
    }
}
