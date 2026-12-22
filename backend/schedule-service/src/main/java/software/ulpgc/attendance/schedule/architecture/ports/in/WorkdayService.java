package software.ulpgc.attendance.schedule.architecture.ports.in;

import software.ulpgc.attendance.schedule.architecture.model.ExpectedWorkday;

import java.time.LocalDate;
import java.util.List;

public interface WorkdayService {
    List<ExpectedWorkday> expectedWorkdays(String employeeId, LocalDate from, LocalDate to);
}
