package software.ulpgc.attendance.authentication;

import software.ulpgc.attendance.authentication.architecture.model.EmployeeStatus;
import software.ulpgc.attendance.authentication.architecture.ports.out.EmployeeDirectoryPort;

import java.util.Set;
import java.util.UUID;

public class FakeEmployeeDirectory implements EmployeeDirectoryPort {
    public static final UUID BOSS = new UUID(1, 1);
    public static final UUID ANA = new UUID(1, 2);
    public static final UUID LUIS = new UUID(1, 3);
    public static final UUID FORMER = new UUID(1, 4);

    @Override
    public EmployeeStatus statusOf(UUID employeeId) {
        if (employeeId.equals(FORMER)) return EmployeeStatus.INACTIVE;
        return Set.of(BOSS, ANA, LUIS).contains(employeeId) ? EmployeeStatus.ACTIVE : EmployeeStatus.NOT_FOUND;
    }
}
