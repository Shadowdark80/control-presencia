package software.ulpgc.attendance.employee.architecture.ports.in;

import software.ulpgc.attendance.employee.architecture.model.Employee;

import java.util.List;

public interface EmployeeService {
    Employee register(String code, String fullName);

    Employee get(String employeeId);

    Employee findByCode(String code);

    List<Employee> list();

    Employee deactivate(String employeeId);
}
